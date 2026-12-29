package com.ethora.chat.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.config.TypingIndicatorPosition
import com.ethora.chat.core.e2ee.E2eeRuntime
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.threads.ThreadSupport
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.LocalChatThemeOverrides
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs

/**
 * The thread that is open: its root key (the parent's archive id) and a fallback
 * root for when the root is not in the room's loaded messages (its reference JSON
 * carries the text and the author).
 */
data class ThreadTarget(val key: String, val fallback: Message)

internal fun localDay(message: Message): LocalDate =
    java.time.Instant.ofEpochMilli(message.date.time).atZone(ZoneId.systemDefault()).toLocalDate()

/**
 * A thread over the chat (RN `ThreadWrapper`): the root, its replies and the full composer with
 * "Also send to". It slides in from the end; the arrow, system Back and a swipe from the start
 * edge close it.
 */
@Composable
internal fun ThreadPane(
    room: Room,
    target: ThreadTarget,
    actions: ConversationActions,
    composerBlocked: @Composable (() -> Unit)?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    // 0 in place, 1 off screen.
    val away = remember { Animatable(1f) }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val closed by rememberUpdatedState(onClose)
    val close: () -> Unit = remember {
        {
            focus.clearFocus()
            scope.launch {
                away.animateTo(1f, tween(240))
                closed()
            }
        }
    }
    RoomOverlays.Register()
    LaunchedEffect(Unit) {
        focus.clearFocus()
        away.animateTo(0f, tween(320))
    }
    BackHandler { close() }

    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = away.value * size.width * if (rtl) -1 else 1
                shadowElevation = if (away.value > 0f) 8.dp.toPx() else 0f
            }
            .background(LocalChatThemeOverrides.current.chatBackground ?: chatPalette().chatBackground)
            // The chat is underneath: touches on empty parts must not reach it.
            .pointerInput(Unit) { }
            .edgeSwipe(
                rtl = rtl,
                onDrag = { scope.launch { away.snapTo(it) } },
                onRelease = { fraction, velocity ->
                    if (shouldCloseOnRelease(fraction, velocity)) close() else scope.launch { away.animateTo(0f, tween(240)) }
                }
            )
    ) {
        ThreadContent(room, target, actions, composerBlocked, close)
    }
}

/** A drag that starts at the start edge: its share of the width, then the speed it ended with, in dp/s. */
private fun Modifier.edgeSwipe(rtl: Boolean, onDrag: (Float) -> Unit, onRelease: (Float, Float) -> Unit): Modifier =
    pointerInput(rtl) {
        val direction = if (rtl) -1 else 1
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val fromEdge = if (rtl) size.width - down.position.x else down.position.x
            if (fromEdge > 28.dp.toPx()) return@awaitEachGesture
            val tracker = VelocityTracker()
            var dragging = false
            var fraction = 0f
            while (true) {
                val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
                val dx = (change.position.x - down.position.x) * direction
                val dy = abs(change.position.y - down.position.y)
                if (!dragging) {
                    if (!change.pressed || dy > 16.dp.toPx()) break
                    dragging = dx > 12.dp.toPx()
                }
                if (dragging) {
                    tracker.addPosition(change.uptimeMillis, change.position)
                    fraction = (dx / size.width).coerceIn(0f, 1f)
                    onDrag(fraction)
                    val released = !change.pressed
                    change.consume()
                    if (released) break
                }
            }
            if (dragging) onRelease(fraction, tracker.calculateVelocity().x * direction / density)
        }
    }

@Composable
private fun ThreadContent(
    room: Room,
    target: ThreadTarget,
    actions: ConversationActions,
    composerBlocked: @Composable (() -> Unit)?,
    onClose: () -> Unit
) {
    val t = rememberChatTranslator()
    val palette = chatPalette()
    val viewModel = actions.viewModel
    val scope = rememberCoroutineScope()
    val loading by viewModel.threadLoading.collectAsState()
    val composing by viewModel.composingUsers.collectAsState()
    val all = actions.allMessages
    val root = remember(all, target) {
        all.firstOrNull { ThreadSupport.threadKey(it) == target.key || it.id == target.key } ?: target.fallback
    }
    val replies = remember(all, target.key) {
        all.filter { ThreadSupport.isThreadReplyOf(it, target.key) }.sortedBy { it.timestamp ?: it.date.time }
    }
    val rows = remember(root, replies) { listOf(root) + replies }

    var editing by remember { mutableStateOf<Message?>(null) }
    var deleting by remember { mutableStateOf<Message?>(null) }
    var alsoSend by remember { mutableStateOf(false) }
    val menu = remember { MessageMenuState() }
    val here = ConversationActions(
        viewModel = viewModel,
        config = actions.config,
        allMessages = all,
        myLocalPart = actions.myLocalPart,
        isMine = actions.isMine,
        receiptOf = actions.receiptOf,
        pendingMediaOf = actions.pendingMediaOf,
        onOpenFile = actions.onOpenFile,
        onOpenProfile = actions.onOpenProfile,
        onEdit = { editing = it },
        onDelete = { deleting = it },
        onOpenThread = null
    )

    LaunchedEffect(target.key) { viewModel.loadThreadHistory(target.key) }

    val list = rememberLazyListState()
    KeepBottomInPlace(list)
    val atBottom by remember { derivedStateOf { !list.canScrollForward } }
    var unread by remember { mutableIntStateOf(0) }
    var tail by remember { mutableStateOf<String?>(null) }
    // Follow new replies from the bottom, count them from higher up; one's own always scrolls.
    LaunchedEffect(replies.lastOrNull()?.id, replies.size) {
        val newest = replies.lastOrNull() ?: return@LaunchedEffect
        val known = tail
        if (newest.id == known) return@LaunchedEffect
        tail = newest.id
        val total = list.layoutInfo.totalItemsCount
        val last = list.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        if (known == null || here.isMine(newest) || last >= total - 3) {
            list.scrollToItem(replies.size, Int.MAX_VALUE / 2)
        } else {
            unread += replies.size - 1 - replies.indexOfLast { it.id == known }
        }
    }
    LaunchedEffect(atBottom) { if (atBottom) unread = 0 }

    Column(Modifier.fillMaxSize()) {
        ChatPageHeader(title = t("thread.title"), onBack = onClose)
        Box(
            Modifier.weight(1f).fillMaxWidth().hideKeyboardOnTap().onGloballyPositioned {
                menu.area = Rect(it.positionInRoot(), Size(it.size.width.toFloat(), it.size.height.toFloat()))
            }
        ) {
            LazyColumn(Modifier.fillMaxSize(), state = list, contentPadding = PaddingValues(vertical = 8.dp)) {
                itemsIndexed(rows, key = { index, message -> if (index == 0) "root-${message.id}" else message.id }) { index, message ->
                    Column {
                        if (index == 0 || localDay(message) != localDay(rows[index - 1])) ConversationDay(message, actions.config)
                        ConversationMessage(message, here, menu)
                    }
                }
            }
            if (loading && replies.isEmpty()) {
                CircularProgressIndicator(
                    Modifier.align(Alignment.TopCenter).padding(top = 8.dp).size(24.dp),
                    color = palette.primary, strokeWidth = 2.dp
                )
            }
            ScrollToBottomButton(
                visible = !atBottom,
                unread = unread,
                onClick = { scope.launch { list.animateScrollToItem(rows.lastIndex, Int.MAX_VALUE / 2) } },
                modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp)
            )
            val typing = actions.config?.customTypingIndicator?.takeIf { it.enabled }
            if (typing?.position == TypingIndicatorPosition.OVERLAY || typing?.position == TypingIndicatorPosition.FLOATING) {
                CustomTypingIndicator(typing, composing, Modifier.align(Alignment.BottomStart))
            }
            ConversationMenu(menu, here)
        }
        ChatDock {
            if (composerBlocked != null) {
                composerBlocked()
            } else if (room.e2ee == true && !E2eeRuntime.isEnabled() && editing == null) {
                EncryptedSendNotice()
            } else {
                AlsoSendRow(room.title.ifBlank { room.name }, alsoSend) { alsoSend = it }
                val mediaAllowed = actions.config?.disableMedia != true
                ChatInput(
                    onSendMessage = { text, _ ->
                        val edited = editing
                        if (edited != null) {
                            viewModel.editMessage(edited.id, text)
                            editing = null
                        } else {
                            viewModel.sendMessage(text, target.key, alsoSend)
                        }
                        viewModel.sendStopTyping()
                    },
                    onSendMediaBatch = if (!mediaAllowed) null else { files, caption, _ ->
                        viewModel.sendMediaBatch(files, caption, target.key, showInChannel = alsoSend)
                        viewModel.sendStopTyping()
                    },
                    onSendVoice = if (!mediaAllowed) null else { clip ->
                        viewModel.sendVoice(clip, target.key, showInChannel = alsoSend)
                    },
                    onStartTyping = viewModel::sendStartTyping,
                    onStopTyping = viewModel::sendStopTyping,
                    editText = editing?.body,
                    onEditCancel = { editing = null }
                )
            }
        }
    }
    deleting?.let { message ->
        DeleteMessageDialog(onConfirm = { viewModel.deleteMessage(message.id) }, onDismiss = { deleting = null })
    }
}

@Composable
private fun AlsoSendRow(roomName: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val shape = RoundedCornerShape(5.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(checked, role = Role.Checkbox, onValueChange = onChange)
            .padding(start = 20.dp, end = 20.dp, top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(18.dp)
                .background(if (checked) palette.primary else Color.Transparent, shape)
                .border(1.5.dp, if (checked) palette.primary else palette.textMuted, shape),
            Alignment.Center
        ) {
            if (checked) Text("✓", color = palette.textOnPrimary, fontSize = 12.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            buildAnnotatedString {
                append(t("thread.alsoSendTo"))
                append(" ")
                withStyle(SpanStyle(color = palette.primary, fontWeight = FontWeight.SemiBold)) { append(roomName) }
            },
            color = palette.textSecondary, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * The thread a message opens: [parentKey] when it is a reply (its parent), else the
 * message's own key. The root comes from the loaded messages, or from the reply's
 * reference JSON when the root is not loaded (web `openThreadForJump` fallback).
 */
internal fun threadTargetFor(message: Message, all: List<Message>, parentKey: String?): ThreadTarget {
    if (parentKey == null) {
        return ThreadTarget(key = ThreadSupport.threadKey(message), fallback = message)
    }
    val loaded = all.firstOrNull { ThreadSupport.threadKey(it) == parentKey || it.id == parentKey }
    if (loaded != null) return ThreadTarget(key = parentKey, fallback = loaded)
    val ref = ThreadSupport.parseMessageReference(message.mainMessage)
    val stub = Message(
        id = parentKey,
        user = com.ethora.chat.core.models.User(id = parentKey, name = ref?.userName),
        date = message.date,
        body = ref?.text ?: "",
        roomJid = message.roomJid
    )
    return ThreadTarget(key = parentKey, fallback = stub)
}
