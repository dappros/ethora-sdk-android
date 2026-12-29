package com.ethora.chat.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.config.isUserBlockEnabled
import com.ethora.chat.core.i18n.shouldShowLanguageSelector
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.store.RoomManagementLogic
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.SenderDirectory
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.core.xmpp.XMPPClient
import com.ethora.chat.ui.call.CallHeaderButtons
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.LocalChatThemeOverrides
import com.ethora.chat.ui.styling.chatPalette

/**
 * Header of a conversation (RN `ChatHeader`): back or the host's menu, picture, name and a line
 * with the connection state, who is typing or the member count, then the action icons.
 */
@Composable
internal fun ChatRoomHeader(
    room: Room,
    config: ChatConfig?,
    xmppClient: XMPPClient?,
    composingUsers: List<String>,
    /** Null hides the arrow. */
    onBack: (() -> Unit)?,
    /** Null when the chat info cannot be opened from here. */
    onOpenInfo: (() -> Unit)?,
    /** Null hides the search icon. */
    onSearch: (() -> Unit)?,
    callsAllowed: Boolean,
    onOpenRoom: ((Room) -> Unit)?,
    onLeft: () -> Unit
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val title = config?.chatHeaderSettings?.roomTitleOverrides
        ?.let { it[room.jid] ?: it[room.jid.substringBefore('@')] }
        ?: room.title.ifBlank { room.name }
    Surface(
        color = LocalChatThemeOverrides.current.headerBackground ?: palette.surface,
        contentColor = palette.text,
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
        shadowElevation = 4.dp
    ) {
        Row(
            Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val hostMenu = config?.headerChatMenu
            if (hostMenu != null) {
                HeaderIconButton(ChatIcons.BurgerMenu, t("header.menu"), onClick = hostMenu)
            } else if (onBack != null) {
                HeaderIconButton(ChatIcons.Back, t("header.action.back"), palette.textSecondary, onBack)
            }
            if (config?.chatHeaderBurgerMenu == true && onOpenRoom != null) RoomSwitcher(room, onOpenRoom)
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .then(if (onOpenInfo != null) Modifier.clickable(onClickLabel = t("header.chatMenu"), onClick = onOpenInfo) else Modifier)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChatAvatar(
                    name = title,
                    imageUrl = RoomManagementLogic.roomAvatar(room, UserStore.currentUser.value?.xmppUsername),
                    size = 40.dp
                )
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            title, color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false)
                        )
                        if (room.e2ee == true) {
                            Icon(ChatIcons.Lock, t("e2ee.roomEncrypted"), Modifier.size(15.dp), tint = palette.textSecondary)
                        }
                    }
                    HeaderSubtitle(room, composingUsers, showCount = config?.disableUserCount != true)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                if (onSearch != null) HeaderIconButton(ChatIcons.Search, t("search.messages.title"), onClick = onSearch)
                if (shouldShowLanguageSelector(config?.translates)) LanguageSelectorButton()
                if (callsAllowed) CallHeaderButtons(room = room, xmppClient = xmppClient, videoCalls = config?.videoCalls)
                if (config?.disableChatInfo?.disableRoomMenu != true && config?.disableRoomMenu != true) {
                    RoomMenu(room, config, onLeft)
                }
            }
        }
    }
}

@Composable
private fun HeaderSubtitle(room: Room, composingUsers: List<String>, showCount: Boolean) {
    val t = rememberChatTranslator()
    val connection = rememberConnectionLabel(t)
    val count = maxOf(room.usersCnt, room.members?.size ?: 0)
    val text = when {
        connection != null -> connection
        composingUsers.isNotEmpty() -> return TypingIndicator(composingUsers)
        showCount -> t(if (count == 1) "header.userCountSingular" else "header.userCountPlural", mapOf("count" to count))
        else -> return
    }
    Text(
        text, color = chatPalette().textSecondary, fontSize = 14.sp, lineHeight = 18.sp,
        maxLines = 1, overflow = TextOverflow.Ellipsis
    )
}

@Composable
internal fun HeaderIconButton(icon: ImageVector, label: String, tint: Color = chatPalette().icon, onClick: () -> Unit) {
    Box(Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onClick), Alignment.Center) {
        Icon(icon, label, Modifier.size(24.dp), tint = tint)
    }
}

/** `chatHeaderBurgerMenu`: the other chats, one tap away, for hosts that show no room list. */
@Composable
private fun RoomSwitcher(current: Room, onOpenRoom: (Room) -> Unit) {
    val palette = chatPalette()
    val rooms by RoomStore.rooms.collectAsState()
    var open by remember { mutableStateOf(false) }
    Box {
        HeaderIconButton(ChatIcons.BurgerMenu, rememberChatTranslator()("roomList.title")) { open = true }
        DropdownMenu(open, onDismissRequest = { open = false }, containerColor = palette.surface) {
            rooms.forEach { room ->
                DropdownMenuItem(
                    text = {
                        Text(
                            room.title.ifBlank { room.name },
                            color = if (room.jid == current.jid) palette.primary else palette.text,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    },
                    onClick = {
                        open = false
                        if (room.jid != current.jid) onOpenRoom(room)
                    }
                )
            }
        }
    }
}

/** The three dots: report, block, leave (RN `RoomMenu`). Nothing to offer, no button. */
@Composable
private fun RoomMenu(room: Room, config: ChatConfig?, onLeft: () -> Unit) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val peer = remember(room.members, room.type) {
        RoomManagementLogic.privatePeer(room, UserStore.currentUser.value?.xmppUsername)
    }?.takeIf { config.isUserBlockEnabled() }
    var open by remember { mutableStateOf(false) }
    var dialog by remember { mutableStateOf<String?>(null) }
    val items = buildList {
        if (RoomManagementLogic.showReport(room, config)) add(Triple("report", t("action.report"), ChatIcons.Report))
        if (peer != null) add(Triple("block", t("action.block"), ChatIcons.Block))
        if (RoomManagementLogic.canLeaveRoom(room.jid, config?.defaultRooms)) {
            add(Triple("leave", t("action.leave"), ChatIcons.Leave))
        }
    }
    if (items.isEmpty()) return
    Box {
        HeaderIconButton(ChatIcons.More, t("header.chatMenu")) { open = true }
        DropdownMenu(open, onDismissRequest = { open = false }, containerColor = palette.surface, shape = RoundedCornerShape(12.dp)) {
            items.forEach { (id, label, icon) ->
                DropdownMenuItem(
                    text = { Text(label, color = palette.danger, fontSize = 16.sp) },
                    leadingIcon = { Icon(icon, null, Modifier.size(20.dp), tint = palette.danger) },
                    onClick = {
                        open = false
                        dialog = id
                    }
                )
            }
        }
    }
    val close = { dialog = null }
    when (dialog) {
        "report" -> ReportRoomDialog(room, onDismiss = close)
        "leave" -> LeaveRoomDialog(room, onDismiss = close, onLeft = onLeft)
        "block" -> peer?.xmppUsername?.let { username ->
            val people by SenderDirectory.people.collectAsState()
            BlockUserDialog(
                peer = username,
                displayName = people[SenderDirectory.keyOf(username)]?.name ?: room.title,
                roomJidForReport = room.jid,
                onDismiss = close,
                onBlocked = onLeft
            )
        }
    }
}
