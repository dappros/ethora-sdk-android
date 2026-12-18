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
import com.ethora.chat.core.models.MessageProps
import com.ethora.chat.core.models.SendInputProps
import com.ethora.chat.core.store.ChatConnectionStatus
import com.ethora.chat.core.store.ConnectionStore
import com.ethora.chat.core.store.PendingMediaSendQueue
import com.ethora.chat.core.store.ScrollPositionStore
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.core.xmpp.XMPPClient
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.shape.RoundedCornerShape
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
    val viewModel = remember(room.jid, xmppClient) { ChatRoomViewModel(room, xmppClient) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val allRoomMessages by viewModel.messages.collectAsState()
    // Main list: thread-only replies are shown in their thread instead (web MessageList filter).
    val messages = remember(allRoomMessages) { allRoomMessages.filter(ThreadSupport::isMainListMessage) }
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
            val ts = com.ethora.chat.core.store.RoomStore.resolveReadMarkerOnLeave(room.jid)
            com.ethora.chat.core.store.RoomStore.setLastViewedTimestamp(room.jid, ts)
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
                    val ts = com.ethora.chat.core.store.RoomStore.resolveReadMarkerOnLeave(room.jid)
                    com.ethora.chat.core.store.RoomStore.setLastViewedTimestamp(room.jid, ts)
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
    val latestFromOtherId = messages.lastOrNull()
        ?.takeIf { !isMessageFromCurrentUser(it, viewModel.currentUserXmppUsername, viewModel.currentUserId) }
        ?.id
    val lastSentDisplayedMarker = remember(room.jid) { mutableStateOf<String?>(null) }
    LaunchedEffect(room.jid, isActivelyViewed, latestFromOtherId) {
        val markerId = latestFromOtherId ?: return@LaunchedEffect
        if (!isActivelyViewed || lastSentDisplayedMarker.value == markerId) return@LaunchedEffect
        kotlinx.coroutines.delay(1_000)
        lastSentDisplayedMarker.value = markerId
        xmppClient?.sendDisplayedMarkerStanza(markerId, room.jid)
    }

    // ---- Read receipts in (web Message tickInfo) ----
    // Watermarks come from RoomStore: the `room` argument can be a stale snapshot.
    val storeRooms by com.ethora.chat.core.store.RoomStore.rooms.collectAsState()
    val lastDisplayedByUser = storeRooms.firstOrNull { it.jid == room.jid }?.lastDisplayedByUser
    val messageIndexById = remember(messages) {
        HashMap<String, Int>(messages.size * 2).also { index ->
            messages.forEachIndexed { i, m -> index[m.id] = i }
        }
    }

    // Coroutine scope for scroll animations
    val coroutineScope = rememberCoroutineScope()
    
    // Clipboard manager
    val clipboardManager = LocalClipboardManager.current
    
    // State for file preview dialog
    var previewMessage by remember { mutableStateOf<com.ethora.chat.core.models.Message?>(null) }
    // Album viewer: the image attachments of the tapped message and the starting one.
    var previewAlbumUrls by remember { mutableStateOf<List<String>?>(null) }
    var previewAlbumIndex by remember { mutableStateOf(0) }
    
    // State for context menu (tap position + message bounds in root coords for placement)
    var contextMenuMessage by remember { mutableStateOf<com.ethora.chat.core.models.Message?>(null) }
    var contextMenuTap by remember { mutableStateOf(Pair(0f, 0f)) }
    var contextMenuBounds by remember { mutableStateOf(Pair(0f, 0f) to Pair(0f, 0f)) }
    // Messages area box position/size in root (for overlay positioning in same coordinate system)
    var messagesBoxOrigin by remember { mutableStateOf(Pair(0f, 0f)) }
    var messagesBoxSize by remember { mutableStateOf(Pair(0f, 0f)) }
    
    // State for edit mode
    var editMessageId by remember { mutableStateOf<String?>(null) }
    var editMessageText by remember { mutableStateOf("") }
    
    // State for chat info screen
    var showChatInfo by remember { mutableStateOf(false) }
    
    // State for replying
    var replyingToMessage by remember { mutableStateOf<com.ethora.chat.core.models.Message?>(null) }

    // Open thread (web ThreadWrapper). Set by Reply, the quote, or the reply count pill.
    var openThread by remember(room.jid) { mutableStateOf<ThreadTarget?>(null) }

    // State for delete confirmation (like web: modal before delete)
    var deleteConfirmMessageId by remember { mutableStateOf<String?>(null) }

    // Dismiss context menu on back press
    BackHandler(enabled = contextMenuMessage != null) {
        contextMenuMessage = null
        contextMenuTap = Pair(0f, 0f)
        contextMenuBounds = Pair(0f, 0f) to Pair(0f, 0f)
    }
    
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
            if (messages.isEmpty()) return@derivedStateOf true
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
                val count = viewModel.messages.value.size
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
                if (idx >= 0) messages.size - 1 - idx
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

    // Keyboard-aware auto-scroll: when the IME opens, pin the list to the bottom
    // so the newest message is visible above the keyboard. Matches web's onFocus scroll.
    val density = LocalDensity.current
    val imeBottom = WindowInsets.ime.getBottom(density)
    val isImeVisible = imeBottom > 0
    var wasImeVisible by remember { mutableStateOf(isImeVisible) }
    LaunchedEffect(isImeVisible, messages.size) {
        if (isImeVisible && !wasImeVisible && messages.isNotEmpty()) {
            val isAtBottomNow = !listState.canScrollForward
            // Use totalItemsCount so the trailing typing-indicator item is accounted for.
            val total = listState.layoutInfo.totalItemsCount
            val nearBottom = isAtBottomNow ||
                listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index?.let {
                    total > 0 && it >= total - 3
                } == true
            if (nearBottom) {
                // Small delay lets the list re-layout after the IME insets apply.
                kotlinx.coroutines.delay(50)
                scrollToTrueBottom(animate = true)
            }
        }
        wasImeVisible = isImeVisible
    }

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

    // Restore scroll position after loading older messages (avoid jumps).
    // If the user manually scrolled forward (toward newer messages) while the
    // older-message fetch was in flight, firstVisibleItemIndex will be well
    // past the anchor — pulling them back at that point is the bug that
    // throws them to the top after a "scroll up, then quickly scroll down"
    // gesture, and also the bug that lands a freshly-opened chat at the top
    // instead of the bottom (because the auto-scroll already settled at the
    // bottom by the time loadMore returns).
    LaunchedEffect(scrollRestoreAnchor, isLoadingMore, messages.size) {
        val anchorId = scrollRestoreAnchor
        if (anchorId != null && !isLoadingMore) {
            val anchorIndex = messages.indexOfFirst { it.id == anchorId }
            if (anchorIndex >= 0) {
                kotlinx.coroutines.delay(50)
                val firstVisibleIdx = listState.firstVisibleItemIndex
                if (firstVisibleIdx > anchorIndex + 5) {
                    android.util.Log.d("ChatRoomView", "Skipping anchor restore: user scrolled past (firstVisibleIdx=$firstVisibleIdx, anchorIndex=$anchorIndex)")
                    viewModel.clearScrollRestoreAnchor()
                    return@LaunchedEffect
                }
                listState.scrollToItem(anchorIndex)
                android.util.Log.d("ChatRoomView", "Restored scroll to anchor $anchorId at index $anchorIndex")
            }
            viewModel.clearScrollRestoreAnchor()
        }
    }
    
    // Save scroll position when navigating back
    DisposableEffect(room.jid) {
        onDispose {
            val currentIndex = listState.firstVisibleItemIndex
            ScrollPositionStore.saveScrollPosition(room.jid, currentIndex)
            android.util.Log.d("ChatRoomView", "Saved scroll position on dispose: $currentIndex")
        }
    }
    
    // Scroll position restoration
    // Save scroll position before loading older messages, restore after loading
    
    // Detect when user scrolls near the visual top (older messages) using pixel-based detection
    // User wants: when scroll position reaches 1050px (150px from top of 1200px area), trigger loading
    var lastLoadTrigger by remember { mutableStateOf(0L) }
    
    val isAtTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 300
        }
    }

    val currentViewModel by rememberUpdatedState(newValue = viewModel)

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }
        .collect { (firstVisibleIndex, firstVisibleOffset) ->
            val totalItems = listState.layoutInfo.totalItemsCount
            if (totalItems == 0) return@collect

            // Don't trigger loadMore until the initial auto-scroll-to-bottom has
            // run. On chat open, the list briefly renders at index 0 before the
            // auto-scroll fires; without this gate, that brief moment fires
            // loadMore → sets scrollRestoreAnchor → after auto-scroll lands the
            // user at the bottom, the anchor restore yanks them back to the top.
            if (!initialAutoScrollDone) return@collect

            val currentIsLoadingMore = isLoadingMore
            val nearTop = firstVisibleIndex <= 2 && firstVisibleOffset < 300

            val now = System.currentTimeMillis()
            val shouldTrigger = nearTop &&
                               !currentIsLoadingMore &&
                               (now - lastLoadTrigger) > 600

            if (shouldTrigger) {
                lastLoadTrigger = now

                // Need ID of OLDEST message (to load messages before it)
                // messages are sorted ascending: messages.first()=oldest
                val oldestMessageId = messages
                    .filter { it.id != "delimiter-new" }
                    .firstOrNull()
                    ?.id

                android.util.Log.i("ChatRoomView", "🚀 Load more triggered: firstVisibleIndex=$firstVisibleIndex (nearTop=$nearTop), oldestMessageId=$oldestMessageId")
                viewModel.loadMoreMessages(idOfMessageBefore = oldestMessageId)
            }
        }
    }
    

    // Get chat config
    val config by com.ethora.chat.core.store.ChatStore.config.collectAsState()
    val searchEnabled = isMessageSearchEnabled(config) && config?.chatHeaderSettings?.hideSearch != true
    // Reactions, replies and interactions (web config keys; see ReactionsConfig)
    val disableInteractions = config?.disableInteractions == true
    val reactionsEnabled = config?.disableReactions != true && config?.reactions?.enabled != false
    val reactionPickerEnabled = config?.reactions?.picker != false
    val quickReactionList = config?.reactions?.quickReactions
        ?.filter { it.isNotBlank() }
        ?.take(8)
        ?.takeIf { it.isNotEmpty() }
        ?: com.ethora.chat.core.reactions.ReactionEmojis.DEFAULT_QUICK_REACTIONS
    val repliesEnabled = config?.disableReplies != true
    val currentUserLocalPart = currentUser?.xmppUsername?.substringBefore("@")?.takeIf { it.isNotBlank() }
        ?: currentUser?.id
    val themeOverrides = com.ethora.chat.ui.styling.LocalChatThemeOverrides.current
    val chatBackgroundColor = themeOverrides.chatBackground ?: MaterialTheme.colorScheme.background

    Column(
        modifier = modifier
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
                val customTitle = headerSettings?.roomTitleOverrides?.let { overrides ->
                    overrides[room.jid]
                        ?: overrides[room.jid.substringBefore("@")]
                }
                val hideChatInfoButton = headerSettings?.chatInfoButtonDisabled == true
                val showBackButton = if (config?.disableRooms == true) {
                    false
                } else {
                    headerSettings?.backButtonDisabled != true
                }
                ChatRoomHeader(
                    title = customTitle ?: room.title,
                    subtitle = typingSubtitle(composingUsers),
                    onBack = {
                        // Save scroll position before navigating back
                        val currentIndex = listState.firstVisibleItemIndex
                        ScrollPositionStore.saveScrollPosition(room.jid, currentIndex)
                        android.util.Log.d("ChatRoomView", "Saved scroll position on back: $currentIndex")
                        onBack()
                    },
                    onInfoClick = { showChatInfo = true },
                    showInfoButton = !hideChatInfoButton,
                    showBackButton = showBackButton,
                    onSearchClick = if (searchEnabled) ({ showSearch = true }) else null,
                    showLanguageButton = com.ethora.chat.core.i18n.shouldShowLanguageSelector(config?.translates),
                    trailingActions = {
                        if (!peerSuspended) CallHeaderButtons(
                            room = room,
                            xmppClient = xmppClient,
                            videoCalls = config?.videoCalls
                        )
                    }
                )
            }
        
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
                .onGloballyPositioned { coords ->
                    val pos = coords.localToRoot(androidx.compose.ui.geometry.Offset.Zero)
                    messagesBoxOrigin = Pair(pos.x, pos.y)
                    messagesBoxSize = Pair(coords.size.width.toFloat(), coords.size.height.toFloat())
                }
        ) {
            when {
                // Loader only when loading AND no messages (persistence first: show cached messages immediately)
                isLoading && messages.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.padding(bottom = 12.dp))
                        Text(
                            text = "Loading messages...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
                messages.isNotEmpty() -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom),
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

                            // "New messages" delimiter — synthetic Message injected by
                            // MessageStore.normalizeDelimiterPosition. Renders a centered
                            // pill (web parity with MessageContainer.tsx:91-95) and
                            // short-circuits date-separator + grouping + bubble logic.
                            if (message.id == "delimiter-new") {
                                NewMessageDivider(colors = config?.colors)
                                return@items
                            }

                            // Scheduled-call invite: one card per slug, the newest message wins (web
                            // collapseScheduledCallMessages); it takes precedence over the system path.
                            message.scheduledCall?.let { meta ->
                                val newest = messages.lastOrNull { it?.scheduledCall?.slug == meta.slug }
                                if (newest?.id == message.id) {
                                    com.ethora.chat.ui.call.booking.ScheduledCallCard(meta = meta, room = room)
                                }
                                return@items
                            }

                            // Admin-broadcast / system message — render a centered
                            // banner instead of a chat bubble (web parity:
                            // MessageContainer.tsx renders <SystemMessage> when
                            // isSystemMessage === 'true'). Show the day separator
                            // first, then short-circuit grouping + bubble logic.
                            if (message.isSystemMessage == "true") {
                                val prevForSep = if (index > 0) messages[index - 1] else null
                                val showSep = prevForSep?.let { prev ->
                                    val c = java.util.Calendar.getInstance().apply {
                                        time = message.date
                                        set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
                                        set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
                                    }
                                    val p = java.util.Calendar.getInstance().apply {
                                        time = prev.date
                                        set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
                                        set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
                                    }
                                    c.get(java.util.Calendar.YEAR) != p.get(java.util.Calendar.YEAR) ||
                                        c.get(java.util.Calendar.DAY_OF_YEAR) != p.get(java.util.Calendar.DAY_OF_YEAR)
                                } ?: true
                                Column {
                                    if (showSep) {
                                        DateSeparator(date = message.date)
                                    }
                                    SystemMessageBanner(
                                        messageText = message.body,
                                        colors = config?.colors
                                    )
                                }
                                return@items
                            }

                            // Calculate if we should show date separator
                            // In oldest-first list, messages[index-1] is OLDER than messages[index]
                            // We show separator if day changes between current and PREVIOUS (older) item
                            val prevMessage = if (index > 0) messages[index - 1] else null
                            val showDateSeparator = prevMessage?.let { prev ->
                                val currentDate = java.util.Calendar.getInstance().apply {
                                    time = message.date
                                    set(java.util.Calendar.HOUR_OF_DAY, 0)
                                    set(java.util.Calendar.MINUTE, 0)
                                    set(java.util.Calendar.SECOND, 0)
                                    set(java.util.Calendar.MILLISECOND, 0)
                                }
                                val prevDate = java.util.Calendar.getInstance().apply {
                                    time = prev.date
                                    set(java.util.Calendar.HOUR_OF_DAY, 0)
                                    set(java.util.Calendar.MINUTE, 0)
                                    set(java.util.Calendar.SECOND, 0)
                                    set(java.util.Calendar.MILLISECOND, 0)
                                }
                                // Show separator if dates are different
                                currentDate.get(java.util.Calendar.YEAR) != prevDate.get(java.util.Calendar.YEAR) ||
                                currentDate.get(java.util.Calendar.DAY_OF_YEAR) != prevDate.get(java.util.Calendar.DAY_OF_YEAR)
                            } ?: true // Show separator for the very first (oldest) message
                            
                            // Show date separator if needed, then the message
                            Column {
                                if (showDateSeparator) {
                                    DateSeparator(date = message.date)
                                }
                                
                                // Check if this message is from the current user
                                // Compare by checking if senderJID/xmppUsername contains the current user's xmppUsername
                                val currentUserXmppUsername = viewModel.currentUserXmppUsername
                                val messageXmppUsername = message.user.xmppUsername ?: ""
                                val messageUserJID = message.user.userJID ?: ""
                                
                                val isUser = isMessageFromCurrentUser(
                                    message = message,
                                    currentUserXmppUsername = currentUserXmppUsername,
                                    currentUserId = viewModel.currentUserId
                                )
                                
                                // Determine if this is the first message in a group
                                // Group messages from the same user that are within 5 minutes of each other
                                // Chronological previous is index - 1 (older)
                                // Chronological next is index + 1 (newer)
                                //
                                // Non-bubble rows (the system / admin-broadcast banner and the
                                // "New Messages" delimiter) are NOT chat bubbles and must act as
                                // hard group boundaries: the first real message after one always
                                // shows its avatar + username, and we never group a bubble with a
                                // banner/delimiter sitting next to it. We therefore (a) detect an
                                // adjacent boundary and (b) skip those rows when looking for the
                                // nearest same-sender neighbour.
                                fun isBoundaryRow(m: com.ethora.chat.core.models.Message?): Boolean =
                                    m != null && (m.isSystemMessage == "true" || m.id == "delimiter-new")

                                val prevIsBoundary = isBoundaryRow(if (index > 0) messages[index - 1] else null)
                                val nextIsBoundary = isBoundaryRow(if (index < messages.size - 1) messages[index + 1] else null)

                                val prevChronological = run {
                                    var i = index - 1
                                    while (i >= 0 && isBoundaryRow(messages[i])) i--
                                    if (i >= 0) messages[i] else null
                                }
                                val nextChronological = run {
                                    var i = index + 1
                                    while (i < messages.size && isBoundaryRow(messages[i])) i++
                                    if (i < messages.size) messages[i] else null
                                }

                                val isFirstInGroup = when {
                                    // A banner / delimiter directly above → always start a new group
                                    prevIsBoundary -> true
                                    // Chronologically first (no older message from same user within window)
                                    prevChronological == null -> true
                                    // Different user
                                    prevChronological.user.id != message.user.id -> true
                                    // More than 5 minutes apart (prevChronological is older)
                                    else -> {
                                        val timeDiff = (message.timestamp ?: message.date.time) - (prevChronological.timestamp ?: prevChronological.date.time)
                                        timeDiff > 5 * 60 * 1000 // 5 minutes in milliseconds
                                    }
                                }

                                val isLastInGroup = when {
                                    // A banner / delimiter directly below → close the group here
                                    nextIsBoundary -> true
                                    // Chronologically last (no newer message from same user within window)
                                    nextChronological == null -> true
                                    // Different user
                                    nextChronological.user.id != message.user.id -> true
                                    // More than 5 minutes apart (nextChronological is newer)
                                    else -> {
                                        val timeDiff = (nextChronological.timestamp ?: nextChronological.date.time) - (message.timestamp ?: message.date.time)
                                        timeDiff > 5 * 60 * 1000 // 5 minutes in milliseconds
                                    }
                                }
                                
                                // Quote for a reply shown in the main list (web `referencedMessage`):
                                // the loaded parent, else a stub built from the reference JSON.
                                val parentRef = ThreadSupport.parseMessageReference(message.mainMessage)
                                val parentMessage = parentRef?.id?.let { parentId ->
                                    allRoomMessages.firstOrNull {
                                        ThreadSupport.threadKey(it) == parentId || it.id == parentId
                                    } ?: com.ethora.chat.core.models.Message(
                                        id = parentId,
                                        user = com.ethora.chat.core.models.User(
                                            id = parentId,
                                            name = parentRef.userName
                                        ),
                                        date = java.util.Date(),
                                        body = parentRef.text ?: "",
                                        roomJid = room.jid
                                    )
                                }
                                // Thread this message opens: its parent for a reply, else itself.
                                val threadKeyForMessage = ThreadSupport.threadParentFor(message)
                                
                                // Add spacing between different users (add extra top padding if first in group and different user)
                                val topPadding = if (isFirstInGroup && prevChronological != null && prevChronological.user.id != message.user.id) {
                                    12.dp
                                } else {
                                    0.dp
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .padding(top = topPadding)
                                        .background(
                                            if (highlightedId == message.id) {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                            } else {
                                                androidx.compose.ui.graphics.Color.Transparent
                                            }
                                        )
                                ) {
                                    val customMessageComponent = config?.customComponents?.customMessageComponent
                                    if (customMessageComponent != null) {
                                        customMessageComponent(
                                            MessageProps(
                                                message = message,
                                                isUser = isUser,
                                                isReply = message.isReply == true
                                            )
                                        )
                                    } else {
                                        val pendingMediaItem = pendingMediaItems
                                            .firstOrNull { it.messageId == message.id }
                                        val pendingMediaStatus = pendingMediaItem?.status
                                        val sendFailed = isUser && (
                                            // A bubble is "failed" iff something explicit said so —
                                            // either the per-message `sendFailed` flag (set by the
                                            // 6 s pending-timeout or by an XMPP transport rejection)
                                            // or the media queue's hard-failed states. Connection-
                                            // level dips to DEGRADED/CONNECTING used to flip every
                                            // pending bubble red here, even though sends were still
                                            // in flight — that turned "sending" into a permanent
                                            // false alarm. Pending stays pending; only timeouts /
                                            // explicit failures cross over to the failed state.
                                            message.sendFailed == true ||
                                                pendingMediaStatus == com.ethora.chat.core.store.PendingMediaSendStatus.FAILED_WAITING_RETRY ||
                                                pendingMediaStatus == com.ethora.chat.core.store.PendingMediaSendStatus.PERMANENTLY_FAILED
                                        )
                                        val openFailedActions = { tapX: Float, tapY: Float, left: Float, top: Float, right: Float, bottom: Float ->
                                            contextMenuMessage = message
                                            contextMenuTap = Pair(tapX, tapY)
                                            contextMenuBounds = Pair(left, top) to Pair(right, bottom)
                                        }
                                        val openThreadFor: () -> Unit = {
                                            openThread = threadTargetFor(message, allRoomMessages, threadKeyForMessage)
                                        }
                                        MessageBubble(
                                            message = message,
                                            isUser = isUser,
                                            parentMessage = parentMessage,
                                            showReactions = reactionsEnabled,
                                            onReactionToggle = if (reactionsEnabled && !disableInteractions) ({ emoji: String ->
                                                viewModel.toggleReaction(message, emoji)
                                            }) else null,
                                            currentUserLocalPart = currentUserLocalPart,
                                            onOpenThread = openThreadFor,
                                            threadReplyCount = if (threadKeyForMessage == null) {
                                                allRoomMessages.count { reply ->
                                                    ThreadSupport.isThreadReplyOf(reply, ThreadSupport.threadKey(message))
                                                }
                                            } else 0,
                                            showAvatar = isFirstInGroup, // Show avatar on first message in group
                                            showUsername = isFirstInGroup, // Only show username on first message
                                            // Web parity: timestamp only on the LAST message of a
                                            // consecutive same-sender group (within the 5-minute
                                            // window). Otherwise every bubble carries "20:25" which
                                            // is visual noise. `isLastInGroup` is already computed
                                            // above from chronological neighbours + time window.
                                            showTimestamp = isLastInGroup,
                                            pendingMediaStatus = pendingMediaStatus,
                                            sendFailed = sendFailed,
                                            receiptInfo = if (isUser && message.pending != true) {
                                                com.ethora.chat.core.store.ReadReceipts.compute(
                                                    messageId = message.id,
                                                    receivedBy = message.receivedBy,
                                                    messageIndexById = messageIndexById,
                                                    lastDisplayedByUser = lastDisplayedByUser,
                                                    currentXmppUsername = viewModel.currentUserXmppUsername
                                                )
                                            } else {
                                                null
                                            },
                                            onMediaClick = { msg -> previewMessage = msg; previewAlbumUrls = null },
                                            onAttachmentClick = { source, index ->
                                                val attachments = com.ethora.chat.core.models.MessageAttachments.forMessage(source)
                                                val picked = attachments.getOrNull(index)
                                                if (picked != null) {
                                                    val images = attachments.filter { it.isImage }.map { it.location }
                                                    previewAlbumUrls = images.takeIf { it.size > 1 }
                                                    previewAlbumIndex = images.indexOf(picked.location).coerceAtLeast(0)
                                                    previewMessage = source.withAttachment(picked)
                                                }
                                            },
                                            onFailedClick = openFailedActions,
                                            onLongPress = if (disableInteractions) null else ({ tapX: Float, tapY: Float, left: Float, top: Float, right: Float, bottom: Float ->
                                                contextMenuMessage = message
                                                contextMenuTap = Pair(tapX, tapY)
                                                contextMenuBounds = Pair(left, top) to Pair(right, bottom)
                                            }),
                                            onQuoteClick = { parent -> viewModel.jumpToQuotedMessage(parent) },
                                            onAvatarClick = { user ->
                                                val disableProfiles = config?.disableProfilesInteractions == true
                                                if (!disableProfiles && user.name != "Deleted User" && !message.senderMasked) {
                                                    // The message copy is stale: prefer the room's member record per field (web F22).
                                                    val local = (user.xmppUsername ?: user.id).substringBefore('@')
                                                    val member = room.members.orEmpty().firstOrNull {
                                                        it.xmppUsername.orEmpty().substringBefore('@') == local
                                                    }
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
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Typing indicator as the LAST item inside the scroll
                        // container — matches web's Composing.tsx which renders
                        // inside MessagesScroll. This way it scrolls together
                        // with the messages, never overlaps any bubble, and
                        // "user at bottom" + auto-scroll keeps it visible.
                        if (composingUsers.isNotEmpty()) {
                            item(key = "typing-indicator") {
                                TypingIndicator(users = composingUsers)
                            }
                        }
                    }

                    // (Typing indicator is now a LazyColumn item above; no
                    // overlay or sibling row is needed.)

                    // History loader overlayed at the top of the messages list when loading more
                    // Positioned over the oldest messages (top of the list in reverseLayout)
                    if (isLoadingMore && isAtTop) {
                        Box(
                            modifier = Modifier
                                .align(androidx.compose.ui.Alignment.TopCenter)
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Loading older messages...",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                    
                    // Jump window: the list shows archive messages around a target.
                    if (jumpWindow != null) {
                        Surface(
                            modifier = Modifier
                                .align(androidx.compose.ui.Alignment.BottomCenter)
                                .padding(bottom = 16.dp),
                            shape = MaterialTheme.shapes.extraLarge,
                            color = MaterialTheme.colorScheme.primary,
                            shadowElevation = 4.dp
                        ) {
                            TextButton(onClick = {
                                scrollToLiveTail = true
                                viewModel.jumpToLatest()
                            }) {
                                Text("Jump to latest messages", color = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }
                    jumpNotice?.let { notice ->
                        JumpNoticeCard(
                            notice = notice,
                            onDismiss = { viewModel.dismissJumpNotice() },
                            modifier = Modifier
                                .align(androidx.compose.ui.Alignment.TopCenter)
                                .padding(12.dp)
                        )
                    }

                    // Scroll to bottom button (floating action button) with animation
                    Box(
                        modifier = Modifier
                            .align(androidx.compose.ui.Alignment.BottomEnd)
                            .padding(16.dp)
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showScrollToBottom,
                            enter = fadeIn(animationSpec = tween(300)) + 
                                    slideInVertically(
                                        initialOffsetY = { it },
                                        animationSpec = tween(300, easing = FastOutSlowInEasing)
                                    ),
                            exit = fadeOut(animationSpec = tween(200)) + 
                                   slideOutVertically(
                                       targetOffsetY = { it },
                                       animationSpec = tween(200)
                                   )
                        ) {
                            Box {
                                FloatingActionButton(
                                    onClick = {
                                        if (jumpWindow != null) {
                                            scrollToLiveTail = true
                                            viewModel.jumpToLatest()
                                        }
                                        coroutineScope.launch {
                                            if (jumpWindow == null) scrollToTrueBottom(animate = true)
                                            unreadCount = 0
                                        }
                                    },
                                    modifier = Modifier.size(48.dp),
                                    shape = CircleShape,
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    elevation = FloatingActionButtonDefaults.elevation(
                                        defaultElevation = 6.dp,
                                        pressedElevation = 8.dp
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Scroll to bottom",
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                
                                // Unread count badge
                                if (unreadCount > 0) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .align(androidx.compose.ui.Alignment.TopEnd)
                                            .offset(x = 4.dp, y = (-4).dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = androidx.compose.ui.Alignment.Center
                                        ) {
                                            Text(
                                                text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onError,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    // Empty state
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No messages yet",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Start the conversation!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }
                }
            }
            // Context menu overlay inside same Box so coordinates match
            contextMenuMessage?.let { msg ->
                val (boxLeft, boxTop) = messagesBoxOrigin
                val (boxW, boxH) = messagesBoxSize
                val relLeft = contextMenuBounds.first.first - boxLeft
                val relTop = contextMenuBounds.first.second - boxTop
                val relRight = contextMenuBounds.second.first - boxLeft
                val relBottom = contextMenuBounds.second.second - boxTop
                val isUserMessage = isMessageFromCurrentUser(
                    message = msg,
                    currentUserXmppUsername = viewModel.currentUserXmppUsername,
                    currentUserId = viewModel.currentUserId
                )
                val dismissMenu = {
                    contextMenuMessage = null
                    contextMenuTap = Pair(0f, 0f)
                    contextMenuBounds = Pair(0f, 0f) to Pair(0f, 0f)
                }
                val customMessageActions = config?.customComponents?.customMessageActionsComponent
                if (customMessageActions != null) {
                    customMessageActions(
                        MessageActionsProps(
                            message = msg,
                            isUser = isUserMessage,
                            onCopy = { clipboardManager.setText(AnnotatedString(msg.body)) },
                            onEdit = {
                                editMessageId = msg.id
                                editMessageText = msg.body
                                dismissMenu()
                            },
                            onDelete = {
                                deleteConfirmMessageId = msg.id
                                dismissMenu()
                            },
                            onDismiss = dismissMenu
                        )
                    )
                } else {
                    MessageContextMenu(
                        message = msg,
                        isUser = isUserMessage,
                        visible = true,
                        tapX = contextMenuTap.first,
                        tapY = contextMenuTap.second,
                        boundsLeft = relLeft,
                        boundsTop = relTop,
                        boundsRight = relRight,
                        boundsBottom = relBottom,
                        containerWidthPx = boxW,
                        containerHeightPx = boxH,
                        onDismiss = dismissMenu,
                        onCopy = {
                            clipboardManager.setText(AnnotatedString(msg.body))
                        },
                        onEdit = {
                            editMessageId = msg.id
                            editMessageText = msg.body
                            dismissMenu()
                        },
                        onDelete = {
                            deleteConfirmMessageId = msg.id
                            dismissMenu()
                        },
                        onResend = {
                            viewModel.resendMessage(msg.id)
                            dismissMenu()
                        },
                        quickReactions = if (reactionsEnabled) quickReactionList else null,
                        myReactions = msg.reaction?.get(currentUserLocalPart)?.emoji?.toSet().orEmpty(),
                        pickerEnabled = reactionPickerEnabled,
                        onReaction = if (reactionsEnabled) ({ emoji: String ->
                            viewModel.toggleReaction(msg, emoji)
                            dismissMenu()
                        }) else null,
                        onReply = if (repliesEnabled) ({
                            openThread = threadTargetFor(msg, allRoomMessages, ThreadSupport.threadParentFor(msg))
                            dismissMenu()
                        }) else null
                    )
                }
            }
        }
        
        // Typing indicator is now rendered as the final `item` inside the
        // LazyColumn (see above), so the list itself carries it. No sibling
        // row here — that previously ate ~46 dp off the messages Box and made
        // the last bubble feel hidden when someone started typing.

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
                if (replyingToMessage != null) {
                    replyingToMessage = null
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
        if (customInputComponent != null) {
            customInputComponent(
                SendInputProps(
                    onSendMessage = { text -> handleSendMessage(text, replyingToMessage?.id) },
                    onSendMedia = if (handleSendMedia == null) null else mediaBytes@{ bytes, mime ->
                        viewModel.sendMedia(bytes, mime)
                    },
                    placeholderText = "Type a message...",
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
                    if (replyingToMessage != null) {
                        replyingToMessage = null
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
                    if (replyingToMessage != null) {
                        replyingToMessage = null
                    }
                    viewModel.sendStopTyping()
                }
            if (peerSuspended) {
                Text(
                    text = com.ethora.chat.ui.i18n.rememberChatTranslator()("peer.suspended.notice"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                )
            } else ChatInput(
                onSendMessage = handleSendMessage,
                onSendMedia = handleSendMedia,
                onSendMediaWithCaption = handleSendMediaWithCaption,
                onSendMediaBatch = handleSendMediaBatch,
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
                replyingToMessage = replyingToMessage,
                onReplyCancel = {
                    replyingToMessage = null
                },
                canSendMessage = canSendMessage
            )
        }
        
        // Thread panel (full screen)
        openThread?.let { target ->
            ThreadDialog(
                room = room,
                target = target,
                viewModel = viewModel,
                allMessages = allRoomMessages,
                isMine = { msg ->
                    isMessageFromCurrentUser(
                        message = msg,
                        currentUserXmppUsername = viewModel.currentUserXmppUsername,
                        currentUserId = viewModel.currentUserId
                    )
                },
                localPartOfCurrentUser = currentUserLocalPart,
                reactionsEnabled = reactionsEnabled,
                quickReactions = quickReactionList,
                pickerEnabled = reactionPickerEnabled,
                interactionsEnabled = !disableInteractions,
                onClose = { openThread = null }
            )
        }

        // File preview dialog
        val roomImageUrls = remember(messages) {
            messages
                .filter { it.mimetype?.startsWith("image/") == true }
                .mapNotNull { msg -> msg.location?.takeIf { it.isNotBlank() } ?: msg.locationPreview?.takeIf { it.isNotBlank() } }
        }
        val initialImageIndex = remember(previewMessage, roomImageUrls) {
            val previewUrl = previewMessage?.let { it.location?.takeIf { u -> u.isNotBlank() } ?: it.locationPreview?.takeIf { u -> u.isNotBlank() } }
            if (previewUrl == null) 0 else roomImageUrls.indexOf(previewUrl).takeIf { it >= 0 } ?: 0
        }
        FilePreviewDialog(
            message = previewMessage,
            galleryImageUrls = previewAlbumUrls ?: roomImageUrls,
            galleryInitialIndex = if (previewAlbumUrls != null) previewAlbumIndex else initialImageIndex,
            onDismiss = {
                previewMessage = null
                previewAlbumUrls = null
            }
        )
        
        // Delete confirmation dialog (like web ChatWrapper delete modal)
        if (deleteConfirmMessageId != null) {
            AlertDialog(
                onDismissRequest = { deleteConfirmMessageId = null },
                title = { Text("Delete message") },
                text = { Text("Are you sure you want to delete this message?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteMessage(deleteConfirmMessageId!!)
                            deleteConfirmMessageId = null
                        }
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { deleteConfirmMessageId = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
        } // End of else block - closes the else that starts at line 148
    }
}

private fun typingSubtitle(users: List<String>): String? = when {
    users.isEmpty() -> null
    users.size == 1 -> "${users[0]} is typing"
    users.size == 2 -> "${users[0]} and ${users[1]} are typing"
    else -> "${users.size} people are typing"
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun ChatRoomHeader(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    onInfoClick: () -> Unit,
    showInfoButton: Boolean,
    showBackButton: Boolean,
    onSearchClick: (() -> Unit)? = null,
    showLanguageButton: Boolean,
    trailingActions: @Composable () -> Unit = {}
) {
    val t = com.ethora.chat.ui.i18n.rememberChatTranslator()
    val headerColor = com.ethora.chat.ui.styling.LocalChatThemeOverrides.current.headerBackground
        ?: MaterialTheme.colorScheme.surface
    Surface(
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        color = headerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackButton) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = t("header.action.back")
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (onSearchClick != null) {
                IconButton(onClick = onSearchClick, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search messages"
                    )
                }
            }

            if (showLanguageButton) {
                LanguageSelectorButton()
            }
            trailingActions()

            if (showInfoButton) {
                IconButton(onClick = onInfoClick, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = t("header.chatMenu")
                    )
                }
            }
        }
    }
}

@Composable
private fun JumpNoticeCard(
    notice: JumpNotice,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 3.dp,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            when (notice) {
                is JumpNotice.Archived -> {
                    Text(
                        text = "Older message",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = notice.preview.body,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "This message is older than the history available in this chat, so it cannot be shown in place.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                is JumpNotice.NotFound -> Text(
                    text = "That message is too far back to load.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                Text("Dismiss")
            }
        }
    }
}
