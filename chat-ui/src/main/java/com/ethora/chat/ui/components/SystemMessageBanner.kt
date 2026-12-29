package com.ethora.chat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.config.ChatColors
import com.ethora.chat.ui.styling.chatPalette

/** A system or call-log row: a centred chip instead of a bubble. */
@Composable
@Suppress("UNUSED_PARAMETER") // [colors] is kept for callers: the palette already carries them
fun SystemMessageBanner(messageText: String, colors: ChatColors?) {
    val palette = chatPalette()
    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 16.dp), contentAlignment = Alignment.Center) {
        Text(
            text = messageText,
            // Already the brand colour when the host set one.
            color = palette.dateLabel,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .bubbleWidth(minShare = 0f)
                .background(palette.dateLabelBackground, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
