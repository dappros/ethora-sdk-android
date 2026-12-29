package com.ethora.chat.ui.components

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.ui.i18n.ChatTranslator
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.chatPalette
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

/** The language dates are written in: the captions' language, else the phone's. */
internal val ChatTranslator.dateLocale: Locale
    get() = locale?.let(Locale::forLanguageTag) ?: Locale.getDefault()

/** "Today", "Yesterday", "12 March" or, for another year, "12 March 2025", as the locale writes it. */
internal fun dayLabel(date: Date, t: ChatTranslator, today: LocalDate = LocalDate.now()): String {
    val day = Instant.ofEpochMilli(date.time).atZone(ZoneId.systemDefault()).toLocalDate()
    return when {
        day == today -> t("date.today")
        day == today.minusDays(1) -> t("date.yesterday")
        else -> {
            val skeleton = if (day.year == today.year) "MMMMd" else "MMMMdyyyy"
            SimpleDateFormat(DateFormat.getBestDateTimePattern(t.dateLocale, skeleton), t.dateLocale).format(date)
        }
    }
}

/** The day between messages: a pill with a line on both sides. */
@Composable
fun DateSeparator(date: Date, modifier: Modifier = Modifier) {
    val palette = chatPalette()
    LinedPill(
        text = dayLabel(date, rememberChatTranslator()),
        color = palette.dateLabel,
        background = palette.dateLabelBackground,
        margin = 16.dp,
        modifier = modifier
    )
}

@Composable
internal fun LinedPill(
    text: String,
    color: Color,
    background: Color,
    margin: Dp,
    modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.Normal
) {
    val line = chatPalette().divider
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = margin),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(Modifier.weight(1f), 1.dp, line)
        Text(
            text, color = color, fontSize = 12.sp, lineHeight = 14.sp, fontWeight = weight, maxLines = 1,
            modifier = Modifier.background(background, RoundedCornerShape(118.dp)).padding(horizontal = 8.dp, vertical = 5.dp)
        )
        HorizontalDivider(Modifier.weight(1f), 1.dp, line)
    }
}
