package com.ethora.chat.ui.call.booking

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ethora.chat.core.call.booking.ScheduledCallDetails
import com.ethora.chat.core.call.booking.ScheduledCallRules
import com.ethora.chat.core.call.booking.ScheduledCallsAPIHelper
import com.ethora.chat.core.store.ChatToasts
import com.ethora.chat.ui.components.ChatDialogCard
import com.ethora.chat.ui.i18n.ChatTranslator
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.chatPalette
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// Shared pieces of the booking screens (RN `bookingShared.tsx`).

private fun localeOf(t: ChatTranslator): Locale = t.locale?.let { Locale.forLanguageTag(it) } ?: Locale.ENGLISH

private fun format(ms: Long, skeleton: String, locale: Locale): String =
    DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton).replace('b', 'a').replace('B', 'a'), locale)
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(ms))

/** "Tue, Dec 29, 2026" in the app language. */
internal fun formatDay(ms: Long, t: ChatTranslator): String = format(ms, "EEEdMMMyyyy", localeOf(t))

/** "09:30" or "09:30 AM", as the app language writes it. */
internal fun formatClock(ms: Long, t: ChatTranslator): String = format(ms, "jjmm", localeOf(t))

/** "{date} at {time} · 30 min". */
internal fun describeWhen(startAt: String, minutes: Int, t: ChatTranslator): String {
    val start = ScheduledCallRules.parseInstant(startAt) ?: return ""
    val starts = t("booking.card.starts", mapOf("date" to formatDay(start, t), "time" to formatClock(start, t)))
    return "$starts · ${t("booking.duration.minutes", mapOf("n" to minutes))}"
}

/** Clock time from which Join works. */
internal fun joinOpensAt(startAt: String, t: ChatTranslator): String? =
    ScheduledCallRules.parseInstant(startAt)?.let { formatClock(it - ScheduledCallRules.JOIN_LEAD_MINUTES * 60_000L, t) }

/** The full record of a call, kept per slug and version of its card. */
internal object ScheduledCallDetailsCache {
    private val cache = ConcurrentHashMap<String, ScheduledCallDetails>()

    suspend fun get(slug: String, version: String): ScheduledCallDetails {
        val key = "$slug|$version"
        cache[key]?.let { return it }
        return ScheduledCallsAPIHelper.getScheduledCall(slug).also {
            if (cache.size > 200) cache.clear()
            cache[key] = it
        }
    }
}

/** Requests of the booking screens go on when their card scrolls away. */
internal val bookingScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

internal fun cancelScheduledCall(slug: String, onDone: () -> Unit = {}) {
    bookingScope.launch {
        try {
            ScheduledCallsAPIHelper.cancelScheduledCall(slug)
            ChatToasts.showKey("booking.toast.cancelled", isSuccess = true)
            onDone()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            ChatToasts.showKey("booking.error.cancel", isError = true)
        }
    }
}

@Composable
internal fun BookingButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    plain: Boolean = false
) {
    val palette = chatPalette()
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (plain) palette.surfaceSecondary else palette.primary)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (plain) palette.text else palette.textOnPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun BookingChip(label: String, selected: Boolean, onClick: () -> Unit, color: Color? = null) {
    val palette = chatPalette()
    val shape = RoundedCornerShape(16.dp)
    Text(
        text = label,
        color = color ?: if (selected) palette.primary else palette.text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) palette.primary.copy(alpha = 0.1f) else Color.Transparent)
            .border(1.dp, if (selected) palette.primary else palette.border, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

/** Outlined caption of the call's state. */
@Composable
internal fun StatePill(label: String, color: Color) {
    val shape = RoundedCornerShape(10.dp)
    Text(
        label, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.border(1.dp, color, shape).padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

/** "Add to calendar" with one chip per link; nothing without links. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CalendarButtons(google: String?, outlook: String?, ics: String?) {
    val links = listOfNotNull(
        google?.let { "booking.calendar.google" to it },
        outlook?.let { "booking.calendar.outlook" to it },
        ics?.let { "booking.calendar.ics" to it }
    )
    if (links.isEmpty()) return
    val t = rememberChatTranslator()
    val context = LocalContext.current
    val palette = chatPalette()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(t("booking.calendar.add"), color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            links.forEach { (key, url) ->
                BookingChip(t(key), selected = false, onClick = { openLink(context, url) }, color = palette.primary)
            }
        }
    }
}

private fun openLink(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        ChatToasts.showKey("booking.error.openLink", isError = true)
    }
}

/** "Cancel this call?" */
@Composable
internal fun CancelCallDialog(slug: String, onDismiss: () -> Unit, onCancelled: () -> Unit = {}) {
    val t = rememberChatTranslator()
    val palette = chatPalette()
    Dialog(onDismissRequest = onDismiss) {
        ChatDialogCard {
            Text(t("booking.confirm.cancelTitle"), color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(
                t("booking.confirm.cancelMessage"), color = palette.textSecondary, fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
            )
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.danger)
                        .clickable(role = Role.Button) {
                            onDismiss()
                            cancelScheduledCall(slug, onCancelled)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(t("booking.action.cancelCall"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                BookingButton(t("booking.action.keepCall"), onDismiss, Modifier.fillMaxWidth(), plain = true)
            }
        }
    }
}
