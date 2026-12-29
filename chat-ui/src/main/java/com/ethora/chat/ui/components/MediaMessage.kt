package com.ethora.chat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ethora.chat.core.media.FileKind
import com.ethora.chat.core.media.UploadProgress
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.PendingMediaSendQueue
import com.ethora.chat.core.store.PendingMediaSendStatus
import com.ethora.chat.core.util.FileSizeFormatter
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import com.ethora.chat.ui.styling.isDarkSurface
import com.ethora.chat.ui.styling.parseHexColor
import java.util.concurrent.ConcurrentHashMap

/** Upload of one file of an own message: [progress] 0..1 while it is sent, or [failed]. */
internal data class UploadState(val progress: Float, val failed: Boolean)

/** Per file, in message order; null entries are uploaded. Empty when nothing is being sent. */
@Composable
internal fun rememberUploads(message: Message): List<UploadState?> {
    if (message.pending != true && message.sendFailed != true) return emptyList()
    val queue by PendingMediaSendQueue.items.collectAsState()
    val item = queue.firstOrNull { it.messageId == message.id } ?: return emptyList()
    val progress by UploadProgress.progress.collectAsState()
    val failed = item.status == PendingMediaSendStatus.PERMANENTLY_FAILED ||
        item.status == PendingMediaSendStatus.FAILED_WAITING_RETRY
    return item.effectiveFiles.map { file ->
        if (file.uploaded != null) null else UploadState(progress[file.localFilePath] ?: 0f, failed)
    }
}

/** One file of a message, drawn by its kind: picture, video, voice message or file card. */
@Composable
fun MediaMessage(
    message: Message,
    isUser: Boolean,
    onMediaClick: (Message) -> Unit,
    modifier: Modifier = Modifier
) = MediaMessage(message, isUser, onMediaClick, modifier, upload = null, onRetry = null)

@Composable
internal fun MediaMessage(
    message: Message,
    isUser: Boolean,
    onMediaClick: (Message) -> Unit,
    modifier: Modifier = Modifier,
    upload: UploadState?,
    onRetry: (() -> Unit)?
) {
    // Secure-files URLs carry the viewer token; the bare URL is never loaded.
    val fileUrl = rememberSecureFileUrl(message.location).orEmpty()
    val previewUrl = rememberSecureFileUrl(message.locationPreview)
    val name = FileKind.displayName(message.originalName, message.fileName, message.location, message.mimetype)
    when (FileKind.of(message.mimetype, name, message.location, message.duration, message.waveForm)) {
        FileKind.IMAGE -> VisualMessage(previewUrl ?: fileUrl, fileUrl, name, false, modifier, upload, onRetry) { onMediaClick(message) }
        FileKind.VIDEO -> VisualMessage(previewUrl, null, name, true, modifier, upload, onRetry) { onMediaClick(message) }
        FileKind.AUDIO -> AudioPlayerView(
            audioUrl = fileUrl,
            modifier = modifier,
            duration = message.duration,
            waveForm = message.waveForm,
            isUser = isUser
        )
        FileKind.FILE -> FileCard(
            name = name,
            previewUrl = previewUrl,
            size = message.size,
            isUser = isUser,
            upload = upload,
            modifier = modifier,
            onClick = { if (upload?.failed == true && onRetry != null) onRetry() else onMediaClick(message) }
        )
    }
}

/** Natural sizes seen this session, so a bubble has its final size at once when it scrolls back. */
private val naturalSizes = ConcurrentHashMap<String, Pair<Float, Float>>()

/** A picture, or a video's poster with a play badge. [fallbackUrl] is tried when [url] fails. */
@Composable
private fun VisualMessage(
    url: String?,
    fallbackUrl: String?,
    name: String,
    isVideo: Boolean,
    modifier: Modifier,
    upload: UploadState?,
    onRetry: (() -> Unit)?,
    onClick: () -> Unit
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val key = url.orEmpty().substringBefore('?')
    var natural by remember(key) { mutableStateOf(naturalSizes[key] ?: (0f to 0f)) }
    var useFallback by remember(key) { mutableStateOf(false) }
    var loaded by remember(key) { mutableStateOf(false) }
    var failed by remember(key) { mutableStateOf(false) }
    val (width, height) = fitMediaDimensions(
        natural.first, natural.second, LocalConfiguration.current.screenWidthDp.toFloat()
    )
    val model = coilModelFor(if (useFallback) fallbackUrl else url)
    Box(
        modifier = modifier
            .size(width.dp, height.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isVideo) Color.Black else palette.surfaceSecondary)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (model != null && !failed) {
            AsyncImage(
                model = model,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onSuccess = {
                    loaded = true
                    val size = it.painter.intrinsicSize
                    if (size.width > 0f && size.height > 0f && size.width.isFinite()) {
                        natural = size.width to size.height
                        naturalSizes[key] = natural
                    }
                },
                onError = {
                    if (!useFallback && !fallbackUrl.isNullOrBlank() && fallbackUrl != url) useFallback = true else failed = true
                }
            )
        }
        when {
            isVideo -> PlayBadge(t("media.videoPlay"))
            model == null || failed -> Column(
                Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(t("media.imageUnavailable"), color = palette.textSecondary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(t("media.imageUnavailableHint"), color = palette.textMuted, fontSize = 12.sp)
            }
            !loaded && upload == null ->
                CircularProgressIndicator(Modifier.size(24.dp), color = palette.textMuted, strokeWidth = 2.dp)
        }
        if (upload != null) UploadOverlay(upload, onRetry)
    }
}

@Composable
internal fun PlayBadge(label: String?) {
    Box(
        Modifier.size(48.dp).background(Color.Black.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(ChatIcons.Play, contentDescription = label, tint = Color.White, modifier = Modifier.size(28.dp))
    }
}

/** Percent and progress line over a file being sent, or Retry when it failed. */
@Composable
internal fun BoxScope.UploadOverlay(upload: UploadState, onRetry: (() -> Unit)?) {
    val t = rememberChatTranslator()
    Box(
        Modifier.matchParentSize().background(Color(0x80080C18)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (upload.failed) {
                Text(t("attachment.uploadFailed"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                if (onRetry != null) {
                    Text(
                        text = t("attachment.retryUpload"),
                        color = Color(0xFF111827),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .clickable(onClick = onRetry)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            } else {
                CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                Text(
                    "${(upload.progress * 100).toInt()}%",
                    color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                )
            }
        }
        if (!upload.failed) {
            Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(3.dp).background(Color.White.copy(alpha = 0.3f))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(upload.progress.coerceIn(0f, 1f)).background(Color.White))
            }
        }
    }
}

/** The card shared by documents and sealed attachments: a tile, a name and a pill with a note. */
@Composable
internal fun FileCardFrame(
    title: String,
    note: String,
    isUser: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    noteIsError: Boolean = false,
    noteBusy: Boolean = false,
    noteLines: Int = 1,
    tile: @Composable BoxScope.() -> Unit
) {
    val palette = chatPalette()
    val dark = isDarkSurface(palette.surface)
    val background = when {
        dark -> if (isUser) palette.messageBackgroundUser else palette.surfaceSecondary
        isUser -> Color(0xFFEDF5FF)
        else -> Color(0xFFF7F9FC)
    }
    val border = when {
        dark -> palette.border
        isUser -> Color(0xFFD7E6FF)
        else -> Color(0xFFE7ECF3)
    }
    val brand = ChatStore.config.collectAsState().value?.colors?.primary?.let(::parseHexColor)
    val nameColor = when {
        !isUser -> palette.text
        dark -> palette.senderName
        else -> brand ?: Color(0xFF1D4ED8)
    }
    Row(
        modifier = modifier
            .padding(8.dp)
            .widthIn(min = 196.dp, max = 260.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (dark) palette.surfaceHighlight else Color(0xFFF3EAFB)),
            contentAlignment = Alignment.Center,
            content = tile
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = nameColor,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            if (note.isNotEmpty()) {
                Row(
                    Modifier
                        .background(palette.surface, RoundedCornerShape(if (noteLines > 1) 10.dp else 999.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (noteBusy) {
                        CircularProgressIndicator(Modifier.size(10.dp), color = palette.textMuted, strokeWidth = 1.5.dp)
                    }
                    Text(
                        note, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        color = when {
                            noteIsError -> palette.danger
                            dark -> palette.textSecondary
                            else -> Color(0xFF667085)
                        },
                        maxLines = noteLines, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
internal fun FileCard(
    name: String,
    previewUrl: String?,
    size: String?,
    isUser: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    upload: UploadState? = null
) {
    val t = rememberChatTranslator()
    var previewFailed by remember(previewUrl) { mutableStateOf(false) }
    val uploading = upload != null && !upload.failed
    FileCardFrame(
        title = shortFileName(name),
        note = when {
            upload?.failed == true -> "${t("attachment.uploadFailed")} · ${t("attachment.retryUpload")}"
            upload != null -> if (upload.progress > 0f) t("media.uploadProgress", mapOf("percent" to (upload.progress * 100).toInt()))
            else t("media.uploading")
            !size.isNullOrBlank() && size != "0" -> FileSizeFormatter.format(size)
            else -> name.substringAfterLast('.', "").uppercase()
        },
        noteIsError = upload?.failed == true,
        noteBusy = uploading,
        isUser = isUser,
        enabled = !uploading,
        onClick = onClick,
        modifier = modifier
    ) {
        if (previewUrl != null && !previewFailed) {
            AsyncImage(
                model = coilModelFor(previewUrl),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onError = { previewFailed = true }
            )
        } else {
            Icon(ChatIcons.IconDoc, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(36.dp))
        }
    }
}
