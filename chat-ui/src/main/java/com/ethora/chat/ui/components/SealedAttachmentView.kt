package com.ethora.chat.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ethora.chat.core.e2ee.E2eeRuntime
import com.ethora.chat.core.e2ee.OpenedSealedFile
import com.ethora.chat.core.e2ee.SealedFiles
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.MessageAttachment
import com.ethora.chat.core.models.MessageAttachments
import com.ethora.chat.core.models.withAttachment
import com.ethora.chat.core.util.FileSizeFormatter
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** The files of this message are ciphertext on the server. */
internal fun Message.isSealed(): Boolean = clientEncrypted == "true" || !e2eeKeys.isNullOrEmpty()

/** An opened file described as an ordinary attachment on this device. */
internal fun OpenedSealedFile.asAttachment() = MessageAttachment(
    location = "file://$path",
    mimetype = mimetype,
    originalName = name,
    fileName = name,
    size = size.toString()
)

/**
 * Attachments of an encrypted room: a card that downloads and decrypts the file on tap, then the
 * file itself. Port of RN `SealedAttachment`.
 */
@Composable
internal fun SealedAttachments(message: Message, isUser: Boolean, onOpen: (Message) -> Unit) {
    val attachments = remember(message) {
        MessageAttachments.forMessage(message).ifEmpty { listOf(MessageAttachment()) }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        attachments.forEachIndexed { index, attachment ->
            key(attachment.location, index) {
                SealedAttachment(message, attachment, message.e2eeKeys?.getOrNull(index), isUser, onOpen)
            }
        }
    }
}

private enum class SealedPhase { IDLE, WORKING, FAILED }

@Composable
private fun SealedAttachment(
    message: Message,
    attachment: MessageAttachment,
    keyMaterial: String?,
    isUser: Boolean,
    onOpen: (Message) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val t = rememberChatTranslator()
    val palette = chatPalette()
    var phase by remember { mutableStateOf(SealedPhase.IDLE) }
    var progress by remember { mutableFloatStateOf(0f) }
    var opened by remember { mutableStateOf<OpenedSealedFile?>(null) }
    val canOpen = !keyMaterial.isNullOrBlank() && attachment.location.isNotBlank()

    LaunchedEffect(canOpen) {
        if (canOpen) opened = SealedFiles.find(context, attachment.location)
    }
    opened?.let { file ->
        MediaMessage(message.withAttachment(file.asAttachment()).copy(waveForm = null), isUser, onOpen)
        return
    }

    val working = phase == SealedPhase.WORKING
    FileCardFrame(
        title = t("media.sealedFile"),
        note = when {
            !canOpen -> t(if (E2eeRuntime.isEnabled()) "media.sealedUnavailable" else "media.sealedUnsupported")
            working -> "${t("media.sealedDownloading")} ${(progress * 100).toInt()}%"
            phase == SealedPhase.FAILED -> t("media.sealedDownloadFailed")
            !attachment.size.isNullOrBlank() && attachment.size != "0" -> FileSizeFormatter.format(attachment.size!!)
            else -> t("media.sealedDownload")
        },
        noteIsError = canOpen && phase == SealedPhase.FAILED,
        noteLines = 2,
        isUser = isUser,
        enabled = canOpen && !working,
        onClick = {
            phase = SealedPhase.WORKING
            progress = 0f
            scope.launch {
                try {
                    opened = SealedFiles.open(context, attachment.location, keyMaterial!!) { progress = it }
                    phase = SealedPhase.IDLE
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    android.util.Log.w("SealedAttachment", "sealed attachment could not be opened", e)
                    phase = SealedPhase.FAILED
                }
            }
        }
    ) {
        if (working) {
            CircularProgressIndicator(Modifier.size(22.dp), color = palette.textSecondary, strokeWidth = 2.dp)
        } else {
            Icon(ChatIcons.Lock, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(26.dp))
        }
    }
}
