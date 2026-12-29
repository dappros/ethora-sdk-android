package com.ethora.chat.ui.call

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/** Where the small video tile rests (RN `usePipTile`). Pure, in any one unit. */
internal object PipMath {
    const val MARGIN = 12f
    const val FLICK_PROJECTION_MS = 160f
    const val GROW_RATIO = 1.12f
    const val SHRINK_RATIO = 0.9f
    val SMALL = 104f to 148f
    val LARGE = 156f to 222f

    data class Corner(val right: Boolean = true, val bottom: Boolean = false)

    fun size(large: Boolean) = if (large) LARGE else SMALL

    /** Top-left point of the tile in [corner] of a [width] x [height] stage. */
    fun rest(corner: Corner, large: Boolean, width: Float, height: Float, topInset: Float): Pair<Float, Float> {
        val (w, h) = size(large)
        val top = MARGIN + topInset
        return (if (corner.right) max(MARGIN, width - w - MARGIN) else MARGIN) to
            (if (corner.bottom) max(top, height - h - MARGIN) else top)
    }

    /** The corner nearest to where a flick (velocity in units per ms) carries the tile. */
    fun nearest(x: Float, y: Float, vx: Float, vy: Float, large: Boolean, width: Float, height: Float): Corner {
        val (w, h) = size(large)
        return Corner(
            right = x + vx * FLICK_PROJECTION_MS + w / 2 > width / 2,
            bottom = y + vy * FLICK_PROJECTION_MS + h / 2 > height / 2
        )
    }

    fun afterPinch(large: Boolean, scale: Float): Boolean = when {
        scale >= GROW_RATIO -> true
        scale <= SHRINK_RATIO -> false
        else -> large
    }
}

/**
 * The small video of a call: drag it and it snaps to a corner, pinch it for the other size, tap
 * it to swap it with the main video.
 */
@Composable
internal fun PipTile(
    stageWidth: Dp,
    stageHeight: Dp,
    topInset: Dp,
    swapLabel: String,
    onTap: (() -> Unit)?,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    var large by rememberSaveable { mutableStateOf(false) }
    var right by rememberSaveable { mutableStateOf(true) }
    var bottom by rememberSaveable { mutableStateOf(false) }
    var pinch by remember { mutableFloatStateOf(1f) }
    val stage by rememberUpdatedState(Triple(stageWidth.value, stageHeight.value, topInset.value))
    val tap by rememberUpdatedState(onTap)

    fun target(): Offset {
        val (x, y) = PipMath.rest(PipMath.Corner(right, bottom), large, stage.first, stage.second, stage.third)
        return Offset(x, y)
    }

    // Damping 20, stiffness 220, mass 0.8 as in RN.
    val offsetSpring = remember { spring<Offset>(dampingRatio = 0.75f, stiffness = 275f) }
    val position = remember { Animatable(target(), Offset.VectorConverter) }
    val width = remember { Animatable(PipMath.size(large).first) }
    val height = remember { Animatable(PipMath.size(large).second) }

    // Glued to its corner when the stage changes size (rotation, split screen).
    LaunchedEffect(stageWidth, stageHeight, topInset) { position.snapTo(target()) }

    fun settle() {
        val (w, h) = PipMath.size(large)
        val sizeSpring = spring<Float>(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = 275f)
        scope.launch { position.animateTo(target(), offsetSpring) }
        scope.launch { width.animateTo(w, sizeSpring) }
        scope.launch { height.animateTo(h, sizeSpring) }
    }

    Box(
        modifier = Modifier
            .offset { IntOffset((position.value.x * density).roundToInt(), (position.value.y * density).roundToInt()) }
            .size(width.value.dp, height.value.dp)
            .graphicsLayer {
                scaleX = pinch
                scaleY = pinch
            }
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black)
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
            .semantics {
                contentDescription = swapLabel
                if (onTap != null) onClick(swapLabel) { onTap(); true }
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    // Ours from the start: the swipe-to-minimise of the screen must not see it.
                    down.consume()
                    val velocity = VelocityTracker()
                    // Tracked in stage coordinates: the tile moves under the finger.
                    var at = position.value
                    var travelled = Offset.Zero
                    var moved = false
                    var startDistance = 0f
                    var ratio = 1f
                    while (true) {
                        val event = awaitPointerEvent()
                        val fingers = event.changes.filter { it.pressed }
                        if (fingers.isEmpty()) {
                            event.changes.forEach { it.consume() }
                            break
                        }
                        if (fingers.size >= 2) {
                            val distance = hypot(
                                fingers[0].position.x - fingers[1].position.x,
                                fingers[0].position.y - fingers[1].position.y
                            ) * pinch
                            if (startDistance <= 0f) startDistance = distance
                            else {
                                ratio = (distance / startDistance).coerceIn(0.6f, 1.8f)
                                pinch = ratio
                            }
                            moved = true
                        }
                        val delta = event.changes.first().positionChange() / density
                        travelled += delta
                        velocity.addPosition(event.changes.first().uptimeMillis, travelled)
                        if (!moved && (abs(travelled.x) > 4f || abs(travelled.y) > 4f)) moved = true
                        if (moved) {
                            at += delta
                            val next = at
                            scope.launch { position.snapTo(next) }
                        }
                        event.changes.forEach { it.consume() }
                    }
                    if (!moved) {
                        tap?.invoke()
                        return@awaitEachGesture
                    }
                    if (startDistance > 0f) {
                        val from = PipMath.size(large)
                        large = PipMath.afterPinch(large, ratio)
                        pinch = 1f
                        // Keep the size the fingers left it at, the spring takes it from there.
                        scope.launch { width.snapTo(from.first * ratio) }
                        scope.launch { height.snapTo(from.second * ratio) }
                    }
                    val speed = velocity.calculateVelocity()
                    val corner = PipMath.nearest(
                        at.x, at.y, speed.x / 1000f, speed.y / 1000f, large, stage.first, stage.second
                    )
                    right = corner.right
                    bottom = corner.bottom
                    settle()
                }
            }
    ) {
        content()
    }
}
