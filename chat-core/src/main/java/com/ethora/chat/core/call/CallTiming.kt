package com.ethora.chat.core.call

import java.util.concurrent.ConcurrentHashMap

/**
 * Ring timing shared by caller and callee (web `calls/callTiming.ts`, DPP-890 / DPP-818).
 * Pure functions so the deadlines are unit-tested without clocks.
 */
object CallTiming {
    /** Backend call TTL: how long a call rings. */
    const val CALL_RING_TIMEOUT_MS = 60_000L

    /** Answer stops being offered this long before the ring ends (time to connect). */
    const val CALL_ANSWER_BUFFER_MS = 5_000L

    /** After the ring window the caller waits this long for the server's final state. */
    const val CALL_RESULT_DELIVERY_TIMEOUT_MS = 5_000L

    /** Callee: last moment Answer is offered. [ringExpiresAt] is the trusted server deadline. */
    fun answerUntil(ringExpiresAt: Long?, tokenIssuedAt: Long, jwtExpiresAt: Long? = null): Long {
        val fromRing = (ringExpiresAt ?: (tokenIssuedAt + CALL_RING_TIMEOUT_MS)) - CALL_ANSWER_BUFFER_MS
        return if (jwtExpiresAt == null) fromRing else minOf(fromRing, jwtExpiresAt - CALL_ANSWER_BUFFER_MS)
    }

    /** Caller: when to give up and show "No answer". */
    fun outgoingResultDeadline(ringExpiresAt: Long?, startedAt: Long): Long =
        (ringExpiresAt ?: (startedAt + CALL_RING_TIMEOUT_MS)) + CALL_RESULT_DELIVERY_TIMEOUT_MS

    /**
     * Web `shouldIgnoreIncomingToken`: an incoming token never interrupts a call that is
     * dialling, connecting or live; the same ring is never restarted; a different callId
     * replaces a ring whose cancel was lost.
     */
    fun shouldIgnoreIncomingToken(state: CallState, roomJid: String, callId: String?): Boolean {
        if (state.phase == CallPhase.IDLE || state.phase == CallPhase.ERROR) return false
        if (state.phase != CallPhase.RINGING_INCOMING || state.direction != CallDirection.INCOMING) return true
        val next = callId?.takeIf { it.isNotBlank() }
        if (next != null || state.callId != null) return next == state.callId
        return state.roomJid.orEmpty() == roomJid
    }
}

/** The moment both sides were in a LiveKit call, so both show the same time (RN `useSharedCallElapsed`). */
object CallAnchor {
    /** LiveKit reports the join time in seconds or milliseconds depending on the version. */
    fun toMs(joinedAt: Long?): Long? = joinedAt?.takeIf { it > 0 }?.let { if (it < 100_000_000_000L) it * 1000 else it }

    /**
     * 1:1: when the later of the two joined. Group: when the first person joined, once at least
     * two are in. Null while we are alone; [now] when the server did not say.
     */
    fun anchor(isGroup: Boolean, localJoinedAt: Long?, remoteJoinedAt: List<Long?>, now: Long): Long? {
        if (remoteJoinedAt.isEmpty()) return null
        val local = toMs(localJoinedAt)
        val remotes = remoteJoinedAt.mapNotNull { toMs(it) }
        val at = if (isGroup) {
            val joins = listOfNotNull(local) + remotes
            if (joins.size >= 2) joins.min() else now
        } else {
            val remote = remotes.firstOrNull()
            if (local != null && remote != null) maxOf(local, remote) else now
        }
        return minOf(at, now)
    }
}

/**
 * Calls this device already accepted, declined or saw end (web/RN "handled calls"): a replayed
 * call-token or push for one of them never rings again. Kept for [TTL_MS].
 */
object HandledCalls {
    const val TTL_MS = 120_000L
    private val handled = ConcurrentHashMap<String, Long>()

    /** `callId`, else `room:<bare room>`, else `incoming-call`. */
    fun key(callId: String?, roomBareName: String?): String = when {
        !callId.isNullOrBlank() -> callId
        !roomBareName.isNullOrBlank() -> "room:${roomBareName.substringBefore('@')}"
        else -> "incoming-call"
    }

    fun mark(callId: String?, roomBareName: String?, now: Long = System.currentTimeMillis()) {
        if (callId.isNullOrBlank() && roomBareName.isNullOrBlank()) return
        handled[key(callId, roomBareName)] = now
    }

    fun isHandled(callId: String?, roomBareName: String?, now: Long = System.currentTimeMillis()): Boolean {
        handled.entries.removeIf { now - it.value > TTL_MS }
        // A call with an id is matched by id only: a new call in the same room still rings.
        return handled.containsKey(key(callId, roomBareName))
    }

    fun clear() = handled.clear()
}
