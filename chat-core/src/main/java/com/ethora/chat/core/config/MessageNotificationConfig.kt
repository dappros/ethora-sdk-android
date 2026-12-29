package com.ethora.chat.core.config

import androidx.compose.runtime.Composable
import com.ethora.chat.core.models.Message

/**
 * Notification horizontal position
 */
enum class NotificationHorizontalPosition {
    LEFT,
    RIGHT,
    CENTER
}

/**
 * Notification vertical position
 */
enum class NotificationVerticalPosition {
    TOP,
    BOTTOM
}

/**
 * Notification offset
 * Matches web: offset values can be number | string
 */
data class NotificationOffset(
    val top: Any? = null, // Float (number) or String (e.g., "20px", "1rem")
    val bottom: Any? = null,
    val left: Any? = null,
    val right: Any? = null
)

/**
 * Notification position
 */
data class NotificationPosition(
    val horizontal: NotificationHorizontalPosition? = null,
    val vertical: NotificationVerticalPosition? = null,
    val offset: NotificationOffset? = null
)

/**
 * Message notification parameters
 */
data class MessageNotificationParams(
    val roomJID: String,
    val messageId: String,
    val message: Message,
    val roomName: String,
    val senderName: String
)

/** One toast as a host [MessageNotificationConfig.customComponent] sees it. */
data class MessageNotificationProps(
    val id: String,
    val params: MessageNotificationParams,
    val timestamp: Long,
    val durationMs: Long,
    val onClose: () -> Unit,
    /** Opens the room (or runs [MessageNotificationConfig.onClick]). */
    val onNavigateToMessage: () -> Unit
)

/**
 * In-app notifications for a live message in a chat that is not open (RN `inAppNotifications`).
 * Off unless [enabled] is true. By default one banner slides in from the top for 4 s; an explicit
 * [position] or [customComponent] switches to stacked toasts ([maxNotifications], 3, for 30 s).
 */
data class MessageNotificationConfig(
    val enabled: Boolean? = null,
    val showInContext: Boolean? = null,
    val position: NotificationPosition? = null,
    val maxNotifications: Int? = null,
    val duration: Long? = null, // in milliseconds
    val onClick: ((MessageNotificationParams) -> Unit)? = null,
    val customComponent: (@Composable (MessageNotificationProps) -> Unit)? = null
)
