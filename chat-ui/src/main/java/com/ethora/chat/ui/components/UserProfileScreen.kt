package com.ethora.chat.ui.components

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ethora.chat.core.call.CallPhase
import com.ethora.chat.core.call.CallService
import com.ethora.chat.core.call.CallStore
import com.ethora.chat.core.config.isUserBlockEnabled
import com.ethora.chat.core.i18n.canonicalLocale
import com.ethora.chat.core.i18n.chatLanguageChoices
import com.ethora.chat.core.i18n.isLanguageSelected
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomType
import com.ethora.chat.core.models.User
import com.ethora.chat.core.models.createRoomFromApi
import com.ethora.chat.core.networking.AccountFile
import com.ethora.chat.core.networking.AccountService
import com.ethora.chat.core.networking.RoomsAPIHelper
import com.ethora.chat.core.store.BlockedUsers
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.ChatToasts
import com.ethora.chat.core.store.ReaderLanguageStore
import com.ethora.chat.core.store.RoomManagementLogic
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.SuspendedPeers
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.File
import java.util.Date

private enum class OwnTab { LANGUAGE, MEDIA, DOCUMENTS }
private enum class OwnPage { SETTINGS, EDIT }

/** Text shared from a profile: the name, and the id under it. */
internal fun profileShareText(name: String, id: String?): String =
    listOf(name, id.orEmpty()).filter { it.isNotBlank() }.joinToString("\n")

/**
 * A person's profile (RN `UserProfileModal`). For the signed-in user it offers account, edit and
 * their files; for anyone else message, calls, share and block.
 *
 * [onCreateChat] gets the 1:1 chat to show, new or existing.
 */
@Composable
fun UserProfileScreen(
    user: User,
    onBack: () -> Unit,
    onCreateChat: (Room) -> Unit,
    modifier: Modifier = Modifier
) {
    val me by UserStore.currentUser.collectAsState()
    val self = me
    BackHandler(onBack = onBack)
    if (self != null && BlockedUsers.keyOf(user.xmppUsername ?: user.id) == BlockedUsers.keyOf(self.xmppUsername)) {
        OwnProfile(self, onBack, modifier)
    } else {
        PeerProfile(user, onBack, onCreateChat, modifier)
    }
}

@Composable
private fun rememberShareProfile(user: User): () -> Unit {
    val context = LocalContext.current
    return {
        val send = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, profileShareText(user.fullName, user.xmppUsername ?: user.id))
        context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

@Composable
private fun AboutCard(user: User) {
    val t = rememberChatTranslator()
    ProfileFact(
        t("modal.profile.about"),
        user.description?.takeIf { it.length > 4 } ?: t("modal.profile.noDescription")
    )
}

@Composable
private fun rememberCopyUserId(user: User): ProfileAction {
    val clipboard = LocalClipboardManager.current
    return ProfileAction(ChatIcons.Copy, rememberChatTranslator()("action.copyUserId")) {
        clipboard.setText(AnnotatedString(user.xmppUsername ?: user.id))
    }
}

@Composable
private fun PeerProfile(user: User, onBack: () -> Unit, onCreateChat: (Room) -> Unit, modifier: Modifier) {
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    val config by ChatStore.config.collectAsState()
    val suspendedPeers by SuspendedPeers.suspended.collectAsState()
    val blockedIds by BlockedUsers.ids.collectAsState()
    val call by CallStore.state.collectAsState()
    val target = user.xmppUsername ?: user.id
    val peerName = target.substringBefore('@')
    val suspended = peerName in suspendedPeers
    var opening by remember { mutableStateOf(false) }
    var unblocking by remember { mutableStateOf(false) }
    var confirmBlock by remember { mutableStateOf(false) }
    LaunchedEffect(peerName) { SuspendedPeers.watch(listOf(peerName)) }

    /** Opens the 1:1 chat with this person, creating it when there is none, then runs [then]. */
    fun openChat(e2ee: Boolean, then: (Room) -> Unit = {}) {
        if (opening) return
        opening = true
        scope.launch {
            try {
                val existing = RoomManagementLogic.privateRoomWith(RoomStore.rooms.value, target, e2ee)
                val room = existing ?: run {
                    ChatToasts.showKey("toast.roomCreating", titleKey = "toast.roomCreationTitle")
                    val api = RoomsAPIHelper.createPrivateRoom(username = target, e2ee = e2ee)
                    val created = createRoomFromApi(api, ChatStore.getEffectiveConference(), usersArrayLength = 2)
                    if (RoomStore.getRoomByJid(created.jid) == null) RoomStore.addRoom(created)
                    RoomStore.getRoomByJid(created.jid) ?: created
                }
                if (RoomStore.currentRoom.value?.jid == room.jid) {
                    // Already in that chat: only the profile pages above it have to go.
                    RoomOpener.closeInfo(room.jid)
                    onBack()
                } else {
                    RoomStore.setCurrentRoom(room)
                    onCreateChat(room)
                    RoomOpener.open(room)
                }
                then(room)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("UserProfileScreen", "Failed to open the private chat", e)
                ChatToasts.showKey("toast.failedToCreateRoom", isError = true)
            } finally {
                opening = false
            }
        }
    }

    fun dial(video: Boolean) = openChat(e2ee = false) { CallService.startCallFromProfile(it.jid, video) }

    val blocked = config.isUserBlockEnabled() && BlockedUsers.keyOf(peerName) in blockedIds
    val callRoom = remember { Room(id = "", jid = "", name = "", title = "", type = RoomType.PRIVATE) }
    val canCall = !suspended && !blocked && call.phase == CallPhase.IDLE && CallService.canCall(callRoom, config?.videoCalls)
    val audioCalls = canCall && CallService.canPlaceAudioCall(callRoom, config?.videoCalls)
    val share = rememberShareProfile(user)
    val copyId = rememberCopyUserId(user)
    val actions = buildList {
        // A suspended account cannot be messaged.
        if (config?.hideMemberSendMessageAction != true && !suspended) {
            add(ProfileAction(ChatIcons.Chat, t("action.message")) { openChat(e2ee = false) })
            if (config?.e2ee?.enabled == true) {
                add(ProfileAction(ChatIcons.Lock, t("action.encryptedMessage")) { openChat(e2ee = true) })
            }
        }
        if (canCall) {
            add(ProfileAction(ChatIcons.VideoCall, t(if (audioCalls) "action.videoCall" else "action.call")) { dial(video = true) })
        }
        if (audioCalls) add(ProfileAction(ChatIcons.AudioCall, t("action.audioCall")) { dial(video = false) })
        add(ProfileAction(ChatIcons.Share, t("action.share"), onClick = share))
        if (config.isUserBlockEnabled() && peerName.isNotEmpty()) {
            add(
                ProfileAction(ChatIcons.Block, t(if (blocked) "action.unblock" else "action.block"), destructive = !blocked) {
                    if (!blocked) confirmBlock = true
                    else if (!unblocking) {
                        unblocking = true
                        scope.launch {
                            if (!BlockedUsers.unblock(target)) ChatToasts.showKey("toast.unblockFailed", isError = true)
                            unblocking = false
                        }
                    }
                }
            )
        }
    }

    ProfileScaffold(
        title = user.fullName.ifBlank { t("user.unknown") },
        imageUrl = user.profileImage,
        onBack = onBack,
        modifier = modifier,
        titleBadge = if (suspended) ({ SuspendedBadge() }) else null,
        actions = actions,
        menu = { collapsed -> if (collapsed) actions + copyId else listOf(copyId) }
    ) {
        AboutCard(user)
        if (config?.e2ee?.enabled == true) EncryptionCard(target)
    }
    if (confirmBlock) {
        BlockUserDialog(
            peer = target,
            displayName = user.fullName,
            roomJidForReport = RoomStore.currentRoom.value?.jid,
            onDismiss = { confirmBlock = false },
            onBlocked = onBack
        )
    }
}

@Composable
private fun OwnProfile(user: User, onBack: () -> Unit, modifier: Modifier) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    val config by ChatStore.config.collectAsState()
    val chatLanguage by ReaderLanguageStore.chatLanguage.collectAsState()
    var page by remember { mutableStateOf<OwnPage?>(null) }
    var confirmLogout by remember { mutableStateOf(false) }
    var files by remember { mutableStateOf<List<AccountFile>?>(null) }
    var picked by remember { mutableStateOf<OwnTab?>(null) }
    var opened by remember { mutableStateOf<Message?>(null) }

    LaunchedEffect(user.id) {
        files = AccountService.listFiles().getOrElse {
            android.util.Log.w("UserProfileScreen", "Could not load the account's files", it)
            emptyList()
        }
    }
    val asMessages = remember(files) {
        files.orEmpty().map { file ->
            Message(
                id = file.url,
                user = user,
                date = Date(0),
                body = "",
                roomJid = "",
                location = file.url,
                locationPreview = file.previewUrl,
                mimetype = file.mimetype,
                originalName = file.name
            )
        }
    }
    val (media, documents) = remember(asMessages) {
        asMessages.partition { it.mimetype.orEmpty().let { type -> type.startsWith("image/") || type.startsWith("video/") } }
    }
    val languages = chatLanguageChoices(config?.settings?.languages?.chatLanguages, config?.translates?.languages)
    val tabs = buildList {
        if (config?.translates?.enabled == true && languages.isNotEmpty()) add(OwnTab.LANGUAGE)
        if (media.isNotEmpty()) add(OwnTab.MEDIA)
        if (documents.isNotEmpty()) add(OwnTab.DOCUMENTS)
    }
    val tab = picked?.takeIf { it in tabs } ?: tabs.firstOrNull()

    val share = rememberShareProfile(user)
    val copyId = rememberCopyUserId(user)
    val actions = buildList {
        add(ProfileAction(ChatIcons.Profile, t("action.account")) { page = OwnPage.SETTINGS })
        add(ProfileAction(ChatIcons.Share, t("action.share"), onClick = share))
        add(ProfileAction(ChatIcons.Edit, t("action.edit")) { page = OwnPage.EDIT })
        if (config?.logout?.enabled == true) {
            add(ProfileAction(ChatIcons.Logout, t("action.logOut"), destructive = true) { confirmLogout = true })
        }
    }

    Box(modifier.fillMaxSize()) {
        ProfileScaffold(
            title = user.fullName.ifBlank { t("modal.profile.title") },
            imageUrl = user.profileImage,
            onBack = onBack,
            actions = actions,
            menu = { collapsed -> if (collapsed) actions + copyId else listOf(copyId) }
        ) {
            AboutCard(user)
            if (tab != null) {
                ProfileCard {
                    ProfileTabs(
                        tabs = tabs.map {
                            it to t(
                                when (it) {
                                    OwnTab.LANGUAGE -> "modal.profile.language"
                                    OwnTab.MEDIA -> "modal.profile.media"
                                    OwnTab.DOCUMENTS -> "modal.profile.documents"
                                }
                            )
                        },
                        active = tab,
                        onPick = { picked = it },
                        badge = {
                            when (it) {
                                OwnTab.LANGUAGE -> 0
                                OwnTab.MEDIA -> media.size
                                OwnTab.DOCUMENTS -> documents.size
                            }
                        }
                    )
                    when (tab) {
                        OwnTab.LANGUAGE -> languages.forEach { option ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { scope.launch { AccountService.setChatLanguage(option.id) } }
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(option.name, color = palette.text, fontSize = 16.sp)
                                if (isLanguageSelected(option.id, chatLanguage?.let { canonicalLocale(it) }, languages)) {
                                    Icon(ChatIcons.SingleTick, null, Modifier.size(18.dp), tint = palette.primary)
                                }
                            }
                        }
                        OwnTab.MEDIA -> MediaTiles(media, onOpen = { opened = it })
                        OwnTab.DOCUMENTS -> documents.forEach { file ->
                            Row(
                                Modifier.fillMaxWidth().clickable { opened = file }.padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(ChatIcons.IconDoc, null, Modifier.size(32.dp), tint = palette.icon)
                                Text(
                                    file.originalName.orEmpty(),
                                    color = palette.text,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            } else if (files == null) {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(24.dp), color = palette.primary, strokeWidth = 2.dp)
                }
            }
        }
        PageOver(page, onBack = { page = null }) { open ->
            when (open) {
                OwnPage.SETTINGS -> AccountSettingsScreen(onBack = { page = null })
                OwnPage.EDIT -> EditProfileScreen(user, onBack = { page = null })
            }
        }
    }
    MediaViewer(opened, media) { opened = null }
    if (confirmLogout) LogoutConfirm(config?.logout, onDismiss = { confirmLogout = false })
}

/** Name, about and picture of the signed-in user (RN `EditUserModal`). */
@Composable
private fun EditProfileScreen(user: User, onBack: () -> Unit) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var firstName by remember { mutableStateOf(user.firstName.orEmpty()) }
    var lastName by remember { mutableStateOf(user.lastName.orEmpty()) }
    var about by remember { mutableStateOf(user.description.orEmpty()) }
    var picture by remember { mutableStateOf<File?>(null) }
    var saving by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { copyPickedImage(context, uri)?.let { picture = it } }
    }
    Column(Modifier.fillMaxSize()) {
        ChatPageHeader(title = t("action.editProfile"), onBack = onBack) {
            ChatButton(
                t("action.save"),
                onClick = {
                    saving = true
                    scope.launch {
                        val file = picture
                        val mime = when (file?.extension?.lowercase()) {
                            "png" -> "image/png"
                            "webp" -> "image/webp"
                            "gif" -> "image/gif"
                            else -> "image/jpeg"
                        }
                        val result = AccountService.updateProfile(firstName.trim(), lastName.trim(), about.trim(), file, mime)
                        saving = false
                        if (result.isSuccess) onBack() else ChatToasts.showKey("toast.error", isError = true)
                    }
                },
                kind = ChatButtonKind.OUTLINED,
                enabled = firstName.isNotBlank(),
                busy = saving,
                modifier = Modifier.width(128.dp)
            )
        }
        Column(
            Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Box(
                Modifier.size(120.dp).clickable(enabled = !saving) {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            ) {
                if (picture != null) {
                    AsyncImage(picture, t("action.changePhoto"), Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                } else {
                    ChatAvatar(name = "$firstName $lastName".trim(), imageUrl = user.profileImage, size = 120.dp)
                }
                Box(
                    Modifier.align(Alignment.BottomEnd).size(36.dp).clip(CircleShape).background(palette.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(ChatIcons.Camera, t("action.changePhoto"), Modifier.size(18.dp), tint = palette.textOnPrimary)
                }
            }
            ChatTextField(firstName, { firstName = it }, label = t("field.firstName"), placeholder = t("field.firstName"), enabled = !saving)
            ChatTextField(lastName, { lastName = it }, label = t("field.lastName"), placeholder = t("field.lastName"), enabled = !saving)
            ChatTextField(
                about, { about = it },
                label = t("modal.profile.about"),
                placeholder = t("modal.profile.about"),
                singleLine = false,
                enabled = !saving
            )
        }
    }
}
