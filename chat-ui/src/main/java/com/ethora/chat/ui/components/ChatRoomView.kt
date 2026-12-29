package com.ethora.chat.ui.components

import androidx.compose.animation.*
import com.ethora.chat.core.threads.ThreadSupport
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.runtime.snapshotFlow
import androidx.activity.compose.BackHandler
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.withAttachment
import com.ethora.chat.ui.call.CallHeaderButtons
import com.ethora.chat.core.models.MessageActionsProps
import com.ethora.chat.core.models.CustomScrollableAreaProps
import com.ethora.chat.core.models.DecoratedMessage
import com.ethora.chat.core.models.MessageProps
import com.ethora.chat.core.models.ScrollControllerAPI
import com.ethora.chat.core.models.SendInputProps
import com.ethora.chat.core.store.ChatConnectionStatus
import com.ethora.chat.core.store.ConnectionStore
import com.ethora.chat.core.store.PendingMediaSendQueue
import com.ethora.chat.core.store.ScrollPositionStore
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.core.xmpp.XMPPClient
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.shape.RoundedCornerShape
import com.ethora.chat.core.config.TypingIndicatorPosition
import com.ethora.chat.core.config.isMessageSearchEnabled
import com.ethora.chat.core.store.JumpRequestStore
import com.ethora.chat.core.store.PendingJumpPreview
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.xmpp.replyParentIdOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

private fun normalizeLocalPart(value: String?): String {
    return value
        ?.trim()
        ?.lowercase()
        ?.substringBefore("/")
        ?.substringBefore("@")
        .orEmpty()
}

private fun isMessageFromCurrentUser(
    message: com.ethora.chat.core.models.Message,
    currentUserXmppUsername: String?,
    currentUserId: String?
): Boolean {
    val currentLocal = normalizeLocalPart(currentUserXmppUsername)
    val messageLocalFromXmpp = normalizeLocalPart(message.user.xmppUsername)
    val messageLocalFromUserJid = normalizeLocalPart(message.user.userJID)
    val messageLocalFromId = normalizeLocalPart(message.user.id)
    val currentIdLocal = normalizeLocalPart(currentUserId)

    if (currentLocal.isNotEmpty()) {
        if (messageLocalFromXmpp == currentLocal) return true
        if (messageLocalFromUserJid == currentLocal) return true
        if (messageLocalFromId == currentLocal) return true
    }
    if (currentIdLocal.isNotEmpty()) {
        if (messageLocalFromId == currentIdLocal) return true
        if (messageLocalFromXmpp == currentIdLocal) return true
        if (messageLocalFromUserJid == currentIdLocal) return true
    }
    return false
}

/**
 * Chat room view
 */
@Composable
fun ChatRoomView(
    room: Room,
    xmppClient: XMPPClient?,
    onBack: () -> Unit,
    /** Opens another chat (a search hit in a different room). Without it, only this chat's hits open. */
    onOpenRoom: ((Room) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val config by com.ethora.chat.core.store.ChatStore.config.collectAsState()
    val viewModel = remember(room.jid, xmppClient) { ChatRoomViewModel(room, xmppClient) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val allRoomMessages by viewModel.messages.collectAsState()
    // Main list: thread-only replies are shown in their thread instead (web MessageList filter).
    val chatMessages = remember(allRoomMessages) { allRoomMessages.filter(ThreadSupport::isMainListMessage) }
    // Set while the reader is scrolled up: the newest message they had by then. What arrives later
    // gets a "New messages" line of its own.
    var seenUpTo by remember(room.jid) { mutableStateOf<Long?>(null) }
    val messages = remember(chatMessages, seenUpTo) { withLocalDivider(chatMessages, seenUpTo) }
    val isLoading by viewModel.isLoading.collectAsState()
    val currentUser by UserStore.currentUser.collectAsState()
    val isLoadingMore by viewModel.isLoadingMore.collectAsState()
    val composingUsers by viewModel.composingUsers.collectAsState()
    val scrollRestoreAnchor by viewModel.scrollRestoreAnchor.collectAsState()
    val connectionState by ConnectionStore.state.collectAsState()
    val pendingMediaItems by PendingMediaSendQueue.items.collectAsState()

    // ---- Jump to message and message search (web useJumpToMessage / MessageSearchModal) ----
    val jumpTarget by viewModel.jumpTarget.collectAsState()
    val jumpWindow by viewModel.jumpWindow.collectAsState()
    val jumpNotice by viewModel.jumpNotice.collectAsState()
    val allRooms by RoomStore.rooms.collectAsState()
    var showSearch by remember(room.jid) { mutableStateOf(false) }
    var highlightedId by remember(room.jid) { mutableStateOf<String?>(null) }
    // Set when "jump to latest" leaves a window: the list then goes to the live tail.
    var scrollToLiveTail by remember(room.jid) { mutableStateOf(false) }
    
    // Update lastViewedTimestamp when room is opened; send presence to receive real-time messages
    LaunchedEffect(room.jid, xmppClient) {
        com.ethora.chat.core.store.RoomStore.setLastViewedTimestamp(room.jid, 0)
        xmppClient?.let { client ->
            if (client.isFullyConnected()) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    client.sendPresenceInRoom(room.jid)
                }
                android.util.Log.d("ChatRoomView", "Room opened: $room.jid, sent presence")
            }
        }
        android.util.Log.d("ChatRoomView", "Room opened: $room.jid, set lastViewedTimestamp to 0")
    }
    
    // Update lastViewedTimestamp when room is closed (set to current time).
    // Web parity: also write the new read marker to the server's private store
    // (XEP-0049) so other devices see the same read state.
    val disposeScope = rememberCoroutineScope()
    DisposableEffect(room.jid, xmppClient) {
        onDispose {
            // v1.0.40: was `System.currentTimeMillis()` — now resolves to the
            // latest message the SDK actually knows about for this room
            // (or keeps the existing marker if there's no newer message).
            // See `RoomStore.resolveReadMarkerOnLeave` for why "now()" was
            // destructive for host apps reading unread from outside the
            // `Chat` composable.
            val ts = com.ethora.chat.core.store.RoomStore.markRoomLeft(room.jid)
            // `disposeScope` from rememberCoroutineScope() is cancelled in the
            // same tick as the composable disposal, so a suspending XMPP send
            // launched here usually loses the race. Route through the SDK's
            // long-lived writeScope instead.
            com.ethora.chat.core.store.InitBeforeLoadFlow.writeCurrentTimestampAsync(
                xmppClient, room.jid, ts
            )
            android.util.Log.d("ChatRoomView", "Room closed: ${room.jid}, lastViewedTimestamp=$ts")
        }
    }

    // Auto-detect whether the user is actually VIEWING this room — without
    // needing the host app to call any explicit API. Three Compose-native
    // signals are combined:
    //
    //   1. `Modifier.onGloballyPositioned` (attached to the root Column below)
    //      reports the composable's window-clipped bounds. Catches host apps
    //      that keep `Chat` composed but visually hidden (0-size Box, offscreen
    //      HorizontalPager page, etc.) — bounds shrink to zero.
    //   2. `LocalWindowInfo.isWindowFocused` flips to false when a Dialog,
    //      BottomSheet, system notification shade, etc. takes input focus.
    //   3. Activity lifecycle ≥ RESUMED — false when the app is backgrounded.
    //
    // When all three are true → user is viewing → mark room as active.
    // Any of them false → user is NOT viewing → flush read marker + drop the
    // `currentRoom` shortcut so messages received in that state count toward
    // the unread badge.
    //
    // We can't trust `hasViewportBounds` until the first layout pass fires
    // `onGloballyPositioned`. Until then it's "unknown", not "invisible". The
    // `firstLayoutDone` gate below delays our reaction until the layout has
    // produced a real measurement — otherwise a visible composable would
    // briefly look invisible (wasted server write) and an invisible
    // composable would never get its initial "not viewing" emission (we'd
    // stay stuck in the active-room shortcut set by EthoraChat.kt).
    val windowInfo = LocalWindowInfo.current
    var hasViewportBounds by remember { mutableStateOf(false) }
    var firstLayoutDone by remember { mutableStateOf(false) }
    var isLifecycleResumed by remember(lifecycleOwner) {
        mutableStateOf(
            lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        )
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { source, _ ->
            isLifecycleResumed = source.lifecycle.currentState
                .isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val isActivelyViewed by remember {
        derivedStateOf {
            hasViewportBounds && windowInfo.isWindowFocused && isLifecycleResumed
        }
    }
    LaunchedEffect(room.jid, xmppClient, firstLayoutDone) {
        if (!firstLayoutDone) return@LaunchedEffect
        // `snapshotFlow` re-emits the current value on (re)subscription, so
        // the first `collect` reflects the post-layout state without needing
        // `drop(1)`. Subsequent emissions only fire on actual transitions.
        snapshotFlow { isActivelyViewed }
            .collect { active ->
                if (active) {
                    com.ethora.chat.core.store.RoomStore.setLastViewedTimestamp(room.jid, 0)
                    com.ethora.chat.core.store.RoomStore.setCurrentRoom(room)
                    android.util.Log.d("ChatRoomView", "→ actively viewing room=${room.jid}")
                } else {
                    // v1.0.40: resolve to latest known message timestamp
                    // (or keep existing) instead of now(); see
                    // `RoomStore.resolveReadMarkerOnLeave` rationale.
                    val ts = com.ethora.chat.core.store.RoomStore.markRoomLeft(room.jid)
                    com.ethora.chat.core.store.RoomStore.setCurrentRoom(null)
                    com.ethora.chat.core.store.InitBeforeLoadFlow.writeCurrentTimestampAsync(
                        xmppClient, room.jid, ts
                    )
                    android.util.Log.d(
                        "ChatRoomView",
                        "→ no longer viewing — flushed marker room=${room.jid} ts=$ts"
                    )
                }
            }
    }
    
    // ---- Read marker out (web MessageList flushMarkRead) ----
    // While the user is actively viewing the room, publish the newest message as
    // displayed, but only when someone else sent it. Debounced 1 s like web.
    val latestFromOtherId = chatMessages.lastOrNull()
        ?.takeIf { !isMessageFromCurrentUser(it, viewModel.currentUserXmppUsername, viewModel.currentUserId) }
        ?.id
    val lastSentDisplayedMarker = remember(room.jid) { mutableStateOf<String?>(null) }
    LaunchedEffect(room.jid, isActivelyViewed, latestFromOtherId, seenUpTo == null) {
        val markerId = latestFromOtherId ?: return@LaunchedEffect
        // Scrolled up: the newest message has not been seen yet.
        if (!isActivelyViewed || seenUpTo != null || lastSentDisplayedMarker.value == markerId) return@LaunchedEffect
        kotlinx.coroutines.delay(1_000)
        lastSentDisplayedMarker.value = markerId
        xmppClient?.sendDisplayedMarkerStanza(markerId, room.jid)
    }

    // ---- Read receipts in (web Message tickInfo) ----
    // Watermarks come from RoomStore: the `room` argument can be a stale snapshot.
    val storeRooms by com.ethora.chat.core.store.RoomStore.rooms.collectAsState()
    val lastDisplayedByUser = storeRooms.firstOrNull { it.jid == room.jid }?.lastDisplayedByUser
    val messageIndexById = remember(allRoomMessages) {
        HashMap<String, Int>(allRoomMessages.size * 2).also { index ->
            allRoomMessages.forEachIndexed { i, m -> index[m.id] = i }
        }
    }

    // Coroutine scope for scroll animations
    val coroutineScope = rememberCoroutineScope()
    
    // The file on screen, as a message that holds just that file.
    var openedFile by remember(room.jid) { mutableStateOf<com.ethora.chat.core.models.Message?>(null) }
    val menu = remember(room.jid) { MessageMenuState() }

    // State for edit mode
    var editMessageId by remember { mutableStateOf<String?>(null) }
    var editMessageText by remember { mutableStateOf("") }
    
    // State for chat info screen
    var showChatInfo by remember { mutableStateOf(false) }
    
    // Open thread (web ThreadWrapper). Set by Reply, the quote, or the reply count pill.
    var openThread by remember(room.jid) { mutableStateOf<ThreadTarget?>(null) }

    // State for delete confirmation (like web: modal before delete)
    var deleteConfirmMessageId by remember { mutableStateOf<String?>(null) }

    // Selected user for profile view
    val selectedUser by UserStore.selectedUser.collectAsState()
    // Suspended peers (web F6): a 1:1 with a suspended account has no composer and no calls.
    val suspendedPeers by com.ethora.chat.core.store.SuspendedPeers.suspended.collectAsState()
    val selfLocal = UserStore.currentUser.value?.xmppUsername.orEmpty().substringBefore('@')
    val privatePeer = if (room.type == com.ethora.chat.core.models.RoomType.PRIVATE) {
        room.members.orEmpty().map { it.xmppUsername.orEmpty().substringBefore('@') }
            .firstOrNull { it.isNotEmpty() && it != selfLocal }
    } else null
    val peerSuspended = privatePeer != null && privatePeer in suspendedPeers
    LaunchedEffect(room.jid, room.members?.size) {
        com.ethora.chat.core.store.SuspendedPeers.watch(room.members.orEmpty().map { it.xmppUsername })
    }
    
    // Get saved scroll position or default to 0 (bottom in reverse layout)
    val savedScrollPosition = remember(room.jid) { 
        ScrollPositionStore.getScrollPosition(room.jid) 
    }
    
    // LazyListState for scroll detection - restore saved position or start at bottom
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = savedScrollPosition ?: 0
    )
    
    // Track if scroll to bottom button should be shown
    var showScrollToBottom by remember(room.jid) { mutableStateOf(false) }

    // Track unread count (messages that arrived while scrolled up).
    // Per-room state MUST be keyed by room.jid — otherwise switching rooms
    // inside the same Chat composable carries stale tail anchors and counter
    // values into the new room, producing inflated badges (e.g. "23" on a
    // room that has only 2 unread). initialAutoScrollDone below was already
    // keyed; these were the leftovers.
    var unreadCount by remember(room.jid) { mutableStateOf(0) }
    var lastMessageCount by remember(room.jid) { mutableStateOf(messages.size) }
    // Track the id of the newest (tail) message we've already accounted for.
    // load-more only prepends older messages, so the tail id is unchanged —
    // that's how we distinguish it from a real incoming message arrival.
    var lastTailId by remember(room.jid) { mutableStateOf(messages.lastOrNull()?.id) }
    var pendingOwnMessageAutoScroll by remember(room.jid) { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START || event == Lifecycle.Event.ON_RESUME) {
                viewModel.processPendingMediaQueue()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // True when the viewport ends within ~3 items of the list's tail. Used to
    // decide "new incoming → auto-scroll" AND to know whether the user has
    // manually scrolled up (if not near bottom, they're reading older messages).
    // Web's equivalent: `isUserScrolledUp.current = distanceFromBottom > 150`.
    val isNearBottom by remember {
        derivedStateOf {
            val totalCount = listState.layoutInfo.totalItemsCount
            if (totalCount == 0) return@derivedStateOf true
            val lastVisibleIdx = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            val isAtEndOfContent = !listState.canScrollForward
            isAtEndOfContent || lastVisibleIdx >= totalCount - 3
        }
    }

    // (Removed the snapshotFlow-based `userHasScrolledUp` latch — it read
    // listState during the brief window when MAM had populated the list but
    // the initial auto-scroll hadn't run yet, so it flipped to "user scrolled
    // up" by mistake and disabled subsequent auto-scroll. The unified
    // messages.size effect below uses listState.layoutInfo directly AFTER the
    // auto-scroll has settled, which avoids the race.)

    // Two-stage scroll-to-bottom (option Q11=c):
    //   1) INSTANT jump to the last index via `scrollToItem(lastIdx)`. This
    //      guarantees the tail of the list is actually laid out — no more
    //      "landed at a random spot" because `animateScrollToItem` decided to
    //      short-circuit before the item was composed.
    //   2) `animateScrollBy(Float.MAX_VALUE)` (clamped by LazyColumn to max
    //      scroll). Flushes any remaining pixels below the item — trailing
    //      contentPadding, the typing-indicator item's own height, or late
    //      image expansions — and the animation settles smoothly at the real
    //      bottom instead of a few pixels short.
    suspend fun scrollToTrueBottom(animate: Boolean = true) {
        val total = listState.layoutInfo.totalItemsCount
        if (total <= 0) return
        listState.scrollToItem(total - 1)
        if (animate) {
            listState.animateScrollBy(Float.MAX_VALUE)
        } else {
            listState.scrollBy(Float.MAX_VALUE)
        }
    }

    // ---- Show/hide the "scroll to bottom" FAB ----
    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset, messages.size) {
        val isAtBottom = !listState.canScrollForward
        showScrollToBottom = !isAtBottom && messages.isNotEmpty()
        if (isAtBottom) unreadCount = 0
    }

    // ---- Unified scroll-on-messages-change effect ----
    // Matches web's MessageList.tsx restoreScrollPosition + new-message logic:
    //   • First non-empty load for a room → jump to bottom (no animation).
    //   • Every subsequent increase → if the user is AT or NEAR the bottom
    //     (last ≥ 3 items visible or !canScrollForward), re-pin to the new
    //     bottom; otherwise bump `unreadCount`.
    //
    // The "second load wave" bug is now impossible because the near-bottom
    // check always runs AFTER the previous auto-scroll has settled — if we
    // were pinned, canScrollForward is still false and we re-pin.
    var initialAutoScrollDone by remember(room.jid) { mutableStateOf(false) }

    // Scrolled up: what arrives below stays unread if the reader leaves from here.
    LaunchedEffect(room.jid, isNearBottom, initialAutoScrollDone) {
        val seen = if (isNearBottom || !initialAutoScrollDone || jumpWindow != null) null
        else com.ethora.chat.core.store.ReadMarkers.newestAcked(chatMessages)
        seenUpTo = seen
        RoomStore.setReadBoundary(room.jid, seen)
    }

    // ---- Jump to message: scroll to the target, flash it, page the window at its edges ----
    LaunchedEffect(jumpTarget, messages) {
        val target = jumpTarget ?: return@LaunchedEffect
        val index = messages.indexOfFirst { it.id == target.messageId }
        if (index < 0) return@LaunchedEffect
        // A jump places the list: the bottom pin below must not undo it.
        initialAutoScrollDone = true
        listState.scrollToItem(index, -(listState.layoutInfo.viewportSize.height / 3))
        highlightedId = messages[index].id
        viewModel.consumeJumpTarget(target.at)
    }
    LaunchedEffect(highlightedId) {
        if (highlightedId == null) return@LaunchedEffect
        kotlinx.coroutines.delay(1000)
        highlightedId = null
    }
    LaunchedEffect(room.jid) {
        snapshotFlow { listState.firstVisibleItemIndex to (listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0) }
            .collect { (first, last) ->
                if (viewModel.jumpWindow.value == null) return@collect
                if (first <= 3) viewModel.loadOlderInWindow()
                val count = listState.layoutInfo.totalItemsCount
                if (count > 0 && last >= count - 4) viewModel.loadNewerInWindow()
            }
    }
    LaunchedEffect(jumpWindow, messages.size) {
        if (jumpWindow == null && scrollToLiveTail && messages.isNotEmpty()) {
            scrollToLiveTail = false
            scrollToTrueBottom(animate = false)
        }
    }
    LaunchedEffect(room.jid, messages.size) {
        if (messages.isEmpty()) return@LaunchedEffect
        // A jump window is not the live tail: nothing to pin, nothing unread to count.
        if (jumpWindow != null) {
            lastMessageCount = messages.size
            lastTailId = messages.lastOrNull()?.id
            return@LaunchedEffect
        }

        // Let the new items measure before we inspect listState.
        kotlinx.coroutines.delay(60)

        if (!initialAutoScrollDone) {
            // Wait for LazyColumn to finish composing the new items — without
            // this, animateScrollToItem can land BEFORE the last item is laid
            // out, leaving the list a few pixels above the true bottom.
            kotlinx.coroutines.withTimeoutOrNull(600) {
                snapshotFlow { listState.layoutInfo.totalItemsCount }
                    .first { it >= messages.size }
            }
            // Initial jump.
            scrollToTrueBottom(animate = false)
            // Async renderers (AsyncImage, media players, avatar bitmaps) can
            // grow items AFTER first layout, which shifts the bottom further
            // down. Re-pin a few times, but only while the user hasn't scrolled
            // away — so gestures aren't fought.
            repeat(4) {
                kotlinx.coroutines.delay(120)
                val total = listState.layoutInfo.totalItemsCount
                val lastVisibleIdx = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                val nearBottom = !listState.canScrollForward ||
                    (total > 0 && lastVisibleIdx >= total - 2)
                if (!nearBottom) return@repeat
                scrollToTrueBottom(animate = false)
            }
            initialAutoScrollDone = true
            lastMessageCount = messages.size
            lastTailId = messages.lastOrNull()?.id
            unreadCount = 0
            return@LaunchedEffect
        }

        // Count ONLY messages that appeared past the previous tail. load-more
        // prepends older messages without touching the tail, so its growth must
        // not bump `unreadCount`. The `!isLoadingMore` guard alone races with
        // the viewmodel's finally-block that flips the flag right after pushing
        // messages, so we additionally compare tail ids here.
        val newTailId = messages.lastOrNull()?.id
        val previousTailId = lastTailId
        val newAtTail: Int = when {
            previousTailId == null -> 0
            newTailId == previousTailId -> 0
            else -> {
                val idx = messages.indexOfLast { it.id == previousTailId }
                if (idx >= 0) messages.drop(idx + 1).count { !it.isDivider() }
                else (messages.size - lastMessageCount).coerceAtLeast(0)
            }
        }

        if (newAtTail > 0 && !isLoadingMore) {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisibleIdx = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            val atEndOfContent = !listState.canScrollForward
            val atOrNearBottom = atEndOfContent ||
                (total > 0 && lastVisibleIdx >= total - 3)
            if (atOrNearBottom) {
                scrollToTrueBottom(animate = true)
                unreadCount = 0
            } else {
                unreadCount += newAtTail
            }
        }
        lastMessageCount = messages.size
        // Advance the tail anchor — otherwise `previousTailId` stays at the
        // first-load tail forever, every later emission re-counts the same
        // gap and `unreadCount` accumulates as 1+2+3+… → "99+" badge after
        // ~14 messages. The badge has to count strictly NEW arrivals.
        lastTailId = newTailId
    }

    // ---- Scroll after the user sends a message — ALWAYS ----
    LaunchedEffect(messages.size, pendingOwnMessageAutoScroll) {
        if (!pendingOwnMessageAutoScroll) return@LaunchedEffect
        if (messages.isEmpty()) return@LaunchedEffect
        kotlinx.coroutines.delay(50)
        scrollToTrueBottom(animate = true)
        unreadCount = 0
        pendingOwnMessageAutoScroll = false
    }

    // Debug logging
    LaunchedEffect(messages.size, isLoading) {
        if (messages.isEmpty() && !isLoading) {
            android.util.Log.w("ChatRoomView", "No messages displayed but not loading!")
        }
    }

    KeepBottomInPlace(listState)

    // ---- Auto-scroll when the typing indicator appears ----
    //
    // The typing indicator is a LazyColumn item that's appended to the bottom
    // of the list. If the user is at-or-near the bottom when another user
    // starts typing, the new item lands below the visible viewport (hidden
    // behind the input field) — they never see "X is typing…" because the
    // list size grew but the scroll position didn't follow.
    //
    // Fix: on the empty→non-empty transition of `composingUsers`, check if
    // the user was near the bottom *before* the indicator pushed the list
    // down, and if so animate-scroll to the new bottom. If they're scrolled
    // up reading older messages, don't fight them.
    var hadComposingUsers by remember { mutableStateOf(composingUsers.isNotEmpty()) }
    LaunchedEffect(composingUsers.isNotEmpty()) {
        val nowComposing = composingUsers.isNotEmpty()
        if (nowComposing && !hadComposingUsers && messages.isNotEmpty()) {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisibleIdx = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            val nearBottom = !listState.canScrollForward ||
                (total > 0 && lastVisibleIdx >= total - 2)
            if (nearBottom) {
                // Brief delay lets the typing-indicator item compose so
                // scrollToTrueBottom sees the updated totalItemsCount.
                kotlinx.coroutines.delay(60)
                scrollToTrueBottom(animate = true)
            }
        }
        hadComposingUsers = nowComposing
    }

    // Older messages are prepended under stable keys, so the list keeps its place by itself.
    LaunchedEffect(scrollRestoreAnchor, isLoadingMore) {
        if (scrollRestoreAnchor != null && !isLoadingMore) viewModel.clearScrollRestoreAnchor()
    }

    // Save scroll position when navigating back
    DisposableEffect(room.jid) {
        onDispose {
            val currentIndex = listState.firstVisibleItemIndex
            ScrollPositionStore.saveScrollPosition(room.jid, currentIndex)
            android.util.Log.d("ChatRoomView", "Saved scroll position on dispose: $currentIndex")
        }
    }
    
    val isAtTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 300 }
    }

    // ---- Older history (RN MessageList checkIfLoadMore) ----
    // Asked for while the reader is still far from the top, so a normal scroll finds it there. A
    // list that does not fill the screen never scrolls: it asks by itself until it does.
    val hasMoreMessages by viewModel.hasMoreMessages.collectAsState()
    val latestMessages by rememberUpdatedState(messages)
    val screenDensity = LocalDensity.current
    val wantsOlder by remember(room.jid) {
        derivedStateOf {
            val layout = listState.layoutInfo
            val visible = layout.visibleItemsInfo
            if (visible.isEmpty()) return@derivedStateOf true
            val averageHeight = visible.sumOf { it.size } / visible.size
            val above = listState.firstVisibleItemIndex * averageHeight + listState.firstVisibleItemScrollOffset
            above < maxOf(with(screenDensity) { PREFETCH_MIN_DISTANCE.toPx() }.toInt(), PREFETCH_SCREENS * layout.viewportSize.height)
        }
    }
    // Pages in a row that showed nothing new (receipts, reactions). The reader's scroll resets it.
    var idlePages by remember(room.jid) { mutableStateOf(0) }
    var countBeforePage by remember(room.jid) { mutableStateOf(-1) }
    LaunchedEffect(listState.isScrollInProgress) { if (listState.isScrollInProgress) idlePages = 0 }
    LaunchedEffect(room.jid, wantsOlder, isLoadingMore, isLoading, initialAutoScrollDone, hasMoreMessages, jumpWindow, jumpTarget, idlePages >= MAX_IDLE_PAGES) {
        // A host's own list asks for history itself.
        if (config?.customComponents?.customScrollableArea != null) return@LaunchedEffect
        if (!wantsOlder || isLoadingMore || isLoading || !hasMoreMessages || jumpWindow != null || jumpTarget != null) return@LaunchedEffect
        if (idlePages >= MAX_IDLE_PAGES) return@LaunchedEffect
        if (allRoomMessages.isEmpty() || (!initialAutoScrollDone && latestMessages.isNotEmpty())) return@LaunchedEffect
        val idle = countBeforePage == latestMessages.size
        // Let the last page be laid out; after one that added nothing, give the server a rest.
        kotlinx.coroutines.delay(if (idle) 1_000 else 80)
        if (idle && ++idlePages >= MAX_IDLE_PAGES) return@LaunchedEffect
        if (!idle) idlePages = 0
        countBeforePage = latestMessages.size
        viewModel.loadMoreMessages()
    }

    // Get chat config
    val searchEnabled = isMessageSearchEnabled(config) && config?.chatHeaderSettings?.hideSearch != true
    val currentUserLocalPart = currentUser?.xmppUsername?.substringBefore("@")?.takeIf { it.isNotBlank() }
        ?: currentUser?.id
    val customArea = config?.customComponents?.customScrollableArea
    val liveRoom = storeRooms.firstOrNull { it.jid == room.jid } ?: room
    val themeOverrides = com.ethora.chat.ui.styling.LocalChatThemeOverrides.current
    val palette = com.ethora.chat.ui.styling.chatPalette()
    val t = com.ethora.chat.ui.i18n.rememberChatTranslator()
    val chatBackgroundColor = (config?.chatRoomStyles?.get("backgroundColor") as? String)
        ?.let { com.ethora.chat.ui.styling.parseHexColor(it) }
        ?: themeOverrides.chatBackground ?: palette.chatBackground

    val actions = ConversationActions(
        viewModel = viewModel,
        config = config,
        allMessages = allRoomMessages,
        myLocalPart = currentUserLocalPart,
        isMine = { isMessageFromCurrentUser(it, viewModel.currentUserXmppUsername, viewModel.currentUserId) },
        receiptOf = { message ->
            com.ethora.chat.core.store.ReadReceipts.compute(
                messageId = message.id,
                receivedBy = message.receivedBy,
                messageIndexById = messageIndexById,
                lastDisplayedByUser = lastDisplayedByUser,
                currentXmppUsername = viewModel.currentUserXmppUsername
            )
        },
        pendingMediaOf = { message -> pendingMediaItems.firstOrNull { it.messageId == message.id }?.status },
        onOpenFile = { openedFile = it },
        onOpenProfile = { message, user ->
            if (config?.disableProfilesInteractions != true && user.name != "Deleted User" && !message.senderMasked) {
                // The message copy is stale: prefer the room's member record per field (web F22).
                val local = (user.xmppUsername ?: user.id).substringBefore('@')
                val member = liveRoom.members.orEmpty().firstOrNull { it.xmppUsername.orEmpty().substringBefore('@') == local }
                UserStore.setSelectedUser(
                    if (member == null) user else user.copy(
                        firstName = member.firstName?.takeIf { it.isNotBlank() } ?: user.firstName,
                        lastName = member.lastName?.takeIf { it.isNotBlank() } ?: user.lastName,
                        profileImage = member.profileImage?.takeIf { it.isNotBlank() } ?: user.profileImage,
                        description = member.description?.takeIf { it.isNotBlank() } ?: user.description,
                        xmppUsername = member.xmppUsername ?: user.xmppUsername ?: local
                    )
                )
            }
        },
        onEdit = {
            editMessageId = it.id
            editMessageText = it.body
        },
        onDelete = { deleteConfirmMessageId = it.id },
        onOpenThread = { openThread = threadTargetFor(it, allRoomMessages, ThreadSupport.threadParentFor(it)) }
    )
    // Replies by the key of the message they answer, for the pill under it.
    val repliesByParent = remember(allRoomMessages) {
        allRoomMessages.filter { it.isReply == true && it.isDeleted != true }
            .groupBy { ThreadSupport.parseMessageReference(it.mainMessage)?.id }
    }
    if (selectedUser != null || showChatInfo) RoomOverlays.Register()

    Box(modifier.fillMaxSize().consumeOuterInsets()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(chatBackgroundColor)
            .onGloballyPositioned { coords ->
                // Feeds the `isActivelyViewed` derived state above. Zero
                // window-clipped bounds → host has hidden us (0-size Box,
                // offscreen Pager page, etc.) → treat as "not viewing".
                val bounds = coords.boundsInWindow()
                hasViewportBounds = bounds.width > 0f && bounds.height > 0f
                if (!firstLayoutDone) firstLayoutDone = true
            }
    ) {
        // Show user profile screen if user is selected
        selectedUser?.let { user ->
            UserProfileScreen(
                user = user,
                onBack = {
                    UserStore.clearSelectedUser()
                },
                onCreateChat = { newRoom: Room ->
                    UserStore.clearSelectedUser()
                    onBack() // Go back to room list
                    // The room will be selected automatically via RoomStore.setCurrentRoom
                }
            )
            return@Column
        }
        
        // Show chat info screen if requested, otherwise show chat room
        if (showChatInfo) {
            ChatInfoScreen(
                room = room,
                onBack = { showChatInfo = false },
                xmppClient = xmppClient
            )
        } else {
            // Header (only if not disabled)
            if (config?.disableHeader != true) {
                val headerSettings = config?.chatHeaderSettings
                val showBack = config?.disableRooms != true && headerSettings?.backButtonDisabled != true
                val infoAllowed = headerSettings?.chatInfoButtonDisabled != true &&
                    config?.disableChatInfo?.disableChatHeaderMenu != true
                val leaveRoomScreen = {
                    ScrollPositionStore.saveScrollPosition(room.jid, listState.firstVisibleItemIndex)
                    onBack()
                }
                ChatRoomHeader(
                    room = liveRoom,
                    config = config,
                    xmppClient = xmppClient,
                    composingUsers = composingUsers,
                    onBack = if (showBack) leaveRoomScreen else null,
                    onOpenInfo = if (infoAllowed) ({ showChatInfo = true }) else null,
                    onSearch = if (searchEnabled) ({ showSearch = true }) else null,
                    callsAllowed = !peerSuspended,
                    onOpenRoom = onOpenRoom?.let { open ->
                        { target: Room ->
                            RoomStore.setCurrentRoom(target)
                            open(target)
                        }
                    },
                    onLeft = leaveRoomScreen
                )
                com.ethora.chat.ui.call.HeaderCallBar()
            }
            config?.chatHeaderAdditional?.takeIf { it.enabled }?.element?.invoke()
        
        // Message search (header button): full-screen over the room.
        if (showSearch) {
            MessageSearchDialog(
                currentRoom = room,
                rooms = allRooms,
                myXmppUsername = currentUser?.xmppUsername,
                canOpenOtherRooms = onOpenRoom != null,
                onDismiss = { showSearch = false },
                onOpenHit = { hit, target ->
                    showSearch = false
                    val senderName = target.members.orEmpty().firstOrNull { it.id == hit.fromUserId }
                        ?.let { member ->
                            "${member.firstName.orEmpty()} ${member.lastName.orEmpty()}".trim()
                                .ifEmpty { member.name.orEmpty() }
                        }
                        .orEmpty()
                    JumpRequestStore.request(
                        roomJid = target.jid,
                        ids = listOf(hit.stanzaId, hit.messageId),
                        createdAt = hit.createdAt,
                        body = hit.body,
                        preview = PendingJumpPreview(target.jid, senderName, hit.body, hit.createdAt)
                    )
                    if (target.jid != room.jid) {
                        RoomStore.setCurrentRoom(target)
                        onOpenRoom?.invoke(target)
                    }
                }
            )
        }

        // Messages list
        Box(
            modifier = Modifier
                .weight(1f)
                .hideKeyboardOnTap()
                .onGloballyPositioned { coords ->
                    menu.area = androidx.compose.ui.geometry.Rect(
                        coords.localToRoot(androidx.compose.ui.geometry.Offset.Zero),
                        androidx.compose.ui.geometry.Size(coords.size.width.toFloat(), coords.size.height.toFloat())
                    )
                }
        ) {
            themeOverrides.chatBackgroundImage?.let { image ->
                coil3.compose.AsyncImage(
                    model = image,
                    contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
            val customTyping = config?.customTypingIndicator?.takeIf { it.enabled }
            val messageRow: @Composable (com.ethora.chat.core.models.Message, Boolean) -> Unit = row@{ message, showDay ->
                // One card per scheduled call: the newest message about it (web
                // collapseScheduledCallMessages). Older ones take no space, not even a date.
                val meta = message.scheduledCall
                if (meta != null && messages.lastOrNull { it.scheduledCall?.slug == meta.slug }?.id != message.id) return@row
                Column {
                    if (showDay) ConversationDay(message, config)
                    val systemMessage = config?.customSystemMessage
                    when {
                        meta != null -> com.ethora.chat.ui.call.booking.ScheduledCallCard(meta = meta, room = room)
                        message.isSystemMessage == "true" && systemMessage != null ->
                            systemMessage(MessageProps(message = message, isUser = false, isReply = false))
                        message.isSystemMessage == "true" -> SystemMessageBanner(
                            messageText = com.ethora.chat.core.call.CallLogs.label(message) { key, vars -> t(key, vars) },
                            colors = config?.colors
                        )
                        else -> ConversationMessage(
                            message = message,
                            actions = actions,
                            menu = menu,
                            parentMessage = quotedParent(message, actions),
                            threadReplies = if (ThreadSupport.threadParentFor(message) == null) {
                                repliesByParent[ThreadSupport.threadKey(message)].orEmpty()
                            } else emptyList(),
                            highlighted = highlightedId == message.id
                        )
                    }
                }
            }
            when {
                // Loader only when loading AND no messages (persistence first: show cached messages immediately)
                isLoading && messages.isEmpty() -> {
                    CircularProgressIndicator(Modifier.align(Alignment.Center), color = palette.primary)
                }
                messages.isNotEmpty() && customArea != null -> {
                    val shown = messages.filterNot { it.isDivider() }
                    val decorated = shown.mapIndexed { index, message ->
                        DecoratedMessage(message, index == 0 || localDay(shown[index - 1]) != localDay(message))
                    }
                    customArea(
                        CustomScrollableAreaProps(
                            roomJID = room.jid,
                            messages = shown,
                            decoratedMessages = decorated,
                            isLoading = isLoading || isLoadingMore,
                            isReply = false,
                            activeMessage = null,
                            loadMoreMessages = { _, _, _ -> viewModel.loadMoreMessages() },
                            renderMessage = { row -> messageRow(row.message, row.showDateLabel) },
                            scrollController = HostScroll,
                            typingIndicator = if (composingUsers.isEmpty()) null else ({ TypingIndicator(composingUsers) }),
                            config = config
                        )
                    )
                }
                messages.isNotEmpty() -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.Bottom,
                        reverseLayout = false
                    ) {
                        items(
                            count = messages.size,
                            key = { index -> 
                                messages.getOrNull(index)?.id ?: "item_$index"
                            }
                        ) { index ->
                            val message = messages.getOrNull(index)

                            if (message == null) {
                                android.util.Log.e("ChatRoomView", "Message is null at index $index")
                                return@items
                            }

                            if (message.isDivider()) {
                                val label = config?.customComponents?.customNewMessageLabel
                                if (label != null) {
                                    label(com.ethora.chat.core.models.NewMessageLabelProps(config?.colors?.primary))
                                } else {
                                    NewMessageDivider(colors = config?.colors)
                                }
                                return@items
                            }

                            val previous = messages.getOrNull(index - 1)?.let { if (it.isDivider()) messages.getOrNull(index - 2) else it }
                            messageRow(message, previous == null || localDay(previous) != localDay(message))
                        }

                        // The header says who is typing; without one, or with the host's own notice, the list does.
                        if (composingUsers.isNotEmpty()) {
                            if (customTyping != null) {
                                if (customTyping.position == null || customTyping.position == TypingIndicatorPosition.BOTTOM) {
                                    item(key = "typing-indicator") { CustomTypingIndicator(customTyping, composingUsers) }
                                }
                            } else if (config?.disableHeader == true) {
                                item(key = "typing-indicator") {
                                    TypingIndicator(composingUsers, Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }

                    // Only a reader who outran the prefetch and reached the very top sees it.
                    if (isLoadingMore && isAtTop) {
                        CircularProgressIndicator(
                            Modifier.align(Alignment.TopCenter).padding(top = 12.dp).size(24.dp),
                            color = palette.primary,
                            strokeWidth = 2.dp
                        )
                    }

                    // Jump window: the list shows archive messages around a target.
                    if (jumpWindow != null) {
                        JumpToLatestButton(
                            onClick = {
                                scrollToLiveTail = true
                                viewModel.jumpToLatest()
                            },
                            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
                        )
                    }
                    ScrollToBottomButton(
                        visible = showScrollToBottom && jumpWindow == null,
                        unread = unreadCount,
                        onClick = {
                            coroutineScope.launch {
                                scrollToTrueBottom(animate = true)
                                unreadCount = 0
                            }
                        },
                        modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp)
                    )
                }
                else -> {
                    ChatPlaceholder("room.empty", "room.empty.hint")
                }
            }
            if (customTyping != null) when (customTyping.position) {
                TypingIndicatorPosition.TOP -> CustomTypingIndicator(customTyping, composingUsers, Modifier.align(Alignment.TopStart))
                TypingIndicatorPosition.OVERLAY, TypingIndicatorPosition.FLOATING ->
                    CustomTypingIndicator(customTyping, composingUsers, Modifier.align(Alignment.BottomStart))
                else -> Unit
            }
            ConversationMenu(menu, actions)
        }

        // Input (disable media if config says so)
        val disableMedia = config?.disableMedia == true
        val canSendMessage = true
        val handleSendMessage: (String, String?) -> Unit = sendHandler@{ text, parentId ->
            if (editMessageId != null) {
                // Edit mode: edit existing message
                viewModel.editMessage(editMessageId!!, text)
                editMessageId = null
                editMessageText = ""
            } else {
                // Normal mode: send new message (could be a reply)
                viewModel.sendMessage(text, parentId)
                // ALWAYS pin to the bottom on send — web parity. Arming the
                // flag AND kicking off an immediate scroll covers both the race
                // where the optimistic message hasn't reached the LazyColumn yet
                // (flag causes the LaunchedEffect to fire when it does) and the
                // common case where it's already there.
                pendingOwnMessageAutoScroll = true
                coroutineScope.launch {
                    kotlinx.coroutines.delay(60)
                    scrollToTrueBottom(animate = true)
                }
            }
            // Stop typing when message is sent
            viewModel.sendStopTyping()
        }
        val handleSendMedia: ((java.io.File, String) -> Unit)? = if (disableMedia) null else mediaHandler@{ file, mimeType ->
            viewModel.sendMedia(file, mimeType)
            // Same always-scroll-on-send rule for media.
            pendingOwnMessageAutoScroll = true
            coroutineScope.launch {
                kotlinx.coroutines.delay(60)
                scrollToTrueBottom(animate = true)
            }
            // Stop typing when media is sent
            viewModel.sendStopTyping()
        }

        val customInputComponent = config?.customComponents?.customInputComponent
        ChatDock {
        if (liveRoom.e2ee == true && !com.ethora.chat.core.e2ee.E2eeRuntime.isEnabled() && editMessageId == null) {
            EncryptedSendNotice()
        } else if (customInputComponent != null) {
            customInputComponent(
                SendInputProps(
                    onSendMessage = { text -> handleSendMessage(text, null) },
                    onSendMedia = if (handleSendMedia == null) null else mediaBytes@{ bytes, mime ->
                        viewModel.sendMedia(bytes, mime)
                    },
                    placeholderText = t("input.placeholder"),
                    messageText = if (editMessageId != null) editMessageText else "",
                    isEditing = editMessageId != null,
                    editMessageId = editMessageId,
                    canSend = canSendMessage
                )
            )
        } else {
            val handleSendMediaBatch: ((List<Pair<java.io.File, String>>, String?, String?) -> Unit)? =
                if (disableMedia) null else batchHandler@{ files, caption, replyId ->
                    viewModel.sendMediaBatch(files, caption, replyId)
                    pendingOwnMessageAutoScroll = true
                    coroutineScope.launch {
                        kotlinx.coroutines.delay(60)
                        scrollToTrueBottom(animate = true)
                    }
                    viewModel.sendStopTyping()
                }
            val handleSendMediaWithCaption: ((java.io.File, String, String, String?) -> Unit)? =
                if (disableMedia) null else comboHandler@{ file, mimeType, caption, replyId ->
                    viewModel.sendMediaWithCaption(file, mimeType, caption, replyId)
                    pendingOwnMessageAutoScroll = true
                    coroutineScope.launch {
                        kotlinx.coroutines.delay(60)
                        scrollToTrueBottom(animate = true)
                    }
                    viewModel.sendStopTyping()
                }
            if (peerSuspended) PeerSuspendedNotice() else ChatInput(
                onSendMessage = handleSendMessage,
                onSendMedia = handleSendMedia,
                onSendMediaWithCaption = handleSendMediaWithCaption,
                onSendMediaBatch = handleSendMediaBatch,
                onSendVoice = if (disableMedia) null else { clip ->
                    viewModel.sendVoice(clip, null)
                    pendingOwnMessageAutoScroll = true
                },
                onStartTyping = {
                    viewModel.sendStartTyping()
                },
                onStopTyping = {
                    viewModel.sendStopTyping()
                },
                editText = if (editMessageId != null) editMessageText else null,
                onEditCancel = {
                    editMessageId = null
                    editMessageText = ""
                },
                canSendMessage = canSendMessage
            )
        }
        
        }

        deleteConfirmMessageId?.let { id ->
            DeleteMessageDialog(onConfirm = { viewModel.deleteMessage(id) }, onDismiss = { deleteConfirmMessageId = null })
        }
        }
    }

    // Over the header and the composer, so it covers the whole room.
    if (selectedUser == null && !showChatInfo) {
        openThread?.let { target ->
            key(target.key) {
                ThreadPane(
                    room = liveRoom,
                    target = target,
                    actions = actions,
                    composerBlocked = if (peerSuspended) ({ PeerSuspendedNotice() }) else null,
                    onClose = { openThread = null }
                )
            }
        }
        when (val notice = jumpNotice) {
            is JumpNotice.Archived -> ArchivedMessageCard(notice.preview, onClose = viewModel::dismissJumpNotice)
            is JumpNotice.NotFound -> LaunchedEffect(notice) {
                com.ethora.chat.core.store.ChatToasts.showKey("search.messages.notFound", isError = true)
                viewModel.dismissJumpNotice()
            }
            null -> Unit
        }
    }
    }

    openedFile?.let { file ->
        OpenedFile(
            file = file,
            messages = allRoomMessages,
            actions = actions,
            onReachedOldest = {
                if (jumpWindow == null && hasMoreMessages && !isLoadingMore) viewModel.loadMoreMessages()
            },
            onDismiss = { openedFile = null }
        )
    }
}

/** A host's own list (`customScrollableArea`) scrolls itself: there is nothing here to drive. */
private object HostScroll : ScrollControllerAPI {
    override fun scrollToBottom() = Unit
    override suspend fun waitForImagesLoaded() = Unit
    override val showScrollButton: Boolean = false
    override val newMessagesCount: Int = 0
    override fun resetNewMessageCounter() = Unit
}

/**
 * Keeps the last visible row at the same distance from the composer while the list gets shorter or
 * taller (keyboard, attachments), as an inverted list does.
 */
@Composable
internal fun KeepBottomInPlace(list: LazyListState) {
    LaunchedEffect(list) {
        var height = 0
        snapshotFlow { list.layoutInfo.viewportSize.height }.collect { now ->
            val delta = height - now
            // Growing at the very bottom, the list has already closed the gap by itself.
            if (height > 0 && (delta > 0 || (delta < 0 && list.canScrollForward))) list.scroll { scrollBy(delta.toFloat()) }
            if (now > 0) height = now
        }
    }
}

private const val MAX_IDLE_PAGES = 40
private const val PREFETCH_SCREENS = 3
private val PREFETCH_MIN_DISTANCE = 1200.dp
private const val LOCAL_DIVIDER_ID = "delimiter-new-local"

/** The "New messages" rows: the store's own (`delimiter-new`) and the one for a reader scrolled up. */
internal fun com.ethora.chat.core.models.Message.isDivider(): Boolean = id.startsWith("delimiter-new")

/** Puts a "New messages" row before the first message newer than [seenUpTo]. */
internal fun withLocalDivider(
    messages: List<com.ethora.chat.core.models.Message>,
    seenUpTo: Long?
): List<com.ethora.chat.core.models.Message> {
    if (seenUpTo == null) return messages
    val first = messages.indexOfFirst { !it.isDivider() && (it.timestamp ?: it.date.time) > seenUpTo }
    if (first <= 0) return messages
    val divider = com.ethora.chat.core.models.Message(
        id = LOCAL_DIVIDER_ID,
        user = com.ethora.chat.core.models.User(id = "system"),
        date = java.util.Date(seenUpTo),
        timestamp = seenUpTo,
        body = "",
        roomJid = messages[first].roomJid
    )
    // The store's line may sit right there already.
    if (messages[first - 1].isDivider()) return messages
    return messages.subList(0, first) + divider + messages.subList(first, messages.size)
}

/** The day label, or the host's own. */
@Composable
internal fun ConversationDay(message: com.ethora.chat.core.models.Message, config: com.ethora.chat.core.config.ChatConfig?) {
    val custom = config?.customComponents?.customDaySeparator
    if (custom == null) {
        DateSeparator(date = message.date)
    } else {
        val label = dayLabel(message.date, com.ethora.chat.ui.i18n.rememberChatTranslator())
        custom(com.ethora.chat.core.models.DaySeparatorProps(message.date, label))
    }
}

@Composable
private fun PeerSuspendedNotice() {
    Text(
        text = com.ethora.chat.ui.i18n.rememberChatTranslator()("peer.suspended.notice"),
        fontSize = 14.sp,
        color = com.ethora.chat.ui.styling.chatPalette().textSecondary,
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    )
}

/**
 * A tapped file: a picture or video opens the viewer over everything of that kind in the same
 * list (the chat, or the one thread), anything else opens its own page.
 */
@Composable
private fun OpenedFile(
    file: com.ethora.chat.core.models.Message,
    messages: List<com.ethora.chat.core.models.Message>,
    actions: ConversationActions,
    onReachedOldest: () -> Unit,
    onDismiss: () -> Unit
) {
    val opened = remember(file) { mediaOf(file).firstOrNull() }
    if (opened == null) {
        FilePage(file, onDismiss)
        return
    }
    val blocked by com.ethora.chat.core.store.BlockedUsers.ids.collectAsState()
    val restricted by com.ethora.chat.core.store.TrustSafetyStore.blocked.collectAsState()
    val revealed by com.ethora.chat.core.store.TrustSafetyStore.revealed.collectAsState()
    val feed = remember(messages, file.id, blocked, restricted, revealed) {
        val thread = messages.firstOrNull { it.id == file.id }?.let(ThreadSupport::replyParentId)
        // What the chat covers or hides must not show up by swiping.
        collectMedia(messages.filter { ThreadSupport.replyParentId(it) == thread }) { message ->
            (message.id == file.id || message.moderation == null || message.moderation?.action == "none") &&
                (message.id in revealed || (!message.isSensitive && message.id !in restricted)) &&
                (actions.isMine(message) ||
                    !com.ethora.chat.core.store.BlockedUsers.isBlocked(message.user.xmppUsername ?: message.user.id))
        }
    }
    // An unsealed or still uploading file is not in the feed: it opens alone.
    val inFeed = feed.any { it.key == opened.key }
    fun source(item: MediaItemRef) = messages.firstOrNull { it.id == item.message.id } ?: item.message
    MediaViewer(
        items = if (inFeed) feed else listOf(opened),
        initialKey = opened.key,
        actions = ViewerActions(
            onReply = if (actions.canReply) ({ item -> actions.onOpenThread?.invoke(source(item)) }) else null,
            canDelete = { actions.interactive && actions.isMine(it.message) },
            onDelete = { actions.onDelete(source(it)) },
            historyKey = messages.size,
            onReachedOldest = { if (inFeed) onReachedOldest() }
        ),
        onDismiss = onDismiss
    )
}
