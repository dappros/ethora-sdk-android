package com.ethora.chat.core.models

import java.util.Date

/**
 * Message model
 */
data class Message(
    val id: String,
    val user: User,
    val date: Date,
    val body: String,
    val roomJid: String,
    val key: String? = null,
    val coinsInMessage: String? = null,
    val numberOfReplies: Int? = null,
    val isSystemMessage: String? = null,
    val isMediafile: String? = null,
    val locationPreview: String? = null,
    val mimetype: String? = null,
    val location: String? = null,
    val pending: Boolean? = null,
    /** True when an optimistic send did not reach the server within the
     *  pending-timeout window or hit a network/XMPP failure. Used by the UI
     *  to render the persistent "Sending failed. Tap to retry or delete."
     *  state regardless of current connection status. */
    val sendFailed: Boolean? = null,
    val timestamp: Long? = null,
    val showInChannel: String? = null,
    val activeMessage: Boolean? = null,
    val isReply: Boolean? = null,
    val isDeleted: Boolean? = null,
    val mainMessage: String? = null,
    val reply: List<Reply>? = null,
    val reaction: Map<String, ReactionMessage>? = null,
    val fileName: String? = null,
    val translations: Map<String, MessageTranslation>? = null,
    val langSource: String? = null,
    val originalName: String? = null,
    val size: String? = null,
    val xmppId: String? = null,
    val xmppFrom: String? = null,
    val waveForm: String? = null, // Waveform data for audio messages
    /** Server-assigned XEP-0359 stanza-id (the value carried inside the
     *  `<stanza-id>` element of the echo / archive). This is what Ethora's
     *  server uses to look up messages for `<replace>` and `<delete>`
     *  stanzas, NOT the original `<message id>` attribute we send with the
     *  send stanza. Populated by `parseAndHandleRealtimeMessage` and
     *  `parseMAMResult`; preserved through reconcile via `.copy()` because
     *  it's not in any override list. Not persisted to the Room DB — after
     *  app restart, messages come back from MAM with `id = archive-id`
     *  directly, so this field is only needed for the in-session window. */
    val archiveId: String? = null,
    /** True once an edit (live `<replace>` or a local edit) changed the body. Web `isEdited`. */
    val isEdited: Boolean? = null,
    /** Caption typed with the files (web `caption` attribute on <data>). Null when none. */
    val caption: String? = null,
    /** All files of a multi-attach media message (web `attachments`). Null for single-file messages. */
    val attachments: List<MessageAttachment>? = null,
    /** E2EE room, and this message did not arrive inside an OMEMO payload (sent in clear). */
    val unencrypted: Boolean? = null,
    /** Per-file keys of a sealed attachment, from the decrypted OMEMO body. */
    val e2eeKeys: List<String>? = null,
    /** Set by the sender when this message's attachments are sealed. */
    val clientEncrypted: String? = null,
    /** XEP-0184 delivery receipts: local part of each recipient -> time they were received.
     *  Session-only (not in MessageEntity), mirrors web Message.receivedBy. */
    val receivedBy: Map<String, Long>? = null,
    /** Async translation is on its way (`<translation-pending xmlns="ethora:translate"/>`). Session only. */
    val translationPending: Boolean = false,
    /** When the pending mark was set locally (edit or on-demand request), epoch ms. Session only. */
    val translationPendingSince: Long? = null,
    /** Trust & Safety: the server flagged an attachment (`<data isSensitive="true">`). */
    val isSensitive: Boolean = false,
    val sensitiveCategory: String? = null,
    /** Moderation state of this message (`urn:ethora:moderation`). */
    val moderation: Moderation? = null,
    /** The sender's name was masked by a suspension ("Suspended account"). */
    val senderMasked: Boolean = false,
    /** Why a send failed, e.g. [FAILED_PEER_SUSPENDED] (no Retry then). */
    val failedReason: String? = null,
    /** A scheduled-call invite (`<data type="scheduledCall">`), rendered as a card. */
    val scheduledCall: com.ethora.chat.core.call.booking.ScheduledCallMeta? = null,
    /** The facts of a call-log row, so it is worded in the reader's language. Session only. */
    val callLog: com.ethora.chat.core.call.CallLogMeta? = null,
    /** Length of a voice message in seconds (web `<data duration>`). */
    val duration: String? = null
) {
    companion object {
        const val FAILED_PEER_SUSPENDED = "peer-suspended"
    }
}

/** Moderation state (web `message.moderation`): [action] is blur, hidden or deleted. */
data class Moderation(val action: String, val category: String? = null, val by: String? = null) {
    /** Personal or health information (pii / phi): its own wording. */
    val isPersonal: Boolean get() = category?.lowercase() == "pii" || category?.lowercase() == "phi"

    companion object {
        const val BLUR = "blur"
        const val HIDDEN = "hidden"
        const val DELETED = "deleted"
        const val RESTORE = "restore"
        const val MASKED = "masked"
    }
}

/**
 * Reply is an alias for Message
 */
typealias Reply = Message

/**
 * Reaction message
 */
data class ReactionMessage(
    val emoji: List<String>,
    val data: Map<String, String>
)

/**
 * Last message in a room
 */
data class LastMessage(
    val body: String,
    val date: Date? = null,
    val emoji: String? = null,
    val locationPreview: String? = null,
    val filename: String? = null,
    val mimetype: String? = null,
    val originalName: String? = null
)
