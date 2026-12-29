package com.ethora.chat.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.ethora.chat.ui.styling.chatPalette

/**
 * A full-size page over the current screen, shown while [page] is not null. System Back closes it.
 * The screen underneath stays composed. It rises from the bottom when [fromBottom], else slides in
 * from the end.
 */
@Composable
internal fun <T : Any> PageOver(
    page: T?,
    onBack: () -> Unit,
    fromBottom: Boolean = false,
    content: @Composable (T) -> Unit
) {
    var last by remember { mutableStateOf(page) }
    if (page != null && last != page) last = page
    val end = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
    AnimatedVisibility(
        visible = page != null,
        enter = if (fromBottom) slideInVertically(tween(300)) { it } else slideInHorizontally(tween(300)) { it * end },
        exit = if (fromBottom) slideOutVertically(tween(250)) { it } else slideOutHorizontally(tween(250)) { it * end }
    ) {
        BackHandler(enabled = page != null, onBack = onBack)
        // Touches on empty parts of the page must not reach the screen below.
        Box(Modifier.fillMaxSize().background(chatPalette().listBackground).pointerInput(Unit) { }) {
            last?.let { content(it) }
        }
    }
}
