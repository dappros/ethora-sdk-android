package com.ethora.chat.core.store

import android.util.Log
import com.ethora.chat.core.config.AccountBlockedInfo
import com.ethora.chat.core.config.AccountSuspension
import com.ethora.chat.core.config.isUserBlockEnabled
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.RoomType
import com.ethora.chat.core.networking.AgeLockedException
import com.ethora.chat.core.networking.AgeStatus
import com.ethora.chat.core.networking.FileAccess
import com.ethora.chat.core.networking.HttpStatusException
import com.ethora.chat.core.networking.RoomManagementAPIHelper
import com.ethora.chat.core.networking.SecureFileUrl
import com.ethora.chat.core.networking.TrustSafetyAPIHelper
import com.ethora.chat.core.networking.TrustSafetyPolicy
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * Sensitive media session state (web `trustSafety` slice, F2/F3): revealed and removed
 * messages, the app policy and the viewer's age. Never persisted; cleared on logout.
 */
object TrustSafetyStore {
    enum class Reveal { REVEALED, UNAVAILABLE, NEEDS_AGE, REMOVED }

    private val _revealed = MutableStateFlow<Set<String>>(emptySet())
    val revealed: StateFlow<Set<String>> = _revealed.asStateFlow()

    /** messageId -> `moderation` or `age-required`. */
    private val _blocked = MutableStateFlow<Map<String, String>>(emptyMap())
    val blocked: StateFlow<Map<String, String>> = _blocked.asStateFlow()

    private val policies = ConcurrentHashMap<String, TrustSafetyPolicy>()
    @Volatile private var age: AgeStatus? = null
    private val probeCache = object : LinkedHashMap<String, FileAccess>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, FileAccess>?) = size > 300
    }

    fun hide(messageId: String) {
        _revealed.value = _revealed.value - messageId
    }

    /** One tap on a covered media (no automatic retries). */
    suspend fun reveal(message: Message, isOwn: Boolean, afterDialog: Boolean = false): Reveal {
        if (isOwn) return revealed(message.id)
        val appId = ChatStore.getEffectiveAppId()
        val policy = policies[appId] ?: try {
            TrustSafetyAPIHelper.policy(appId).also { policies[appId] = it }
        } catch (e: Exception) {
            TrustSafetyPolicy(enabled = true, ageGate = true)
        }
        if (policy.ageGate) {
            val known = age ?: try { TrustSafetyAPIHelper.age().also { age = it } } catch (e: Exception) { null }
            when (known?.isAdult) {
                false -> return Reveal.UNAVAILABLE
                null -> return if (afterDialog) Reveal.UNAVAILABLE else Reveal.NEEDS_AGE
                true -> Unit
            }
        }
        val url = originalUrl(message) ?: return revealed(message.id)
        val key = url.substringBefore('?')
        val access = TrustSafetyAPIHelper.probe(SecureFileUrl.withFileToken(url))
        synchronized(probeCache) { probeCache[key] = access }
        return when (access) {
            FileAccess.MODERATION -> {
                _blocked.value = _blocked.value + (message.id to "moderation")
                Reveal.REMOVED
            }
            FileAccess.AGE_REQUIRED -> if (age?.isAdult != null || afterDialog) Reveal.UNAVAILABLE else Reveal.NEEDS_AGE
            FileAccess.FORBIDDEN -> Reveal.UNAVAILABLE
            FileAccess.OK, FileAccess.UNKNOWN -> revealed(message.id)
        }
    }

    /** Age dialog submit. Returns null on success, else the string key of the error. */
    suspend fun declareAge(dateOfBirth: String): String? = try {
        age = TrustSafetyAPIHelper.declareAge(dateOfBirth)
        null
    } catch (e: AgeLockedException) {
        "ts.age.locked"
    } catch (e: Exception) {
        "ts.age.error"
    }

    private fun revealed(id: String): Reveal {
        _revealed.value = _revealed.value + id
        return Reveal.REVEALED
    }

    private fun originalUrl(message: Message): String? {
        val attachments = message.attachments.orEmpty()
        return attachments.firstOrNull {
            !it.location.isNullOrBlank() && (it.mimetype.orEmpty().startsWith("image/") || it.mimetype.orEmpty().startsWith("video/"))
        }?.location ?: attachments.firstOrNull { !it.location.isNullOrBlank() }?.location
            ?: message.location?.takeIf { it.isNotBlank() }
    }

    /** Web F3 date rule: `YYYY-MM-DD`, year >= 1900, a real date, not after [today] (`YYYY-MM-DD`). */
    fun isValidDateOfBirth(value: String, today: String): Boolean {
        val m = Regex("^(\\d{4})-(\\d{2})-(\\d{2})$").find(value.trim()) ?: return false
        val (y, mo, d) = m.destructured
        if (y.toInt() < 1900) return false
        return try {
            java.time.LocalDate.of(y.toInt(), mo.toInt(), d.toInt())
            value.trim() <= today
        } catch (e: Exception) {
            false
        }
    }

    fun reset() {
        _revealed.value = emptySet()
        _blocked.value = emptyMap()
        policies.clear()
        age = null
        synchronized(probeCache) { probeCache.clear() }
    }
}

/**
 * Suspended accounts other than ours (web `suspendedPeersLookup.ts`, F6). Names are queued as
 * they appear; one batch after 250 ms quiet (max 1.5 s wait, 500 per request); an answer is
 * good for 5 min; a failure skips the name for 60 s; 404/405/501 turns lookups off.
 */
object SuspendedPeers {
    private const val TAG = "SuspendedPeers"
    private const val QUIET_MS = 250L
    private const val MAX_WAIT_MS = 1_500L
    private const val TTL_MS = 300_000L
    private const val FAILURE_SKIP_MS = 60_000L
    private const val MAX_BATCH = 500

    private val _suspended = MutableStateFlow<Set<String>>(emptySet())
    val suspended: StateFlow<Set<String>> = _suspended.asStateFlow()

    private val checkedAt = ConcurrentHashMap<String, Long>()
    private val skipUntil = ConcurrentHashMap<String, Long>()
    private val queue = LinkedHashSet<String>()
    private var firstQueuedAt = 0L
    private var flushJob: Job? = null
    @Volatile private var routeMissing = false
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private fun enabled(): Boolean = ChatStore.getConfig()?.disableSuspendedPeers != true && !routeMissing

    fun isSuspended(xmppUsername: String?): Boolean =
        xmppUsername != null && local(xmppUsername) in _suspended.value

    fun markSuspended(xmppUsername: String) {
        val name = local(xmppUsername)
        if (name.isEmpty()) return
        _suspended.value = _suspended.value + name
        checkedAt[name] = System.currentTimeMillis()
    }

    /** Ask about [names] (shown on screen). Self, recent answers and skipped names are left out. */
    fun watch(names: Collection<String?>, now: Long = System.currentTimeMillis()) {
        if (!enabled() || UserStore.token.value.isNullOrBlank()) return
        val self = local(UserStore.currentUser.value?.xmppUsername.orEmpty())
        val fresh = names.mapNotNull { it?.let(::local) }.filter { name ->
            name.isNotEmpty() && name != self &&
                (checkedAt[name]?.let { now - it >= TTL_MS } ?: true) &&
                (skipUntil[name]?.let { now >= it } ?: true)
        }
        if (fresh.isEmpty()) return
        synchronized(queue) {
            if (queue.isEmpty()) firstQueuedAt = now
            queue.addAll(fresh)
            flushJob?.cancel()
            val wait = minOf(QUIET_MS, (firstQueuedAt + MAX_WAIT_MS - now).coerceAtLeast(0))
            flushJob = scope.launch {
                delay(wait)
                flush()
            }
        }
    }

    private suspend fun flush() {
        val batch = synchronized(queue) {
            queue.take(MAX_BATCH).also { queue.removeAll(it.toSet()) }
        }
        if (batch.isEmpty()) return
        val now = System.currentTimeMillis()
        try {
            val result = TrustSafetyAPIHelper.suspendedStatus(batch)
            batch.forEach { checkedAt[it] = now }
            _suspended.value = (_suspended.value - batch.toSet()) + batch.filter { it in result }
        } catch (e: HttpStatusException) {
            if (e.status == 404 || e.status == 405 || e.status == 501) routeMissing = true
            batch.forEach { skipUntil[it] = now + FAILURE_SKIP_MS }
        } catch (e: Exception) {
            Log.w(TAG, "suspended-status lookup failed", e)
            batch.forEach { skipUntil[it] = now + FAILURE_SKIP_MS }
        }
        synchronized(queue) { if (queue.isNotEmpty()) scope.launch { flush() } }
    }

    private fun local(name: String) = name.trim().substringBefore('/').substringBefore('@')

    fun reset() {
        _suspended.value = emptySet()
        checkedAt.clear()
        skipUntil.clear()
        synchronized(queue) { queue.clear() }
        routeMissing = false
    }
}

/**
 * Users the signed-in user blocked (web `blockedUserIds`, F8), keyed the RN way: the part after
 * the last `_`, so `<appId>_<id>` and `<id>` match. Only active when blocking is enabled.
 */
object BlockedUsers {
    private val _ids = MutableStateFlow<Set<String>>(emptySet())
    val ids: StateFlow<Set<String>> = _ids.asStateFlow()
    @Volatile private var hydratedKey: String? = null

    fun keyOf(xmppUsername: String?): String =
        xmppUsername.orEmpty().substringBefore('@').substringAfterLast('_').lowercase()

    fun isBlocked(xmppUsername: String?): Boolean =
        ChatStore.getConfig().isUserBlockEnabled() && !xmppUsername.isNullOrBlank() && keyOf(xmppUsername) in _ids.value

    /** RN `blockAccountOf`: `<appId>_<local>` when the peer has no underscore. */
    fun accountOf(peer: String): String {
        val local = peer.substringBefore('@')
        if (local.contains('_')) return local
        val appId = UserStore.currentUser.value?.xmppUsername.orEmpty().substringBefore('_')
        return if (appId.isNotEmpty()) "${appId}_$local" else local
    }

    fun setAll(usernames: Collection<String>) {
        _ids.value = usernames.map(::keyOf).filter { it.isNotEmpty() }.toSet()
    }

    /** `GET /v1/chats/blocked` once per signed-in user. */
    suspend fun hydrateIfNeeded() {
        if (!ChatStore.getConfig().isUserBlockEnabled()) return
        val key = "${UserStore.currentUser.value?.xmppUsername}|${UserStore.token.value}"
        if (UserStore.token.value.isNullOrBlank() || hydratedKey == key) return
        hydratedKey = key
        try {
            setAll(RoomManagementAPIHelper.getBlockedUsers())
        } catch (e: Exception) {
            hydratedKey = null
        }
    }

    /**
     * Blocks [peer]: POST, add the id, remove the private rooms with them. Returns the jids of
     * the removed rooms, or null when the request failed.
     */
    suspend fun block(peer: String): List<String>? {
        try {
            RoomManagementAPIHelper.blockUser(accountOf(peer))
        } catch (e: Exception) {
            return null
        }
        val key = keyOf(peer)
        _ids.value = _ids.value + key
        val self = UserStore.currentUser.value?.xmppUsername.orEmpty().substringBefore('@')
        val removed = RoomStore.rooms.value.filter { room ->
            room.type == RoomType.PRIVATE && room.members.orEmpty().any {
                val local = it.xmppUsername.orEmpty().substringBefore('@')
                local != self && keyOf(local) == key
            }
        }.map { it.jid }
        removed.forEach { RoomStore.removeRoom(it) }
        return removed
    }

    /**
     * Unblocks [xmppUsername] and reloads the room list, so the private chats with them come
     * back. Returns false when the server refused.
     */
    suspend fun unblock(xmppUsername: String): Boolean {
        try {
            RoomManagementAPIHelper.unblockUser(accountOf(xmppUsername))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            return false
        }
        _ids.value = _ids.value - keyOf(xmppUsername)
        try {
            com.ethora.chat.core.networking.RoomsAPIHelper.getRooms().forEach { RoomStore.addRoom(it) }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("BlockedUsers", "Room list refresh after unblock failed", e)
        }
        return true
    }

    fun reset() {
        _ids.value = emptySet()
        hydratedKey = null
    }
}

/**
 * Own account suspended or archived (web `accountBlocked.ts`, F7). Learned from the API only
 * (403 + `USER_SUSPENDED` / `USER_ARCHIVED`); never from XMPP auth failures.
 */
object AccountStatus {
    private val _blocked = MutableStateFlow<AccountBlockedInfo?>(null)
    val blocked: StateFlow<AccountBlockedInfo?> = _blocked.asStateFlow()
    @Volatile private var userKey: String? = null

    /** Paths still allowed while blocked: session-start sign-in. */
    private val SIGN_IN = Regex("/v[12]/users/(login-with-email|login|client)(\\?|$)")

    fun isAllowedWhileBlocked(path: String): Boolean = SIGN_IN.containsMatchIn(path)

    fun isBlocked(): Boolean {
        val info = _blocked.value ?: return false
        val current = UserStore.currentUser.value?.xmppUsername
        // A different user signing in clears the block; a block learned before any user attaches to the next.
        if (userKey != null && current != null && current != userKey) {
            _blocked.value = null
            userKey = null
            return false
        }
        if (userKey == null && current != null) userKey = current
        return info.blocked.isNotEmpty()
    }

    /** Inspects an API error; records the block (and tells the host once) when it is one. */
    fun onApiError(status: Int, body: String?): Boolean {
        val info = parse(status, body) ?: return false
        if (_blocked.value == null) {
            userKey = UserStore.currentUser.value?.xmppUsername
            _blocked.value = info
            try {
                ChatStore.getConfig()?.onAccountBlocked?.invoke(info)
            } catch (e: Exception) {
                Log.w("AccountStatus", "onAccountBlocked threw", e)
            }
        }
        return true
    }

    internal fun parse(status: Int, body: String?): AccountBlockedInfo? {
        if (status != 403) return null
        val root = try {
            JsonParser.parseString(body.orEmpty()).takeIf { it.isJsonObject }?.asJsonObject
        } catch (e: Exception) {
            null
        } ?: return null
        fun JsonObject.str(k: String) = get(k)?.takeIf { it.isJsonPrimitive }?.asString
        fun JsonObject.obj(k: String) = get(k)?.takeIf { it.isJsonObject }?.asJsonObject
        val code = root.str("code")
            ?: root.obj("error")?.str("code")
            ?: root.get("errors")?.takeIf { it.isJsonArray }?.asJsonArray?.firstOrNull()
                ?.takeIf { it.isJsonObject }?.asJsonObject?.str("code")
        val kind = when (code) {
            "USER_SUSPENDED" -> "suspended"
            "USER_ARCHIVED" -> "archived"
            else -> return null
        }
        val s = root.obj("details")?.obj("suspension") ?: root.obj("suspension")
        val suspension = s?.let {
            AccountSuspension(
                reasonCode = it.str("reasonCode")?.takeIf { r -> r.isNotBlank() } ?: "other",
                message = it.str("message"),
                suspendedAt = it.str("suspendedAt"),
                until = it.str("until"),
                supportContact = it.str("supportContact")
            )
        }
        return AccountBlockedInfo(kind, code, suspension)
    }

    /** Web support-link rule; null when the value must stay plain text. */
    fun supportLink(value: String?): String? {
        val v = value?.trim().orEmpty()
        if (v.isEmpty()) return null
        val lower = v.lowercase()
        return when {
            lower.startsWith("http://") || lower.startsWith("https://") -> v
            lower.startsWith("mailto:") -> v.takeIf { it.contains('@') }
            Regex("^[a-z][a-z0-9+.-]*:").containsMatchIn(lower) -> null
            v.contains('@') -> "mailto:$v"
            Regex("^[A-Za-z0-9.-]+\\.[A-Za-z]{2,}(/\\S*)?$").matches(v) -> "https://$v"
            else -> null
        }
    }

    fun reset() {
        _blocked.value = null
        userKey = null
    }
}
