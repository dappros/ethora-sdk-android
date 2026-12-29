package com.ethora.chat.ui.call

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import kotlinx.coroutines.launch

/** Values of the full screen to strip morph; progress 0 is the full screen, 1 the strip. */
internal object CallMorph {
    /** Share of the screen height the finger travels for the whole morph. */
    const val TRAVEL = 0.6f

    fun interpolate(at: Float, stops: List<Pair<Float, Float>>): Float {
        if (at <= stops.first().first) return stops.first().second
        for (i in 1 until stops.size) {
            val (x1, y1) = stops[i]
            if (at <= x1) {
                val (x0, y0) = stops[i - 1]
                return y0 + (y1 - y0) * (at - x0) / (x1 - x0)
            }
        }
        return stops.last().second
    }

    private val RADIUS = listOf(0f to 0f, 0.08f to 36f, 0.7f to 28f, 1f to CALL_BAR_RADIUS.toFloat())
    private val CONTENT = listOf(0f to 1f, 0.55f to 0.85f, 0.85f to 0f)
    private val BAR = listOf(0f to 0f, 0.35f to 0f, 0.9f to 1f)

    fun radius(progress: Float) = interpolate(progress, RADIUS)
    fun contentAlpha(progress: Float) = interpolate(progress, CONTENT)
    fun barAlpha(progress: Float) = interpolate(progress, BAR)

    /** Let go here: past a quarter of the way, or flicked up faster than 0.8 dp/ms. */
    fun collapses(progress: Float, velocityY: Float): Boolean = progress > 0.25f || velocityY < -0.8f
}

private val EaseOutCubic = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)

/**
 * The full-screen call that turns into the strip under the header: swiped up or minimised it
 * shrinks into place while the strip's colour fades in; opened from the strip it plays backwards.
 */
@Composable
internal fun CollapsibleCallSurface(
    enterFromBar: Boolean,
    collapseRequested: Boolean,
    barColor: Color,
    onCollapsed: () -> Unit,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val inset = callTopInset()
    val progress = remember { Animatable(if (enterFromBar) 1f else 0f) }
    var collapsing by remember { mutableStateOf(false) }
    val done by rememberUpdatedState(onCollapsed)
    // Read once: the anchor does not move while the call covers it.
    val anchor = remember { CallUi.barAnchorY.value }
    val top: Dp = (anchor?.let { with(density) { it.toDp() } } ?: inset) + CALL_BAR_TOP.dp

    LaunchedEffect(Unit) {
        if (enterFromBar) progress.animateTo(0f, tween(300, easing = EaseOutCubic))
    }

    fun collapse() {
        if (collapsing) return
        collapsing = true
        scope.launch {
            progress.animateTo(1f, tween(280, easing = EaseOutCubic))
            done()
        }
    }
    LaunchedEffect(collapseRequested) { if (collapseRequested) collapse() }

    // The gesture sits on the still outer box: the surface itself moves under the finger.
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                val travel = size.height * CallMorph.TRAVEL
                val velocity = VelocityTracker()
                var pulled = 0f
                fun springBack() {
                    scope.launch { progress.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = 260f)) }
                }
                detectVerticalDragGestures(
                    onDragStart = {
                        pulled = 0f
                        velocity.resetTracking()
                    },
                    onDragCancel = { if (!collapsing) springBack() },
                    onDragEnd = {
                        // Pixels per second to dp per millisecond.
                        val speed = velocity.calculateVelocity().y / density.density / 1000f
                        if (!collapsing) {
                            if (CallMorph.collapses(progress.value, speed)) collapse() else springBack()
                        }
                    }
                ) { change, delta ->
                    if (collapsing) return@detectVerticalDragGestures
                    change.consume()
                    pulled += delta
                    // Fed with the travelled distance: the surface itself moves under the finger.
                    velocity.addPosition(change.uptimeMillis, androidx.compose.ui.geometry.Offset(0f, pulled))
                    val next = (-pulled / travel).coerceIn(0f, 1f)
                    scope.launch { progress.snapTo(next) }
                }
            }
    ) {
        val fullWidth = maxWidth
        val fullHeight = maxHeight
        val p = progress.value
        Box(
            modifier = Modifier
                .offset(x = lerp(0.dp, CALL_BAR_SIDE.dp, p), y = lerp(0.dp, top, p))
                .requiredSizeFrom(lerp(fullWidth, fullWidth - (CALL_BAR_SIDE * 2).dp, p), lerp(fullHeight, CALL_BAR_HEIGHT.dp, p))
                .clip(RoundedCornerShape(CallMorph.radius(p).dp))
                .background(CallCanvas)
                .drawWithContent {
                    drawContent()
                    drawRect(barColor, alpha = CallMorph.barAlpha(progress.value))
                }
        ) {
            // Fixed full-screen size: the content is clipped, never laid out again per frame.
            Box(
                Modifier
                    .wrapContentSize(Alignment.TopStart, unbounded = true)
                    .requiredSize(fullWidth, fullHeight)
                    .graphicsLayer { alpha = CallMorph.contentAlpha(progress.value) }
            ) {
                content()
            }
        }
    }
}

private fun Modifier.requiredSizeFrom(width: Dp, height: Dp): Modifier =
    this.wrapContentSize(Alignment.TopStart, unbounded = true).requiredSize(width, height)
