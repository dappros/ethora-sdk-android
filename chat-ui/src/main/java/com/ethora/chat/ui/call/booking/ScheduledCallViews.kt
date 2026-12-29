package com.ethora.chat.ui.call.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.call.CallKind
import com.ethora.chat.core.call.CallService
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
import com.ethora.chat.ui.call.HeaderCallButton
import com.ethora.chat.ui.components.ChatBottomSheet
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** "Schedule call" header button: shown where calls can be placed and booking is on. */
@Composable
fun ScheduleCallButton(room: Room) {
    val config by ChatStore.config.collectAsState()
    if (!ScheduledCallRules.isEnabled(config) || !CallService.canCall(room, config?.videoCalls)) return
    val t = rememberChatTranslator()
    var open by remember { mutableStateOf(false) }
    HeaderCallButton(ChatIcons.BookingScheduleCall, t("booking.scheduleCallLabel")) { open = true }
    if (open) ScheduleCallDialog(room = room, editing = null, onDismiss = { open = false })
}

/** The state of a call and the moment it was read, renewed at each transition (join opens, starts, ends). */
@Composable
private fun rememberPhase(status: String, startAt: String, minutes: Int): Pair<ScheduledCallPhase, Long> {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(status, startAt, minutes, now) {
        val start = ScheduledCallRules.parseInstant(startAt)
        val next = listOfNotNull(ScheduledCallRules.nextTransition(startAt, minutes, now), start?.takeIf { it > now }).minOrNull()
            ?: return@LaunchedEffect
        delay((next - System.currentTimeMillis()).coerceIn(0L, 2_000_000_000L))
        now = maxOf(System.currentTimeMillis(), now + 1)
    }
    return ScheduledCallRules.phase(status, startAt, minutes, now) to now
}

private fun kindOf(kind: String) = if (kind == "audio") CallKind.AUDIO else CallKind.VIDEO

private fun kindKey(kind: String) = if (kind == "audio") "call.audioCall" else "call.videoCall"

private fun join(roomJid: String, kind: String) {
    CallService.reportStart(CallService.startRoomCall(roomJid, kindOf(kind)))
}

/**
 * Invite card for a scheduled-call room message (RN `ScheduledCallCard`). The caller renders
 * only the newest message per slug.
 */
@Composable
fun ScheduledCallCard(meta: ScheduledCallMeta, room: Room) {
    val t = rememberChatTranslator()
    val palette = chatPalette()
    val config by ChatStore.config.collectAsState()
    val user by UserStore.currentUser.collectAsState()
    val (phase, now) = rememberPhase(meta.status, meta.startAt, meta.durationMinutes)
    val bookingOn = ScheduledCallRules.isEnabled(config)
    val live = phase == ScheduledCallPhase.UPCOMING || phase == ScheduledCallPhase.JOINABLE
    val version = "${meta.status}|${meta.startAt}|${meta.durationMinutes}|${meta.title}|${meta.kind}"

    // An older invite does not say who made it: ask once per version of the card.
    var fetchedCreator by remember(meta.slug) { mutableStateOf<String?>(null) }
    LaunchedEffect(meta.slug, version, live, bookingOn) {
        if (!live || !bookingOn || !meta.createdBy.isNullOrBlank()) return@LaunchedEffect
        try {
            fetchedCreator = ScheduledCallDetailsCache.get(meta.slug, version).call.createdBy
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Unknown creator: the room role decides.
        }
    }
    val canManage = bookingOn && live && ScheduledCallRules.canManage(
        user?.id, meta.createdBy?.takeIf { it.isNotBlank() } ?: fetchedCreator, room.createdBy, room.role
    )
    var editing by remember { mutableStateOf<ScheduledCallDetails?>(null) }
    var confirmCancel by remember { mutableStateOf(false) }
    val apiOrigin = runCatching { com.ethora.chat.core.networking.TrustSafetyAPIHelper.root() }.getOrNull()
    val struck = if (phase == ScheduledCallPhase.CANCELLED) TextDecoration.LineThrough else null
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .alpha(if (live) 1f else 0.6f)
            .clip(shape)
            .background(palette.surface)
            .border(1.dp, palette.border, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                ScheduledCallRules.displayTitle(meta.title, t("call.title")),
                color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textDecoration = struck,
                maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
            )
            StatePill(
                t(ScheduledCallRules.stateKey(phase, meta.startAt, now)),
                when (phase) {
                    ScheduledCallPhase.CANCELLED -> palette.danger
                    ScheduledCallPhase.JOINABLE -> palette.success
                    else -> palette.textSecondary
                }
            )
        }
        Text(describeWhen(meta.startAt, meta.durationMinutes, t), color = palette.textSecondary, fontSize = 14.sp, textDecoration = struck)
        Text(
            t(kindKey(meta.kind)) + if (meta.status == "updated") " · ${t("booking.state.updated")}" else "",
            color = palette.textSecondary, fontSize = 12.sp
        )
        if (live) {
            if (bookingOn) {
                BookingButton(
                    t("booking.action.join"),
                    onClick = { join(room.jid, meta.kind) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = phase == ScheduledCallPhase.JOINABLE
                )
                if (phase == ScheduledCallPhase.UPCOMING) {
                    joinOpensAt(meta.startAt, t)?.let {
                        Text(
                            t("booking.card.opensAt", mapOf("time" to it)), color = palette.textMuted, fontSize = 12.sp,
                            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            CalendarButtons(
                google = ScheduledCallRules.safeCalendarLink("google", meta.googleUrl, meta.slug, apiOrigin),
                outlook = ScheduledCallRules.safeCalendarLink("outlook", meta.outlookUrl, meta.slug, apiOrigin),
                ics = ScheduledCallRules.safeCalendarLink("ics", meta.icsUrl, meta.slug, apiOrigin)
            )
        }
        if (canManage) {
            ManageButtons(
                onEdit = {
                    // The form needs the whole record (notes): fetched when it is asked for.
                    bookingScope.launch {
                        try {
                            editing = ScheduledCallDetailsCache.get(meta.slug, version)
                        } catch (_: Exception) {
                            ChatToasts.showKey("booking.error.failed", isError = true)
                        }
                    }
                },
                onCancel = { confirmCancel = true }
            )
        }
    }
    editing?.let { details -> ScheduleCallDialog(room = room, editing = details, onDismiss = { editing = null }) }
    if (confirmCancel) CancelCallDialog(meta.slug, onDismiss = { confirmCancel = false })
}

@Composable
private fun ManageButtons(onEdit: () -> Unit, onCancel: () -> Unit) {
    val t = rememberChatTranslator()
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BookingButton(t("booking.action.edit"), onEdit, Modifier.weight(1f), plain = true)
        BookingButton(t("booking.action.cancelCall"), onCancel, Modifier.weight(1f), plain = true)
    }
}

/** The sheet both booking screens use. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun BookingSheet(title: String, onDismiss: () -> Unit, gap: Int, content: @Composable ColumnScope.() -> Unit) {
    ChatBottomSheet(onDismiss = onDismiss, topRadius = 20.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.9f).dp)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp)
        ) {
            Text(
                title, color = chatPalette().text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(gap.dp), content = content)
        }
    }
}

/** Create or edit form (RN `ScheduleCallSheet`). Edit sends only the changed fields. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleCallDialog(room: Room, editing: ScheduledCallDetails?, onDismiss: () -> Unit) {
    val t = rememberChatTranslator()
    val palette = chatPalette()
    val config by ChatStore.config.collectAsState()
    val zone = ZoneId.systemDefault()
    val existing = editing?.call
    val initialStart = remember {
        existing?.let { ScheduledCallRules.parseInstant(it.startAt) } ?: ScheduledCallRules.defaultStart(System.currentTimeMillis())
    }
    var title by remember { mutableStateOf(existing?.title?.takeIf { it != ScheduledCallRules.DEFAULT_TITLE }.orEmpty()) }
    var notes by remember { mutableStateOf(existing?.description.orEmpty()) }
    var start by remember { mutableLongStateOf(initialStart) }
    var duration by remember { mutableIntStateOf(existing?.durationMinutes ?: ScheduledCallRules.DEFAULT_DURATION) }
    var kind by remember { mutableStateOf(existing?.kind ?: "video") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val audioAllowed = config?.videoCalls?.enableAudioCalls == true || existing?.kind == "audio"
    val durations = (ScheduledCallRules.DURATION_PRESETS + listOfNotNull(existing?.durationMinutes)).distinct().sorted()

    fun save() {
        // A call that already began can still be edited; a new one must lie ahead.
        if (existing == null && start < System.currentTimeMillis() - ScheduledCallRules.START_SKEW_MS) {
            error = t("booking.error.pastTime")
            return
        }
        val name = title.trim().ifEmpty { t("call.title") }
        val startIso = Instant.ofEpochMilli(start).toString()
        saving = true
        error = null
        bookingScope.launch {
            try {
                if (existing == null) {
                    ScheduledCallsAPIHelper.createScheduledCall(
                        buildMap {
                            put("chatName", room.jid.substringBefore('@'))
                            put("title", name)
                            notes.trim().takeIf { it.isNotEmpty() }?.let { put("description", it) }
                            put("startAt", startIso)
                            put("durationMinutes", duration)
                            put("timezone", zone.id)
                            put("kind", kind)
                        }
                    )
                    ChatToasts.showKey("booking.toast.scheduled", isSuccess = true)
                } else {
                    val shownTitle = existing.title.takeIf { it != ScheduledCallRules.DEFAULT_TITLE }.orEmpty()
                    val changes = buildMap<String, Any> {
                        if (title.trim() != shownTitle.trim()) put("title", name)
                        if (notes.trim() != existing.description.orEmpty().trim()) put("description", notes.trim())
                        if (start != initialStart) put("startAt", startIso)
                        if (duration != existing.durationMinutes) put("durationMinutes", duration)
                        if (kind != existing.kind) put("kind", kind)
                    }
                    if (changes.isNotEmpty()) {
                        ScheduledCallsAPIHelper.updateScheduledCall(existing.slug, changes)
                        ChatToasts.showKey("booking.toast.updated", isSuccess = true)
                    }
                }
                saving = false
                onDismiss()
            } catch (e: Exception) {
                saving = false
                error = t(if ((e as? ScheduledCallApiError)?.code == "START_IN_PAST") "booking.error.pastTime" else "booking.error.save")
            }
        }
    }

    BookingSheet(
        title = t(if (existing == null) "booking.sheet.createTitle" else "booking.sheet.editTitle"),
        onDismiss = { if (!saving) onDismiss() },
        gap = 14
    ) {
        Field(t("booking.field.title")) {
            SheetInput(title, { title = it.take(ScheduledCallRules.TITLE_MAX) }, t("call.title"), singleLine = true)
        }
        Field(t("booking.field.date")) {
            Stepper(formatDay(start, t), t("booking.field.date")) { start = ScheduledCallRules.shiftDays(start, it.toLong(), zone) }
        }
        Field(t("booking.field.time")) {
            Stepper(formatClock(start, t), t("booking.field.time")) { start += it * ScheduledCallRules.TIME_STEP_MINUTES * 60_000L }
        }
        Field(t("booking.field.duration")) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                durations.forEach { minutes ->
                    BookingChip(t("booking.duration.minutes", mapOf("n" to minutes)), selected = duration == minutes, onClick = { duration = minutes })
                }
            }
        }
        if (audioAllowed) {
            Field(t("booking.field.kind")) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("video", "audio").forEach { k -> BookingChip(t(kindKey(k)), selected = kind == k, onClick = { kind = k }) }
                }
            }
        }
        Field(t("booking.field.notes")) {
            SheetInput(notes, { notes = it.take(ScheduledCallRules.DESCRIPTION_MAX) }, t("booking.field.notesPlaceholder"), singleLine = false)
        }
        error?.let { Text(it, color = palette.danger, fontSize = 13.sp) }
        BookingButton(
            t(if (existing == null) "booking.action.create" else "booking.action.save"),
            onClick = ::save,
            modifier = Modifier.fillMaxWidth(),
            enabled = !saving
        )
    }
}

@Composable
private fun Field(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = chatPalette().textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        content()
    }
}

@Composable
private fun SheetInput(value: String, onChange: (String) -> Unit, placeholder: String, singleLine: Boolean) {
    val palette = chatPalette()
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = singleLine,
        textStyle = TextStyle(color = palette.text, fontSize = 15.sp),
        cursorBrush = SolidColor(palette.primary),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surfaceSecondary)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .then(if (singleLine) Modifier else Modifier.heightIn(min = 48.dp)),
        decorationBox = { field ->
            Box {
                if (value.isEmpty()) Text(placeholder, color = palette.textMuted, fontSize = 15.sp)
                field()
            }
        }
    )
}

/** `<` value `>`. */
@Composable
private fun Stepper(value: String, label: String, onStep: (Int) -> Unit) {
    val palette = chatPalette()
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(palette.surfaceSecondary),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepperArrow("‹", "$label −") { onStep(-1) }
        Text(
            value, color = palette.text, fontSize = 15.sp, fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
        )
        StepperArrow("›", "$label +") { onStep(1) }
    }
}

@Composable
private fun StepperArrow(glyph: String, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 44.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(glyph, color = chatPalette().primary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
    }
}

/**
 * Pre-join sheet (RN `ScheduledCallPreJoin`): mount once at the chat root. Nothing (camera,
 * mic, call request) starts until "Join", which uses the normal place-call path.
 */
@Composable
fun ScheduledCallPreJoinHost(@Suppress("UNUSED_PARAMETER") xmppClient: XMPPClient?) {
    val state by ScheduledCallOpener.preJoin.collectAsState()
    val current = state ?: return
    val t = rememberChatTranslator()
    val palette = chatPalette()
    val close = { ScheduledCallOpener.dismissPreJoin() }
    var editing by remember(current.slug) { mutableStateOf(false) }
    var confirmCancel by remember(current.slug) { mutableStateOf(false) }

    val ready = current as? ScheduledCallOpener.PreJoin.Ready
    val room = ready?.let { RoomStore.getRoomByJid(it.roomJid) }
    if (editing && ready != null && room != null) {
        ScheduleCallDialog(room = room, editing = ready.details, onDismiss = close)
        return
    }

    BookingSheet(title = t("booking.prejoin.title"), onDismiss = close, gap = 10) {
        when (current) {
            is ScheduledCallOpener.PreJoin.Loading -> Text(t("call.connecting"), color = palette.textSecondary, fontSize = 14.sp)
            is ScheduledCallOpener.PreJoin.Failed -> {
                Text(
                    t(
                        when (current.reason) {
                            "not-found" -> "booking.error.notFound"
                            "not-a-member" -> "booking.error.notMember"
                            "cancelled" -> "booking.error.cancelled"
                            else -> "booking.error.failed"
                        }
                    ),
                    color = palette.text, fontSize = 14.sp
                )
                BookingButton(t("booking.action.close"), close, Modifier.fillMaxWidth(), plain = true)
            }
            is ScheduledCallOpener.PreJoin.Ready -> {
                val c = current.details.call
                val (phase, now) = rememberPhase(c.status, c.startAt, c.durationMinutes)
                val live = phase == ScheduledCallPhase.UPCOMING || phase == ScheduledCallPhase.JOINABLE
                val config by ChatStore.config.collectAsState()
                val user by UserStore.currentUser.collectAsState()
                val chatName = current.details.chatTitle?.takeIf { it.isNotBlank() } ?: room?.title?.takeIf { it.isNotBlank() }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        ScheduledCallRules.displayTitle(c.title, t("call.title")), color = palette.text,
                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)
                    )
                    StatePill(
                        t(ScheduledCallRules.stateKey(phase, c.startAt, now)),
                        when (phase) {
                            ScheduledCallPhase.CANCELLED -> palette.danger
                            ScheduledCallPhase.JOINABLE -> palette.success
                            else -> palette.textSecondary
                        }
                    )
                }
                Text(describeWhen(c.startAt, c.durationMinutes, t), color = palette.textSecondary, fontSize = 14.sp)
                Text(listOfNotNull(t(kindKey(c.kind)), chatName).joinToString(" · "), color = palette.textSecondary, fontSize = 12.sp)
                c.description?.takeIf { it.isNotBlank() }?.let { Text(it, color = palette.text, fontSize = 14.sp) }
                if (live) {
                    BookingButton(
                        t("booking.action.join"),
                        onClick = {
                            close()
                            join(current.roomJid, c.kind)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = phase == ScheduledCallPhase.JOINABLE && ScheduledCallRules.isEnabled(config)
                    )
                    val opens = joinOpensAt(c.startAt, t).takeIf { phase == ScheduledCallPhase.UPCOMING }
                    Text(
                        if (opens != null) t("booking.prejoin.joinFrom", mapOf("time" to opens)) else t("booking.prejoin.hint"),
                        color = palette.textMuted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                    )
                    val links = current.details.links
                    fun web(url: String?) = url?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
                    CalendarButtons(google = web(links.google), outlook = web(links.outlook), ics = web(links.ics))
                    if (room != null && ScheduledCallRules.canManage(user?.id, c.createdBy, room.createdBy, room.role)) {
                        ManageButtons(onEdit = { editing = true }, onCancel = { confirmCancel = true })
                    }
                }
            }
        }
    }
    if (confirmCancel) CancelCallDialog(current.slug, onDismiss = { confirmCancel = false }, onCancelled = close)
}
