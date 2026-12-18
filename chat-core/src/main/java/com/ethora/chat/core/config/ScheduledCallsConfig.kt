package com.ethora.chat.core.config

/**
 * Scheduled calls (web `scheduledCalls`). Booking only decides WHEN; the call itself goes
 * through the normal call path.
 *
 * @param enabled Default: on whenever `videoCalls.enabled`; false hides "Schedule call" and Join.
 * @param onOpenError Called when a call link or reminder cannot be opened:
 *   reason `not-found`, `not-a-member`, `cancelled` or `network`.
 * @param hosts Extra https hosts for `https://<host>/call/<slug>`; app.chat.ethora.com always works.
 * @param schemes Custom URL schemes (without "://"); null accepts any custom scheme.
 */
data class ScheduledCallsConfig(
    val enabled: Boolean? = null,
    val onOpenError: ((slug: String, reason: String) -> Unit)? = null,
    val hosts: List<String>? = null,
    val schemes: List<String>? = null
)
