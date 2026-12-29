package com.ethora.chat.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ethora.chat.core.models.Room
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Opens a room from a screen that has no navigation of its own (a user profile inside a chat). */
internal object RoomOpener {
    private val _open = MutableSharedFlow<Room>(extraBufferCapacity = 4)
    val open: SharedFlow<Room> = _open.asSharedFlow()

    fun open(room: Room) {
        _open.tryEmit(room)
    }

    private var closeInfoOf: String? = null

    /** The chat profile of [roomJid] closes itself when it comes back on screen. */
    fun closeInfo(roomJid: String) {
        closeInfoOf = roomJid
    }

    fun takeCloseInfo(roomJid: String): Boolean {
        val asked = closeInfoOf
        closeInfoOf = null
        return asked == roomJid
    }
}

private val PushEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
private val PopEasing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)
private const val PUSH_MS = 320
private const val POP_MS = 240

/** A finished drag closes the room when it went far enough or was fast enough. */
internal fun shouldCloseOnRelease(draggedFraction: Float, velocityDpPerSecond: Float): Boolean =
    draggedFraction > 0.35f || velocityDpPerSecond > 600f

/**
 * The room list with the open room on top (RN `RoomStack`). The room slides in from the end, the
 * list underneath moves back a little and dims; system Back and a swipe from the start edge
 * close it. The list stays composed, so it keeps its scroll position and search.
 */
@Composable
internal fun RoomStack(
    room: Room?,
    onClose: () -> Unit,
    list: @Composable () -> Unit,
    content: @Composable (room: Room, close: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val progress = remember { Animatable(if (room != null) 1f else 0f) }
    var shown by remember { mutableStateOf(room) }
    val currentRoom by rememberUpdatedState(room)
    val currentOnClose by rememberUpdatedState(onClose)
    if (room != null && shown?.jid != room.jid) shown = room

    LaunchedEffect(room?.jid) {
        if (room == null) {
            // Closed by our own animation, or removed from outside: nothing left to show.
            progress.snapTo(0f)
            shown = null
        } else if (progress.value < 1f || progress.isRunning) {
            focus.clearFocus()
            progress.animateTo(1f, tween(PUSH_MS, easing = PushEasing))
        }
    }

    val close: () -> Unit = remember {
        {
            val closing = currentRoom?.jid
            focus.clearFocus()
            scope.launch {
                // Opening another room meanwhile cancels this animation, and with it the close.
                progress.animateTo(0f, tween(POP_MS, easing = PopEasing))
                if (currentRoom?.jid == closing) currentOnClose()
            }
        }
    }

    val palette = chatPalette()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val covered by remember { androidx.compose.runtime.derivedStateOf { shown != null && progress.value >= 1f } }
    Box(
        modifier
            .fillMaxSize()
            .clipToBounds()
            .pointerInput(shown != null, rtl) {
                if (shown == null) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    // A thread or a profile is open over the room: its own Back comes first.
                    if (RoomOverlays.count > 0) return@awaitEachGesture
                    val fromEdge = if (rtl) size.width - down.position.x else down.position.x
                    if (fromEdge > 28.dp.toPx()) return@awaitEachGesture
                    val tracker = VelocityTracker()
                    tracker.addPosition(down.uptimeMillis, down.position)
                    var dragging = false
                    var dragged = 0f
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        val dx = (change.position.x - down.position.x) * if (rtl) -1 else 1
                        val dy = abs(change.position.y - down.position.y)
                        if (!dragging) {
                            if (!change.pressed || dy > 12.dp.toPx() && dy > dx) break
                            if (dx > 12.dp.toPx() && dx > dy) dragging = true
                        }
                        if (dragging) {
                            tracker.addPosition(change.uptimeMillis, change.position)
                            change.consume()
                            dragged = (dx / size.width).coerceIn(0f, 1f)
                            val at = 1f - dragged
                            scope.launch { progress.snapTo(at) }
                            if (!change.pressed) break
                        }
                    }
                    if (dragging) {
                        val velocity = tracker.calculateVelocity().x * (if (rtl) -1 else 1) / density
                        if (shouldCloseOnRelease(dragged, velocity)) close()
                        else scope.launch { progress.animateTo(1f, tween(POP_MS, easing = PopEasing)) }
                    }
                }
            }
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { translationX = -0.3f * size.width * progress.value * if (rtl) -1 else 1 }
                .drawWithContent {
                    if (!covered) {
                        drawContent()
                        if (progress.value > 0f) drawRect(Color.Black.copy(alpha = 0.25f * progress.value))
                    }
                }
                .then(if (covered) Modifier.clearAndSetSemantics { } else Modifier)
        ) {
            list()
        }
        shown?.let { open ->
            key(open.jid) {
                BackHandler { close() }
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = (1f - progress.value) * size.width * if (rtl) -1 else 1
                            shadowElevation = if (progress.value < 1f) 8.dp.toPx() else 0f
                        }
                        .background(palette.chatBackground)
                        // Touches on empty parts of the room must not reach the list below.
                        .pointerInput(Unit) { }
                ) {
                    content(room?.takeIf { it.jid == open.jid } ?: open, close)
                }
            }
        }
    }
}
