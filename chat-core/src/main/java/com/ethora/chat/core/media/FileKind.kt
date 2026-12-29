package com.ethora.chat.core.media

import com.ethora.chat.core.models.MessageAttachment
import java.net.URLDecoder

/** Which card a file gets in a bubble. Port of RN `helpers/fileKind.ts` and `mimeToExtension.ts`. */
enum class FileKind {
    IMAGE, VIDEO, AUDIO, FILE;

    val isVisual: Boolean get() = this == IMAGE || this == VIDEO

    companion object {
        private val AUDIO_EXTENSION = Regex("\\.(mp3|m4a|wav|aac|ogg|flac|weba|webm|opus|amr|3gp|3gpp)$", RegexOption.IGNORE_CASE)
        private val AUDIO_NAME = Regex(
            "(?:^|[_\\-./])(voice|voicemail|audio|audio-message|audiomessage|recording|voice-?note)(?:[_\\-./]|$)",
            RegexOption.IGNORE_CASE
        )
        private val VALID_EXTENSION = Regex("\\.[a-z0-9]{1,8}$", RegexOption.IGNORE_CASE)
        private val EXTENSIONS = mapOf(
            "image/jpeg" to ".jpg", "image/jpg" to ".jpg", "image/png" to ".png", "image/gif" to ".gif",
            "image/webp" to ".webp", "image/heic" to ".heic", "image/heif" to ".heif", "image/bmp" to ".bmp",
            "image/svg+xml" to ".svg", "image/tiff" to ".tiff",
            "video/mp4" to ".mp4", "video/quicktime" to ".mov", "video/x-m4v" to ".m4v", "video/webm" to ".webm",
            "video/3gpp" to ".3gp", "video/x-matroska" to ".mkv", "video/mpeg" to ".mpeg",
            "audio/mpeg" to ".mp3", "audio/mp3" to ".mp3", "audio/mp4" to ".m4a", "audio/x-m4a" to ".m4a",
            "audio/wav" to ".wav", "audio/x-wav" to ".wav", "audio/aac" to ".aac", "audio/ogg" to ".ogg",
            "audio/flac" to ".flac", "audio/webm" to ".weba",
            "application/pdf" to ".pdf", "application/msword" to ".doc",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document" to ".docx",
            "application/vnd.ms-excel" to ".xls",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" to ".xlsx",
            "application/vnd.ms-powerpoint" to ".ppt",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation" to ".pptx",
            "text/plain" to ".txt", "text/csv" to ".csv", "text/html" to ".html", "application/json" to ".json",
            "application/xml" to ".xml", "text/xml" to ".xml", "application/rtf" to ".rtf",
            "application/zip" to ".zip", "application/x-rar-compressed" to ".rar",
            "application/x-7z-compressed" to ".7z", "application/gzip" to ".gz", "application/x-tar" to ".tar"
        )

        fun of(
            mimetype: String?,
            name: String? = null,
            url: String? = null,
            duration: String? = null,
            waveForm: String? = null
        ): FileKind {
            val mime = mimetype.orEmpty().lowercase()
            return when {
                mime.startsWith("image/") -> IMAGE
                mime.startsWith("video/") -> VIDEO
                mime.startsWith("audio/") -> AUDIO
                looksLikeAudio(name, url, duration, waveForm) -> AUDIO
                // Some voice senders ship "octet-stream" and a bare or `.bin` name. A name or type
                // that says what the file is wins: "audio-guide.pdf" is a document (RN shows a player).
                hasDocumentName(name) || (mime.isNotBlank() && "application/octet-stream" !in mime) -> FILE
                mime.isNotBlank() || hasAudioName(name, url) -> AUDIO
                else -> FILE
            }
        }

        fun of(attachment: MessageAttachment, waveForm: String? = null): FileKind =
            of(attachment.mimetype, displayName(attachment), attachment.location, attachment.duration, waveForm)

        /** A voice message sent without an audio mimetype: by its length, waveform or extension. */
        private fun looksLikeAudio(name: String?, url: String?, duration: String?, waveForm: String?): Boolean {
            if ((duration?.toDoubleOrNull() ?: 0.0) > 0) return true
            if (!waveForm.isNullOrBlank()) return true
            return listOf(name.orEmpty(), pathOf(url)).any { AUDIO_EXTENSION.containsMatchIn(it) }
        }

        private fun hasAudioName(name: String?, url: String?): Boolean =
            listOf(name.orEmpty(), pathOf(url)).any { AUDIO_NAME.containsMatchIn(it) }

        private fun hasDocumentName(name: String?): Boolean =
            VALID_EXTENSION.find(name.orEmpty())?.value?.lowercase()?.let { it != ".bin" } == true

        private fun pathOf(url: String?): String = decode(url.orEmpty().substringBefore('?').substringBefore('#'))

        /** The sender's file name, else the stored one, else the URL's; always with an extension. */
        fun displayName(attachment: MessageAttachment): String = displayName(
            attachment.originalName, attachment.fileName, attachment.location, attachment.mimetype
        )

        fun displayName(originalName: String?, fileName: String?, url: String?, mimetype: String?): String {
            val base = listOf(originalName, fileName, nameFromUrl(url)).firstOrNull { !it.isNullOrBlank() }?.trim() ?: "file"
            return if (VALID_EXTENSION.containsMatchIn(base)) base else base + extensionFor(mimetype)
        }

        fun extensionFor(mimetype: String?): String =
            EXTENSIONS[mimetype.orEmpty().lowercase().substringBefore(';').trim()] ?: ".bin"

        /** A name safe to write into a folder. */
        fun safeFileName(name: String): String =
            name.replace(Regex("[/\\\\]"), "_").replace(Regex("[\\x00-\\x1f\\x7f]"), "").trim()
                .takeIf { it.isNotEmpty() && it != "." && it != ".." } ?: "file"

        private fun nameFromUrl(url: String?): String =
            decode(url.orEmpty().substringBefore('?').substringBefore('#').substringAfterLast('/'))

        private fun decode(value: String): String =
            runCatching { URLDecoder.decode(value.replace("+", "%2B"), "UTF-8") }.getOrDefault(value)
    }
}
