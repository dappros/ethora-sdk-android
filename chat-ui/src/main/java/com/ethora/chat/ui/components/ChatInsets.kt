package com.ethora.chat.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView

/**
 * Counts the space the host already leaves above and below the chat (a toolbar, a tab bar) as
 * covered by it. Without this a chat above a tab bar would be lifted by the whole keyboard height,
 * and one under a toolbar would add the status bar's height again.
 */
internal fun Modifier.consumeOuterInsets(): Modifier = composed {
    val view = LocalView.current
    val density = LocalDensity.current
    var gaps by remember { mutableStateOf(0 to 0) }
    onGloballyPositioned { coordinates ->
        val top = coordinates.positionInWindow().y.toInt()
        gaps = top.coerceAtLeast(0) to (view.rootView.height - top - coordinates.size.height).coerceAtLeast(0)
    }.consumeWindowInsets(with(density) { PaddingValues(top = gaps.first.toDp(), bottom = gaps.second.toDp()) })
}

/** Pages open over a room (thread, profile). While there are any, the room's own edge swipe is off. */
internal object RoomOverlays {
    var count by mutableIntStateOf(0)
        private set

    @Composable
    fun Register() {
        DisposableEffect(Unit) {
            count++
            onDispose { count-- }
        }
    }
}
