package com.ethora.chat.core.store

import android.util.Log
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.xmpp.HistoryPage
import com.ethora.chat.core.xmpp.XMPPClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Pulls what each room missed while the stream was down (RN `updateMessagesTillLast`): pages going
 * back from the newest until the message that was newest before the gap. That anchor is taken while
 * the stream is down ([captureAnchors]) and kept until its gap is closed, so a live message or a
 * failed page never hides a hole. A gap of more than [PAGES] pages replaces the cache instead,
 * except in the open room, which is read to the end. Rooms with nothing cached have no gap.
 */
object IncrementalHistoryLoader {
    private const val TAG = "IncrementalHistoryLoader"
    private const val PAGES = 4
    private const val STAGGER_MS = 125L
    /** Page size once an open room needs more than [PAGES] pages. */
    private const val DEEP_PAGE = 50
    private val RETRY_DELAYS_MS = listOf(1_000L, 3_000L)
    private val ARCHIVE_ID = Regex("^\\d{13,}$")
    private val mutex = Mutex()

    /** Rooms with a gap that is not closed yet, and the newest message before it. */
    private val gaps = java.util.concurrent.ConcurrentHashMap<String, RoomAnchor>()

    internal data class RoomAnchor(
        val id: String?,
        val xmppId: String?,
        val timestamp: Long
    )

    /** Last non-pending, non-delimiter message. Matches web's
     * `getAnchorFromRoom`: scans from newest → oldest and picks the first
     * message that was actually delivered. */
    internal fun anchorOf(cached: List<Message>): RoomAnchor? {
        if (cached.isEmpty()) return null
        val sorted = cached.sortedBy { it.timestamp ?: it.date.time }
        for (i in sorted.indices.reversed()) {
            val m = sorted[i]
            if (m.id == "delimiter-new") continue
            if (m.pending == true || m.sendFailed == true) continue
            if (m.body.isBlank() && m.isMediafile != "true") continue
            return RoomAnchor(
                id = m.id,
                xmppId = m.xmppId,
                timestamp = serverTime(m)
            )
        }
        return null
    }

    /** 4-level fallback match, same priority as web's `anchorMatches`:
     *  stableKey (xmppId || id), then xmppId, then id, then timestamp. */
    internal fun anchorMatches(
        anchor: RoomAnchor,
        candidate: Message
    ): Boolean {
        val candidateStable = (candidate.xmppId ?: candidate.id).trim()
        val anchorStable = (anchor.xmppId ?: anchor.id).orEmpty().trim()
        if (anchorStable.isNotEmpty() && candidateStable.isNotEmpty() && anchorStable == candidateStable) return true

        if (!anchor.xmppId.isNullOrBlank() && !candidate.xmppId.isNullOrBlank() &&
            anchor.xmppId == candidate.xmppId) return true

        if (!anchor.id.isNullOrBlank() && anchor.id == candidate.id) return true

        val ts = serverTime(candidate)
        return ts > 0 && anchor.timestamp > 0 && ts == anchor.timestamp
    }

    /** An archive id starts with the server's own time; other rows may carry this device's. */
    private fun serverTime(message: Message): Long =
        (message.archiveId ?: message.id).takeIf { ARCHIVE_ID.matches(it) }?.take(13)?.toLongOrNull()
            ?: message.timestamp ?: message.date.time

    /** Call while the stream is down. A gap left from before keeps its older anchor. */
    fun captureAnchors() {
        MessageStore.messages.value.forEach { (jid, messages) -> captureAnchor(jid, messages) }
    }

    /** [cached] ends where the server's history may have gone on without us. */
    internal fun captureAnchor(jid: String, cached: List<Message>) {
        anchorOf(cached)?.let { gaps.putIfAbsent(jid, it) }
    }

    fun hasOpenGaps(): Boolean = gaps.isNotEmpty()

    internal fun openGap(jid: String): RoomAnchor? = gaps[jid]

    /** The cache of [jid] (of every room when null) is gone, and its gap with it. */
    internal fun forget(jid: String? = null) {
        if (jid == null) gaps.clear() else gaps.remove(jid)
    }

    /** The fetched stretch, with what arrived live meanwhile and local rows the server does not have yet. */
    internal fun replacement(fetched: List<Message>, cached: List<Message>): List<Message> {
        val ids = fetched.flatMapTo(HashSet()) { listOfNotNull(it.id, it.xmppId) }
        val from = fetched.minOfOrNull(::serverTime) ?: Long.MAX_VALUE
        val kept = cached.filter {
            (it.pending == true || it.sendFailed == true || serverTime(it) >= from) && it.id !in ids && it.xmppId !in ids
        }
        return (fetched + kept).distinctBy { it.id }.sortedBy { it.timestamp ?: it.date.time }
    }

    internal sealed interface GapResult {
        /** The pages join up with the cache. */
        object Closed : GapResult
        /** Too far for a closed room: show [fetched] only. */
        class Replace(val fetched: List<Message>) : GapResult
        /** A page did not come: the gap is still there. */
        object Open : GapResult
    }

    internal suspend fun closeGap(
        anchor: RoomAnchor,
        pageSize: Int,
        isRoomOpen: () -> Boolean,
        store: (List<Message>) -> Unit,
        fetch: suspend (size: Int, before: Long?) -> HistoryPage
    ): GapResult {
        val fetched = ArrayList<Message>()
        var cursor: Long? = null
        var pages = 0
        while (true) {
            val page = fetch(if (pages < PAGES) pageSize else DEEP_PAGE, cursor)
            if (!page.ok) return GapResult.Open
            if (page.messages.isNotEmpty()) {
                fetched.addAll(page.messages)
                store(page.messages)
            }
            val reached = page.messages.any { anchorMatches(anchor, it) || serverTime(it) <= anchor.timestamp }
            if (reached || page.complete) return GapResult.Closed
            pages++
            // The open room may show older pages the reader scrolled to: a refill would jump.
            if (pages >= PAGES && !isRoomOpen()) return GapResult.Replace(fetched)
            val next = page.first
            val before = cursor
            // Without progress the same page would come for ever.
            if (next == null || (before != null && next >= before)) return GapResult.Open
            cursor = next
        }
    }

    /** Closes every known gap, the open room's first. What fails stays known for the next call. */
    suspend fun updateMessagesTillLast(
        xmppClient: XMPPClient?,
        batchSize: Int = 5,
        messagesPerFetch: Int = 5
    ) {
        if (xmppClient == null) return
        mutex.withLock {
            val activeJid = RoomStore.currentRoom.value?.jid
            val rooms = gaps.keys.toList().sortedWith(
                compareByDescending<String> { it == activeJid }
                    .thenByDescending { RoomStore.getRoomByJid(it)?.lastMessageTimestamp ?: 0L }
                    .thenBy { it }
            )
            for (batch in rooms.chunked(maxOf(1, batchSize))) {
                if (!xmppClient.isFullyConnected()) return
                coroutineScope {
                    batch.forEachIndexed { index, jid ->
                        launch {
                            delay(index * STAGGER_MS)
                            for (wait in RETRY_DELAYS_MS + 0L) {
                                if (catchUp(xmppClient, jid, messagesPerFetch) || !xmppClient.isFullyConnected()) break
                                delay(wait)
                            }
                        }
                    }
                }
            }
        }
    }

    /** True when the room has no gap any more. */
    private suspend fun catchUp(client: XMPPClient, jid: String, pageSize: Int): Boolean {
        val anchor = gaps[jid] ?: return true
        val result = try {
            closeGap(
                anchor, pageSize,
                isRoomOpen = { jid == RoomStore.currentRoom.value?.jid },
                store = { MessageStore.addMessages(jid, it) }
            ) { size, before -> client.getHistoryPage(jid, max = size, beforeMessageId = before?.toString()) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Catch-up failed for $jid", e)
            return false
        }
        when (result) {
            GapResult.Open -> return false
            GapResult.Closed -> Unit
            is GapResult.Replace -> {
                MessageStore.replaceHistory(jid, replacement(result.fetched, MessageStore.getMessagesForRoom(jid)))
                // There is older history again, whatever was known about the cache before.
                RoomStore.getRoomByJid(jid)?.takeIf { it.historyComplete == true }
                    ?.let { RoomStore.updateRoom(it.copy(historyComplete = null)) }
            }
        }
        gaps.remove(jid, anchor)
        return true
    }
}
