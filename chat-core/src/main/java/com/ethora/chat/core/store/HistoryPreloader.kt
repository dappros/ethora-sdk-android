package com.ethora.chat.core.store

import android.util.Log
import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.config.HistoryPreloadMode
import com.ethora.chat.core.config.HistoryQoSSettings
import com.ethora.chat.core.models.HistoryPreloadState
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.xmpp.HistoryPage
import com.ethora.chat.core.xmpp.TimestampUtils
import com.ethora.chat.core.xmpp.XMPPClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** `ChatConfig.historyPreload` and the older `historyQoS` names, as numbers. */
data class ResolvedHistoryPreload(
    val mode: HistoryPreloadMode,
    /** 0: no limit. */
    val topRooms: Int,
    val concurrency: Int,
    /** The preview pass; null when the preload has a single pass. */
    val firstPassSize: Int?,
    val secondPassSize: Int
) {
    companion object {
        const val DEFAULT_TOP_ROOMS = 8
        const val DEFAULT_CONCURRENCY = 3

        fun of(config: ChatConfig?): ResolvedHistoryPreload {
            val own = config?.historyPreload
            val qos = config?.xmppSettings?.historyQoS ?: HistoryQoSSettings()
            val mode = own?.mode ?: HistoryPreloadMode.STAGED
            fun Int?.positive() = this?.takeIf { it > 0 }
            return ResolvedHistoryPreload(
                mode = mode,
                topRooms = if (mode == HistoryPreloadMode.ALL) 0
                else own?.topRooms.positive() ?: qos.preloadTopKRooms.positive() ?: DEFAULT_TOP_ROOMS,
                concurrency = own?.concurrency.positive() ?: qos.stagedPreloadConcurrency.positive() ?: DEFAULT_CONCURRENCY,
                firstPassSize = if (qos.stagedPreloadEnabled) maxOf(1, qos.stagedPreloadFirstPassSize) else null,
                secondPassSize = maxOf(1, qos.stagedPreloadSecondPassSize)
            )
        }
    }
}

/** Which rooms a preload pass covers, and in what order. Pure, so it is unit-tested. */
internal object HistoryPreloadPlan {
    /** The preview pass covers this many times `topRooms` rooms that have no preview yet. */
    const val PREVIEW_ROOM_FACTOR = 4

    fun activity(room: Room): Long = room.lastMessageTimestamp?.takeIf { it > 0 }
        ?: room.lastMessage?.date?.time
        ?: TimestampUtils.getTimestampFromUnknown(room.updatedAt ?: room.createdAt)

    private fun ranked(rooms: List<Room>, activeJid: String?): List<Room> = rooms.sortedWith(
        compareByDescending<Room> { it.jid == activeJid }
            .thenByDescending { activity(it) }
            .thenBy { it.jid }
    )

    /**
     * Top N by recent activity first, then without the rooms already done. The other way round
     * every reconnect would slide the window down the list until "top N" had become "all".
     */
    fun full(rooms: List<Room>, activeJid: String?, limit: Int): List<String> =
        ranked(rooms, activeJid).let { if (limit > 0) it.take(limit) else it }
            .filter { it.historyPreloadState != HistoryPreloadState.DONE }
            .map { it.jid }

    /** Rooms the list has nothing to show for. Here the limit counts only those. */
    fun preview(rooms: List<Room>, activeJid: String?, limit: Int, hasMessages: (String) -> Boolean): List<String> =
        ranked(rooms, activeJid)
            .filter { it.historyPreloadState != HistoryPreloadState.DONE }
            .filter { it.lastMessage?.body.isNullOrBlank() && !hasMessages(it.jid) }
            .let { if (limit > 0) it.take(limit * PREVIEW_ROOM_FACTOR) else it }
            .map { it.jid }

    /** A room the user opened meanwhile goes first. */
    fun pickNext(queue: List<String>, activeJid: String?): String? =
        queue.firstOrNull { it == activeJid } ?: queue.firstOrNull()

    /** Every message of a full page is unread: there may be more further back. */
    fun needsMoreForUnread(page: List<Message>, pageSize: Int, lastViewed: Long): Boolean {
        if (lastViewed <= 0 || page.size < pageSize) return false
        val oldest = page.minOfOrNull { it.timestamp ?: it.date.time } ?: return false
        return oldest > lastViewed
    }
}

/**
 * Fills the room list in the background (RN `historyPreloadScheduler`): a one-message preview for
 * rooms without one, then a page for the most active rooms. The rest load when they are opened.
 */
object HistoryPreloader {
    private const val TAG = "HistoryPreloader"
    private const val RETRIES = 2
    private const val MAX_UNREAD_PAGES = 8
    private const val JOIN_TIMEOUT_MS = 3_000L
    private const val FIRST_WAVE = 30
    private const val BACKGROUND_PAUSE_MS = 400L

    private val mutex = Mutex()

    suspend fun run(client: XMPPClient, config: ChatConfig? = ChatStore.getConfig()) {
        val settings = ResolvedHistoryPreload.of(config)
        if (settings.mode == HistoryPreloadMode.OFF) return
        // One sweep at a time: a second one finds the first one's rooms done.
        mutex.withLock {
            val activeJid = RoomStore.currentRoom.value?.jid
            settings.firstPassSize?.let { size ->
                val rooms = HistoryPreloadPlan.preview(RoomStore.rooms.value, activeJid, settings.topRooms) {
                    MessageStore.getMessagesForRoom(it).isNotEmpty()
                }
                sweep(client, rooms, size, settings.concurrency, markDone = false)
            }
            val rooms = HistoryPreloadPlan.full(RoomStore.rooms.value, activeJid, settings.topRooms)
            sweep(client, rooms, settings.secondPassSize, settings.concurrency, markDone = true)
        }
    }

    private suspend fun sweep(client: XMPPClient, rooms: List<String>, pageSize: Int, concurrency: Int, markDone: Boolean) {
        if (rooms.isEmpty()) return
        val queue = ArrayList(rooms)
        val lock = Any()
        var started = 0
        coroutineScope {
            repeat(minOf(concurrency, rooms.size)) {
                launch {
                    while (true) {
                        val jid = synchronized(lock) {
                            HistoryPreloadPlan.pickNext(queue, RoomStore.currentRoom.value?.jid)?.also {
                                queue.remove(it)
                                started++
                            }
                        } ?: break
                        loadRoom(client, jid, pageSize, markDone)
                        // Past the first wave, leave the socket some air for the user.
                        if (started > FIRST_WAVE) delay(BACKGROUND_PAUSE_MS)
                    }
                }
            }
        }
    }

    private suspend fun loadRoom(client: XMPPClient, jid: String, pageSize: Int, markDone: Boolean) {
        val before = RoomStore.getRoomByJid(jid) ?: return
        // Opened, or preloaded by another path, while it waited.
        if (before.historyPreloadState == HistoryPreloadState.DONE) return
        if (markDone) RoomStore.setHistoryPreloadState(jid, HistoryPreloadState.LOADING)
        for (attempt in 0..RETRIES) {
            try {
                client.ensureRoomPresence(jid, JOIN_TIMEOUT_MS, true, "history_preload")
                val page = client.getHistoryPage(jid, max = pageSize, beforeMessageId = null)
                if (page.ok) {
                    loadUnreadTail(client, jid, page, pageSize)
                    if (markDone) RoomStore.setHistoryPreloadState(jid, HistoryPreloadState.DONE)
                    return
                }
            } catch (e: CancellationException) {
                RoomStore.setHistoryPreloadState(jid, HistoryPreloadState.IDLE)
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Preload failed for $jid", e)
            }
            if (!client.isFullyConnected()) break
            if (attempt < RETRIES) delay(240L shl attempt)
        }
        if (markDone) RoomStore.setHistoryPreloadState(jid, HistoryPreloadState.ERROR)
    }

    /** The unread badge counts loaded messages, so read back until the marker (or the budget) is reached. */
    private suspend fun loadUnreadTail(client: XMPPClient, jid: String, first: HistoryPage, pageSize: Int) {
        if (first.messages.isNotEmpty()) MessageStore.addMessages(jid, first.messages)
        if (pageSize < 2) return
        val lastViewed = RoomStore.getRoomByJid(jid)?.lastViewedTimestamp ?: 0L
        var page = first
        for (extra in 0 until MAX_UNREAD_PAGES) {
            val cursor = page.first ?: return
            if (page.complete || !HistoryPreloadPlan.needsMoreForUnread(page.messages, pageSize, lastViewed)) return
            page = client.getHistoryPage(jid, max = pageSize, beforeMessageId = cursor.toString())
            if (!page.ok || page.messages.isEmpty()) return
            MessageStore.addMessages(jid, page.messages)
        }
    }
}
