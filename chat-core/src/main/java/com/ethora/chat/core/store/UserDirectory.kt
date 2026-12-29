package com.ethora.chat.core.store

import android.util.Log
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.RoomMember
import com.ethora.chat.core.networking.RoomManagementAPIHelper
import com.ethora.chat.core.networking.UserLookupOutcome
import com.ethora.chat.core.xmpp.EthoraEventParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/** Lookups that recently failed, so they are not repeated on every message. */
internal class NegativeUserCache {
    enum class Kind { NOT_FOUND, FORBIDDEN, ERROR }
    private data class Entry(val until: Long, val kind: Kind, val attempts: Int)

    private val entries = HashMap<String, Entry>()

    @Synchronized
    fun mark(id: String, kind: Kind, now: Long) {
        val attempts = (entries[id]?.takeIf { it.kind == Kind.ERROR }?.attempts ?: 0) + 1
        val ttl = if (kind == Kind.ERROR) ERROR_BACKOFF_MS[minOf(attempts, ERROR_BACKOFF_MS.size) - 1] else ANSWER_TTL_MS
        entries[id] = Entry(now + ttl, kind, attempts)
    }

    /** An expired error is kept, so the next one waits longer. */
    @Synchronized
    fun blocks(id: String, now: Long): Boolean = (entries[id]?.until ?: 0L) > now

    @Synchronized
    fun forget(id: String) { entries.remove(id) }

    @Synchronized
    fun clear() = entries.clear()

    companion object {
        const val ANSWER_TTL_MS = 10 * 60_000L
        val ERROR_BACKOFF_MS = longArrayOf(5_000L, 30_000L)
    }
}

/**
 * Names and pictures of senders the room's member list does not cover: GET /chats/my returns at
 * most 30 members of a big room, so older messages came from people it does not name. Unknown
 * senders are looked up on demand and written into the messages that show them.
 */
object UserDirectory {
    private const val TAG = "UserDirectory"
    private const val DEBOUNCE_MS = 150L
    private const val CONCURRENCY = 4
    private const val MAX_PENDING = 200
    private const val ROOM_RETRY_MS = 30_000L

    /** More unknown senders than this in one room: its whole member list is read instead. */
    internal const val SINGLE_FETCH_LIMIT = 10

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val lock = Any()
    private val known = HashMap<String, RoomMember>()
    private val pending = LinkedHashMap<String, String>()
    private val inFlight = HashSet<String>()
    private val roomsDone = HashMap<String, Long>()
    private val negative = NegativeUserCache()
    private val permits = Semaphore(CONCURRENCY)
    private var debounce: Job? = null
    private var generation = 0

    /** `appId_userId`, the only shape the server can look up; null for anything else. */
    internal fun lookupId(raw: String?): String? =
        raw?.substringBefore('/')?.substringBefore('@')?.trim()?.takeIf { EthoraEventParser.isSafeKey(it, "") }

    internal fun hasName(message: Message): Boolean {
        val user = message.user
        if (!user.firstName.isNullOrBlank() || !user.lastName.isNullOrBlank()) return true
        val name = user.name?.takeIf { it.isNotBlank() } ?: return false
        return lookupId(name) != (lookupId(user.xmppUsername) ?: lookupId(user.id)) || lookupId(name) == null
    }

    private fun senderId(message: Message): String? = lookupId(message.user.xmppUsername) ?: lookupId(message.user.id)

    /** The room that has more than [SINGLE_FETCH_LIMIT] of the unknown senders, if any. */
    internal fun roomToFetch(wanted: Map<String, String>, isDone: (String) -> Boolean): String? =
        wanted.values.groupingBy { it }.eachCount()
            .filter { it.value > SINGLE_FETCH_LIMIT && !isDone(it.key) }
            .maxByOrNull { it.value }?.key

    /** Names already known are filled in at once; the rest are looked up. Cheap to call on every write. */
    fun withKnownSenders(roomJid: String, messages: List<Message>): List<Message> {
        if (messages.none { !hasName(it) && it.isSystemMessage != "true" }) return messages
        val wanted = LinkedHashSet<String>()
        val result = messages.map { message ->
            if (hasName(message) || message.isSystemMessage == "true") return@map message
            val id = senderId(message) ?: return@map message
            val member = synchronized(lock) { known[id] } ?: memberOf(roomJid, id)
            if (member == null) wanted.add(id)
            member?.let { named(message, it) } ?: message
        }
        request(roomJid, wanted)
        return result
    }

    private fun memberOf(roomJid: String, id: String): RoomMember? =
        RoomStore.getRoomByJid(roomJid)?.members?.firstOrNull {
            lookupId(it.xmppUsername) == id && (!it.firstName.isNullOrBlank() || !it.lastName.isNullOrBlank())
        }

    private fun named(message: Message, member: RoomMember): Message {
        val full = listOfNotNull(member.firstName, member.lastName).filter { it.isNotBlank() }.joinToString(" ")
        return message.copy(
            user = message.user.copy(
                firstName = member.firstName ?: message.user.firstName,
                lastName = member.lastName ?: message.user.lastName,
                name = full.ifBlank { message.user.name },
                profileImage = member.profileImage ?: message.user.profileImage
            )
        )
    }

    private fun request(roomJid: String, ids: Set<String>) {
        if (ids.isEmpty() || UserStore.token.value.isNullOrBlank()) return
        val now = System.currentTimeMillis()
        synchronized(lock) {
            var added = false
            ids.forEach { id ->
                if (id in known || id in inFlight || id in pending || negative.blocks(id, now)) return@forEach
                pending[id] = roomJid
                added = true
                if (pending.size > MAX_PENDING) pending.remove(pending.keys.first())
            }
            if (!added) return
            debounce?.cancel()
            debounce = scope.launch {
                delay(DEBOUNCE_MS)
                flush()
            }
        }
    }

    private fun flush() {
        val now = System.currentTimeMillis()
        val (wanted, started) = synchronized(lock) {
            val copy = LinkedHashMap(pending)
            pending.clear()
            inFlight.addAll(copy.keys)
            copy to generation
        }
        if (wanted.isEmpty()) return
        scope.launch {
            var left: Map<String, String> = wanted
            val roomJid = roomToFetch(wanted) { jid -> synchronized(lock) { (roomsDone[jid] ?: 0L) > now } }
            if (roomJid != null) {
                val members = runCatching { RoomManagementAPIHelper.getAllMembers(roomJid.substringBefore('@')) }
                    .onFailure { Log.d(TAG, "member list failed: ${it.message}") }.getOrNull()
                synchronized(lock) {
                    roomsDone[roomJid] = if (members != null) Long.MAX_VALUE else now + ROOM_RETRY_MS
                }
                if (isCurrent(started) && members != null) {
                    left = wanted - members.mapNotNull { lookupId(it.xmppUsername) }.toSet()
                    store(members)
                }
            }
            left.keys.forEach { id -> launch { permits.withPermit { fetchOne(id, started) } } }
            synchronized(lock) { if (generation == started) inFlight.removeAll(wanted.keys - left.keys) }
        }
    }

    private suspend fun fetchOne(id: String, started: Int) {
        if (!isCurrent(started)) return
        val outcome = RoomManagementAPIHelper.lookupUser(id)
        if (!isCurrent(started)) return
        synchronized(lock) { inFlight.remove(id) }
        val now = System.currentTimeMillis()
        when (outcome) {
            is UserLookupOutcome.Ok -> {
                negative.forget(id)
                store(listOf(outcome.user.copy(xmppUsername = id)))
            }
            is UserLookupOutcome.NotFound -> negative.mark(id, NegativeUserCache.Kind.NOT_FOUND, now)
            is UserLookupOutcome.Forbidden -> negative.mark(id, NegativeUserCache.Kind.FORBIDDEN, now)
            else -> negative.mark(id, NegativeUserCache.Kind.ERROR, now)
        }
    }

    private fun isCurrent(started: Int) = synchronized(lock) { generation == started }

    private fun store(members: List<RoomMember>) {
        val byId = members.mapNotNull { m -> lookupId(m.xmppUsername)?.let { it to m } }.toMap()
        if (byId.isEmpty()) return
        synchronized(lock) { known.putAll(byId) }
        MessageStore.applySenderProfiles { message ->
            if (hasName(message)) null else senderId(message)?.let(byId::get)?.let { named(message, it) }
        }
    }

    /** The server said this profile changed: every loaded message of theirs shows the new one. */
    fun onProfileChanged(id: String, member: RoomMember) {
        val key = lookupId(id) ?: return
        synchronized(lock) { known[key] = member }
        negative.forget(key)
        MessageStore.applySenderProfiles { message ->
            if (message.senderMasked || senderId(message) != key) null else named(message, member)
        }
    }

    /** Another account, or signed out: nothing found for the previous session is kept. */
    fun reset() {
        synchronized(lock) {
            generation++
            debounce?.cancel()
            known.clear()
            pending.clear()
            inFlight.clear()
            roomsDone.clear()
        }
        negative.clear()
    }
}
