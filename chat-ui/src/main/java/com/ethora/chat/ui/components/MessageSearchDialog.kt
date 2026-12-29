package com.ethora.chat.ui.components

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomMember
import com.ethora.chat.core.networking.MessageSearchService
import com.ethora.chat.core.networking.RoomManagementAPIHelper
import com.ethora.chat.core.search.MESSAGE_SEARCH_DEBOUNCE_MS
import com.ethora.chat.core.search.MESSAGE_SEARCH_MIN_QUERY_LENGTH
import com.ethora.chat.core.search.MESSAGE_SEARCH_PAGE_SIZE
import com.ethora.chat.core.search.MessageSearchHit
import com.ethora.chat.core.search.MessageSearchParams
import com.ethora.chat.core.search.PersonMatch
import com.ethora.chat.core.search.SearchSender
import com.ethora.chat.core.search.buildSnippet
import com.ethora.chat.core.search.dayEndIso
import com.ethora.chat.core.search.dayStartIso
import com.ethora.chat.core.search.isBackwardsDateRange
import com.ethora.chat.core.search.isValidDay
import com.ethora.chat.core.search.key
import com.ethora.chat.core.search.matchPeople
import com.ethora.chat.core.search.mergeSearchHits
import com.ethora.chat.core.search.resolveSearchSender
import com.ethora.chat.core.search.xmppLocalPart
import com.ethora.chat.ui.i18n.ChatTranslator
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Message search (web MessageSearchModal + useMessageSearch). Debounced,
 * superseded requests are cancelled, results are paged by server offset.
 */
class MessageSearchController(private val scope: CoroutineScope) {

    enum class Status { IDLE, LOADING, LOADING_MORE, DONE, ERROR }

    data class State(
        val status: Status = Status.IDLE,
        val items: List<MessageSearchHit> = emptyList(),
        val total: Int = 0,
        /** Server rows consumed so far: the offset of the next page. */
        val nextOffset: Int = 0
    ) {
        val hasMore: Boolean get() = nextOffset < total
    }

    private data class Request(
        val query: String,
        val chatId: String?,
        val fromUserId: String?,
        val since: String?,
        val until: String?
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    private var request: Request? = null
    private var job: Job? = null

    /** Called on every change; a request identical to the last one is a no-op. */
    fun update(
        query: String,
        chatId: String?,
        fromUserId: String?,
        since: String?,
        until: String?
    ) {
        val next = Request(query.trim(), chatId, fromUserId, since, until)
        if (next == request) return
        request = next
        job?.cancel()
        if (next.query.length < MESSAGE_SEARCH_MIN_QUERY_LENGTH) {
            job = null
            _state.value = State()
            return
        }
        job = scope.launch {
            delay(MESSAGE_SEARCH_DEBOUNCE_MS)
            runPage(next, offset = 0, append = false)
        }
    }

    fun loadMore() {
        val current = request ?: return
        val state = _state.value
        if (state.status != Status.DONE || !state.hasMore) return
        job?.cancel()
        job = scope.launch { runPage(current, state.nextOffset, append = true) }
    }

    fun retry() {
        val current = request ?: return
        job?.cancel()
        job = scope.launch { runPage(current, offset = 0, append = false) }
    }

    private suspend fun runPage(request: Request, offset: Int, append: Boolean) {
        _state.update { it.copy(status = if (append) Status.LOADING_MORE else Status.LOADING) }
        try {
            val page = MessageSearchService.search(
                MessageSearchParams(
                    q = request.query,
                    chatId = request.chatId,
                    fromUserId = request.fromUserId,
                    since = request.since,
                    until = request.until,
                    limit = MESSAGE_SEARCH_PAGE_SIZE,
                    offset = offset
                )
            )
            _state.update { current ->
                State(
                    status = Status.DONE,
                    items = if (append) mergeSearchHits(current.items, page.items) else page.items,
                    total = page.total,
                    nextOffset = page.nextOffset
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.w("MessageSearch", "Search failed: ${e.message}")
            _state.update { it.copy(status = Status.ERROR) }
        }
    }
}

/** The room a hit belongs to among [rooms], or null when it is not one the user can open here. */
fun messageHitRoom(hit: MessageSearchHit, rooms: List<Room>): Room? =
    rooms.firstOrNull { it.jid == hit.room }
        ?: rooms.firstOrNull { it.jid.substringBefore('@') == hit.chatId }

/** Display names of every member the app knows, by user id and by local JID part. */
private fun memberNames(rooms: List<Room>): Pair<Map<String, String>, Map<String, String>> {
    val byId = HashMap<String, String>()
    val byLocal = HashMap<String, String>()
    for (room in rooms) {
        for (member in room.members.orEmpty()) {
            val name = memberDisplayName(member)
            if (name.isEmpty()) continue
            byId.putIfAbsent(member.id, name)
            member.xmppUsername?.let { byLocal.putIfAbsent(xmppLocalPart(it), name) }
        }
    }
    return byId to byLocal
}

private fun memberDisplayName(member: RoomMember): String =
    "${member.firstName.orEmpty()} ${member.lastName.orEmpty()}".trim().ifEmpty { member.name.orEmpty() }

/** Sender label for a hit: "You", the member's name, or "Someone". */
private fun senderLabel(hit: MessageSearchHit, names: SenderNames, myXmppUsername: String?, t: ChatTranslator): String =
    when (val sender = resolveSearchSender(hit, names.byUserId, names.byLocalPart, myXmppUsername)) {
        SearchSender.Self -> t("search.messages.you")
        is SearchSender.Named -> sender.name
        SearchSender.Unknown -> t("search.messages.someone")
    }

internal class SenderNames(val byUserId: Map<String, String>, val byLocalPart: Map<String, String>)

@Composable
internal fun rememberSenderNames(rooms: List<Room>): SenderNames = remember(rooms) {
    val (byId, byLocal) = memberNames(rooms)
    SenderNames(byId, byLocal)
}

/** "12 Mar", with the year when it is another one. */
internal fun formatHitDate(iso: String, locale: Locale = Locale.getDefault()): String = try {
    val day = Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDate()
    val skeleton = if (day.year == LocalDate.now().year) "dMMM" else "dMMMyyyy"
    day.format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale))
} catch (_: Exception) {
    ""
}

/** The snippet of a hit with the query highlighted. */
@Composable
fun SearchSnippet(body: String, query: String) {
    val palette = chatPalette()
    Text(
        text = buildAnnotatedString {
            for (part in buildSnippet(body, query)) {
                if (part.match) {
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.SemiBold,
                            color = palette.primary,
                            background = palette.primary.copy(alpha = 0.12f)
                        )
                    ) { append(part.text) }
                } else {
                    append(part.text)
                }
            }
        },
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = palette.text,
        maxLines = 4,
        overflow = TextOverflow.Ellipsis
    )
}

/** One search result row. Tapping it opens the message. */
@Composable
fun MessageHitRow(
    hit: MessageSearchHit,
    query: String,
    headline: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val palette = chatPalette()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                headline, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = palette.textSecondary,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
            )
            Text(formatHitDate(hit.createdAt, rememberChatTranslator().dateLocale), fontSize = 12.sp, color = palette.textMuted, maxLines = 1)
        }
        SearchSnippet(body = hit.body, query = query)
    }
}

/**
 * Full-screen message search for one room, or all chats when [canOpenOtherRooms]. [onOpenHit]
 * receives the hit and the room it belongs to.
 */
@Composable
fun MessageSearchDialog(
    currentRoom: Room,
    rooms: List<Room>,
    myXmppUsername: String?,
    canOpenOtherRooms: Boolean,
    onDismiss: () -> Unit,
    onOpenHit: (MessageSearchHit, Room) -> Unit
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    val controller = remember { MessageSearchController(scope) }
    val state by controller.state.collectAsState()
    val names = rememberSenderNames(rooms)

    var query by remember { mutableStateOf("") }
    var allChats by remember { mutableStateOf(false) }
    var filtersOpen by remember { mutableStateOf(false) }
    var senderQuery by remember { mutableStateOf("") }
    var sender by remember { mutableStateOf<PersonMatch?>(null) }
    var sinceDay by remember { mutableStateOf("") }
    var untilDay by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    // A backwards range searches nothing (and says so) instead of quietly dropping the dates.
    val backwards = isBackwardsDateRange(sinceDay, untilDay)
    val activeFilters = listOf(sender != null, isValidDay(sinceDay), isValidDay(untilDay)).count { it }
    LaunchedEffect(query, allChats, sender?.id, sinceDay, untilDay) {
        controller.update(
            query = if (backwards) "" else query,
            chatId = if (allChats) null else currentRoom.jid.substringBefore('@'),
            fromUserId = sender?.id,
            since = if (backwards) null else dayStartIso(sinceDay),
            until = if (backwards) null else dayEndIso(untilDay)
        )
    }

    // A big room carries only its first members: the sender filter reads the whole list once.
    val room = rooms.firstOrNull { it.jid == currentRoom.jid } ?: currentRoom
    var directory by remember { mutableStateOf<List<RoomMember>>(emptyList()) }
    val needsDirectory = !allChats && room.usersCnt > room.members.orEmpty().size && (filtersOpen || senderQuery.isNotBlank())
    LaunchedEffect(needsDirectory) {
        if (!needsDirectory || directory.isNotEmpty()) return@LaunchedEffect
        try {
            directory = RoomManagementAPIHelper.getAllMembers(currentRoom.jid.substringBefore('@'))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.w("MessageSearch", "Member list failed: ${e.message}")
        }
    }
    val candidates = remember(senderQuery, allChats, rooms, directory) {
        if (senderQuery.isBlank()) emptyList()
        else matchPeople(
            (if (allChats) rooms.flatMap { it.members.orEmpty() } else room.members.orEmpty() + directory)
                .map { it.id to memberDisplayName(it) },
            senderQuery
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        LaunchedEffect(Unit) { focusRequester.requestFocus() }
        Column(Modifier.fillMaxSize().background(palette.surface).navigationBarsPadding().imePadding()) {
            ChatPageHeader(
                title = if (canOpenOtherRooms) t("search.messages.title") else currentRoom.title.ifBlank { t("search.messages.title") },
                onBack = onDismiss
            )
            val trimmed = query.trim()
            val status = state.status
            LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                item(key = "controls") {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ChatSearchField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = t(if (allChats) "search.messages.placeholderAll" else "search.messages.placeholderChat"),
                            fieldModifier = Modifier.focusRequester(focusRequester)
                        )
                        if (canOpenOtherRooms) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ScopePill(t("search.messages.scopeChat"), !allChats, Modifier.weight(1f)) { allChats = false }
                                ScopePill(t("search.messages.scopeAll"), allChats, Modifier.weight(1f)) { allChats = true }
                            }
                        }
                        Row(
                            Modifier.clickable { filtersOpen = !filtersOpen },
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val lit = filtersOpen || activeFilters > 0
                            Text(t("search.messages.filters"), color = if (lit) palette.primary else palette.textSecondary, fontSize = 14.sp)
                            if (activeFilters > 0) {
                                Text(
                                    activeFilters.toString(), color = palette.textOnPrimary, fontSize = 12.sp, textAlign = TextAlign.Center,
                                    modifier = Modifier.background(palette.primary, CircleShape).widthIn(min = 18.dp).padding(horizontal = 5.dp)
                                )
                            }
                        }
                        if (filtersOpen) {
                            Column(
                                Modifier.fillMaxWidth().border(1.dp, palette.border, RoundedCornerShape(12.dp)).padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FieldLabel(t("search.messages.filterSender"))
                                val chosen = sender
                                if (chosen != null) {
                                    Row(
                                        Modifier.background(palette.surfaceSecondary, CircleShape).padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(chosen.name, color = palette.text, fontSize = 14.sp)
                                        Icon(
                                            ChatIcons.Close, t("search.messages.filterClear"),
                                            Modifier.size(12.dp).clickable { sender = null }, tint = palette.textSecondary
                                        )
                                    }
                                } else {
                                    FilterField(senderQuery, t("search.messages.filterSenderPlaceholder")) { senderQuery = it }
                                    candidates.forEach { person ->
                                        Text(
                                            person.name, color = palette.text, fontSize = 14.sp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    sender = person
                                                    senderQuery = ""
                                                }
                                                .padding(horizontal = 4.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    // The text is kept as typed; it filters once it is a whole date.
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        FieldLabel(t("search.messages.filterSince"))
                                        FilterField(sinceDay, "YYYY-MM-DD") { sinceDay = it.take(10) }
                                    }
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        FieldLabel(t("search.messages.filterUntil"))
                                        FilterField(untilDay, "YYYY-MM-DD") { untilDay = it.take(10) }
                                    }
                                }
                                if (backwards) Text(t("search.messages.dateOrder"), color = palette.danger, fontSize = 14.sp)
                                if (activeFilters > 0) {
                                    LinkText(t("search.messages.filterClearAll")) {
                                        sender = null
                                        senderQuery = ""
                                        sinceDay = ""
                                        untilDay = ""
                                    }
                                }
                            }
                        }
                        when {
                            backwards -> Unit
                            trimmed.isEmpty() -> HintText(t("search.messages.hint"))
                            trimmed.length < MESSAGE_SEARCH_MIN_QUERY_LENGTH ->
                                HintText(t("search.messages.tooShort", mapOf("count" to MESSAGE_SEARCH_MIN_QUERY_LENGTH)))
                            status == MessageSearchController.Status.LOADING -> Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(Modifier.size(20.dp), color = palette.primary, strokeWidth = 2.dp)
                                HintText(t("search.messages.searching"))
                            }
                            status == MessageSearchController.Status.ERROR -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(t("search.messages.error"), color = palette.danger, fontSize = 14.sp)
                                LinkText(t("search.messages.retry"), controller::retry)
                            }
                            status == MessageSearchController.Status.DONE && state.items.isEmpty() -> HintText(t("search.messages.empty"))
                        }
                        if (state.items.isNotEmpty()) {
                            Text(t("search.messages.count", mapOf("count" to state.total)), color = palette.textMuted, fontSize = 12.sp)
                        }
                    }
                }
                itemsIndexed(state.items, key = { _, hit -> hit.key() }) { index, hit ->
                    if (index > 0) HorizontalDivider(thickness = 0.5.dp, color = palette.divider)
                    val target = messageHitRoom(hit, rooms)
                    val who = senderLabel(hit, names, myXmppUsername, t)
                    MessageHitRow(
                        hit = hit,
                        query = trimmed,
                        headline = if (allChats) "${target?.title?.ifBlank { null } ?: t("search.messages.chat")} · $who" else who,
                        enabled = target != null && (canOpenOtherRooms || target.jid == currentRoom.jid),
                        onClick = { target?.let { onOpenHit(hit, it) } }
                    )
                }
                if (state.items.isNotEmpty() && state.hasMore) {
                    item(key = "more") {
                        val busy = status == MessageSearchController.Status.LOADING_MORE
                        Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                            PillButton(
                                t(if (busy) "search.messages.searching" else "search.messages.loadMore"),
                                enabled = !busy,
                                onClick = controller::loadMore
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScopePill(label: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val palette = chatPalette()
    Box(
        modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(if (active) palette.primary.copy(alpha = 0.12f) else Color.Transparent)
            .border(1.dp, if (active) palette.primary else palette.border, CircleShape)
            .selectable(active, role = Role.Tab, onClick = onClick),
        Alignment.Center
    ) {
        Text(label, color = if (active) palette.primary else palette.textSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun FilterField(value: String, placeholder: String, onValueChange: (String) -> Unit) {
    val palette = chatPalette()
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(color = palette.text, fontSize = 14.sp),
        cursorBrush = SolidColor(palette.primary),
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
        decorationBox = { field ->
            Box(
                Modifier.fillMaxWidth().height(38.dp).background(palette.surfaceSecondary, RoundedCornerShape(8.dp)).padding(horizontal = 10.dp),
                Alignment.CenterStart
            ) {
                if (value.isEmpty()) Text(placeholder, color = palette.textMuted, fontSize = 14.sp, maxLines = 1)
                field()
            }
        }
    )
}

@Composable
private fun FieldLabel(text: String) = Text(text, color = chatPalette().textMuted, fontSize = 12.sp)

@Composable
private fun HintText(text: String) = Text(text, color = chatPalette().textMuted, fontSize = 14.sp)

@Composable
private fun LinkText(text: String, onClick: () -> Unit) = Text(
    text, color = chatPalette().primary, fontSize = 14.sp, fontWeight = FontWeight.Medium,
    modifier = Modifier.clickable(onClick = onClick)
)
