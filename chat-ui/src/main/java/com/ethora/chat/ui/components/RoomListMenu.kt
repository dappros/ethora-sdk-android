package com.ethora.chat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.config.LogoutConfig
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.User
import com.ethora.chat.core.search.MessageSearchHit
import com.ethora.chat.core.search.SearchSender
import com.ethora.chat.core.search.key
import com.ethora.chat.core.search.resolveSearchSender
import com.ethora.chat.core.service.LogoutService
import com.ethora.chat.core.store.ChatConnectionStatus
import com.ethora.chat.core.store.ConnectionStore
import com.ethora.chat.core.store.MessageLoader
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.ui.i18n.ChatTranslator
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/** Top bar of the list: optional host menu, title or connection state, own avatar (RN `HeaderRoomList`). */
@Composable
internal fun RoomListHeader(
    config: ChatConfig?,
    user: User?,
    onOpenMenu: () -> Unit,
    onDiscover: () -> Unit
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val headerMenu = config?.headerMenu?.takeIf { config.disableRoomMenu != true }
    val connectionLabel = rememberConnectionLabel(t)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = palette.surface,
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
        shadowElevation = 4.dp
    ) {
        Box(
            Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .fillMaxWidth()
                .height(59.dp)
                .padding(start = 16.dp, end = 16.dp, bottom = 6.dp)
        ) {
            if (headerMenu != null) {
                HeaderIcon(ChatIcons.BurgerMenu, t("header.menu"), Modifier.align(Alignment.CenterStart), headerMenu)
            }
            Box(Modifier.align(Alignment.Center)) {
                when {
                    connectionLabel != null -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(Modifier.size(18.dp), color = palette.textSecondary, strokeWidth = 2.dp)
                        Text(connectionLabel, color = palette.textSecondary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }
                    !config?.headerLogo.isNullOrBlank() -> AsyncImage(
                        model = config?.headerLogo,
                        contentDescription = t("roomList.title"),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(36.dp)
                    )
                    else -> Text(t("roomList.title"), color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                }
            }
            Row(
                Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Hosts that run their own menu get the directory as a button of its own.
                val menuHidden = config?.chatHeaderSettings?.disableMenu == true
                if (config?.disablePublicChatsDirectory != true && (headerMenu != null || menuHidden)) {
                    HeaderIcon(ChatIcons.Discover, t("publicChats.title"), onClick = onDiscover)
                }
                if (!menuHidden) {
                    ChatAvatar(
                        name = user?.fullName.orEmpty(),
                        imageUrl = user?.profileImage,
                        size = 36.dp,
                        modifier = Modifier.testTag(RoomListViewTestTags.MENU_BUTTON),
                        onClick = onOpenMenu
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderIcon(icon: ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.size(40.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, label, Modifier.size(24.dp), tint = chatPalette().icon)
    }
}

/** "Connecting…" until the stream is up, "Updating…" while the rooms load; null when live. */
@Composable
internal fun rememberConnectionLabel(t: ChatTranslator): String? {
    val connection by ConnectionStore.state.collectAsState()
    val roomsLoading by RoomStore.isLoading.collectAsState()
    val syncing by MessageLoader.syncing.collectAsState()
    return when {
        connection.status == ChatConnectionStatus.CONNECTING || connection.status == ChatConnectionStatus.DEGRADED ||
            connection.isRecovering -> t("connection.connecting")
        connection.status == ChatConnectionStatus.ONLINE && (roomsLoading || syncing) ->
            t("connection.updating")
        else -> null
    }
}

private class MenuRow(
    val icon: ImageVector,
    val label: String,
    val tag: String? = null,
    val accent: Boolean = false,
    val onClick: () -> Unit
)

/** The list's bottom sheet (RN `HeaderRoomListMenu`). An action runs after the sheet has closed. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RoomListMenuSheet(
    config: ChatConfig?,
    onDismiss: () -> Unit,
    onNewChat: () -> Unit,
    onProfile: () -> Unit,
    onSettings: () -> Unit,
    onDiscover: () -> Unit,
    onLogout: () -> Unit
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val rows = buildList {
        if (config?.chatHeaderSettings?.disableCreate != true && config?.disableNewChatButton != true) {
            add(MenuRow(ChatIcons.AddNew, t("menu.newChat"), RoomListViewTestTags.CREATE_ROOM_BUTTON, onClick = onNewChat))
        }
        add(MenuRow(ChatIcons.Profile, t("menu.profile"), onClick = onProfile))
        add(MenuRow(ChatIcons.Setting, t("menu.settings"), onClick = onSettings))
        if (config?.disablePublicChatsDirectory != true) {
            add(MenuRow(ChatIcons.Discover, t("publicChats.title"), onClick = onDiscover))
        }
        if (config?.logout?.enabled == true) {
            add(MenuRow(ChatIcons.Logout, config.logout.label ?: t("menu.logout"), accent = true, onClick = onLogout))
        }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheet,
        modifier = Modifier.padding(horizontal = 3.dp),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        containerColor = palette.surface,
        contentColor = palette.text,
        scrimColor = Color.Black.copy(alpha = 0.5f),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 8.dp, bottom = 8.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (palette.dark) palette.border else Color(0xFFC9CBD1))
            )
        }
    ) {
        Column(Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
            rows.forEachIndexed { index, row ->
                val tint = if (row.accent) palette.primary else palette.text
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (row.tag != null) Modifier.testTag(row.tag) else Modifier)
                        .clickable {
                            scope.launch {
                                sheet.hide()
                                onDismiss()
                                row.onClick()
                            }
                        }
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(26.dp), contentAlignment = Alignment.Center) {
                        Icon(row.icon, null, Modifier.size(20.dp), tint = if (row.accent) palette.primary else palette.icon)
                    }
                    Text(
                        row.label,
                        color = tint,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
                if (index < rows.lastIndex) {
                    HorizontalDivider(
                        Modifier.padding(start = 54.dp),
                        thickness = 0.5.dp,
                        color = if (palette.dark) palette.divider else Color(0xFFE4E4E9)
                    )
                }
            }
        }
    }
}

/** Outlives the composable, so a logout that finishes after the screen closed still runs its after-hook. */
private val logoutScope = MainScope()

/** Runs the host's before-hook, then the SDK logout, then the after-hook once the session is gone. */
internal fun runLogout(config: LogoutConfig?) {
    logoutScope.launch {
        val proceed = try {
            config?.onBeforeLogout?.invoke() ?: true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // The host could not finish its own work (RN: the hook threw), so the session stays.
            android.util.Log.w("EthoraLogout", "onBeforeLogout failed, logout cancelled", e)
            false
        }
        if (proceed) LogoutService.performLogout(onComplete = { afterLogout(config) })
    }
}

internal fun afterLogout(config: LogoutConfig?) {
    logoutScope.launch {
        try {
            config?.onAfterLogout?.invoke()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.w("EthoraLogout", "onAfterLogout failed", e)
        }
    }
}

/** Asks before signing out, unless `logout.confirm` is off. */
@Composable
internal fun LogoutConfirm(config: LogoutConfig?, onDismiss: () -> Unit) {
    val t = rememberChatTranslator()
    if (config?.confirm == false) {
        LaunchedEffect(Unit) {
            onDismiss()
            runLogout(config)
        }
        return
    }
    ChatConfirmDialog(
        title = config?.confirmTitle ?: config?.label ?: t("menu.logout"),
        message = config?.confirmMessage ?: t("menu.logoutConfirm"),
        confirmText = config?.confirmButton ?: config?.label ?: t("menu.logout"),
        cancelText = config?.cancelButton,
        danger = true,
        onConfirm = {
            onDismiss()
            runLogout(config)
        },
        onDismiss = onDismiss
    )
}

/** Message hits under the matching chats: count, rows, "Show more", and the loading, empty and error notes. */
internal fun LazyListScope.messageMatches(
    query: String,
    state: MessageSearchController.State,
    controller: MessageSearchController,
    rooms: List<Room>,
    names: SenderNames,
    me: String?,
    noChats: Boolean,
    t: ChatTranslator,
    onOpen: (MessageSearchHit, Room) -> Unit
) {
    val loading = state.status == MessageSearchController.Status.LOADING
    val empty = state.status == MessageSearchController.Status.DONE && state.items.isEmpty()
    // With chats already listed, "no messages found" would only be noise.
    if (state.status == MessageSearchController.Status.IDLE || (empty && !noChats)) return
    item(key = "message-matches-title") {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(t("search.messages.title"), color = chatPalette().text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            if (state.items.isNotEmpty()) {
                Text(
                    t("search.messages.count", mapOf("count" to state.total)),
                    color = chatPalette().textSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
    items(state.items, key = { "hit-${it.key()}" }) { hit ->
        val room = messageHitRoom(hit, rooms)
        val sender = when (val who = resolveSearchSender(hit, names.byUserId, names.byLocalPart, me)) {
            SearchSender.Self -> t("search.messages.you")
            is SearchSender.Named -> who.name
            SearchSender.Unknown -> t("search.messages.someone")
        }
        MessageHitRow(
            hit = hit,
            query = query,
            headline = "${room?.title?.ifBlank { null } ?: t("search.messages.chat")} · $sender",
            enabled = room != null,
            onClick = { room?.let { onOpen(hit, it) } }
        )
    }
    item(key = "message-matches-end") {
        val palette = chatPalette()
        Column(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when {
                loading -> Text(t("search.messages.searching"), color = palette.textMuted, fontSize = 14.sp)
                state.status == MessageSearchController.Status.ERROR -> {
                    Text(t("search.messages.error"), color = palette.danger, fontSize = 14.sp)
                    PillButton(t("search.messages.retry"), onClick = controller::retry)
                }
                empty -> Text(t("search.messages.empty"), color = palette.textMuted, fontSize = 14.sp)
                state.hasMore -> {
                    val busy = state.status == MessageSearchController.Status.LOADING_MORE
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

/** Small bordered pill (RN `SecondaryPillButton`), or a filled one when [filled]. */
@Composable
internal fun PillButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    filled: Boolean = false,
    muted: Boolean = false,
    onClick: () -> Unit
) {
    val palette = chatPalette()
    val color = when {
        filled -> palette.textOnPrimary
        muted || !enabled -> palette.textSecondary
        else -> palette.primary
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = CircleShape,
        color = if (filled) palette.primary else Color.Transparent,
        border = if (filled) null else androidx.compose.foundation.BorderStroke(1.dp, if (muted) palette.textSecondary else palette.border)
    ) {
        Box(Modifier.heightIn(min = 32.dp).padding(horizontal = 14.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
            Text(text, color = color, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    }
}
