package com.ethora.chat.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.store.RoomManagementLogic
import com.ethora.chat.core.store.RoomPreview
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/** One button behind a room row. */
internal class SwipeAction(val icon: ImageVector, val label: String, val color: Color, val onClick: () -> Unit)

private val ACTION_WIDTH = 84.dp
private val OPEN_THRESHOLD = 42.dp

/**
 * A row that slides aside to show [actions]. The drag moves the row half as far as the finger.
 * [open] is owned by the list, so only one row is open at a time.
 */
@Composable
internal fun SwipeableRow(
    actions: List<SwipeAction>,
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    background: Color,
    content: @Composable () -> Unit
) {
    if (actions.isEmpty()) {
        content()
        return
    }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val total = with(density) { (ACTION_WIDTH * actions.size).toPx() }
    val threshold = with(density) { OPEN_THRESHOLD.toPx() }
    val towardStart = if (LocalLayoutDirection.current == LayoutDirection.Rtl) 1f else -1f
    val offset = remember { Animatable(0f) }
    LaunchedEffect(open, total) { offset.animateTo(if (open) total else 0f, tween(200)) }

    Box(
        Modifier
            .fillMaxWidth()
            .semantics {
                customActions = actions.map { action ->
                    CustomAccessibilityAction(action.label) {
                        action.onClick()
                        true
                    }
                }
            }
    ) {
        if (offset.value > 0f) {
            Row(Modifier.matchParentSize(), horizontalArrangement = Arrangement.End) {
                actions.forEach { action ->
                    Column(
                        modifier = Modifier
                            .width(ACTION_WIDTH)
                            .fillMaxHeight()
                            .background(action.color)
                            .clickable {
                                onOpenChange(false)
                                action.onClick()
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                    ) {
                        Icon(action.icon, null, Modifier.size(22.dp), tint = Color.White)
                        Text(action.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        }
        Box(
            Modifier
                .offset { IntOffset((offset.value * towardStart).roundToInt(), 0) }
                .background(background)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        scope.launch { offset.snapTo((offset.value + delta * towardStart / 2f).coerceIn(0f, total)) }
                    },
                    onDragStopped = {
                        val opens = if (open) offset.value > total - threshold else offset.value > threshold
                        if (opens != open) onOpenChange(opens)
                        else offset.animateTo(if (opens) total else 0f, tween(200))
                    }
                )
        ) {
            content()
        }
    }
}

/** One chat of the list (RN `ChatRoomItem`). [preview] is null while the room has no messages. */
@Composable
internal fun RoomRow(
    room: Room,
    preview: RoomPreview?,
    avatarUrl: String?,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    Column(
        Modifier
            .fillMaxWidth()
            .background(if (isActive) palette.surfaceHighlight else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(RoomListViewTestTags.ROOM_ROW)
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChatAvatar(name = room.title.ifBlank { room.name }, imageUrl = avatarUrl, size = 64.dp)
            Column(Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.padding(top = 8.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = room.title.ifBlank { room.name },
                            color = palette.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (room.e2ee) {
                            Icon(ChatIcons.Lock, t("e2ee.roomEncrypted"), Modifier.size(13.dp), tint = palette.textSecondary)
                        }
                        if (room.muted == true) {
                            Icon(ChatIcons.BellOff, t("action.muted"), Modifier.size(14.dp), tint = palette.textSecondary)
                        }
                    }
                    Text(roomTime(room), color = palette.textSecondary, fontSize = 12.sp, maxLines = 1)
                }
                Row(
                    modifier = Modifier.padding(bottom = 8.dp, end = 8.dp).heightIn(min = 40.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(Modifier.weight(1f)) {
                        val typing = room.composingList.orEmpty()
                        when {
                            room.composing == true && typing.isNotEmpty() -> TypingLine(typing)
                            preview != null -> PreviewText(preview)
                            room.historyComplete == true ->
                                Text(t("room.created"), color = palette.textSecondary, fontSize = 14.sp, maxLines = 1)
                        }
                    }
                    if (room.pendingMessages > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp, color = palette.primary)
                            Text("${room.pendingMessages}", color = palette.primary, fontSize = 12.sp)
                        }
                    }
                    RoomManagementLogic.unreadLabel(room)?.let { label -> UnreadBadge(label, muted = room.muted == true) }
                }
                HorizontalDivider(color = palette.divider, thickness = 1.dp)
            }
        }
    }
}

@Composable
private fun UnreadBadge(label: String, muted: Boolean) {
    val palette = chatPalette()
    Box(
        modifier = Modifier
            .heightIn(min = 24.dp)
            .widthIn(min = 24.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (muted) palette.textSecondary else palette.primary)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (muted) palette.textOnPrimary else palette.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun PreviewText(preview: RoomPreview) {
    val palette = chatPalette()
    Column {
        if (preview.sender != null) {
            Text(
                "${preview.sender}:",
                color = palette.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 190.dp)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            when (preview.kind) {
                RoomPreview.Kind.IMAGE, RoomPreview.Kind.VIDEO -> {
                    val url = rememberSecureFileUrl(preview.thumbnail)
                    if (url != null) {
                        AsyncImage(
                            model = coilModelFor(url),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(20.dp).clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        Icon(ChatIcons.Media, null, Modifier.size(16.dp), tint = palette.textSecondary)
                    }
                }
                RoomPreview.Kind.AUDIO -> Box(
                    Modifier.size(20.dp).clip(CircleShape).background(Color(0xFFD8ECFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(ChatIcons.Play, null, Modifier.size(10.dp), tint = palette.primary)
                }
                RoomPreview.Kind.FILE -> Icon(ChatIcons.IconDoc, null, Modifier.size(16.dp), tint = palette.textSecondary)
                RoomPreview.Kind.TEXT -> Unit
            }
            Text(
                preview.text,
                color = palette.textSecondary,
                fontSize = 14.sp,
                maxLines = if (preview.sender == null && preview.kind == RoomPreview.Kind.TEXT) 2 else 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** "Ann is typing" with three bouncing dots. The wording is English in React Native too. */
@Composable
private fun TypingLine(names: List<String>) {
    val color = Color(0xFF71717A)
    val dots = rememberInfiniteTransition(label = "typing")
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = when (names.size) {
                1 -> "${names[0]} is typing"
                2 -> "${names[0]} and ${names[1]} are typing"
                else -> "${names.size} people are typing"
            },
            color = color,
            fontSize = 12.sp,
            fontStyle = FontStyle.Italic,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        repeat(3) { index ->
            val rise by dots.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    tween(300, easing = FastOutSlowInEasing), RepeatMode.Reverse, StartOffset(index * 200)
                ),
                label = "dot$index"
            )
            Box(
                Modifier
                    .size(4.dp)
                    .graphicsLayer { translationY = -rise * 4.dp.toPx() }
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

/** ISO-8601 to epoch ms; null when it does not parse. */
internal fun isoToMillis(value: String?): Long? =
    value?.let { runCatching { java.time.OffsetDateTime.parse(it).toInstant().toEpochMilli() }.getOrNull() }

/** When the room last moved: its newest message, else its creation. */
internal fun roomActivityMillis(room: Room): Long? =
    room.lastMessageTimestamp?.takeIf { it > 0 } ?: room.lastMessage?.date?.time ?: isoToMillis(room.createdAt)

private fun roomTime(room: Room): String =
    roomActivityMillis(room)?.let { formatRoomTime(it) }.orEmpty()

/** Today `HH:mm`, this year `MM/dd`, older `yyyy/MM/dd`. */
internal fun formatRoomTime(millis: Long, now: Long = System.currentTimeMillis()): String {
    val at = Calendar.getInstance().apply { timeInMillis = millis }
    val today = Calendar.getInstance().apply { timeInMillis = now }
    val pattern = when {
        at.get(Calendar.YEAR) != today.get(Calendar.YEAR) -> "yyyy/MM/dd"
        at.get(Calendar.DAY_OF_YEAR) != today.get(Calendar.DAY_OF_YEAR) -> "MM/dd"
        else -> "HH:mm"
    }
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(millis))
}
