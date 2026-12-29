package com.ethora.chat.core.config

/**
 * Optional features that depend on backend routes not every deployment serves (web `features`).
 *
 * @param userBlock Shows "Block user" and enables the `/v1/chats/blocked` calls. Default false.
 * @param report "Report" on chats. Null keeps it shown; false hides it everywhere.
 */
data class FeaturesConfig(
    val userBlock: Boolean = false,
    val report: Boolean? = null
)

/** Web `AccountBlockedInfo`: the API refused the signed-in account (F7). */
data class AccountBlockedInfo(
    /** `suspended` or `archived`. */
    val blocked: String,
    /** `USER_SUSPENDED` or `USER_ARCHIVED`. */
    val code: String,
    val suspension: AccountSuspension? = null
)

data class AccountSuspension(
    val reasonCode: String = "other",
    val message: String? = null,
    val suspendedAt: String? = null,
    val until: String? = null,
    val supportContact: String? = null
)

/** Effective blocking switch: `features.userBlock == true && !disableUserBlock`. */
fun ChatConfig?.isUserBlockEnabled(): Boolean =
    this?.features?.userBlock == true && this.disableUserBlock != true
