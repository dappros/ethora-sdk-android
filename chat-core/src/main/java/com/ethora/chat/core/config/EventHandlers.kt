package com.ethora.chat.core.config

import com.ethora.chat.core.models.User

/**
 * Message type
 */
enum class MessageType {
    TEXT,
    MEDIA
}

/**
 * Message sent event
 */
data class MessageSentEvent(
    val message: String,
    val roomJID: String,
    val user: User,
    val messageType: MessageType,
    val metadata: Map<String, Any>? = null
)

/**
 * Message failed event
 */
data class MessageFailedEvent(
    val message: String,
    val roomJID: String,
    val error: Throwable,
    val messageType: MessageType
)

/**
 * Message edited event
 */
data class MessageEditedEvent(
    val messageId: String,
    val newMessage: String,
    val roomJID: String,
    val user: User
)

/**
 * Chat event handlers
 */
data class ChatEventHandlers(
    val onMessageSent: (suspend (MessageSentEvent) -> Unit)? = null,
    val onMessageFailed: ((MessageFailedEvent) -> Unit)? = null,
    val onMessageEdited: ((MessageEditedEvent) -> Unit)? = null,
    /** Every inbound `<message/>` stanza, raw, before any SDK routing (web `onXmppEvent`). */
    val onXmppEvent: ((XmppMessageEvent) -> Unit)? = null,
    /** The chat component config changed on the server (web `onChatComponentConfigUpdated`). */
    val onChatComponentConfigUpdated: ((appId: String, version: String) -> Unit)? = null,
    /** The appearance picked in settings, also reported once on start; isDark is what is shown (RN `onThemeChange`). */
    val onThemeChange: ((preference: ChatColorScheme, isDark: Boolean) -> Unit)? = null,
    /** The push switch in settings was flipped (RN `onPushNotificationsToggle`). */
    val onPushNotificationsToggle: ((enabled: Boolean) -> Unit)? = null,
    /** The user pressed Retry on a failed message (RN `onMessageRetry`). */
    val onMessageRetry: ((MessageRetryEvent) -> Unit)? = null
)

/** A failed message is sent again. */
data class MessageRetryEvent(
    val messageId: String,
    val roomJid: String,
    val messageType: MessageType
)

/** Web `XmppMessageEvent`: an E2EE payload may still be encrypted. */
data class XmppMessageEvent(
    val stanza: String,
    val from: String?,
    val to: String?,
    val id: String?,
    val type: String?
)
