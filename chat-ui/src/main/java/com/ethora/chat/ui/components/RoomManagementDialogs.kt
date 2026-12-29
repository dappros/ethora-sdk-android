package com.ethora.chat.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.createRoomFromApi
import com.ethora.chat.core.networking.PublicChat
import com.ethora.chat.core.networking.RoomManagementAPIHelper
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.ChatToasts
import com.ethora.chat.core.store.RoomActions
import com.ethora.chat.core.store.RoomManagementLogic
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.core.xmpp.XMPPClient
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Public chats directory (web `PublicChatsModal`): GET /v1/chats/public, filter, paging and
 * Join / Open. Joining a chat the user is not in fetches the room by name, adds it to the
 * room list and opens it; the room screen joins it over XMPP like it does for a shared link.
 */
@Composable
fun PublicChatsDialog(
    onDismiss: () -> Unit,
    onOpenRoom: (Room) -> Unit
) {
    val t = rememberChatTranslator()
    val palette = chatPalette()
    val scope = rememberCoroutineScope()
    val rooms by RoomStore.rooms.collectAsState()
    val joined = remember(rooms) { RoomManagementLogic.joinedNames(rooms) }

    var items by remember { mutableStateOf<List<PublicChat>>(emptyList()) }
    var total by remember { mutableIntStateOf(0) }
    var nextOffset by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf(DirectoryStatus.LOADING) }
    var filter by remember { mutableStateOf("") }
    var opening by remember { mutableStateOf<String?>(null) }

    fun load(offset: Int) {
        status = if (offset == 0) DirectoryStatus.LOADING else DirectoryStatus.LOADING_MORE
        scope.launch {
            try {
                val page = RoomManagementAPIHelper.getPublicChats(offset = offset)
                items = RoomManagementLogic.mergePublicChats(items, page, offset)
                total = page.total
                nextOffset = page.nextOffset
                status = DirectoryStatus.DONE
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                status = DirectoryStatus.ERROR
            }
        }
    }
    LaunchedEffect(Unit) { load(0) }

    val visible = remember(items, filter) { RoomManagementLogic.filterPublicChats(items, filter) }
    val hasMore = RoomManagementLogic.hasMorePublicChats(nextOffset, total)

    fun open(chat: PublicChat) {
        if (opening != null) return
        val existing = rooms.firstOrNull { it.jid.substringBefore("@") == chat.name }
        if (existing != null) {
            RoomStore.setCurrentRoom(existing)
            onOpenRoom(existing)
            onDismiss()
            return
        }
        opening = chat.name
        scope.launch {
            try {
                val api = RoomManagementAPIHelper.getRoomByName(chat.name)
                val room = createRoomFromApi(api, ChatStore.getEffectiveConference())
                RoomStore.upsertRoom(room)
                RoomStore.setCurrentRoom(room)
                onOpenRoom(room)
                onDismiss()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                status = DirectoryStatus.ERROR
            } finally {
                opening = null
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Column(Modifier.fillMaxSize().background(palette.surface).navigationBarsPadding()) {
            ChatPageHeader(title = t("publicChats.title"), onBack = onDismiss)
            ChatSearchField(
                value = filter,
                onValueChange = { filter = it },
                placeholder = t("publicChats.filter"),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
            when {
                status == DirectoryStatus.LOADING -> CenteredHint {
                    CircularProgressIndicator(color = palette.primary)
                    Text(t("publicChats.loading"), color = palette.textSecondary)
                }
                status == DirectoryStatus.ERROR && items.isEmpty() -> CenteredHint {
                    Text(t("publicChats.error"), color = palette.danger)
                    PillButton(t("search.messages.retry")) { load(0) }
                }
                visible.isEmpty() -> CenteredHint {
                    Text(
                        if (filter.isNotBlank() && hasMore) t("publicChats.emptyFilterMore") else t("publicChats.empty"),
                        color = palette.textSecondary
                    )
                    if (hasMore) {
                        PillButton(t("search.messages.loadMore"), enabled = status != DirectoryStatus.LOADING_MORE) { load(nextOffset) }
                    }
                }
                else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(visible, key = { it.name }) { chat ->
                        PublicChatRow(
                            chat = chat,
                            joined = chat.name in joined,
                            busy = opening == chat.name,
                            onClick = { open(chat) }
                        )
                    }
                    if (hasMore || status == DirectoryStatus.ERROR) {
                        item {
                            Column(
                                Modifier.fillMaxWidth().padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (status == DirectoryStatus.ERROR) Text(t("publicChats.error"), color = palette.danger, fontSize = 14.sp)
                                val busy = status == DirectoryStatus.LOADING_MORE
                                PillButton(
                                    t(
                                        when {
                                            busy -> "search.messages.searching"
                                            status == DirectoryStatus.ERROR -> "search.messages.retry"
                                            else -> "search.messages.loadMore"
                                        }
                                    ),
                                    enabled = !busy
                                ) { load(nextOffset) }
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class DirectoryStatus { LOADING, LOADING_MORE, DONE, ERROR }

@Composable
private fun CenteredHint(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) { content() }
}

@Composable
private fun PublicChatRow(chat: PublicChat, joined: Boolean, busy: Boolean, onClick: () -> Unit) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val title = chat.title.ifBlank { t("search.messages.chat") }
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ChatAvatar(name = title, imageUrl = chat.picture, size = 44.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                color = palette.text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (chat.description.isNotBlank()) {
                Text(
                    chat.description,
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (busy) {
            CircularProgressIndicator(Modifier.padding(horizontal = 14.dp), color = palette.primary, strokeWidth = 2.dp)
        } else {
            PillButton(t(if (joined) "publicChats.open" else "publicChats.join"), filled = !joined, muted = joined, onClick = onClick)
        }
    }
}

/**
 * Report a chat (web `ModalReportChat`): pick a category; `Other` asks for details. The
 * category id sent to the API is the English one. The result is told in a toast.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportRoomDialog(
    room: Room,
    onDismiss: () -> Unit,
    onResult: (success: Boolean) -> Unit = {}
) {
    val t = rememberChatTranslator()
    val palette = chatPalette()
    val scope = rememberCoroutineScope()
    var category by remember { mutableStateOf<RoomManagementLogic.ReportCategory?>(null) }
    var text by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = { if (!sending) onDismiss() }) {
        ChatDialogCard {
            Text(t("modal.report.chatTitle"), color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            FlowRow(
                modifier = Modifier.padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (RoomManagementLogic.REPORT_CATEGORIES + RoomManagementLogic.OTHER_CATEGORY).forEach { option ->
                    val picked = category?.id == option.id
                    Text(
                        t(option.labelKey),
                        color = if (picked) palette.textOnPrimary else palette.text,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (picked) palette.primary else palette.surfaceSecondary)
                            .border(1.dp, if (picked) palette.primary else palette.border, CircleShape)
                            .selectable(selected = picked, enabled = !sending, role = Role.RadioButton) { category = option }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
            if (category?.id == RoomManagementLogic.OTHER_CATEGORY.id) {
                ChatTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = t("field.additionalDetails"),
                    singleLine = false,
                    minHeight = 80.dp,
                    enabled = !sending,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
            Row(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ChatButton(
                    t("action.cancel"),
                    onClick = onDismiss,
                    kind = ChatButtonKind.SECONDARY,
                    enabled = !sending,
                    modifier = Modifier.weight(1f)
                )
                ChatButton(
                    t("action.send"),
                    enabled = RoomManagementLogic.canSubmitReport(category, text),
                    busy = sending,
                    onClick = {
                        val chosen = category ?: return@ChatButton
                        sending = true
                        scope.launch {
                            val ok = try {
                                val already = RoomManagementAPIHelper.reportRoom(
                                    chatName = room.jid.substringBefore("@"),
                                    category = chosen.api,
                                    text = RoomManagementLogic.reportText(chosen, text)
                                )
                                if (already) ChatToasts.showKey("toast.reportAlreadySent")
                                else ChatToasts.showKey("toast.reportSent", isSuccess = true)
                                true
                            } catch (e: CancellationException) {
                                throw e
                            } catch (_: Exception) {
                                ChatToasts.showKey("toast.reportFailed", isError = true)
                                false
                            }
                            sending = false
                            onResult(ok)
                            if (ok) onDismiss()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Asks, then leaves the chat (RN `LeaveChatModal`). Stays open while the server answers. */
@Composable
internal fun LeaveRoomDialog(room: Room, onDismiss: () -> Unit, onLeft: () -> Unit = {}) {
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    var leaving by remember { mutableStateOf(false) }
    val name = room.title.ifBlank { room.name }
    ChatConfirmDialog(
        title = t("modal.leaveChat.title"),
        message = t("modal.leaveChat.descriptionNamed", mapOf("name" to name)),
        confirmText = t("action.leave"),
        danger = true,
        busy = leaving,
        header = {
            ChatAvatar(
                name = name,
                imageUrl = RoomManagementLogic.roomAvatar(room, UserStore.currentUser.value?.xmppUsername),
                size = 40.dp
            )
        },
        onConfirm = {
            leaving = true
            scope.launch {
                val left = RoomActions.leave(room.jid)
                leaving = false
                onDismiss()
                if (left) onLeft() else ChatToasts.showKey("toast.leaveFailed", isError = true)
            }
        },
        onDismiss = onDismiss
    )
}

/**
 * Add people to a chat: pick them from the people the app knows, or type a user id. POST the
 * membership, send the XMPP invites, then reload the room so the member list is current.
 */
@Composable
fun AddMemberDialog(
    room: Room,
    xmppClient: XMPPClient?,
    onDismiss: () -> Unit,
    onResult: (message: String, success: Boolean) -> Unit
) {
    val t = rememberChatTranslator()
    val palette = chatPalette()
    val scope = rememberCoroutineScope()
    val rooms by RoomStore.rooms.collectAsState()
    var picked by remember { mutableStateOf<Set<String>>(emptySet()) }
    var userId by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    val people = remember(rooms, room.members) {
        knownPeople(
            rooms,
            UserStore.currentUser.value?.xmppUsername,
            exclude = room.members.orEmpty().mapNotNull { it.xmppUsername?.substringBefore('@') }.toSet()
        )
    }
    val targets = (picked + listOfNotNull(RoomManagementLogic.normalizeMemberInput(userId))).toList()

    Dialog(onDismissRequest = { if (!sending) onDismiss() }) {
        ChatDialogCard(radius = 20.dp) {
            Text(t("modal.addMembers.title"), color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            if (people.isNotEmpty()) {
                MemberPicker(
                    people = people,
                    selected = picked,
                    onToggle = { picked = if (it in picked) picked - it else picked + it },
                    modifier = Modifier.padding(top = 16.dp),
                    maxListHeight = 260.dp
                )
            }
            ChatTextField(
                value = userId,
                onValueChange = { userId = it },
                placeholder = t("modal.addMembers.userIdPlaceholder"),
                enabled = !sending,
                modifier = Modifier.padding(top = 16.dp)
            )
            Row(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ChatButton(
                    t("action.cancel"),
                    onClick = onDismiss,
                    kind = ChatButtonKind.SECONDARY,
                    enabled = !sending,
                    modifier = Modifier.weight(1f)
                )
                ChatButton(
                    t("action.add"),
                    enabled = targets.isNotEmpty(),
                    busy = sending,
                    onClick = {
                        sending = true
                        scope.launch {
                            val ok = try {
                                RoomManagementAPIHelper.addMembers(room.jid.substringBefore("@"), targets)
                                targets.forEach { xmppClient?.inviteUser(it, room.jid) }
                                true
                            } catch (e: CancellationException) {
                                throw e
                            } catch (_: Exception) {
                                false
                            }
                            // The people are in: a failed reload only leaves the list a little old.
                            if (ok) refreshRoomQuietly(room)
                            sending = false
                            onResult(
                                when {
                                    !ok -> t("toast.failedToAddUser")
                                    targets.size > 1 -> t("toast.usersAddedSuccess")
                                    else -> {
                                        val name = people.firstOrNull { it.xmppUsername == targets[0] }?.let(RoomManagementLogic::memberName)
                                        t("toast.userAddedToRoom", mapOf("userName" to (name ?: targets[0])))
                                    }
                                },
                                ok
                            )
                            if (ok) onDismiss()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Confirm and remove a member from a chat (moderators only). */
@Composable
fun RemoveMemberDialog(
    room: Room,
    xmppUsername: String,
    displayName: String,
    onDismiss: () -> Unit,
    onResult: (message: String, success: Boolean) -> Unit
) {
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    var sending by remember { mutableStateOf(false) }
    ChatConfirmDialog(
        title = displayName,
        message = t("modal.chatProfile.removeMember"),
        confirmText = t("message.remove"),
        danger = true,
        busy = sending,
        header = { ChatAvatar(name = displayName, imageUrl = null, size = 40.dp) },
        onConfirm = {
            sending = true
            scope.launch {
                val ok = try {
                    RoomManagementAPIHelper.removeMembers(room.jid.substringBefore("@"), listOf(xmppUsername))
                    true
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    false
                }
                if (ok) refreshRoomQuietly(room)
                sending = false
                onResult(
                    if (ok) t("toast.userRemovedFromRoom", mapOf("userId" to displayName)) else t("toast.failedToDeleteUser"),
                    ok
                )
                onDismiss()
            }
        },
        onDismiss = onDismiss
    )
}

private suspend fun refreshRoomQuietly(room: Room) {
    try {
        refreshRoom(room)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        android.util.Log.w("RoomManagement", "Room reload failed", e)
    }
}

/** Reloads [room] from the API and stores it, so members and counts are current. */
private suspend fun refreshRoom(room: Room) {
    val api = RoomManagementAPIHelper.getRoomByName(room.jid.substringBefore("@"))
    val fresh = createRoomFromApi(api, ChatStore.getEffectiveConference())
    val now = RoomStore.getRoomByJid(room.jid) ?: room
    RoomStore.updateRoom(now.copy(members = fresh.members ?: now.members, usersCnt = fresh.usersCnt, role = fresh.role ?: now.role))
}
