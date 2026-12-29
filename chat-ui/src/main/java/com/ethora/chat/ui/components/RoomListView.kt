package com.ethora.chat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.config.isMessageSearchEnabled
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomListItemProps
import com.ethora.chat.core.search.MESSAGE_SEARCH_MIN_QUERY_LENGTH
import com.ethora.chat.core.search.MessageSearchHit
import com.ethora.chat.core.store.BlockedUsers
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.JumpRequestStore
import com.ethora.chat.core.store.MessageStore
import com.ethora.chat.core.store.PendingJumpPreview
import com.ethora.chat.core.store.RoomActions
import com.ethora.chat.core.store.RoomManagementLogic
import com.ethora.chat.core.store.RoomPreview
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.SuspendedPeers
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import com.ethora.chat.ui.styling.parseHexColor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Full-screen pages opened from the list's menu. */
private enum class ListPage { PROFILE, SETTINGS }

/**
 * The room list, with the account pages (profile, settings) opening over it. The list stays
 * composed underneath, so it keeps its scroll position and search.
 */
@Composable
fun RoomListView(
    onRoomSelected: (Room) -> Unit,
    modifier: Modifier = Modifier
) {
    var page by remember { mutableStateOf<ListPage?>(null) }
    Box(modifier.fillMaxSize()) {
        RoomListContent(
            onRoomSelected = onRoomSelected,
            onOpenProfile = { page = ListPage.PROFILE },
            onOpenSettings = { page = ListPage.SETTINGS }
        )
        PageOver(page, onBack = { page = null }, fromBottom = true) { open ->
            when (open) {
                ListPage.SETTINGS -> AccountSettingsScreen(onBack = { page = null })
                ListPage.PROFILE -> UserStore.currentUser.collectAsState().value?.let { me ->
                    UserProfileScreen(user = me, onBack = { page = null }, onCreateChat = {})
                }
            }
        }
    }
}

/** Search strip: 8 above, 44 field with a 12 margin, 4 below. */
private val SEARCH_STRIP_HEIGHT = 68.dp
/** What stays visible of the strip while it is scrolled away. */
private val SEARCH_STRIP_PEEK = 16.dp

@Composable
private fun RoomListContent(
    onRoomSelected: (Room) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val t = rememberChatTranslator()
    val palette = chatPalette()
    val scope = rememberCoroutineScope()
    val rooms by RoomStore.rooms.collectAsState()
    val isLoading by RoomStore.isLoading.collectAsState()
    val config by ChatStore.config.collectAsState()
    val messagesByRoom by MessageStore.messages.collectAsState()
    val currentUser by UserStore.currentUser.collectAsState()
    val selectedRoom by RoomStore.currentRoom.collectAsState()
    val blockedIds by BlockedUsers.ids.collectAsState()
    val me = currentUser?.xmppUsername

    var query by rememberSaveable { mutableStateOf("") }
    var searchFocused by remember { mutableStateOf(false) }

    // Message hits under the chat matches (web: chat-list search). Opt-in via enableMessageSearch + appId.
    val messageSearchEnabled = isMessageSearchEnabled(config)
    val messageSearch = remember { MessageSearchController(scope) }
    val messageState by messageSearch.state.collectAsState()
    val senderNames = rememberSenderNames(rooms)
    val showMessageHits = messageSearchEnabled && query.trim().length >= MESSAGE_SEARCH_MIN_QUERY_LENGTH
    LaunchedEffect(query, messageSearchEnabled) {
        messageSearch.update(if (messageSearchEnabled) query else "", null, null, null, null)
    }

    // Suspended badges for the peers of private chats (web F6).
    LaunchedEffect(rooms.size) {
        SuspendedPeers.watch(rooms.mapNotNull { RoomManagementLogic.privatePeer(it, me)?.xmppUsername })
    }

    // Newest message and pending count come from the loaded history, the single source of truth:
    // the copies stored on the room can be stale.
    val rows = remember(rooms, messagesByRoom, blockedIds, me, t) {
        rooms.filterNot { room ->
            // Private chats with a blocked user are hidden (web F8).
            blockedIds.isNotEmpty() && BlockedUsers.isBlocked(RoomManagementLogic.privatePeer(room, me)?.xmppUsername)
        }.map { room ->
            val messages = messagesByRoom[room.jid].orEmpty()
            val newest = RoomPreview.latest(messages)
            val live = room.copy(
                pendingMessages = messages.count { it.pending == true },
                lastMessageTimestamp = newest?.date?.time ?: room.lastMessageTimestamp
            )
            val preview = newest?.let { RoomPreview.of(it, room) { key, vars -> t(key, vars) } }
                ?: room.lastMessage?.takeIf { messages.isEmpty() && (it.body.isNotBlank() || it.mimetype != null) }
                    ?.let { RoomPreview.of(it) { key, vars -> t(key, vars) } }
            RoomListRow(live, preview)
        }.sortedWith(
            compareByDescending<RoomListRow> { roomActivityMillis(it.room) ?: 0L }
                .thenByDescending { isoToMillis(it.room.createdAt) ?: 0L }
        )
    }
    val visible = remember(rows, query) {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) rows
        else rows.filter { it.room.title.lowercase().contains(needle) || it.room.name.lowercase().contains(needle) }
    }

    val viewModel = remember { RoomListViewModel() }
    val creating by viewModel.creating.collectAsState()
    var showNewChat by remember { mutableStateOf(false) }
    var showPublicChats by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }
    var openRow by remember { mutableStateOf<String?>(null) }
    var reportRoom by remember { mutableStateOf<Room?>(null) }
    var leaveRoom by remember { mutableStateOf<Room?>(null) }

    fun open(room: Room) {
        openRow = null
        RoomStore.setCurrentRoom(room)
        onRoomSelected(room)
    }

    val listState = rememberLazyListState()
    val hiddenOffset = with(LocalDensity.current) { (SEARCH_STRIP_HEIGHT - SEARCH_STRIP_PEEK).roundToPx() }
    val searchPinned = searchFocused || query.isNotEmpty()

    // The strip starts scrolled away. The list clamps the offset when it is too short to scroll.
    var stripPlaced by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(rows.isNotEmpty()) {
        if (rows.isNotEmpty() && !stripPlaced) {
            snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > 1 }
            if (!listState.isScrollInProgress && !searchPinned) listState.scrollToItem(0, hiddenOffset)
            stripPlaced = true
        }
    }
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            openRow = null
        } else if (listState.firstVisibleItemIndex == 0) {
            // Never leave the strip half open.
            val at = listState.firstVisibleItemScrollOffset
            if (at in 1 until hiddenOffset) {
                listState.animateScrollToItem(0, if (searchPinned || at < hiddenOffset / 2) 0 else hiddenOffset)
            }
        }
    }

    val styles = config?.roomListStyles
    val background = parseHexColor(styles?.get("backgroundColor") as? String) ?: palette.listBackground
    val listPadding = ((styles?.get("paddingHorizontal") ?: styles?.get("padding")) as? Number)?.toFloat()?.dp ?: 0.dp
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(Modifier.fillMaxSize().background(background)) {
        RoomListHeader(
            config = config,
            user = currentUser,
            onOpenMenu = { showMenu = true },
            onDiscover = { showPublicChats = true }
        )
        com.ethora.chat.ui.call.HeaderCallBar()
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(horizontal = listPadding).testTag(RoomListViewTestTags.ROOMS_LIST),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = bottomInset)
            ) {
                item(key = "room-list-search") {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(SEARCH_STRIP_HEIGHT)
                            .graphicsLayer {
                                val scrolled = if (listState.firstVisibleItemIndex > 0) 1f
                                else (listState.firstVisibleItemScrollOffset / (hiddenOffset * 0.85f)).coerceIn(0f, 1f)
                                val shown = if (searchPinned) 1f else 1f - scrolled
                                alpha = shown
                                val scale = 0.86f + 0.14f * shown
                                scaleX = scale
                                scaleY = scale
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        ChatSearchField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = t("search.placeholder"),
                            background = palette.surface,
                            modifier = Modifier.padding(horizontal = 16.dp),
                            fieldModifier = Modifier
                                .onFocusChanged { searchFocused = it.isFocused }
                                .testTag(RoomListViewTestTags.SEARCH_INPUT)
                        )
                    }
                }
                items(visible, key = { it.room.jid }) { row ->
                    val room = row.room
                    val isActive = selectedRoom?.jid == room.jid
                    val custom = config?.customComponents?.customRoomListItemComponent
                    if (custom != null) {
                        custom(RoomListItemProps(room = room, isActive = isActive, onClick = { open(room) }))
                    } else {
                        SwipeableRow(
                            actions = if (config?.disableRoomSwipeActions == true) emptyList() else buildList {
                                if (config?.disableRoomMute != true) {
                                    val muted = room.muted == true
                                    add(
                                        SwipeAction(
                                            if (muted) ChatIcons.Bell else ChatIcons.BellOff,
                                            t(if (muted) "action.unmute" else "action.mute"),
                                            palette.icon
                                        ) { scope.launch { RoomActions.toggleMute(room.jid) } }
                                    )
                                }
                                if (RoomManagementLogic.showReport(room, config)) {
                                    add(SwipeAction(ChatIcons.Report, t("action.report"), palette.textSecondary) { reportRoom = room })
                                }
                                if (RoomManagementLogic.canLeaveRoom(room.jid, config?.defaultRooms)) {
                                    add(SwipeAction(ChatIcons.Leave, t("action.leave"), palette.danger) { leaveRoom = room })
                                }
                            },
                            open = openRow == room.jid,
                            onOpenChange = { opened ->
                                if (opened) openRow = room.jid else if (openRow == room.jid) openRow = null
                            },
                            background = background
                        ) {
                            RoomRow(
                                room = room,
                                preview = row.preview,
                                avatarUrl = RoomManagementLogic.roomAvatar(room, me),
                                isActive = isActive,
                                onClick = { if (openRow == room.jid) openRow = null else open(room) }
                            )
                        }
                    }
                }
                if (showMessageHits) {
                    messageMatches(
                        query = query.trim(),
                        state = messageState,
                        controller = messageSearch,
                        rooms = rooms,
                        names = senderNames,
                        me = me,
                        noChats = visible.isEmpty(),
                        t = t,
                        onOpen = { hit, target ->
                            requestJump(hit, target)
                            open(target)
                        }
                    )
                }
            }
            when {
                // Only when there is nothing to show yet: a refresh keeps the list.
                isLoading && rooms.isEmpty() ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center), color = palette.primary)
                visible.isEmpty() && !showMessageHits -> Text(
                    text = t(if (query.isNotBlank()) "rooms.noResults" else "rooms.empty"),
                    color = palette.textSecondary,
                    fontSize = 16.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }

    if (showMenu) {
        RoomListMenuSheet(
            config = config,
            onDismiss = { showMenu = false },
            onNewChat = { showNewChat = true },
            onProfile = onOpenProfile,
            onSettings = onOpenSettings,
            onDiscover = { showPublicChats = true },
            onLogout = { confirmLogout = true }
        )
    }
    if (confirmLogout) LogoutConfirm(config?.logout, onDismiss = { confirmLogout = false })
    if (showPublicChats) {
        PublicChatsDialog(onDismiss = { showPublicChats = false }, onOpenRoom = { room -> onRoomSelected(room) })
    }
    if (showNewChat) {
        CreateChatDialog(
            onDismiss = { if (!creating) showNewChat = false },
            busy = creating,
            onCreateChat = { title, type, description, picturePath, members ->
                viewModel.createRoom(title, type, description, picturePath, members) { room ->
                    showNewChat = false
                    open(room)
                }
            }
        )
    }
    reportRoom?.let { ReportRoomDialog(room = it, onDismiss = { reportRoom = null }) }
    leaveRoom?.let { LeaveRoomDialog(room = it, onDismiss = { leaveRoom = null }) }
}

private class RoomListRow(val room: Room, val preview: RoomPreview?)

private fun requestJump(hit: MessageSearchHit, target: Room) {
    JumpRequestStore.request(
        roomJid = target.jid,
        ids = listOf(hit.stanzaId, hit.messageId),
        createdAt = hit.createdAt,
        body = hit.body,
        preview = PendingJumpPreview(target.jid, "", hit.body, hit.createdAt)
    )
}

/**
 * Stable testTag identifiers for [RoomListView]'s child affordances.
 * See [ChatInputTestTags] for the rationale (UI tests + Maestro
 * flows resolve nodes by these tags).
 */
object RoomListViewTestTags {
    const val ROOMS_LIST = "rooms_list"
    const val ROOM_ROW = "room_row"
    const val SEARCH_INPUT = "rooms_search_input"
    /** "New chat" in the menu sheet. */
    const val CREATE_ROOM_BUTTON = "create_room_button"
    /** The avatar in the header, which opens the menu sheet. */
    const val MENU_BUTTON = "rooms_menu_button"
}
