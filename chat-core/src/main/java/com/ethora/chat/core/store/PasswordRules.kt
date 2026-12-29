package com.ethora.chat.core.store

/** The live checks of the change-password form (RN `ChangePassword`). */
data class PasswordRules(val current: String, val next: String, val again: String) {
    /** String key of the hint under "New password", or null. */
    val nextError: String?
        get() = when {
            next.isEmpty() -> null
            next.length < MIN_LENGTH -> "settings.password.tooShort"
            next == current -> "settings.password.sameAsCurrent"
            else -> null
        }

    /** String key of the hint under "Repeat new password", or null. */
    val againError: String? get() = if (again.isNotEmpty() && again != next) "settings.password.mismatch" else null

    val ready: Boolean
        get() = current.isNotEmpty() && next.length >= MIN_LENGTH && next == again && next != current

    companion object {
        const val MIN_LENGTH = 8

        /** Text for a refused change when the server gave no reason of its own. */
        fun failureKey(status: Int?): String =
            if (status == 400 || status == 401 || status == 403) "settings.password.wrongCurrent" else "settings.password.failed"
    }
}
