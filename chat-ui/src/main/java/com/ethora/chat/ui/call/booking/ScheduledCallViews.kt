package com.ethora.chat.ui.call.booking

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.call.CallKind
import com.ethora.chat.core.call.CallPhase
import com.ethora.chat.core.call.CallService
import com.ethora.chat.core.call.CallStore
import com.ethora.chat.core.call.booking.ScheduledCallApiError
import com.ethora.chat.core.call.booking.ScheduledCallDetails
import com.ethora.chat.core.call.booking.ScheduledCallMeta
import com.ethora.chat.core.call.booking.ScheduledCallOpener
import com.ethora.chat.core.call.booking.ScheduledCallPhase
import com.ethora.chat.core.call.booking.ScheduledCallRules
import com.ethora.chat.core.call.booking.ScheduledCallsAPIHelper
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.ChatToasts
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.core.xmpp.XMPPClient
import com.ethora.chat.ui.i18n.ChatTranslator
import com.ethora.chat.ui.i18n.rememberChatTranslator
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** "Schedule call" header button (web `ChatHeader`): shown where calls can be placed and booking is on. */
@Composable
fun ScheduleCallButton(room: Room) {
    val config by ChatStore.config.collectAsState()
    if (!ScheduledCallRules.isEnabled(config) || !CallService.canCall(room, config?.videoCalls)) return
    val t = rememberChatTranslator()
    var open by remember { mutableStateOf(false) }
    IconButton(onClick = { open = true }, modifier = Modifier.size(40.dp)) {
        Icon(Icons.Filled.Event, contentDescription = t("scheduledCall.action.schedule"))
    }
    if (open) ScheduleCallDialog(room = room, editing = null, onDismiss = { open = false })
}

private fun durationText(t: ChatTranslator, minutes: Int) = ScheduledCallRules.formatDuration(
    minutes,
    { t("scheduledCall.duration.min", mapOf("n" to it)) },
    { t("scheduledCall.duration.hour", mapOf("n" to it)) },
    { h, m -> t("scheduledCall.duration.hourMin", mapOf("h" to h, "m" to m)) }
)

private fun dayText(ms: Long) =
    DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()).withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(ms))

private fun timeText(ms: Long) =
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(ms))

private fun whenText(t: ChatTranslator, startAt: String, minutes: Int): String {
    val start = ScheduledCallRules.parseInstant(startAt) ?: return ""
    return "${dayText(start)}, ${timeText(start)} - ${timeText(start + minutes * 60_000L)} (${durationText(t, minutes)})"
}

/** Phase that re-evaluates itself at the next transition (join opens, call ends). */
@Composable
private fun rememberPhase(status: String, startAt: String, minutes: Int): ScheduledCallPhase {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(status, startAt, minutes, now) {
        val next = ScheduledCallRules.nextTransition(startAt, minutes, now) ?: return@LaunchedEffect
        delay((next - System.currentTimeMillis()).coerceIn(0L, 2_000_000_000L))
        now = System.currentTimeMillis()
    }
    return ScheduledCallRules.phase(status, startAt, minutes, now)
}

/**
 * Invite card for a scheduled-call room message (web `ScheduledCallCard`). The caller renders
 * only the newest message per slug.
 */
@Composable
fun ScheduledCallCard(meta: ScheduledCallMeta, room: Room) {
    val t = rememberChatTranslator()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val config by ChatStore.config.collectAsState()
    val call by CallStore.state.collectAsState()
    val phase = rememberPhase(meta.status, meta.startAt, meta.durationMinutes)
    val bookingOn = ScheduledCallRules.isEnabled(config)
    val live = phase == ScheduledCallPhase.UPCOMING || phase == ScheduledCallPhase.JOINABLE
    val me = UserStore.currentUser.value?.id
    val canManage = bookingOn && live && ScheduledCallRules.canManage(me, meta.createdBy, room.createdBy, room.role)
    val canJoin = bookingOn && CallService.canCall(room, config?.videoCalls)
    var busy by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ScheduledCallDetails?>(null) }
    var confirmCancel by remember { mutableStateOf(false) }
    val apiOrigin = runCatching { com.ethora.chat.core.networking.TrustSafetyAPIHelper.root() }.getOrNull()

    Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Center) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 2.dp,
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .alpha(if (phase == ScheduledCallPhase.ENDED || phase == ScheduledCallPhase.CANCELLED) 0.65f else 1f)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Event, contentDescription = null, modifier = Modifier.size(18.dp))
                    Icon(if (meta.kind == "audio") Icons.Filled.Call else Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(t(if (meta.kind == "audio") "scheduledCall.kind.audio" else "scheduledCall.kind.video"), fontSize = 13.sp, modifier = Modifier.weight(1f))
                    val badge = when {
                        phase == ScheduledCallPhase.CANCELLED -> t("scheduledCall.status.cancelled") to MaterialTheme.colorScheme.error
                        phase == ScheduledCallPhase.ENDED -> t("scheduledCall.status.ended") to MaterialTheme.colorScheme.onSurfaceVariant
                        phase == ScheduledCallPhase.JOINABLE -> t("scheduledCall.status.open") to androidx.compose.ui.graphics.Color(0xFF10B981)
                        meta.status == "updated" -> t("scheduledCall.status.updated") to MaterialTheme.colorScheme.primary
                        else -> null
                    }
                    badge?.let { (text, color) -> Text(text, color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
                }
                val struck = if (phase == ScheduledCallPhase.CANCELLED) TextDecoration.LineThrough else null
                Text(ScheduledCallRules.displayTitle(meta.title, t("scheduledCall.default.title")), fontWeight = FontWeight.Bold, textDecoration = struck)
                Text(whenText(t, meta.startAt, meta.durationMinutes), fontSize = 13.sp, textDecoration = struck)
                if (phase == ScheduledCallPhase.UPCOMING && canJoin) {
                    ScheduledCallRules.parseInstant(meta.startAt)?.let { start ->
                        Text(
                            t("scheduledCall.joinOpensAt", mapOf("time" to timeText(start - ScheduledCallRules.JOIN_LEAD_MINUTES * 60_000L))),
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (live) {
                    val links = listOfNotNull(
                        ScheduledCallRules.safeCalendarLink("google", meta.googleUrl, meta.slug, apiOrigin)?.let { "scheduledCall.calendar.google" to it },
                        ScheduledCallRules.safeCalendarLink("outlook", meta.outlookUrl, meta.slug, apiOrigin)?.let { "scheduledCall.calendar.outlook" to it },
                        ScheduledCallRules.safeCalendarLink("ics", meta.icsUrl, meta.slug, apiOrigin)?.let { "scheduledCall.calendar.ics" to it }
                    )
                    if (links.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            links.forEach { (key, url) ->
                                TextButton(onClick = { openBrowser(context, url) }) { Text(t(key), fontSize = 12.sp) }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (canJoin) {
                            Button(
                                enabled = phase == ScheduledCallPhase.JOINABLE && !busy && call.phase == CallPhase.IDLE,
                                onClick = {
                                    busy = true
                                    scope.launch {
                                        try {
                                            ScheduledCallOpener.showReady(ScheduledCallsAPIHelper.getScheduledCall(meta.slug))
                                        } catch (e: Exception) {
                                            ChatToasts.showKey("scheduledCall.error.network", isError = true)
                                        }
                                        busy = false
                                    }
                                }
                            ) { Text(t("scheduledCall.action.join")) }
                        }
                        if (canManage) {
                            TextButton(enabled = !busy, onClick = {
                                busy = true
                                scope.launch {
                                    editing = runCatching { ScheduledCallsAPIHelper.getScheduledCall(meta.slug) }.getOrNull()
                                    if (editing == null) ChatToasts.showKey("scheduledCall.error.network", isError = true)
                                    busy = false
                                }
                            }) { Text(t("scheduledCall.action.edit")) }
                            TextButton(enabled = !busy, onClick = { confirmCancel = true }) {
                                Text(t("scheduledCall.action.cancel"), color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
    editing?.let { details -> ScheduleCallDialog(room = room, editing = details, onDismiss = { editing = null }) }
    if (confirmCancel) {
        AlertDialog(
            onDismissRequest = { confirmCancel = false },
            title = { Text(t("scheduledCall.cancelConfirm.title")) },
            text = { Text(t("scheduledCall.cancelConfirm.description")) },
            confirmButton = {
                TextButton(onClick = {
                    confirmCancel = false
                    scope.launch {
                        try {
                            ScheduledCallsAPIHelper.cancelScheduledCall(meta.slug)
                            ChatToasts.showKey("scheduledCall.toast.cancelled")
                        } catch (e: ScheduledCallApiError) {
                            ChatToasts.showKey(if (e.status == 403) "scheduledCall.error.forbidden" else "scheduledCall.toast.cancelFailed", isError = true)
                        }
                    }
                }) { Text(t("scheduledCall.cancelConfirm.confirm"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmCancel = false }) { Text(t("scheduledCall.cancelConfirm.keep")) } }
        )
    }
}

/** Create or edit form (web `ScheduleCallModal`). Edit sends only the changed fields. */
@Composable
fun ScheduleCallDialog(room: Room, editing: ScheduledCallDetails?, onDismiss: () -> Unit) {
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    val config by ChatStore.config.collectAsState()
    val zone = ZoneId.systemDefault()
    val existing = editing?.call
    val startMs = existing?.let { ScheduledCallRules.parseInstant(it.startAt) } ?: ScheduledCallRules.defaultStart(System.currentTimeMillis())
    val startLocal = Instant.ofEpochMilli(startMs).atZone(zone)
    val initialDate = startLocal.toLocalDate().toString()
    val initialTime = startLocal.toLocalTime().withSecond(0).withNano(0).toString()
    var title by remember { mutableStateOf(existing?.title?.takeIf { it != ScheduledCallRules.DEFAULT_TITLE }.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var date by remember { mutableStateOf(initialDate) }
    var time by remember { mutableStateOf(initialTime) }
    var duration by remember { mutableStateOf(existing?.durationMinutes ?: ScheduledCallRules.DEFAULT_DURATION) }
    var kind by remember { mutableStateOf(existing?.kind ?: "video") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val audioAllowed = config?.videoCalls?.enableAudioCalls == true || existing?.kind == "audio"
    val presets = (ScheduledCallRules.DURATION_PRESETS + listOfNotNull(existing?.durationMinutes)).distinct().sorted()

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(t(if (editing == null) "scheduledCall.form.titleCreate" else "scheduledCall.form.titleEdit")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text(t("scheduledCall.form.title")) },
                    placeholder = { Text(t("scheduledCall.form.titlePlaceholder")) }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(date, { date = it }, label = { Text(t("scheduledCall.form.date")) }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(time, { time = it }, label = { Text(t("scheduledCall.form.time")) }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Text(t("scheduledCall.form.timezone", mapOf("tz" to zone.id)), fontSize = 12.sp)
                Text(t("scheduledCall.form.duration"), fontSize = 13.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presets) { m -> FilterChip(selected = duration == m, onClick = { duration = m }, label = { Text(durationText(t, m)) }) }
                }
                if (audioAllowed) {
                    Text(t("scheduledCall.form.type"), fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = kind == "video", onClick = { kind = "video" }, label = { Text(t("scheduledCall.kind.video")) })
                        FilterChip(selected = kind == "audio", onClick = { kind = "audio" }, label = { Text(t("scheduledCall.kind.audio")) })
                    }
                }
                OutlinedTextField(description, { description = it }, label = { Text(t("scheduledCall.form.description")) })
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
            }
        },
        confirmButton = {
            TextButton(enabled = !saving, onClick = {
                val dateChanged = date != initialDate || time != initialTime
                val invalid = ScheduledCallRules.validate(title, description, date, time, duration, zone,
                    System.currentTimeMillis(), skipPastCheck = editing != null && !dateChanged)
                if (invalid != null) {
                    error = t("scheduledCall.form.error.$invalid")
                    return@TextButton
                }
                val startIso = Instant.ofEpochMilli(ScheduledCallRules.toEpochMs(date, time, zone)!!).toString()
                saving = true
                scope.launch {
                    try {
                        if (editing == null) {
                            val input = buildMap<String, Any> {
                                put("chatName", room.jid.substringBefore('@'))
                                put("title", title.trim().ifEmpty { t("scheduledCall.default.title") })
                                description.trim().takeIf { it.isNotEmpty() }?.let { put("description", it) }
                                put("startAt", startIso)
                                put("durationMinutes", duration)
                                put("timezone", zone.id)
                                put("kind", kind)
                            }
                            ScheduledCallsAPIHelper.createScheduledCall(input)
                            ChatToasts.showKey("scheduledCall.toast.scheduled")
                        } else {
                            val changes = buildMap<String, Any> {
                                if (title.trim() != existing!!.title.trim()) put("title", title.trim().ifEmpty { t("scheduledCall.default.title") })
                                if (description.trim() != existing.description.orEmpty().trim()) put("description", description.trim())
                                if (dateChanged) put("startAt", startIso)
                                if (duration != existing.durationMinutes) put("durationMinutes", duration)
                                if (kind != existing.kind) put("kind", kind)
                            }
                            if (changes.isNotEmpty()) {
                                ScheduledCallsAPIHelper.updateScheduledCall(existing!!.slug, changes)
                                ChatToasts.showKey("scheduledCall.toast.updated")
                            }
                        }
                        saving = false
                        onDismiss()
                    } catch (e: ScheduledCallApiError) {
                        saving = false
                        error = t(
                            when {
                                e.code == "START_IN_PAST" -> "scheduledCall.form.error.startPast"
                                e.status == 403 -> "scheduledCall.error.forbidden"
                                else -> "scheduledCall.form.error.save"
                            }
                        )
                    }
                }
            }) { Text(t(if (editing == null) "scheduledCall.form.submitCreate" else "scheduledCall.form.submitEdit")) }
        },
        dismissButton = { TextButton(enabled = !saving, onClick = onDismiss) { Text(t("action.cancel")) } }
    )
}

/**
 * Pre-join sheet (web `ScheduledCallPreJoin`): mount once at the chat root. Nothing (camera,
 * mic, call request) starts until "Join call", which uses the normal place-call path.
 */
@Composable
fun ScheduledCallPreJoinHost(xmppClient: XMPPClient?) {
    val state by ScheduledCallOpener.preJoin.collectAsState()
    val current = state ?: return
    val t = rememberChatTranslator()
    val context = LocalContext.current
    val config by ChatStore.config.collectAsState()
    val call by CallStore.state.collectAsState()
    val close = { ScheduledCallOpener.dismissPreJoin() }
    AlertDialog(
        onDismissRequest = close,
        title = { Text(t("scheduledCall.prejoin.title")) },
        text = {
            when (current) {
                is ScheduledCallOpener.PreJoin.Loading -> Text("…")
                is ScheduledCallOpener.PreJoin.Failed -> Text(
                    t(
                        when (current.reason) {
                            "not-found" -> "scheduledCall.error.notFound"
                            "not-a-member" -> "scheduledCall.error.notMember"
                            "cancelled" -> "scheduledCall.error.cancelled"
                            else -> "scheduledCall.error.network"
                        }
                    )
                )
                is ScheduledCallOpener.PreJoin.Ready -> {
                    val c = current.details.call
                    val phase = rememberPhase(c.status, c.startAt, c.durationMinutes)
                    val room = RoomStore.getRoomByJid(current.roomJid)
                    val callsAllowed = room != null && CallService.canCall(room, config?.videoCalls)
                    val chatName = current.details.chatTitle?.takeIf { it.isNotBlank() } ?: room?.title?.takeIf { it.isNotBlank() }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(ScheduledCallRules.displayTitle(c.title, t("scheduledCall.default.title")), fontWeight = FontWeight.Bold)
                        Text("${t(if (c.kind == "audio") "scheduledCall.kind.audio" else "scheduledCall.kind.video")} · ${durationText(t, c.durationMinutes)}")
                        Text(whenText(t, c.startAt, c.durationMinutes), fontSize = 13.sp)
                        chatName?.let { Text(t("scheduledCall.prejoin.chat", mapOf("chat" to it)), fontSize = 13.sp) }
                        val notice = when {
                            phase == ScheduledCallPhase.CANCELLED -> t("scheduledCall.prejoin.cancelled")
                            phase == ScheduledCallPhase.ENDED -> t("scheduledCall.prejoin.ended")
                            !callsAllowed -> t("scheduledCall.prejoin.unavailable")
                            call.phase != CallPhase.IDLE -> t("scheduledCall.prejoin.busy")
                            phase == ScheduledCallPhase.UPCOMING -> ScheduledCallRules.parseInstant(c.startAt)?.let { start ->
                                t("scheduledCall.prejoin.notOpen", mapOf("time" to timeText(start - ScheduledCallRules.JOIN_LEAD_MINUTES * 60_000L)))
                                    .replace("..", ".")
                            }
                            else -> null
                        }
                        notice?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp) }
                        if (phase == ScheduledCallPhase.UPCOMING || phase == ScheduledCallPhase.JOINABLE) {
                            Row {
                                listOfNotNull(
                                    current.details.links.google?.let { "scheduledCall.calendar.google" to it },
                                    current.details.links.outlook?.let { "scheduledCall.calendar.outlook" to it },
                                    current.details.links.ics?.let { "scheduledCall.calendar.ics" to it }
                                ).filter { it.second.startsWith("https://") || it.second.startsWith("http://") }.forEach { (key, url) ->
                                    TextButton(onClick = { openBrowser(context, url) }) { Text(t(key), fontSize = 12.sp) }
                                }
                            }
                        }
                        Text(t("scheduledCall.prejoin.hint"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = {
            val ready = current as? ScheduledCallOpener.PreJoin.Ready
            if (ready != null) {
                val c = ready.details.call
                val room = RoomStore.getRoomByJid(ready.roomJid)
                val joinable = ScheduledCallRules.phase(c.status, c.startAt, c.durationMinutes, System.currentTimeMillis()) == ScheduledCallPhase.JOINABLE
                Button(
                    enabled = joinable && room != null && CallService.canCall(room, config?.videoCalls) && call.phase == CallPhase.IDLE,
                    onClick = {
                        close()
                        if (room != null) CallService.placeCall(room, if (c.kind == "audio") CallKind.AUDIO else CallKind.VIDEO, xmppClient, config?.videoCalls)
                    }
                ) { Text(t("scheduledCall.action.joinCall")) }
            }
        },
        dismissButton = { TextButton(onClick = close) { Text(t("action.close")) } }
    )
}

private fun openBrowser(context: android.content.Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
