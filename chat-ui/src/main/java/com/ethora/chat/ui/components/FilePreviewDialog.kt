package com.ethora.chat.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ethora.chat.core.media.FileKind
import com.ethora.chat.core.media.RemoteFiles
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.store.ChatToasts
import com.ethora.chat.core.util.FileSizeFormatter
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import com.ethora.chat.ui.styling.isDarkSurface
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * One file of a chat, full screen. Pictures and videos open in the viewer; with
 * [galleryImageUrls] it pages through those pictures, starting at [galleryInitialIndex].
 */
@Composable
fun FilePreviewDialog(
    message: Message?,
    galleryImageUrls: List<String> = emptyList(),
    galleryInitialIndex: Int = 0,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (message == null) return
    val items = remember(message, galleryImageUrls) {
        val own = mediaOf(message)
        if (own.isEmpty() || galleryImageUrls.size < 2) own
        else galleryImageUrls.map { url ->
            val first = own.first()
            if (url == first.attachment.location) first
            else first.copy(attachment = first.attachment.copy(location = url, locationPreview = null, originalName = null, fileName = null))
        }
    }
    if (items.isEmpty()) {
        FilePage(message, onDismiss, modifier)
    } else {
        MediaViewer(items, items.getOrElse(galleryInitialIndex) { items.first() }.key, ViewerActions(), onDismiss)
    }
}

/** A document, PDF or voice message on a page of its own, with Save in the header. */
@Composable
internal fun FilePage(message: Message, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val url = message.location.orEmpty()
    val name = FileKind.displayName(message.originalName, message.fileName, url, message.mimetype)
    val kind = FileKind.of(message.mimetype, name, url, message.duration, message.waveForm)
    val isPdf = message.mimetype.orEmpty().contains("pdf") || name.endsWith(".pdf", ignoreCase = true)
    var saving by remember { mutableStateOf(false) }
    var pdfFailed by remember { mutableStateOf(false) }
    var opening by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Column(modifier.fillMaxSize().background(palette.chatBackground)) {
            ChatPageHeader(title = t("modal.filePreview.title"), onBack = onDismiss) {
                Box(
                    Modifier.size(44.dp).clip(CircleShape).clickable(enabled = !saving && url.isNotBlank()) {
                        scope.launch {
                            saving = true
                            try {
                                saveChatFile(context, url, name, message.mimetype)
                            } finally {
                                saving = false
                            }
                        }
                    },
                    Alignment.Center
                ) {
                    if (saving) CircularProgressIndicator(Modifier.size(20.dp), color = palette.textSecondary, strokeWidth = 2.dp)
                    else Icon(ChatIcons.Save, t("action.save"), Modifier.size(24.dp), tint = palette.textSecondary)
                }
            }
            when {
                kind == FileKind.AUDIO -> InfoCard {
                    Text(name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = palette.text)
                    AudioPlayerView(rememberSecureFileUrl(url).orEmpty(), duration = message.duration, waveForm = message.waveForm)
                }
                isPdf && !pdfFailed && url.isNotBlank() -> PDFViewer(
                    pdfUrl = url,
                    onError = { pdfFailed = true },
                    modifier = Modifier.weight(1f).navigationBarsPadding()
                )
                else -> InfoCard(
                    onClick = {
                        if (!opening) scope.launch {
                            opening = true
                            try {
                                openInOtherApp(context, url, name, message.mimetype)
                            } finally {
                                opening = false
                            }
                        }
                    }
                ) {
                    if (opening) CircularProgressIndicator(Modifier.size(24.dp), color = palette.primary, strokeWidth = 2.dp)
                    else Icon(ChatIcons.IconDoc, null, Modifier.size(36.dp), tint = palette.icon)
                    Text(name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = palette.text)
                    Text(
                        listOfNotNull(
                            message.mimetype?.takeIf { it.isNotBlank() } ?: t("preview.unknownType"),
                            message.size?.takeIf { it.isNotBlank() && it != "0" }?.let { FileSizeFormatter.format(it) }
                        ).joinToString(" · "),
                        fontSize = 14.sp, color = palette.textSecondary
                    )
                    Text(
                        t(if (pdfFailed) "preview.documentHint" else "preview.unsupportedHint"),
                        fontSize = 14.sp, color = palette.text, modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            ChatToastHost()
        }
    }
}

@Composable
private fun InfoCard(onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val palette = chatPalette()
    Box(Modifier.fillMaxSize().padding(16.dp), Alignment.Center) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (isDarkSurface(palette.surface)) palette.surfaceSecondary else Color(0xFFFFF8ED))
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

/** Hands a document to an app that can show it. The file stays on the device: no web viewer sees it. */
private suspend fun openInOtherApp(context: Context, url: String, name: String, mimetype: String?) {
    try {
        val file = RemoteFiles.fetch(context, url)
        val type = mimetype?.takeIf { it.isNotBlank() }
            ?: android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(name.substringAfterLast('.').lowercase())
            ?: "*/*"
        context.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(ComposerMedia.shareableUri(context, file), type)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: ActivityNotFoundException) {
        ChatToasts.showKey("preview.unsupportedHint")
    } catch (e: Exception) {
        android.util.Log.w("ChatFiles", "opening a file failed", e)
        ChatToasts.showKey("media.imageUnavailableHint", isError = true)
    }
}
