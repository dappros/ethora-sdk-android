package com.ethora.chat.core.store

import com.ethora.chat.core.models.HistoryPreloadState
import com.ethora.chat.core.models.Room

fun normalizeRoomJid(inputJid: String, conferenceDomain: String?): String {
    if (inputJid.contains("@")) return inputJid
    if (conferenceDomain.isNullOrBlank()) return inputJid
    return "$inputJid@$conferenceDomain"
}

fun toBareRoomName(jid: String): String = jid.substringBefore("@")

fun findRoomByJid(rooms: List<Room>, targetJid: String): Room? {
    return rooms.firstOrNull { room ->
        room.jid == targetJid || toBareRoomName(room.jid) == toBareRoomName(targetJid)
    }
}

fun buildPlaceholderRoom(
    normalizedRoomJid: String,
    originalRoomJid: String?,
    titleOverride: String?
): Room {
    val bare = toBareRoomName(normalizedRoomJid)
    val resolvedTitle = titleOverride?.takeIf { it.isNotBlank() } ?: originalRoomJid ?: bare
    return Room(
        id = originalRoomJid?.ifBlank { bare } ?: bare,
        jid = normalizedRoomJid,
        name = resolvedTitle,
        title = resolvedTitle,
        historyPreloadState = HistoryPreloadState.IDLE,
        isPlaceholder = true,
        presenceReady = false
    )
}

/**
 * Merge an API-sourced / placeholder [room] over [existing]. Keeps local
 * unread/pending sticky so /chats/my refresh doesn't wipe them. Only safe
 * for API-sourced writes — `RoomStore.updateRoom` bypasses this.
 */
fun mergeSingleRoomPlaceholder(room: Room, existing: Room?): Room {
    if (existing == null) return room
    // The list may know a newer message than the server's preview (it arrived live).
    val keepPreview = existing.lastMessage != null &&
        (existing.lastMessageTimestamp ?: 0L) >= (room.lastMessageTimestamp ?: 0L)
    return room.copy(
        lastMessage = if (keepPreview) existing.lastMessage else room.lastMessage,
        lastMessageTimestamp = if (keepPreview) existing.lastMessageTimestamp else room.lastMessageTimestamp,
        apiUnreadCount = room.apiUnreadCount ?: existing.apiUnreadCount,
        apiUnreadSeededAt = room.apiUnreadSeededAt ?: existing.apiUnreadSeededAt,
        role = room.role ?: existing.role,
        // 0 means "no marker yet" (createRoomFromApi hardcodes 0 — the API
        // never carries real read markers), so it must fall through to the
        // existing value just like null. A plain `?:` would let the API's
        // hardcoded 0 wipe the local marker on every /chats/my refresh,
        // after which updateUnreadCount's `effectiveBaseline <= 0` guard
        // pins unread at 0 until something rewrites the marker.
        lastViewedTimestamp = room.lastViewedTimestamp?.takeIf { it > 0 }
            ?: existing.lastViewedTimestamp,
        unreadBaselineTimestamp = room.unreadBaselineTimestamp?.takeIf { it > 0 }
            ?: existing.unreadBaselineTimestamp,
        unreadMessages = room.unreadMessages.takeIf { it > 0 } ?: existing.unreadMessages,
        pendingMessages = room.pendingMessages.takeIf { it > 0 } ?: existing.pendingMessages,
        messageStats = room.messageStats ?: existing.messageStats,
        historyComplete = room.historyComplete ?: existing.historyComplete,
        historyPreloadState = if (room.historyPreloadState != HistoryPreloadState.IDLE) {
            room.historyPreloadState
        } else {
            existing.historyPreloadState
        },
        e2ee = if (room.e2eeKnown) room.e2ee else room.e2ee || existing.e2ee,
        e2eeKnown = room.e2eeKnown || existing.e2eeKnown,
        isPlaceholder = false,
        presenceReady = room.presenceReady || existing.presenceReady
    )
}
