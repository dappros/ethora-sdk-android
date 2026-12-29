package com.ethora.chat.core.store

import com.ethora.chat.core.call.CallLogs
import com.ethora.chat.core.models.LastMessage
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.Moderation
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.text.MessageMarkdown

/** What a room list row shows for its newest message (RN `ChatRoomItem` + `LastMessage`). */
data class RoomPreview(
    val text: String,
    /** Who wrote it; null for system rows and names that are not known yet. */
    val sender: String? = null,
    val kind: Kind = Kind.TEXT,
    /** Picture of an image or video message. */
    val thumbnail: String? = null
) {
    enum class Kind { TEXT, IMAGE, VIDEO, AUDIO, FILE }

    companion object {
        /** The newest message worth showing: deleted ones and the unread separator are skipped. */
        fun latest(messages: List<Message>): Message? = messages.lastOrNull {
            it.isDeleted != true && it.id != "delimiter-new" && it.moderation?.action != Moderation.DELETED
        }

        fun of(message: Message, room: Room, t: (key: String, vars: Map<String, Any>?) -> String): RoomPreview {
            if (CallLogs.isCallLog(message)) return RoomPreview(CallLogs.label(message, t))
            when (message.moderation?.action) {
                Moderation.HIDDEN -> return RoomPreview(t("ts.message.hidden", null))
                Moderation.BLUR -> return RoomPreview(
                    t(if (message.moderation.isPersonal) "ts.message.blurredPersonalShort" else "ts.message.blurredShort", null)
                )
            }
            val sender = if (message.isSystemMessage == "true") null else senderName(message, room)
            val files = message.attachments.orEmpty()
            val mime = message.mimetype?.takeIf { it.isNotBlank() } ?: files.firstOrNull()?.mimetype?.takeIf { it.isNotBlank() }
            if (mime == null && message.isMediafile != "true") {
                return RoomPreview(plainText(message.body), sender)
            }
            if (message.clientEncrypted == "true") {
                return RoomPreview(message.caption?.takeIf { it.isNotBlank() } ?: t("media.sealedFile", null), sender, Kind.FILE)
            }
            val type = mime.orEmpty()
            val kind = when {
                type.startsWith("image/") -> Kind.IMAGE
                type.startsWith("video/") -> Kind.VIDEO
                type.startsWith("audio/") || type.contains("application/octet-stream") || !message.waveForm.isNullOrBlank() -> Kind.AUDIO
                else -> Kind.FILE
            }
            val name = message.originalName ?: message.fileName ?: files.firstOrNull()?.displayName
            val text = message.caption?.takeIf { it.isNotBlank() }?.let(::plainText)
                ?: if (files.size > 1) t("attachment.count", mapOf("count" to files.size))
                else when (kind) {
                    Kind.AUDIO -> t("lastMessage.voice", null)
                    Kind.IMAGE -> name ?: t("lastMessage.photo", null)
                    Kind.VIDEO -> name ?: t("lastMessage.video", null)
                    else -> name ?: t("lastMessage.file", null)
                }
            val picture = (message.locationPreview ?: files.firstOrNull()?.locationPreview)?.takeIf { it.isNotBlank() }
                ?: (message.location ?: files.firstOrNull()?.location)?.takeIf { kind == Kind.IMAGE && it.isNotBlank() }
            return RoomPreview(
                text = text,
                sender = sender,
                kind = kind,
                // A flagged picture is never shown uncovered in the list.
                thumbnail = picture.takeIf { (kind == Kind.IMAGE || kind == Kind.VIDEO) && !message.isSensitive }
            )
        }

        /** The stored newest message of a room whose history is not in memory yet. */
        fun of(last: LastMessage, t: (key: String, vars: Map<String, Any>?) -> String): RoomPreview {
            val mime = last.mimetype?.takeIf { it.isNotBlank() } ?: return RoomPreview(plainText(last.body))
            val name = last.originalName ?: last.filename
            return when {
                mime.startsWith("image/") -> RoomPreview(name ?: t("lastMessage.photo", null), kind = Kind.IMAGE, thumbnail = last.locationPreview)
                mime.startsWith("video/") -> RoomPreview(name ?: t("lastMessage.video", null), kind = Kind.VIDEO, thumbnail = last.locationPreview)
                mime.startsWith("audio/") -> RoomPreview(t("lastMessage.voice", null), kind = Kind.AUDIO)
                else -> RoomPreview(name ?: t("lastMessage.file", null), kind = Kind.FILE)
            }
        }

        private fun senderName(message: Message, room: Room): String? {
            val local = (message.user.xmppUsername ?: message.user.id).substringBefore('@')
            val member = room.members.orEmpty().firstOrNull {
                it.xmppUsername?.substringBefore('@') == local || it.id == message.user.id
            }
            member?.let { RoomManagementLogic.memberName(it) }?.let { return it }
            // fullName falls back to the raw id, which says nothing to a reader.
            return message.user.fullName.trim().takeIf { it.isNotEmpty() && it != message.user.id && it.substringBefore('@') != local }
        }

        private val CODE_FENCE = Regex("```[a-zA-Z0-9]*\\n?")
        private val LINK = Regex("!?\\[([^\\]]*)]\\([^)]*\\)")
        private val TAG = Regex("</?[a-zA-Z][^>]*>")
        private val LINE_MARK = Regex("(?m)^\\s*(?:#{1,6}\\s+|>\\s?|[-*+]\\s+|\\d+\\.\\s+)")
        private val TABLE_RULE = Regex("(?m)^\\s*\\|?[\\s:|-]*-{3,}[\\s:|-]*$")
        private val EMPHASIS = Regex("(\\*\\*|__|~~|`|\\*)(?=\\S)(.+?)(?<=\\S)\\1")
        private val UNDERSCORE = Regex("(?<![\\w])_(?=\\S)(.+?)(?<=\\S)_(?![\\w])")
        private val SPACES = Regex("\\s+")

        /** Message text on one line, without its markup. */
        fun plainText(body: String): String {
            var s = MessageMarkdown.decodeEntities(body)
            s = CODE_FENCE.replace(s, "")
            s = LINK.replace(s) { it.groupValues[1] }
            s = TAG.replace(s, "")
            s = TABLE_RULE.replace(s, "")
            s = LINE_MARK.replace(s, "")
            repeat(2) { s = EMPHASIS.replace(s) { it.groupValues[2] } }
            s = UNDERSCORE.replace(s) { it.groupValues[1] }
            return SPACES.replace(s.replace('|', ' '), " ").trim()
        }
    }
}
