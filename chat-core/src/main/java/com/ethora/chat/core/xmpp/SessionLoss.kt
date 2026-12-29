package com.ethora.chat.core.xmpp

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The XMPP password is gone for good: it was rejected and a refresh could not produce a
 * working one (RN `markAuthRecoveryFailed`). One failed recovery is forgiven, the second
 * in a row ends the session.
 */
object SessionLoss {
    const val MAX_RECOVERY_FAILURES = 2

    private val _expired = MutableStateFlow(false)
    /** True after the SDK signed the user out because of a lost session. Reset by the next login. */
    val expired: StateFlow<Boolean> = _expired.asStateFlow()

    fun isLost(consecutiveFailures: Int): Boolean = consecutiveFailures >= MAX_RECOVERY_FAILURES

    /** True when a recovery gave nothing the server has not already rejected. */
    fun recoveryFailed(rejectedPassword: String, freshPassword: String?): Boolean =
        freshPassword.isNullOrBlank() || freshPassword == rejectedPassword

    internal fun setExpired(value: Boolean) {
        _expired.value = value
    }
}
