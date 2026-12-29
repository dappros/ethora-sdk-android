package com.ethora.chat.ui.components

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.config.isMessageSearchEnabled
import com.ethora.chat.core.config.isUserBlockEnabled
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomMember
import com.ethora.chat.core.models.RoomType
import com.ethora.chat.core.models.User
import com.ethora.chat.core.networking.RoomManagementAPIHelper
import com.ethora.chat.core.service.LogoutService
import com.ethora.chat.core.store.BlockedUsers
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.ChatToasts
import com.ethora.chat.core.store.JumpRequestStore
import com.ethora.chat.core.store.PendingJumpPreview
import com.ethora.chat.core.store.RoomActions
import com.ethora.chat.core.store.RoomManagementLogic
import com.ethora.chat.core.store.RoomRemoval
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.SuspendedPeers
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.core.xmpp.XMPPClient
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

/** Members listed per step; the rest sits behind "Show more". */
internal const val MEMBER_PAGE_SIZE = 50

private enum class InfoTab { MEMBERS, MEDIA }

/** Known members first, then everyone the server's directory adds; one row per person. */
internal fun mergeMembers(known: List<RoomMember>, directory: List<RoomMember>): List<RoomMember> =
    (known + directory).distinctBy { member -> BlockedUsers.keyOf(member.xmppUsername).ifEmpty { member.id } }

/**
 * Chat profile (RN `ChatProfileModal`): picture, quick actions, description, members and media.
 */
@Composable
fun ChatInfoScreen(
    room: Room,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    xmppClient: XMPPClient? = null
) {
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val rooms by RoomStore.rooms.collectAsState()
    val config by ChatStore.config.collectAsState()
    val me by UserStore.currentUser.collectAsState()
    val suspended by SuspendedPeers.suspended.collectAsState()
    // The stored copy follows member changes (add, remove, presence) while this screen is open.
    val shown = rooms.firstOrNull { it.jid == room.jid } ?: room
    val flags = config?.disableChatInfo
    val myXmpp = me?.xmppUsername
    val title = shown.title.ifBlank { shown.name.ifBlank { shown.jid.substringBefore("@") } }
    val peer = RoomManagementLogic.privatePeer(shown, myXmpp)
    val canEditIcon = RoomManagementLogic.canEditIcon(shown, config)
    val canManageRoom = RoomManagementLogic.canManageRoom(shown, config?.disableRoomConfig == true)
    val showReport = RoomManagementLogic.showReport(shown, config)
    val hasIcon = !shown.icon.isNullOrBlank() && shown.icon != "none"

    var tab by remember { mutableStateOf(InfoTab.MEMBERS) }
    var memberQuery by remember { mutableStateOf<String?>(null) }
    var searching by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var reporting by remember { mutableStateOf(false) }
    var leaving by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var confirmBlock by remember { mutableStateOf(false) }
    var addingMembers by remember { mutableStateOf(false) }
    var memberToRemove by remember { mutableStateOf<RoomMember?>(null) }
    val scroll = rememberScrollState()

    BackHandler(onBack = onBack)
    // A member's profile opened from here asked for this very chat.
    LaunchedEffect(Unit) { if (RoomOpener.takeCloseInfo(room.jid)) onBack() }

    // The room list carries only the first members of a big chat: load the rest once.
    val known = shown.members.orEmpty()
    var directory by remember(shown.jid) { mutableStateOf<List<RoomMember>>(emptyList()) }
    var directoryLoading by remember(shown.jid) { mutableStateOf(false) }
    val truncated = shown.type != RoomType.PRIVATE && shown.usersCnt > known.size
    LaunchedEffect(shown.jid, truncated) {
        if (!truncated || directory.isNotEmpty() || flags?.hideMembers == true) return@LaunchedEffect
        directoryLoading = true
        try {
            directory = RoomManagementAPIHelper.getAllMembers(shown.jid.substringBefore('@')) { directory = it }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.w("ChatInfoScreen", "Member directory failed", e)
        } finally {
            directoryLoading = false
        }
    }
    val members = remember(known, directory) { mergeMembers(known, directory) }
    val memberCount = RoomManagementLogic.memberCount(shown, members.size)

    val pickPicture = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            if (RoomPicture.replace(context, uri, shown)) ChatToasts.showKey("toast.roomImageUpdated", isSuccess = true)
            else ChatToasts.showKey("toast.failedToUploadImage", isError = true)
        }
    }

    // Searches this chat's messages; without message search it looks through the members instead.
    val openSearch: (() -> Unit)? = when {
        isMessageSearchEnabled(config) -> ({ searching = true })
        flags?.hideMembers != true -> ({
            tab = InfoTab.MEMBERS
            memberQuery = memberQuery.orEmpty()
        })
        else -> null
    }
    val searchAction = openSearch?.let { ProfileAction(ChatIcons.Search, t("action.search"), onClick = it) }
    val reportAction = ProfileAction(ChatIcons.Report, t("action.report")) { reporting = true }
    val leaveAction = ProfileAction(ChatIcons.Leave, t("action.leave")) { leaving = true }
    val canLeave = RoomManagementLogic.canLeaveRoom(shown.jid, config?.defaultRooms)
    val muted = shown.muted == true
    val muteAction = ProfileAction(
        if (muted) ChatIcons.Bell else ChatIcons.BellOff,
        t(if (muted) "action.unmute" else "action.mute")
    ) { scope.launch { RoomActions.toggleMute(shown.jid) } }

    ProfileScaffold(
        title = title,
        subtitle = if (config?.disableUserCount == true) null else t(
            if (memberCount == 1) "modal.chatProfile.memberCountSingular" else "modal.chatProfile.memberCountPlural",
            mapOf("count" to memberCount)
        ),
        imageUrl = RoomManagementLogic.roomAvatar(shown, myXmpp),
        onBack = onBack,
        modifier = modifier,
        scroll = scroll,
        titleBadge = if (peer != null && peer.xmppUsername.orEmpty().substringBefore('@') in suspended) {
            { SuspendedBadge() }
        } else null,
        actions = buildList {
            if (config?.disableRoomMute != true) add(muteAction)
            searchAction?.let(::add)
            if (canLeave) add(leaveAction)
            if (showReport) add(reportAction)
        },
        menu = { collapsed ->
            if (flags?.disableRoomMenu == true) emptyList() else buildList {
                if (canManageRoom) add(ProfileAction(ChatIcons.Edit, t("action.edit")) { editing = true })
                if (canEditIcon) {
                    add(
                        ProfileAction(ChatIcons.AddPhoto, t(if (hasIcon) "action.changePhoto" else "action.addPhoto")) {
                            pickPicture.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    )
                    if (hasIcon) {
                        add(
                            ProfileAction(ChatIcons.Delete, t("modal.chatProfile.removePhoto")) {
                                scope.launch {
                                    if (!RoomPicture.remove(shown)) ChatToasts.showKey("toast.failedToUpdateChat", isError = true)
                                }
                            }
                        )
                    }
                }
                if (collapsed) {
                    if (config?.disableRoomMute != true) add(muteAction)
                    searchAction?.let(::add)
                    if (canLeave) add(leaveAction)
                }
                if (showReport) add(reportAction)
                if (peer != null && config.isUserBlockEnabled()) {
                    add(ProfileAction(ChatIcons.Block, t("action.block"), destructive = true) { confirmBlock = true })
                }
                if (canManageRoom) {
                    add(ProfileAction(ChatIcons.Delete, t("action.deleteAndLeave"), destructive = true) { confirmDelete = true })
                }
            }
        }
    ) {
        if (flags?.disableDescription != true) {
            ProfileFact(t("modal.chatProfile.description"), shown.description?.takeIf { it.isNotBlank() } ?: "—")
        }
        if (flags?.disableType != true) {
            ProfileFact(
                t("modal.chatProfile.chatType"),
                when (shown.type) {
                    RoomType.PUBLIC -> t("modal.chatProfile.typePublic")
                    RoomType.GROUP -> t("modal.chatProfile.typeGroup")
                    RoomType.PRIVATE -> t("modal.chatProfile.typePrivate")
                    null -> "—"
                }
            )
        }
        ProfileCard {
            val showMembers = flags?.hideMembers != true
            if (showMembers) {
                ProfileTabs(
                    tabs = listOf(
                        InfoTab.MEMBERS to t("modal.chatProfile.membersLabel", mapOf("count" to memberCount)),
                        InfoTab.MEDIA to t("modal.chatProfile.media")
                    ),
                    active = tab,
                    onPick = { tab = it },
                    trailing = {
                        if (tab == InfoTab.MEMBERS && memberQuery == null) {
                            Box(
                                Modifier.padding(bottom = 6.dp).size(32.dp).clickable { memberQuery = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(ChatIcons.Search, t("search.members"), Modifier.size(18.dp), tint = chatPalette().textSecondary)
                            }
                        }
                    }
                )
            } else {
                Text(
                    t("modal.chatProfile.media"),
                    color = chatPalette().textSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
            if (!showMembers || tab == InfoTab.MEDIA) {
                RoomMediaGrid(shown, xmppClient ?: LogoutService.peekXMPPClient())
            } else {
                MemberList(
                    members = members,
                    loadingAll = directoryLoading,
                    query = memberQuery,
                    onQueryChange = { memberQuery = it },
                    onAdd = if (RoomManagementLogic.canManageMembers(shown)) ({ addingMembers = true }) else null,
                    onOpen = if (flags?.disableMemberTap == true || config?.disableProfilesInteractions == true) null
                    else { member -> UserStore.setSelectedUser(userOf(member)) },
                    canRemove = { RoomManagementLogic.canRemoveMember(shown, it, myXmpp) },
                    onRemove = { memberToRemove = it }
                )
            }
        }
    }

    if (searching) {
        MessageSearchDialog(
            currentRoom = shown,
            rooms = rooms,
            myXmppUsername = myXmpp,
            canOpenOtherRooms = false,
            onDismiss = { searching = false },
            onOpenHit = { hit, target ->
                searching = false
                JumpRequestStore.request(
                    roomJid = target.jid,
                    ids = listOf(hit.stanzaId, hit.messageId),
                    createdAt = hit.createdAt,
                    body = hit.body,
                    preview = PendingJumpPreview(target.jid, "", hit.body, hit.createdAt)
                )
                onBack()
            }
        )
    }
    if (editing) EditChatDialog(shown, withDescription = flags?.disableDescription != true) { editing = false }
    if (confirmBlock && peer != null) {
        BlockUserDialog(
            peer = peer.xmppUsername.orEmpty(),
            displayName = RoomManagementLogic.memberName(peer) ?: title,
            roomJidForReport = shown.jid,
            onDismiss = { confirmBlock = false },
            onBlocked = onBack
        )
    }
    if (confirmDelete) {
        ChatConfirmDialog(
            title = t("modal.deleteChat.title"),
            message = null,
            confirmText = t("action.delete"),
            danger = true,
            busy = deleting,
            onConfirm = {
                deleting = true
                scope.launch {
                    val deleted = try {
                        RoomManagementAPIHelper.deleteRoom(shown.jid.substringBefore('@'))
                        true
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        android.util.Log.w("ChatInfoScreen", "Deleting the chat failed", e)
                        false
                    }
                    deleting = false
                    confirmDelete = false
                    if (deleted) {
                        RoomStore.removeRoom(shown.jid)
                        RoomRemoval.notifyRemoved(shown.jid)
                        onBack()
                    } else {
                        ChatToasts.showKey("toast.error", isError = true)
                    }
                }
            },
            onDismiss = { confirmDelete = false }
        )
    }
    if (reporting) ReportRoomDialog(room = shown, onDismiss = { reporting = false })
    if (leaving) LeaveRoomDialog(room = shown, onDismiss = { leaving = false }, onLeft = onBack)
    if (addingMembers) {
        AddMemberDialog(
            room = shown,
            xmppClient = xmppClient,
            onDismiss = { addingMembers = false },
            onResult = { message, ok -> ChatToasts.show(ChatToasts.Toast(message, isError = !ok, isSuccess = ok)) }
        )
    }
    memberToRemove?.let { member ->
        RemoveMemberDialog(
            room = shown,
            xmppUsername = member.xmppUsername.orEmpty(),
            displayName = RoomManagementLogic.memberName(member) ?: member.xmppUsername.orEmpty(),
            onDismiss = { memberToRemove = null },
            onResult = { message, ok ->
                if (ok) directory = directory.filterNot { BlockedUsers.keyOf(it.xmppUsername) == BlockedUsers.keyOf(member.xmppUsername) }
                ChatToasts.show(ChatToasts.Toast(message, isError = !ok, isSuccess = ok))
            }
        )
    }
}

internal fun userOf(member: RoomMember): User = User(
    id = member.id,
    name = RoomManagementLogic.memberName(member),
    firstName = member.firstName,
    lastName = member.lastName,
    profileImage = member.profileImage,
    description = member.description,
    xmppUsername = member.xmppUsername,
    userJID = member.xmppUsername
)

@Composable
private fun MemberList(
    members: List<RoomMember>,
    loadingAll: Boolean,
    query: String?,
    onQueryChange: (String?) -> Unit,
    onAdd: (() -> Unit)?,
    onOpen: ((RoomMember) -> Unit)?,
    canRemove: (RoomMember) -> Boolean,
    onRemove: (RoomMember) -> Unit
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    if (onAdd != null) {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onAdd).padding(bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(ChatIcons.AddNew, null, Modifier.size(24.dp), tint = palette.icon)
            Text(t("modal.chatProfile.addMembers"), color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
        HorizontalDivider(Modifier.padding(bottom = 10.dp), thickness = 0.5.dp, color = palette.border)
    }
    if (query != null) {
        val focus = remember { FocusRequester() }
        LaunchedEffect(Unit) { focus.requestFocus() }
        BackHandler { onQueryChange(null) }
        Row(
            Modifier.fillMaxWidth().padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChatSearchField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = t("search.members"),
                modifier = Modifier.weight(1f),
                fieldModifier = Modifier.focusRequester(focus)
            )
            Box(Modifier.size(32.dp).clickable { onQueryChange(null) }, contentAlignment = Alignment.Center) {
                Icon(ChatIcons.Close, t("action.close"), Modifier.size(18.dp), tint = palette.textSecondary)
            }
        }
    }
    val needle = query.orEmpty().trim().lowercase()
    val matching = remember(members, needle) {
        if (needle.isEmpty()) members
        else members.filter { RoomManagementLogic.memberName(it).orEmpty().lowercase().contains(needle) }
    }
    var visibleCount by remember(needle) { mutableIntStateOf(MEMBER_PAGE_SIZE) }
    if (loadingAll) Note(t("modal.chatProfile.membersLoadingAll"), spinner = true)
    if (matching.isEmpty() && !loadingAll) {
        Note(t(if (members.isEmpty()) "modal.chatProfile.membersUnavailable" else "search.noResults"))
    }
    matching.take(visibleCount).forEachIndexed { index, member ->
        if (index > 0) HorizontalDivider(thickness = 0.5.dp, color = palette.divider)
        MemberRow(member, onOpen, if (canRemove(member)) ({ onRemove(member) }) else null)
    }
    val hidden = matching.size - visibleCount
    if (hidden > 0) {
        Text(
            t("modal.chatProfile.membersShowMore", mapOf("count" to minOf(hidden, MEMBER_PAGE_SIZE))),
            color = palette.text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clickable { visibleCount += MEMBER_PAGE_SIZE }.padding(vertical = 14.dp)
        )
    }
}

@Composable
private fun Note(text: String, spinner: Boolean = false) {
    val palette = chatPalette()
    Row(
        Modifier.fillMaxWidth().padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (spinner) CircularProgressIndicator(Modifier.size(16.dp), color = palette.textSecondary, strokeWidth = 2.dp)
        Text(text, color = palette.textSecondary, fontSize = 14.sp)
    }
}

@Composable
private fun MemberRow(member: RoomMember, onOpen: ((RoomMember) -> Unit)?, onRemove: (() -> Unit)?) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val name = RoomManagementLogic.memberName(member) ?: t("user.unknown")
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onOpen != null) Modifier.clickable { onOpen(member) } else Modifier)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ChatAvatar(name = name, imageUrl = member.profileImage, size = 40.dp)
        Column(Modifier.weight(1f)) {
            Text(
                name,
                color = palette.text,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            member.lastActive?.takeIf { it > 0 }?.let { seconds ->
                Text(
                    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(seconds * 1000)),
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                    maxLines = 1
                )
            }
        }
        val banned = member.banStatus == "banned"
        val role = member.role?.takeIf { it.isNotBlank() && it != "none" && it != "participant" }
        if (banned || role != null) {
            Text(
                if (banned) t("status.banned") else role.orEmpty(),
                color = if (banned) palette.danger else palette.textSecondary,
                fontSize = 13.sp
            )
        }
        if (onRemove != null) {
            Box(Modifier.size(36.dp).clickable(onClick = onRemove), contentAlignment = Alignment.Center) {
                Icon(ChatIcons.Delete, t("message.remove"), Modifier.size(20.dp), tint = palette.danger)
            }
        }
    }
}

/** Name and description of a chat, for its moderators (web F15). */
@Composable
private fun EditChatDialog(room: Room, withDescription: Boolean, onDismiss: () -> Unit) {
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(room.title.ifBlank { room.name }) }
    var description by remember { mutableStateOf(room.description.orEmpty()) }
    var saving by remember { mutableStateOf(false) }
    androidx.compose.ui.window.Dialog(onDismissRequest = { if (!saving) onDismiss() }) {
        ChatDialogCard(radius = 20.dp) {
            Text(t("action.editProfile"), color = chatPalette().text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            ChatTextField(
                value = title,
                onValueChange = { title = it.take(120) },
                label = t("modal.chatProfile.chatName"),
                enabled = !saving,
                modifier = Modifier.padding(top = 16.dp)
            )
            if (withDescription) {
                ChatTextField(
                    value = description,
                    onValueChange = { description = it.take(2000) },
                    label = t("modal.chatProfile.description"),
                    singleLine = false,
                    minHeight = 88.dp,
                    enabled = !saving,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            Row(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ChatButton(
                    t("action.cancel"),
                    onClick = onDismiss,
                    kind = ChatButtonKind.SECONDARY,
                    enabled = !saving,
                    modifier = Modifier.weight(1f)
                )
                ChatButton(
                    t("action.save"),
                    enabled = title.isNotBlank(),
                    busy = saving,
                    onClick = {
                        saving = true
                        scope.launch {
                            val saved = try {
                                RoomManagementAPIHelper.patchRoom(
                                    chatName = room.jid.substringBefore('@'),
                                    title = title.trim(),
                                    description = description.trim().takeIf { withDescription }
                                )
                                true
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                android.util.Log.w("ChatInfoScreen", "Saving the chat failed", e)
                                false
                            }
                            saving = false
                            if (saved) {
                                val now = RoomStore.getRoomByJid(room.jid) ?: room
                                RoomStore.updateRoom(
                                    now.copy(
                                        title = title.trim(),
                                        description = if (withDescription) description.trim() else now.description
                                    )
                                )
                                ChatToasts.showKey("toast.chatInfoUpdated", isSuccess = true)
                                onDismiss()
                            } else {
                                ChatToasts.showKey("toast.failedToUpdateChat", isError = true)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
