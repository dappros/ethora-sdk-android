package com.ethora.chat.core.config

/**
 * Disable chat info configuration
 */
data class DisableChatInfoConfig(
    val disableHeader: Boolean? = null,
    val disableDescription: Boolean? = null,
    val disableType: Boolean? = null,
    val disableMembers: Boolean? = null,
    val hideMembers: Boolean? = null,
    val disableChatHeaderMenu: Boolean? = null,
    /** Hides the "more" menu of the chat profile. */
    val disableRoomMenu: Boolean? = null,
    /** The chat picture cannot be changed or removed, whatever the role. */
    val disableIconEdit: Boolean? = null,
    /** Tapping a member does not open their profile. */
    val disableMemberTap: Boolean? = null
)
