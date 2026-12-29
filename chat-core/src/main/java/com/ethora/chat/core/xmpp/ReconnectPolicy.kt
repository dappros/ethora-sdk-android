package com.ethora.chat.core.xmpp

/**
 * Reconnect rules of RN `xmppClient.ts`: exponential backoff clamped to 30 s and never
 * given up, a debounced forced reconnect, and the 30 s foreground watchdog.
 */
object ReconnectPolicy {
    const val BASE_DELAY_MS = 2_000L
    const val MAX_DELAY_MS = 30_000L
    /** Caps the exponent only; there is no limit on the number of attempts. */
    const val MAX_EXPONENT = 5
    const val FORCE_DEBOUNCE_MS = 2_000L
    const val WATCHDOG_INTERVAL_MS = 30_000L
    /** A connect that is still CONNECTING after this long is stuck. */
    const val STUCK_CONNECTING_MS = 30_000L
    const val ALIVE_PROBE_TIMEOUT_MS = 4_000L

    /** Delay before reconnect number [attempt] (1-based). */
    fun delayMs(attempt: Int): Long {
        val exponent = (attempt - 1).coerceIn(0, MAX_EXPONENT)
        return (BASE_DELAY_MS shl exponent).coerceAtMost(MAX_DELAY_MS)
    }

    fun canForce(now: Long, lastForcedAt: Long): Boolean = now - lastForcedAt >= FORCE_DEBOUNCE_MS

    /**
     * May a stream be opened now? Checked in the same step that claims the connect, so whoever is
     * second finds it taken. [replace] also takes down a live or stuck stream, unless one was
     * opened after the request ([openedSinceRequest]).
     */
    fun mayOpen(
        status: ConnectionStatus,
        connectingForMs: Long,
        suppressed: Boolean,
        replace: Boolean,
        openedSinceRequest: Boolean = false
    ): Boolean = when {
        suppressed -> false
        status == ConnectionStatus.CONNECTING ->
            replace && !openedSinceRequest && connectingForMs >= STUCK_CONNECTING_MS
        status == ConnectionStatus.ONLINE -> replace && !openedSinceRequest
        else -> true
    }

    enum class WatchdogAction { NONE, RECONNECT, PROBE }

    /** One watchdog tick. [suppressed] covers logout, a lost session and background suspension. */
    fun watchdog(
        status: ConnectionStatus,
        connectingForMs: Long,
        suppressed: Boolean,
        sendsAwaitingEcho: Boolean
    ): WatchdogAction = when {
        suppressed -> WatchdogAction.NONE
        status == ConnectionStatus.ONLINE ->
            // Unanswered sends mean a busy server, not a dead stream.
            if (sendsAwaitingEcho) WatchdogAction.NONE else WatchdogAction.PROBE
        status == ConnectionStatus.CONNECTING && connectingForMs < STUCK_CONNECTING_MS -> WatchdogAction.NONE
        else -> WatchdogAction.RECONNECT
    }
}
