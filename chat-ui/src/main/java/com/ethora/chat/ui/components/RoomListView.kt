package com.ethora.chat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomListItemProps
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.MessageStore
import com.ethora.chat.core.store.JumpRequestStore
import com.ethora.chat.core.store.PendingJumpPreview
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.core.config.isMessageSearchEnabled
import com.ethora.chat.core.search.MESSAGE_SEARCH_MIN_QUERY_LENGTH
import androidx.compose.runtime.rememberCoroutineScope
import com.ethora.chat.ui.i18n.rememberChatTranslator
import java.text.SimpleDateFormat
import java.util.*

/**
 * Room list view with search and create chat functionality
 */
/**
 * Room list with the account settings screen as an in-place page. The header's settings action
 * opens it, unless the host took over the menu with `ChatConfig.headerMenu`.
 */
@Composable
fun RoomListView(
    onRoomSelected: (Room) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAccountSettings by remember { mutableStateOf(false) }
    if (showAccountSettings) {
        BackHandler { showAccountSettings = false }
        AccountSettingsScreen(onBack = { showAccountSettings = false }, modifier = modifier)
    } else {
        RoomListContent(
            onRoomSelected = onRoomSelected,
            onOpenAccountSettings = { showAccountSettings = true },
            modifier = modifier
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoomListContent(
    onRoomSelected: (Room) -> Unit,
    onOpenAccountSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = rememberChatTranslator()
    val viewModel = remember { RoomListViewModel() }
    val rooms by viewModel.rooms.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val config by ChatStore.config.collectAsState()
    
    // Observe MessageStore to get last messages for rooms
    val messagesByRoom by MessageStore.messages.collectAsState()
    
    var searchText by remember { mutableStateOf(TextFieldValue("")) }

    // Message hits under the chat matches (web: chat-list search). Opt-in via enableMessageSearch + appId.
    val messageSearchEnabled = isMessageSearchEnabled(config)
    val messageSearchScope = rememberCoroutineScope()
    val messageSearch = remember { MessageSearchController(messageSearchScope) }
    val messageState by messageSearch.state.collectAsState()
    val messageSenderNames = rememberSenderNames(rooms)
    val showMessageHits = messageSearchEnabled && searchText.text.trim().length >= MESSAGE_SEARCH_MIN_QUERY_LENGTH
    LaunchedEffect(searchText.text, messageSearchEnabled) {
        messageSearch.update(
            query = if (messageSearchEnabled) searchText.text else "",
            chatId = null,
            fromUserId = null,
            since = null,
            until = null
        )
    }
    var showCreateChatDialog by remember { mutableStateOf(false) }
    var showPublicChats by remember { mutableStateOf(false) }
    
    // Track selected room for active state
    val selectedRoom by RoomStore.currentRoom.collectAsState()
    
    // Enrich rooms with last messages AND a freshly-computed pending count
    // from MessageStore. The stored `room.pendingMessages` field can go stale
    // (e.g. if a pending echo clear fires before the RoomStore updateRoom
    // dispatch reaches RoomListView, or if persistence brings back a non-zero
    // count on restart). Deriving it per render from the single source of
    // truth — the actual message list — avoids the "N sending" indicator
    // sticking after the message has already flipped to pending=false.
    val blockedIds by com.ethora.chat.core.store.BlockedUsers.ids.collectAsState()
    // Suspended badges for the peers of private chats (web F6).
    LaunchedEffect(rooms.size) {
        val me = com.ethora.chat.core.store.UserStore.currentUser.value?.xmppUsername
        com.ethora.chat.core.store.SuspendedPeers.watch(
            rooms.mapNotNull { com.ethora.chat.core.store.RoomManagementLogic.privatePeer(it, me)?.xmppUsername }
        )
    }
    val enrichedRooms = remember(rooms, messagesByRoom, blockedIds) {
        val me = com.ethora.chat.core.store.UserStore.currentUser.value?.xmppUsername
        rooms.filterNot { room ->
            // Private chats with a blocked user are hidden (web F8).
            blockedIds.isNotEmpty() && com.ethora.chat.core.store.BlockedUsers.isBlocked(
                com.ethora.chat.core.store.RoomManagementLogic.privatePeer(room, me)?.xmppUsername
            )
        }.map { room ->
            val roomMessages = messagesByRoom[room.jid] ?: emptyList()
            val livePending = roomMessages.count { it.pending == true }
            val base = room.copy(pendingMessages = livePending)
            if (roomMessages.isNotEmpty()) {
                val lastMessage = roomMessages.lastOrNull()
                lastMessage?.let { msg ->
                    // A moderated message is still the latest, shown by its state (web F4).
                    val moderated = when (msg.moderation?.action) {
                        com.ethora.chat.core.models.Moderation.HIDDEN -> com.ethora.chat.core.store.ChatToasts.tr("ts.message.hidden")
                        com.ethora.chat.core.models.Moderation.BLUR -> com.ethora.chat.core.store.ChatToasts.tr(
                            if (msg.moderation?.isPersonal == true) "ts.message.blurredPersonalShort" else "ts.message.blurredShort"
                        )
                        else -> null
                    }
                    val lastMessageModel = com.ethora.chat.core.models.LastMessage(
                        body = moderated ?: msg.body,
                        date = msg.date,
                        emoji = msg.reaction?.values?.firstOrNull()?.emoji?.firstOrNull(),
                        locationPreview = msg.locationPreview,
                        filename = msg.fileName,
                        mimetype = msg.mimetype,
                        originalName = msg.originalName
                    )
                    base.copy(
                        lastMessage = lastMessageModel,
                        lastMessageTimestamp = msg.timestamp ?: msg.date.time
                    )
                } ?: base
            } else {
                base
            }
        }
    }
    
    // Sort rooms by last message timestamp (newest first) - matches web RoomList sorting
    val sortedRooms = remember(enrichedRooms) {
        enrichedRooms.sortedWith(compareByDescending<Room> { room ->
            // Use lastMessageTimestamp if available, otherwise use lastMessage date, then createdAt
            when {
                room.lastMessageTimestamp != null -> room.lastMessageTimestamp!!
                room.lastMessage?.date != null -> room.lastMessage!!.date!!.time
                room.createdAt != null -> {
                    try {
                        val createdAtStr = room.createdAt!!
                        java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault()).parse(createdAtStr)?.time
                            ?: java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.getDefault()).parse(createdAtStr)?.time
                            ?: 0L
                    } catch (e: Exception) {
                        0L
                    }
                }
                else -> 0L
            }
        }.thenByDescending { room ->
            // Secondary sort by createdAt if timestamps are equal
            room.createdAt?.let { createdAtStr ->
                try {
                    java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault()).parse(createdAtStr)?.time
                        ?: java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.getDefault()).parse(createdAtStr)?.time
                        ?: 0L
                } catch (e: Exception) {
                    0L
                }
            } ?: 0L
        })
    }
    
    // Filter rooms based on search text
    val filteredRooms = remember(sortedRooms, searchText.text) {
        if (searchText.text.isBlank()) {
            sortedRooms
        } else {
            val query = searchText.text.lowercase()
            sortedRooms.filter { room ->
                room.title.lowercase().contains(query) ||
                room.name.lowercase().contains(query) ||
                room.description?.lowercase()?.contains(query) == true ||
                room.lastMessage?.body?.lowercase()?.contains(query) == true
            }
        }
    }

    // Toast message
    val toastMessage by viewModel.toastMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Show toast using Snackbar
    LaunchedEffect(toastMessage) {
        toastMessage?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            viewModel.clearToast()
        }
    }
    
    // Handle created room - navigate to it
    val createdRoom by viewModel.createdRoom.collectAsState()
    LaunchedEffect(createdRoom) {
        createdRoom?.let { room ->
            onRoomSelected(room)
            viewModel.clearCreatedRoom()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        t("tabs.chats"),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    ) 
                },
                actions = {
                    if (config?.disablePublicChatsDirectory != true) {
                        IconButton(onClick = { showPublicChats = true }) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = t("publicChats.title")
                            )
                        }
                    }
                    IconButton(
                        onClick = { showCreateChatDialog = true },
                        modifier = Modifier.testTag(RoomListViewTestTags.CREATE_ROOM_BUTTON)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = t("action.newChat")
                        )
                    }
                    // Host-owned menu (ChatConfig.headerMenu) replaces the built-in settings entry.
                    val headerMenu = config?.headerMenu
                    IconButton(onClick = { if (headerMenu != null) headerMenu() else onOpenAccountSettings() }) {
                        if (headerMenu != null) {
                            Icon(imageVector = Icons.Default.MoreVert, contentDescription = t("header.menu"))
                        } else {
                            Icon(imageVector = Icons.Default.Settings, contentDescription = t("settings.menu.title"))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search bar
            SearchBar(
                searchText = searchText,
                onSearchTextChange = { searchText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag(RoomListViewTestTags.SEARCH_INPUT)
            )
            
            if (isLoading && rooms.isEmpty()) {
                // Only show loader when loading AND no rooms exist (matches web pattern)
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (filteredRooms.isEmpty() && !(showMessageHits && messageState.status != MessageSearchController.Status.IDLE)) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (searchText.text.isNotBlank()) t("rooms.noResults") else t("rooms.empty"),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (searchText.text.isNotBlank()) {
                            TextButton(onClick = { searchText = TextFieldValue("") }) {
                                Text(t("search.clear"))
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(RoomListViewTestTags.ROOMS_LIST),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (showMessageHits) {
                        item(key = "message-hits-header") {
                            Text(
                                text = "Messages",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 4.dp)
                            )
                        }
                        searchHitItems(
                            query = searchText.text.trim(),
                            state = messageState,
                            controller = messageSearch,
                            rooms = rooms,
                            names = messageSenderNames,
                            myXmppUsername = UserStore.currentUser.value?.xmppUsername,
                            showRoomHeadline = true,
                            canOpen = { hit -> messageHitRoom(hit, rooms) != null },
                            onOpen = { hit ->
                                val target = messageHitRoom(hit, rooms)
                                if (target != null) {
                                    JumpRequestStore.request(
                                        roomJid = target.jid,
                                        ids = listOf(hit.stanzaId, hit.messageId),
                                        createdAt = hit.createdAt,
                                        body = hit.body,
                                        preview = PendingJumpPreview(target.jid, "", hit.body, hit.createdAt)
                                    )
                                    RoomStore.setCurrentRoom(target)
                                    onRoomSelected(target)
                                }
                            }
                        )
                    }
                    items(filteredRooms) { room ->
                        val onClick = {
                            RoomStore.setCurrentRoom(room)
                            onRoomSelected(room)
                        }
                        val customRoomItem = config?.customComponents?.customRoomListItemComponent
                        if (customRoomItem != null) {
                            customRoomItem(
                                RoomListItemProps(
                                    room = room,
                                    isActive = selectedRoom?.jid == room.jid,
                                    onClick = onClick
                                )
                            )
                        } else {
                            RoomListItem(
                                room = room,
                                isActive = selectedRoom?.jid == room.jid,
                                onClick = onClick
                            )
                        }
                    }
                }
            }
        }
    }
    
    if (showPublicChats) {
        PublicChatsDialog(
            onDismiss = { showPublicChats = false },
            onOpenRoom = { room -> onRoomSelected(room) }
        )
    }

    // Create chat dialog
    if (showCreateChatDialog) {
        CreateChatDialog(
            onDismiss = { showCreateChatDialog = false },
            onCreateChat = { title, type, description, picturePath, members ->
                viewModel.createRoom(title, type, description, picturePath, members)
                showCreateChatDialog = false
            }
        )
    }
}

/**
 * Search bar component
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBar(
    searchText: TextFieldValue,
    onSearchTextChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier
) {
    val t = rememberChatTranslator()
    OutlinedTextField(
        value = searchText,
        onValueChange = onSearchTextChange,
        modifier = modifier.fillMaxWidth(),
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = t("search.placeholder"),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        },
        placeholder = { 
            Text(
                t("search.placeholder"),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            ) 
        },
        singleLine = true,
        shape = RoundedCornerShape(24.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoomListItem(
    room: Room,
    isActive: Boolean,
    onClick: () -> Unit
) {
    // Get room icon or generate initials
    val roomIcon = com.ethora.chat.core.store.RoomManagementLogic.roomAvatar(
        room, com.ethora.chat.core.store.UserStore.currentUser.value?.xmppUsername
    )
    val roomInitials = getRoomInitials(room.title)
    val backgroundColor = getColorForName(room.title)
    
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(RoomListViewTestTags.ROOM_ROW),
        shape = RoundedCornerShape(16.dp),
        color = if (isActive) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surface
        },
        tonalElevation = if (isActive) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            // Room avatar/icon
            RoomAvatar(
                icon = roomIcon,
                initials = roomInitials,
                backgroundColor = backgroundColor,
                size = 64.dp,
                isActive = isActive
            )
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Room name and time row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(
                        text = room.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isActive) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    
                    room.lastMessage?.let { lastMessage ->
                        lastMessage.date?.let { date ->
                            Text(
                                text = formatTimeToHHMM(date),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isActive) {
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                },
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Last message/typing indicator row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    // Show typing indicator if someone is typing, otherwise show last message
                    val composingList = room.composingList ?: emptyList()
                    if (room.composing == true && composingList.isNotEmpty()) {
                        Text(
                            text = when {
                                composingList.size == 1 -> "${composingList[0]} is typing"
                                composingList.size == 2 -> "${composingList[0]} and ${composingList[1]} are typing"
                                else -> "${composingList.size} people are typing"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontStyle = FontStyle.Italic
                            ),
                            color = if (isActive) {
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        room.lastMessage?.let { lastMessage ->
                            LastMessagePreview(
                                lastMessage = lastMessage,
                                isActive = isActive,
                                modifier = Modifier.weight(1f)
                            )
                        } ?: run {
                            Text(
                                text = "No messages yet",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontStyle = FontStyle.Italic
                                ),
                                color = if (isActive) {
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    
                    // Pending messages indicator
                    if (room.pendingMessages > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = if (isActive) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                            Text(
                                text = "${room.pendingMessages} sending",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontStyle = FontStyle.Italic
                                ),
                                color = if (isActive) {
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                }
                            )
                        }
                    }
                    
                    // Unread dot — boolean indicator rather than a numeric badge.
                    // A filled circle next to the row is enough to signal "there
                    // is new activity here" without us having to keep the count
                    // perfectly accurate across device/session boundaries.
                    if (room.unreadMessages > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = if (isActive) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(10.dp)
                        ) {}
                    }
                }
            }
        }
    }
}

/**
 * Room avatar component - shows icon or initials
 */
@Composable
private fun RoomAvatar(
    icon: String?,
    initials: String,
    backgroundColor: androidx.compose.ui.graphics.Color,
    size: androidx.compose.ui.unit.Dp,
    isActive: Boolean
) {
    Surface(
        modifier = Modifier.size(size),
        shape = CircleShape,
        color = if (icon != null && icon.isNotBlank() && icon != "none") {
            androidx.compose.ui.graphics.Color.Transparent
        } else {
            backgroundColor
        },
        shadowElevation = if (isActive) 4.dp else 2.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            if (icon != null && icon.isNotBlank() && icon != "none") {
                AsyncImage(
                    model = icon,
                    contentDescription = "Room icon",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (isActive) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    }
                )
            }
        }
    }
}

/**
 * Last message preview component - handles different message types
 */
@Composable
private fun LastMessagePreview(
    lastMessage: com.ethora.chat.core.models.LastMessage,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val textColor = if (isActive) {
        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
    }
    
    val emoji = lastMessage.emoji
    val mimetype = lastMessage.mimetype
    
    when {
        // Emoji message
        emoji != null -> {
            Text(
                text = emoji,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = modifier
            )
        }
        // Media messages
        mimetype != null -> {
            val mediaText = when {
                mimetype.startsWith("image/") -> "📷 Photo"
                mimetype.startsWith("video/") -> "🎥 Video"
                mimetype.startsWith("audio/") -> "🎵 Audio"
                else -> "📎 ${lastMessage.originalName ?: lastMessage.filename ?: "File"}"
            }
            Text(
                text = mediaText,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = modifier
            )
        }
        // Text message
        else -> {
            Text(
                text = lastMessage.body,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = modifier
            )
        }
    }
}

/**
 * Get room initials (first 2 letters)
 */
private fun getRoomInitials(name: String): String {
    if (name.isBlank()) return ""
    
    val words = name.trim().split(Regex("\\s+"))
    return when {
        words.size >= 2 -> {
            "${words[0].take(1).uppercase()}${words[1].take(1).uppercase()}"
        }
        words.size == 1 -> {
            val word = words[0]
            if (word.length >= 2) {
                word.take(2).uppercase()
            } else {
                word.take(1).uppercase()
            }
        }
        else -> ""
    }
}

/**
 * Generate color from name (for avatar background)
 */
private fun getColorForName(name: String): androidx.compose.ui.graphics.Color {
    val colors = listOf(
        androidx.compose.ui.graphics.Color(0xFF4287f5), // Blue
        androidx.compose.ui.graphics.Color(0xFF42f5e9), // Cyan
        androidx.compose.ui.graphics.Color(0xFFf542a1), // Pink
        androidx.compose.ui.graphics.Color(0xFFf5a142), // Orange
        androidx.compose.ui.graphics.Color(0xFFa142f5), // Purple
        androidx.compose.ui.graphics.Color(0xFF42f542), // Green
        androidx.compose.ui.graphics.Color(0xFFf54242), // Red
    )
    
    val hash = name.hashCode()
    val index = kotlin.math.abs(hash) % colors.size
    return colors[index]
}

/**
 * Format time to HH:MM format (matches web formatTimeToHHMM)
 */
private fun formatTimeToHHMM(date: java.util.Date): String {
    val now = Calendar.getInstance()
    val messageDate = Calendar.getInstance().apply { time = date }
    
    return when {
        // Same year
        messageDate.get(Calendar.YEAR) == now.get(Calendar.YEAR) -> {
            // Today - show HH:MM
            if (messageDate.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)) {
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
            }
            // This year but not today - show MM/DD
            else {
                SimpleDateFormat("MM/dd", Locale.getDefault()).format(date)
            }
        }
        // Different year - show YYYY/MM/DD
        else -> {
            SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(date)
        }
    }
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
    const val CREATE_ROOM_BUTTON = "create_room_button"
}
