package com.ethora.chat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ethora.chat.core.models.IndexedAttachment
import com.ethora.chat.core.models.MessageAttachment
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.chatPalette

/** Album shapes, as on web (helpers/albumLayout.ts). */
internal enum class AlbumKind { FULL, PAIR, HERO, QUAD }

/** [visible] tiles are drawn; [hidden] items fold into the "+N" overlay on the last one. */
internal data class AlbumLayout(val kind: AlbumKind, val visible: Int, val hidden: Int)

internal object AlbumLayouts {
    fun forCount(count: Int): AlbumLayout = when {
        count <= 1 -> AlbumLayout(AlbumKind.FULL, count.coerceIn(0, 1), 0)
        count == 2 -> AlbumLayout(AlbumKind.PAIR, 2, 0)
        count == 3 -> AlbumLayout(AlbumKind.HERO, 3, 0)
        count == 4 -> AlbumLayout(AlbumKind.QUAD, 4, 0)
        else -> AlbumLayout(AlbumKind.QUAD, 4, count - 4)
    }
}

private val GAP = 3.dp

/**
 * Album of the pictures and videos of one message: two side by side, one large and two small, or
 * a square of four with "+N" on the last. [onTileClick] receives the attachment's index in the
 * message.
 */
@Composable
fun AlbumGrid(
    tiles: List<IndexedAttachment>,
    onTileClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) = AlbumGrid(tiles, onTileClick, modifier, uploads = emptyList(), onRetry = null)

@Composable
internal fun AlbumGrid(
    tiles: List<IndexedAttachment>,
    onTileClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    uploads: List<UploadState?>,
    onRetry: (() -> Unit)?
) {
    val layout = AlbumLayouts.forCount(tiles.size)
    val shown = tiles.take(layout.visible)
    val width = fitMediaDimensions(0f, 0f, LocalConfiguration.current.screenWidthDp.toFloat()).first
    val spaced = Arrangement.spacedBy(GAP)

    @Composable
    fun tile(position: Int, tileModifier: Modifier) {
        val item = shown[position]
        AlbumTile(
            attachment = item.attachment,
            hidden = if (position == shown.lastIndex) layout.hidden else 0,
            upload = uploads.getOrNull(item.index),
            onRetry = onRetry,
            onClick = { onTileClick(item.index) },
            modifier = tileModifier
        )
    }

    Box(modifier.width(width.dp).clip(RoundedCornerShape(10.dp))) {
        val half = Modifier.fillMaxHeight()
        when (layout.kind) {
            AlbumKind.FULL -> if (shown.isNotEmpty()) tile(0, Modifier.fillMaxWidth().aspectRatio(4f / 3f))
            AlbumKind.PAIR -> Row(Modifier.fillMaxWidth().aspectRatio(2f), spaced) {
                tile(0, half.weight(1f))
                tile(1, half.weight(1f))
            }
            AlbumKind.HERO -> Row(Modifier.fillMaxWidth().aspectRatio(4f / 3f), spaced) {
                tile(0, half.weight(2f))
                Column(half.weight(1f), spaced) {
                    tile(1, Modifier.weight(1f).fillMaxWidth())
                    tile(2, Modifier.weight(1f).fillMaxWidth())
                }
            }
            AlbumKind.QUAD -> Column(Modifier.fillMaxWidth().aspectRatio(1f), spaced) {
                for (row in 0..1) Row(Modifier.weight(1f).fillMaxWidth(), spaced) {
                    tile(row * 2, half.weight(1f))
                    tile(row * 2 + 1, half.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AlbumTile(
    attachment: MessageAttachment,
    hidden: Int,
    upload: UploadState?,
    onRetry: (() -> Unit)?,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val t = rememberChatTranslator()
    val preview = attachment.locationPreview?.takeIf { it.isNotBlank() }
    val model = coilModelFor(rememberSecureFileUrl(preview ?: attachment.location.takeIf { attachment.isImage }))
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(3.dp))
            .background(if (attachment.isVideo) Color.Black else chatPalette().surfaceSecondary)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = attachment.displayName,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        when {
            hidden > 0 -> {
                val label = t("attachment.moreLabel", mapOf("count" to hidden))
                Box(
                    Modifier.fillMaxSize().background(Color(0x80080C18)).semantics { contentDescription = label },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        t("attachment.moreCount", mapOf("count" to hidden)),
                        color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 28.sp
                    )
                }
            }
            upload != null -> UploadOverlay(upload, onRetry)
            attachment.isVideo -> PlayBadge(t("media.videoPlay"))
        }
    }
}
