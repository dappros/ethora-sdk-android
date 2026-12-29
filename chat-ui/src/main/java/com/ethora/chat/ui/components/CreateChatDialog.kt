package com.ethora.chat.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.ethora.chat.core.models.RoomType
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * New chat (RN `NewChatModal`): picture, name, description, and here also the chat type and, for
 * a members-only chat, who to add. Stays open while [busy]; the caller closes it once the chat exists.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CreateChatDialog(
    onDismiss: () -> Unit,
    onCreateChat: (String, RoomType, String?, String?, List<String>?) -> Unit,
    busy: Boolean = false
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var picking by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(RoomType.PUBLIC) }
    var picture by remember { mutableStateOf<File?>(null) }
    var members by remember { mutableStateOf<Set<String>>(emptySet()) }
    val people = remember { knownPeople(RoomStore.rooms.value, UserStore.currentUser.value?.xmppUsername) }
    val nameValid = name.trim().length >= 3

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) scope.launch { picture = copyPickedImage(context, uri) }
    }

    Dialog(
        onDismissRequest = { if (picking) picking = false else if (!busy) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(palette.listBackground)
                .clickable(remember { MutableInteractionSource() }, indication = null, enabled = !busy, onClick = onDismiss)
                .imePadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            ChatDialogCard(
                maxWidth = 380.dp,
                radius = 20.dp,
                // Taps on the card itself are not taps on the backdrop.
                modifier = Modifier.clickable(remember { MutableInteractionSource() }, indication = null) { }
            ) {
                Text(
                    t(if (picking) "modal.newChat.selectUsersTitle" else "modal.newChat.title"),
                    color = palette.text,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                if (picking) {
                    MemberPicker(
                        people = people,
                        selected = members,
                        onToggle = { members = if (it in members) members - it else members + it },
                        modifier = Modifier.padding(top = 16.dp)
                    )
                    ChatButton(
                        t("action.backToCreation"),
                        onClick = { picking = false },
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                    )
                    return@ChatDialogCard
                }
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(vertical = 18.dp)
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(palette.icon)
                            .combinedClickable(
                                enabled = !busy,
                                onClickLabel = t("action.addPhoto"),
                                onLongClickLabel = if (picture != null) t("action.removePhoto") else null,
                                onLongClick = { picture = null },
                                onClick = {
                                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (picture != null) {
                            AsyncImage(
                                model = picture,
                                contentDescription = t("action.changePhoto"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(ChatIcons.Camera, t("action.addPhoto"), Modifier.size(26.dp), tint = palette.textOnPrimary)
                        }
                    }
                    ChatTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = t("modal.newChat.roomNamePlaceholder"),
                        error = if (name.isNotEmpty() && !nameValid) t("modal.newChat.nameTooShort") else null,
                        enabled = !busy
                    )
                    ChatTextField(
                        value = description,
                        onValueChange = { description = it },
                        placeholder = t("modal.newChat.descriptionPlaceholder"),
                        singleLine = false,
                        minHeight = 88.dp,
                        enabled = !busy,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    TypeChoice(type, enabled = !busy, onPick = { type = it }, modifier = Modifier.padding(top = 12.dp))
                    if (type == RoomType.GROUP) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.surfaceSecondary)
                                .clickable(enabled = !busy) { picking = true }
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(ChatIcons.Plus, null, Modifier.size(20.dp), tint = palette.primary)
                            Text(
                                if (members.isEmpty()) t("action.addUsers")
                                else t("action.addUsersCount", mapOf("count" to members.size)),
                                color = palette.text,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ChatButton(
                        t("action.cancel"),
                        onClick = onDismiss,
                        kind = ChatButtonKind.SECONDARY,
                        enabled = !busy,
                        modifier = Modifier.weight(1f)
                    )
                    ChatButton(
                        t("modal.newChat.createButton"),
                        onClick = {
                            onCreateChat(
                                name.trim(),
                                type,
                                description.trim().ifEmpty { null },
                                picture?.absolutePath,
                                members.toList().takeIf { type == RoomType.GROUP }
                            )
                        },
                        enabled = nameValid,
                        busy = busy,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/** Public or members-only, as two halves of one control. */
@Composable
private fun TypeChoice(type: RoomType, enabled: Boolean, onPick: (RoomType) -> Unit, modifier: Modifier = Modifier) {
    val t = rememberChatTranslator()
    SegmentedControl(
        options = listOf(
            RoomType.PUBLIC to t("modal.newChat.typePublic"),
            RoomType.GROUP to t("modal.chatProfile.typeGroup")
        ),
        selected = type,
        onSelect = onPick,
        enabled = enabled,
        modifier = modifier
    )
}

/** Segmented control: one raised segment on a filled track. */
@Composable
internal fun <T> SegmentedControl(
    options: List<Pair<T, String>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = chatPalette()
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surfaceSecondary)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            androidx.compose.material3.Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(9.dp),
                color = if (active) palette.surface else androidx.compose.ui.graphics.Color.Transparent,
                shadowElevation = if (active) 2.dp else 0.dp
            ) {
                Text(
                    label,
                    color = if (active) palette.text else palette.textSecondary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier
                        .selectable(selected = active, enabled = enabled, role = Role.RadioButton) { onSelect(value) }
                        .padding(vertical = 9.dp)
                )
            }
        }
    }
}

/** Copies a picked image to the cache, so it can be uploaded after the grant is gone. */
internal suspend fun copyPickedImage(context: android.content.Context, uri: Uri): File? = withContext(Dispatchers.IO) {
    val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
    val extension = android.webkit.MimeTypeMap.getSingleton().getExtensionFromMimeType(mime) ?: "jpg"
    val file = File(context.cacheDir, "picked-${System.currentTimeMillis()}.$extension")
    try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { input.copyTo(it) }
            file
        }
    } catch (e: Exception) {
        android.util.Log.w("EthoraPicker", "Could not read the picked image", e)
        file.delete()
        null
    }
}
