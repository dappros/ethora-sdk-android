package com.ethora.chat.ui.components

import com.ethora.chat.core.media.FileKind
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.MessageAttachment
import com.ethora.chat.core.models.MessageAttachments

/** One picture or video the viewer can show, with the message it came from. */
internal data class MediaItemRef(val message: Message, val attachment: MessageAttachment, val kind: FileKind) {
    /** Same file across history reloads: tokens in the URL change, the path does not. */
    val key: String = "${message.id}|${attachment.location.substringBefore('?')}"
    val name: String get() = FileKind.displayName(attachment)
}

/**
 * Every picture and video of the loaded history, oldest first, for the viewer to page through.
 * [isShown] leaves out what the chat itself does not show (covered or blocked). Port of RN
 * `collectRoomMedia`.
 */
internal fun collectMedia(messages: List<Message>, isShown: (Message) -> Boolean = { true }): List<MediaItemRef> =
    messages.asSequence()
        .filter { it.isMediafile == "true" && it.isDeleted != true && it.pending != true && !it.isSealed() && isShown(it) }
        .sortedBy { it.date.time }
        .flatMap(::mediaOf)
        .toList()

/** The pictures and videos of one message. */
internal fun mediaOf(message: Message): List<MediaItemRef> =
    MessageAttachments.forMessage(message).mapNotNull { attachment ->
        val kind = FileKind.of(attachment)
        if (attachment.location.isBlank() || !kind.isVisual) null else MediaItemRef(message, attachment, kind)
    }
