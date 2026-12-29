package com.ethora.chat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import java.security.MessageDigest

/** Avatar backgrounds, picked by name. Same list and rule as RN `helpers/hashcolor.ts`. */
private val AVATAR_COLORS = longArrayOf(
    0xFF86D1EE, 0xFFBADFFF, 0xFFE2F4FB, 0xFFB1E1D9, 0xFFB8F1C4, 0xFFE0FFBE, 0xFFD3C2F1, 0xFFEEE6F9,
    0xFFE7BDE6, 0xFFFEBDD1, 0xFFFFEBEE, 0xFFF1DCB6, 0xFFFFE0B6, 0xFFE8E4C9, 0xFFF5F2BC
)

internal fun avatarColorFor(name: String): Color {
    if (name.isEmpty()) return Color.Transparent
    val first = MessageDigest.getInstance("SHA-256").digest(name.toByteArray(Charsets.UTF_8))[0].toInt() and 0xFF
    return Color(AVATAR_COLORS[first % AVATAR_COLORS.size])
}

/** Two uppercase initials: one per word, or the first two characters of a single word. */
internal fun avatarInitials(name: String): String {
    val words = name.trim().split(' ').filter { it.isNotEmpty() }
    val chars = when {
        words.isEmpty() -> emptyList()
        words.size >= 2 -> listOf(words[0][0], words[1][0])
        else -> words[0].take(2).toList()
    }
    return chars.filter { it.isLetterOrDigit() }.joinToString("") { it.uppercase() }
}

/**
 * Round avatar of a user or a room: the picture, else the initials on the name's colour. The
 * picture URL gets the viewer's file token, and falls back to the initials when it fails to load.
 */
@Composable
internal fun ChatAvatar(
    name: String,
    imageUrl: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val url = rememberSecureFileUrl(imageUrl?.takeIf { it.isNotBlank() && it != "none" })
    var failed by remember(url) { mutableStateOf(false) }
    val showImage = url != null && !failed
    val fill = if (showImage) Color.Transparent else chatPalette().avatar ?: avatarColorFor(name)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(fill)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (showImage) {
            AsyncImage(
                model = coilModelFor(url),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                onError = { failed = true },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = avatarInitials(name),
                color = if (fill.luminance() > 0.4f) Color(0xFF141414) else Color.White,
                fontSize = (if (size >= 64.dp) 24f else minOf(18f, size.value * 0.42f)).sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

/** The 40x4 handle on top of every sheet. */
@Composable
internal fun ChatSheetGrabber(modifier: Modifier = Modifier) {
    val palette = chatPalette()
    Box(
        modifier = modifier
            .size(width = 40.dp, height = 4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(if (palette.dark) palette.border else Color(0xFFD9D9DE))
    )
}

/** Bottom sheet with the RN look: surface, rounded top, grabber, themed scrim, drag to dismiss. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChatBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    topRadius: Dp = 24.dp,
    scrim: Color? = null,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = chatPalette()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = topRadius, topEnd = topRadius),
        containerColor = palette.surface,
        contentColor = palette.text,
        scrimColor = scrim ?: if (palette.dark) palette.overlay else Color(0x730F0F14),
        dragHandle = { ChatSheetGrabber(Modifier.padding(top = 14.dp, bottom = 14.dp)) },
        content = content
    )
}

/** Page header: surface with rounded bottom corners, back arrow, title, optional actions. */
@Composable
internal fun ChatPageHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = palette.surface,
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(ChatIcons.Back, t("action.back"), Modifier.size(24.dp), tint = palette.textSecondary)
            }
            Text(
                text = title,
                color = palette.text,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }
    }
}

/** Centred card for confirmations, on the themed scrim of a `Dialog`. */
@Composable
internal fun ChatDialogCard(
    modifier: Modifier = Modifier,
    maxWidth: Dp = 400.dp,
    radius: Dp = 16.dp,
    padding: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = chatPalette()
    Surface(
        modifier = modifier.widthIn(max = maxWidth).fillMaxWidth(),
        color = palette.surface,
        contentColor = palette.text,
        shape = RoundedCornerShape(radius),
        shadowElevation = 6.dp
    ) {
        Column(Modifier.padding(padding), content = content)
    }
}
