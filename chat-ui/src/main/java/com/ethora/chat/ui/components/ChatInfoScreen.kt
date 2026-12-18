package com.ethora.chat.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.config.isUserBlockEnabled
import com.ethora.chat.core.models.RoomMember
import com.ethora.chat.core.store.RoomManagementLogic
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.core.xmpp.XMPPClient
import com.ethora.chat.ui.i18n.rememberChatTranslator
import kotlinx.coroutines.launch
import com.ethora.chat.ui.styling.LocalChatThemeOverrides
import java.text.SimpleDateFormat
import java.util.*

/**
 * Chat info screen - displays room information and members
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatInfoScreen(
    room: Room,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    xmppClient: XMPPClient? = null
) {
    val t = rememberChatTranslator()
    val liveRoom by RoomStore.rooms.collectAsState()
    // The stored copy follows member changes (add, remove, presence) while this screen is open.
    val shown = liveRoom.firstOrNull { it.jid == room.jid } ?: room
    val canManage = RoomManagementLogic.canManageMembers(shown)
    val myXmpp = UserStore.currentUser.value?.xmppUsername?.substringBefore("@")
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun toast(message: String) { scope.launch { snackbar.showSnackbar(message) } }
    val config by com.ethora.chat.core.store.ChatStore.config.collectAsState()
    val canManageRoom = RoomManagementLogic.canManageRoom(shown, config?.disableRoomConfig == true)
    val peer = RoomManagementLogic.privatePeer(shown, myXmpp)
    val avatarUrl = RoomManagementLogic.roomAvatar(shown, myXmpp)
    var editing by remember { mutableStateOf(false) }
    var titleDraft by remember { mutableStateOf("") }
    var descriptionDraft by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmBlock by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val pickPicture = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) scope.launch {
            val ok = RoomPicture.replace(context, uri, shown)
            if (!ok) toast(t("toast.failedToUpdateChat"))
        }
    }
    var showReport by remember { mutableStateOf(false) }
    var showAddMember by remember { mutableStateOf(false) }
    var memberToRemove by remember { mutableStateOf<RoomMember?>(null) }
    val overrides = LocalChatThemeOverrides.current
    val screenBg = overrides.chatBackground ?: MaterialTheme.colorScheme.background
    val headerBg = overrides.headerBackground ?: MaterialTheme.colorScheme.surface
    val headerContentColor = if (headerBg.luminance() > 0.5f) Color.Black else Color.White
    val cardBg = overrides.outgoingBubbleBackground
        ?: MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    val cardText = overrides.outgoingBubbleText
        ?: if (cardBg.luminance() > 0.5f) Color.Black else Color.White
    val onScreenBg = if (screenBg.luminance() > 0.5f) Color.Black else Color.White

    Scaffold(
        containerColor = screenBg,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    val headerText = room.title.ifBlank { room.name.ifBlank { room.jid.substringBefore("@") } }
                    Text(text = headerText, maxLines = 1)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = headerBg,
                    titleContentColor = headerContentColor,
                    navigationIconContentColor = headerContentColor,
                    actionIconContentColor = headerContentColor
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Room icon and name
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Room icon/avatar
                    Surface(
                        modifier = Modifier.size(128.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shadowElevation = 4.dp
                    ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        val roomIcon = avatarUrl
                        if (roomIcon != null) {
                            AsyncImage(
                                model = com.ethora.chat.core.networking.SecureFileUrl.withFileToken(roomIcon),
                                contentDescription = room.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = room.name.take(1).uppercase(),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    }
                    
                    if (canManageRoom) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { pickPicture.launch("image/*") }) {
                                Text(t(if (avatarUrl != null) "action.changePhoto" else "action.addPhoto"))
                            }
                            if (!shown.icon.isNullOrBlank() && shown.icon != "none") {
                                TextButton(onClick = {
                                    scope.launch {
                                        if (!RoomPicture.remove(shown)) toast(t("toast.failedToUpdateChat"))
                                    }
                                }) { Text(t("action.removePhoto")) }
                            }
                        }
                    }

                    // Room name (web: title, else name), editable by a moderator (F15)
                    if (editing) {
                        OutlinedTextField(
                            value = titleDraft,
                            onValueChange = { titleDraft = it.take(120) },
                            label = { Text(t("modal.chatProfile.chatName")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (config?.disableChatInfo?.disableDescription != true) {
                            OutlinedTextField(
                                value = descriptionDraft,
                                onValueChange = { descriptionDraft = it.take(2000) },
                                label = { Text(t("modal.chatProfile.description")) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(enabled = !saving, onClick = { editing = false }) { Text(t("action.cancel")) }
                            Button(enabled = !saving && titleDraft.isNotBlank(), onClick = {
                                saving = true
                                scope.launch {
                                    val withDescription = config?.disableChatInfo?.disableDescription != true
                                    val ok = runCatching {
                                        com.ethora.chat.core.networking.RoomManagementAPIHelper.patchRoom(
                                            chatName = shown.jid.substringBefore('@'),
                                            title = titleDraft.trim(),
                                            description = descriptionDraft.trim().takeIf { withDescription }
                                        )
                                    }.isSuccess
                                    saving = false
                                    if (ok) {
                                        RoomStore.updateRoom(
                                            shown.copy(
                                                title = titleDraft.trim(),
                                                description = if (withDescription) descriptionDraft.trim() else shown.description
                                            )
                                        )
                                        editing = false
                                        toast(t("toast.chatInfoUpdated"))
                                    } else {
                                        toast(t("toast.failedToUpdateChat"))
                                    }
                                }
                            }) { Text(t("action.save")) }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = shown.title.ifBlank { shown.name },
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = onScreenBg
                            )
                            if (peer != null && com.ethora.chat.core.store.SuspendedPeers.isSuspended(peer.xmppUsername)) {
                                SuspendedBadge(modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                        if (canManageRoom) {
                            TextButton(onClick = {
                                titleDraft = shown.title.ifBlank { shown.name }
                                descriptionDraft = shown.description.orEmpty()
                                editing = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(t("action.editProfile"))
                            }
                        }
                    }

                    // Member count
                    Text(
                        text = "${room.usersCnt} ${if (room.usersCnt == 1) "member" else "members"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = onScreenBg.copy(alpha = 0.7f)
                    )
                }
            }
            
            // Description
            val roomDescription = room.description
            if (!roomDescription.isNullOrBlank()) {
                item {
                    InfoCard(
                        label = "Description",
                        value = roomDescription,
                        cardColor = cardBg,
                        textColor = cardText
                    )
                }
            }
            
            // Report the chat (any member but a moderator, web F14)
            if (RoomManagementLogic.canReport(shown)) {
                item {
                    OutlinedButton(
                        onClick = { showReport = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(t("modal.report.chatTitle")) }
                }
            }
            // Block the other person of a 1:1 chat (web F8)
            if (peer != null && config.isUserBlockEnabled()) {
                item {
                    OutlinedButton(onClick = { confirmBlock = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(t("action.block"), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            // Delete chat: moderators of group and public rooms (web F14)
            if (canManageRoom) {
                item {
                    OutlinedButton(
                        onClick = { confirmDelete = true },
                        modifier = Modifier.fillMaxWidth(),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                    ) { Text(t("action.deleteChat"), color = MaterialTheme.colorScheme.error) }
                }
            }

            // Members list
            val roomMembers = shown.members
            if (canManage) {
                item {
                    Button(onClick = { showAddMember = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(t("action.addMembers"))
                    }
                }
            }
            if (roomMembers != null && roomMembers.isNotEmpty()) {
                item {
                    Text(
                        text = "Members",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = onScreenBg,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                items(roomMembers) { member ->
                    val isSelf = member.xmppUsername?.substringBefore("@") == myXmpp
                    MemberItem(
                        member = member,
                        cardColor = cardBg,
                        textColor = cardText,
                        onRemove = if (canManage && !isSelf && !member.xmppUsername.isNullOrBlank()) {
                            { memberToRemove = member }
                        } else null
                    )
                }
            }
        }
    }

    if (confirmBlock && peer != null) {
        BlockUserDialog(
            peer = peer.xmppUsername.orEmpty(),
            displayName = listOfNotNull(peer.firstName, peer.lastName).joinToString(" ").ifBlank { peer.name.orEmpty() },
            roomJidForReport = shown.jid,
            onDismiss = { confirmBlock = false },
            onBlocked = onBack
        )
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(t("modal.deleteChat.title")) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    scope.launch {
                        val ok = runCatching {
                            com.ethora.chat.core.networking.RoomManagementAPIHelper.deleteRoom(shown.jid.substringBefore('@'))
                        }.isSuccess
                        if (ok) {
                            RoomStore.removeRoom(shown.jid)
                            com.ethora.chat.core.store.RoomRemoval.notifyRemoved(shown.jid)
                            onBack()
                        } else {
                            toast(t("toast.error"))
                        }
                    }
                }) { Text(t("action.delete"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(t("action.cancel")) } }
        )
    }

    if (showReport) {
        ReportRoomDialog(
            room = shown,
            onDismiss = { showReport = false },
            onResult = { ok -> toast(if (ok) t("toast.reportSent") else t("toast.reportFailed")) }
        )
    }
    if (showAddMember) {
        AddMemberDialog(
            room = shown,
            xmppClient = xmppClient,
            onDismiss = { showAddMember = false },
            onResult = { message, _ -> toast(message) }
        )
    }
    memberToRemove?.let { member ->
        val name = member.name
            ?: "${member.firstName ?: ""} ${member.lastName ?: ""}".trim().ifBlank { member.xmppUsername.orEmpty() }
        RemoveMemberDialog(
            room = shown,
            xmppUsername = member.xmppUsername.orEmpty(),
            displayName = name,
            onDismiss = { memberToRemove = null },
            onResult = { message, _ -> toast(message) }
        )
    }
}

/**
 * Info card component
 */
@Composable
private fun InfoCard(
    label: String,
    value: String,
    cardColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = cardColor
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = textColor.copy(alpha = 0.7f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor
            )
        }
    }
}

/**
 * Member item component
 */
@Composable
private fun MemberItem(
    member: RoomMember,
    cardColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = cardColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = textColor.copy(alpha = 0.15f)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val firstName = member.firstName
                    val lastName = member.lastName
                    val name = member.name
                    val initials = when {
                        !firstName.isNullOrBlank() -> firstName.first().uppercase()
                        !lastName.isNullOrBlank() -> lastName.first().uppercase()
                        !name.isNullOrBlank() -> name.first().uppercase()
                        else -> member.id.firstOrNull()?.uppercase() ?: "?"
                    }
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = textColor
                    )
                }
            }

            // Name and info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = member.name ?: "${member.firstName ?: ""} ${member.lastName ?: ""}".trim()
                        .takeIf { it.isNotBlank() } ?: member.xmppUsername ?: "Unknown",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = textColor
                )

                if (member.lastActive != null) {
                    val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                    val lastActiveValue = member.lastActive
                    if (lastActiveValue != null) {
                        Text(
                            text = dateFormat.format(Date(lastActiveValue * 1000)),
                            style = MaterialTheme.typography.bodySmall,
                            color = textColor.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            if (onRemove != null) {
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove",
                        tint = textColor.copy(alpha = 0.7f)
                    )
                }
            }

            // Role badge
            val memberRole = member.role
            if (!memberRole.isNullOrBlank() && memberRole != "none") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (member.banStatus == "banned") {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        textColor.copy(alpha = 0.15f)
                    }
                ) {
                    Text(
                        text = memberRole,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = if (member.banStatus == "banned") {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            textColor
                        }
                    )
                }
            }
        }
    }
}
