package com.ethora.chat.core.store

import com.ethora.chat.core.models.Message

/**
 * "Read up to here" markers, in server time only. A marker taken from a fast device clock lands in
 * the future, and since markers only move forward no correct one could ever replace it.
 */
object ReadMarkers {
    /** How far ahead a marker must be before it is taken for a wrong clock's leftover. */
    const val FUTURE_TOLERANCE_MS = 5 * 60 * 1000L

    /** Server time of the newest message the server has. Unsent ones carry the device's time. */
    fun newestAcked(messages: List<Message>): Long = messages
        .asSequence()
        .filter { it.id != "delimiter-new" && it.pending != true && it.sendFailed != true }
        .maxOfOrNull { (it.timestamp ?: 0L).takeIf { ts -> ts > 0 } ?: it.date.time } ?: 0L

    /**
     * The marker for a room being left. [boundary] is the newest message the reader reached when
     * they had scrolled up. 0 means there is nothing to anchor to: write no marker.
     */
    fun onLeave(newestAcked: Long, existing: Long, boundary: Long?): Long {
        val base = if (newestAcked > 0) newestAcked else existing.coerceAtLeast(0L)
        if (boundary == null || boundary <= 0L) return base
        return if (base > 0) minOf(boundary, base) else 0L
    }

    /** Both past everything the room has and past real time: only a wrong clock explains it. */
    fun isCorruptFuture(marker: Long, newestAcked: Long, now: Long = System.currentTimeMillis()): Boolean =
        marker > 0 && newestAcked > 0 &&
            marker > newestAcked + FUTURE_TOLERANCE_MS && marker > now + FUTURE_TOLERANCE_MS

    /** Forward only, except over a corrupt marker, and never to a corrupt one. */
    fun shouldReplace(current: Long, next: Long, newestAcked: Long, now: Long = System.currentTimeMillis()): Boolean {
        if (next <= 0L || isCorruptFuture(next, newestAcked, now)) return false
        return next > current || isCorruptFuture(current, newestAcked, now)
    }
}

/** Unread rules that use the server's own count (`unreadCount` of GET /chats/my). */
object UnreadRules {
    /**
     * [local] is what the loaded messages say. The server's count is a floor until the reader has
     * gone past the last message it covered; messages newer than it are added on top.
     */
    fun withServerCount(
        local: Int,
        serverCount: Int?,
        newerThanSeed: Int,
        lastViewed: Long,
        serverLastMessageAt: Long
    ): Int {
        if (serverCount == null || serverCount <= 0) return local
        val readPast = lastViewed > 0 && serverLastMessageAt > 0 && lastViewed >= serverLastMessageAt
        return if (readPast) local else maxOf(local, serverCount + newerThanSeed)
    }

    /** A room without a marker counts from now on, unless the server says something is unread. */
    fun needsSeed(lastViewed: Long?, serverCount: Int?): Boolean = (lastViewed ?: 0L) <= 0L && (serverCount ?: 0) <= 0
}
