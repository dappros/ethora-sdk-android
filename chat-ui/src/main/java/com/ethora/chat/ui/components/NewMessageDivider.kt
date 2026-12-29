package com.ethora.chat.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethora.chat.core.config.ChatColors
import com.ethora.chat.ui.i18n.rememberChatTranslator

/**
 * "New messages" between the last read message and the first unread one. Drawn for the
 * `delimiter-new` item that [com.ethora.chat.core.store.MessageStore] puts into the list.
 */
@Composable
@Suppress("UNUSED_PARAMETER") // [colors] is kept for callers: the pill is the same in every theme
fun NewMessageDivider(colors: ChatColors?) {
    LinedPill(
        text = rememberChatTranslator()("message.newMessages"),
        color = Color.White,
        background = Color(0xFF3F3F3F),
        margin = 10.dp,
        weight = FontWeight.Medium
    )
}
