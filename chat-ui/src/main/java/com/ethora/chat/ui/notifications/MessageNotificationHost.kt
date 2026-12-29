package com.ethora.chat.ui.notifications

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ethora.chat.core.config.MessageNotificationConfig
import com.ethora.chat.core.config.MessageNotificationParams
import com.ethora.chat.core.config.MessageNotificationProps
import com.ethora.chat.core.config.NotificationHorizontalPosition
import com.ethora.chat.core.config.NotificationPosition
import com.ethora.chat.core.config.NotificationVerticalPosition
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.notifications.InAppNotification
import com.ethora.chat.core.notifications.InAppNotificationPolicy
import com.ethora.chat.core.notifications.InAppNotifications
import com.ethora.chat.core.store.RoomPreview
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.ui.components.ChatAvatar
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val DEFAULT_MAX = 3
private const val BANNER_DURATION_MS = 4_000L
private const val STACKED_DURATION_MS = 30_000L

private data class ToastItem(val id: String, val source: InAppNotification, val room: Room?) {
    val roomName: String get() = room?.let { r -> r.title.ifBlank { r.name } }.orEmpty().ifBlank { source.roomJid.substringBefore('@') }
}

/**
 * In-app notifications for a live message in a chat that is not open (RN
 * `MessageNotificationContext`). Mounted once at the chat root; draws nothing unless
 * `ChatConfig.messageNotifications.enabled` is true.
 */
@Composable
internal fun MessageNotificationHost(
    config: MessageNotificationConfig?,
    openRoomJid: String?,
    onOpenRoom: (Room) -> Unit
) {
    if (config?.enabled != true) return
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val scope = rememberCoroutineScope()
    val openRoom by rememberUpdatedState(openRoomJid)
    val max by rememberUpdatedState((config.maxNotifications ?: DEFAULT_MAX).coerceAtLeast(1))
    var toasts by remember { mutableStateOf(listOf<ToastItem>()) }
    val bannerMode = config.position == null && config.customComponent == null
    val duration = config.duration ?: if (bannerMode) BANNER_DURATION_MS else STACKED_DURATION_MS

    DisposableEffect(Unit) {
        val remove = InAppNotifications.queue.addListener { item ->
            // Messages arrive on the socket's thread.
            scope.launch {
                val rooms = RoomStore.rooms.value
                val active = lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
                val muted = InAppNotificationPolicy.isMuted(rooms, item.roomJid)
                if (InAppNotificationPolicy.shouldShow(item.roomJid, openRoom, active, muted)) {
                    val room = rooms.firstOrNull { InAppNotificationPolicy.bareJid(it.jid) == InAppNotificationPolicy.bareJid(item.roomJid) }
                    toasts = (toasts + ToastItem("msg-notification-${item.message.id}-${item.at}", item, room)).takeLast(max)
                }
            }
        }
        onDispose(remove)
    }
    // Opening a chat answers its notifications.
    LaunchedEffect(openRoomJid) {
        val open = InAppNotificationPolicy.bareJid(openRoomJid)
        if (open.isNotEmpty()) toasts = toasts.filter { InAppNotificationPolicy.bareJid(it.source.roomJid) != open }
    }

    if (toasts.isEmpty()) return

    fun open(item: ToastItem) {
        toasts = toasts.filter { it.source.roomJid != item.source.roomJid }
        val onClick = config.onClick
        if (onClick != null) runCatching { onClick(paramsOf(item)) } else item.room?.let(onOpenRoom)
    }

    if (bannerMode) {
        Popup(alignment = Alignment.TopCenter, properties = PopupProperties(focusable = false)) {
            // One banner stands for everything queued behind it.
            ToastBanner(toasts.last(), duration, onClick = { open(toasts.last()) }, onGone = { toasts = emptyList() })
        }
        return
    }
    Popup(alignment = alignmentOf(config.position), properties = PopupProperties(focusable = false)) {
        Column(Modifier.statusBarsPadding().padding(offsetsOf(config.position))) {
            toasts.forEach { item ->
                key(item.id) {
                    val dismiss = { toasts = toasts.filter { it.id != item.id } }
                    LaunchedEffect(item.id) {
                        delay(duration)
                        dismiss()
                    }
                    val custom = config.customComponent
                    if (custom != null) {
                        custom(MessageNotificationProps(item.id, paramsOf(item), item.source.at, duration, dismiss) { open(item) })
                    } else {
                        ToastRow(item, onClick = { open(item) }, onDismiss = dismiss)
                    }
                }
            }
        }
    }
}

private fun paramsOf(item: ToastItem) = MessageNotificationParams(
    roomJID = item.source.roomJid,
    messageId = item.source.message.id,
    message = item.source.message,
    roomName = item.roomName,
    senderName = item.source.senderName
)

@Composable
private fun bodyOf(item: ToastItem): String {
    val t = rememberChatTranslator()
    val message = item.source.message
    // A file says "Photo", not its storage name.
    return item.room?.let { RoomPreview.of(message, it) { key, vars -> t(key, vars) }.text } ?: message.body
}

/**
 * Slides down from the top, stays for [duration], slides back up. A tap opens the room, a flick
 * upwards dismisses. A newer message replaces the content in place and restarts the timer.
 */
@Composable
private fun ToastBanner(item: ToastItem, duration: Long, onClick: () -> Unit, onGone: () -> Unit) {
    val palette = chatPalette()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    // 0 = hidden above the screen, 1 = in place.
    val shown = remember { Animatable(0f) }
    val drag = remember { Animatable(0f) }
    val gone by rememberUpdatedState(onGone)
    var leaving by remember { mutableStateOf(false) }

    suspend fun leave() {
        if (leaving) return
        leaving = true
        shown.animateTo(0f, tween(220, easing = CubicBezierEasing(0.55f, 0.055f, 0.675f, 0.19f)))
        gone()
    }
    LaunchedEffect(Unit) { shown.animateTo(1f, tween(280, easing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f))) }
    LaunchedEffect(item.id, duration) {
        delay(duration)
        // Not this effect's own job: a message arriving now must not stop the exit half way.
        scope.launch { leave() }
    }

    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .statusBarsPadding()
            .graphicsLayer { translationY = (shown.value - 1f) * (size.height + 96.dp.toPx()) + drag.value }
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 16.dp)
            .fillMaxWidth()
            .shadow(12.dp, shape)
            .clip(shape)
            .background(palette.surface)
            .border(Dp.Hairline, palette.border, shape)
            .pointerInput(Unit) {
                val velocity = VelocityTracker()
                detectVerticalDragGestures(
                    onDragStart = { velocity.resetTracking() },
                    onDragCancel = { scope.launch { drag.animateTo(0f, spring()) } },
                    onDragEnd = {
                        val speed = velocity.calculateVelocity().y / density.density / 1000f
                        scope.launch {
                            if (drag.value < -24.dp.toPx() || speed < -0.5f) leave() else drag.animateTo(0f, spring())
                        }
                    }
                ) { change, delta ->
                    velocity.addPointerInputChange(change)
                    change.consume()
                    val next = (drag.value + delta).coerceAtMost(0f)
                    scope.launch { drag.snapTo(next) }
                }
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ChatAvatar(name = item.roomName, imageUrl = item.room?.icon ?: item.room?.picture, size = 40.dp)
        Column(Modifier.weight(1f)) {
            Text(
                item.roomName, color = palette.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                "${item.source.senderName}: ${bodyOf(item)}", color = palette.textSecondary,
                fontSize = 13.sp, lineHeight = 18.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** One of the stacked corner toasts. */
@Composable
private fun ToastRow(item: ToastItem, onClick: () -> Unit, onDismiss: () -> Unit) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) { alpha.animateTo(1f, tween(180)) }
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .graphicsLayer { this.alpha = alpha.value }
            .padding(vertical = 4.dp)
            .widthIn(min = 240.dp, max = 340.dp)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(palette.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(Modifier.weight(1f, fill = false)) {
            Text(
                item.roomName, color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                "${item.source.senderName}: ${bodyOf(item)}", color = palette.textSecondary,
                fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            "×", color = palette.textMuted, fontSize = 18.sp,
            modifier = Modifier.clickable(onClickLabel = t("action.close"), onClick = onDismiss).padding(horizontal = 4.dp)
        )
    }
}

private fun alignmentOf(position: NotificationPosition?): Alignment {
    val top = position?.vertical == NotificationVerticalPosition.TOP
    return when (position?.horizontal) {
        NotificationHorizontalPosition.RIGHT -> if (top) Alignment.TopEnd else Alignment.BottomEnd
        NotificationHorizontalPosition.CENTER -> if (top) Alignment.TopCenter else Alignment.BottomCenter
        else -> if (top) Alignment.TopStart else Alignment.BottomStart
    }
}

/** A number, or a string such as "20px"; 20 dp when unset or not readable. */
internal fun offsetDp(value: Any?): Float = when (value) {
    is Number -> value.toFloat()
    is String -> Regex("^\\s*(\\d+(?:\\.\\d+)?)").find(value)?.groupValues?.get(1)?.toFloatOrNull()
    else -> null
} ?: 20f

private fun offsetsOf(position: NotificationPosition?): androidx.compose.foundation.layout.PaddingValues {
    val offset = position?.offset
    return androidx.compose.foundation.layout.PaddingValues(
        start = offsetDp(offset?.left).dp,
        top = offsetDp(offset?.top).dp,
        end = offsetDp(offset?.right).dp,
        bottom = offsetDp(offset?.bottom).dp
    )
}
