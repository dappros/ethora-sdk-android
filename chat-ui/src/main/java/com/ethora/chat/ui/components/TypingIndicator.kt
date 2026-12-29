package com.ethora.chat.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.config.CustomTypingIndicatorConfig
import com.ethora.chat.core.config.TypingIndicatorPosition
import com.ethora.chat.ui.styling.chatPalette
import com.ethora.chat.ui.styling.parseHexColor

/** "Ann is typing" with three pulsing dots (RN `Composing`). */
@Composable
fun TypingIndicator(users: List<String>, modifier: Modifier = Modifier) {
    val text = when (users.size) {
        0 -> return
        1 -> "${users[0]} is typing"
        2 -> "${users[0]} and ${users[1]} are typing"
        else -> "${users.size} people are typing"
    }
    val color = chatPalette().textSecondary
    val pulse = rememberInfiniteTransition(label = "typing")
    Row(modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text, color = color, fontSize = 12.sp, lineHeight = 16.sp, fontStyle = FontStyle.Italic,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false).padding(end = 4.dp)
        )
        repeat(3) { index ->
            val shown by pulse.animateFloat(
                initialValue = 0.2f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(300), RepeatMode.Reverse, StartOffset(index * 200)),
                label = "dot$index"
            )
            Text(".", color = color, fontSize = 16.sp, lineHeight = 16.sp, modifier = Modifier.graphicsLayer { alpha = shown })
        }
    }
}

/** The host's own typing notice (`customTypingIndicator`); it reads `backgroundColor` and `color` of its styles. */
@Composable
internal fun CustomTypingIndicator(config: CustomTypingIndicatorConfig, users: List<String>, modifier: Modifier = Modifier) {
    if (users.isEmpty()) return
    val palette = chatPalette()
    fun color(key: String) = (config.styles?.get(key) as? String)?.let(::parseHexColor)
    val shape = RoundedCornerShape(12.dp)
    Box(modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Text(
            config.getText(users),
            color = color("color") ?: palette.textSecondary,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontStyle = FontStyle.Italic,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .then(if (config.position == TypingIndicatorPosition.FLOATING) Modifier.shadow(4.dp, shape) else Modifier)
                .background(color("backgroundColor") ?: palette.surface, shape)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
