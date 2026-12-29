package com.ethora.chat.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.ethora.chat.core.store.ChatToasts
import com.ethora.chat.ui.i18n.rememberChatTranslator
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private class ShownToast(val id: Long, val toast: ChatToasts.Toast)

private const val MAX_TOASTS = 5

/**
 * Shows [ChatToasts] as coloured cards at the top. The popup exists only while there is a toast,
 * so it opens above a dialog that is already on screen.
 */
@Composable
internal fun ChatToastHost() {
    val toasts = remember { mutableStateListOf<ShownToast>() }
    LaunchedEffect(Unit) {
        var next = 0L
        ChatToasts.events.collect { toast ->
            if (toasts.size >= MAX_TOASTS) toasts.removeAt(0)
            toasts.add(ShownToast(next++, toast))
        }
    }
    if (toasts.isEmpty()) return
    val top = with(LocalDensity.current) { 70.dp.roundToPx() }
    Popup(
        alignment = Alignment.TopCenter,
        offset = IntOffset(0, top),
        properties = PopupProperties(focusable = false, dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            toasts.forEach { shown ->
                key(shown.id) { ToastCard(shown.toast, onDone = { toasts.remove(shown) }) }
            }
        }
    }
}

@Composable
private fun ToastCard(toast: ChatToasts.Toast, onDone: () -> Unit) {
    val t = rememberChatTranslator()
    val duration = if (toast.long) 5000 else 3000
    val visible = remember { Animatable(0f) }
    val left = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        coroutineScope {
            launch { visible.animateTo(1f, tween(300)) }
            launch { left.animateTo(0f, tween(duration, easing = LinearEasing)) }
            delay(duration.toLong() - 300)
        }
        visible.animateTo(0f, tween(300))
        onDone()
    }
    val color = when {
        toast.isError -> Color(0xFFF44336)
        toast.isSuccess -> Color(0xFF4CAF50)
        else -> Color(0xFF2196F3)
    }
    val title = toast.title ?: when {
        toast.isError -> t("toast.error")
        toast.isSuccess -> t("toast.successTitle")
        else -> null
    }
    Surface(
        modifier = Modifier
            .padding(bottom = 8.dp)
            .width(240.dp)
            .graphicsLayer {
                alpha = visible.value
                translationY = (1f - visible.value) * 10.dp.toPx()
            }
            .semantics { liveRegion = LiveRegionMode.Polite },
        color = color,
        shape = RoundedCornerShape(6.dp),
        shadowElevation = 3.dp
    ) {
        Box {
            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                if (title != null) Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    toast.text,
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = if (title != null) 4.dp else 0.dp)
                )
            }
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(left.value)
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.6f))
            )
        }
    }
}
