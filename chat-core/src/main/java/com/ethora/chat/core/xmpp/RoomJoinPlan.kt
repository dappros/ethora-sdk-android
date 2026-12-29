package com.ethora.chat.core.xmpp

/** Order and pacing of the background MUC join sweep (RN `roomJoinSweep.ts`, `allRoomPresences.xmpp.ts`). */
object RoomJoinPlan {
    const val JOIN_TIMEOUT_MS = 5_000L
    const val PACING_MS = 30L
    val RETRY_DELAYS_MS = listOf(2_000L, 5_000L, 10_000L)

    /** Rooms still to join, most recently active first; equal scores keep the store order. */
    fun order(rooms: List<Pair<String, Long>>, isJoined: (String) -> Boolean): List<String> =
        rooms.filterNot { isJoined(it.first) }.sortedByDescending { it.second }.map { it.first }.distinct()

    /** Takes the next room: the open one jumps the queue, even when it was opened mid-sweep. */
    fun pickNext(queue: MutableList<String>, activeJid: String?): String? {
        if (queue.isEmpty()) return null
        val active = if (activeJid == null) -1 else queue.indexOf(activeJid)
        return queue.removeAt(if (active >= 0) active else 0)
    }
}
