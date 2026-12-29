package com.ethora.chat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.MessageAttachments
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.withAttachment
import com.ethora.chat.core.store.MessageStore
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.xmpp.XMPPClient
import com.ethora.chat.core.xmpp.advanceOlderCursor
import com.ethora.chat.core.xmpp.oldestArchiveCursor
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.launch

/** Pictures and videos of the loaded history, newest first, one message copy per file. */
internal fun roomMedia(messages: List<Message>): List<Message> = messages.asReversed()
    .filter { it.isDeleted != true && it.pending != true && it.sendFailed != true && !it.isSensitive }
    // A sealed file is opened from its bubble, which holds the key.
    .filter { it.e2eeKeys.isNullOrEmpty() && it.clientEncrypted.isNullOrBlank() }
    .flatMap { message ->
        MessageAttachments.forMessage(message).filter { it.isVisual && it.location.isNotBlank() }.map(message::withAttachment)
    }

/** The chat profile's Media tab (RN `ChatMediaGrid`): three columns, older history on demand. */
@Composable
internal fun RoomMediaGrid(room: Room, client: XMPPClient?) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    val all by MessageStore.messages.collectAsState()
    val messages = all[room.jid].orEmpty()
    val files = remember(messages) { roomMedia(messages) }
    var opened by remember { mutableStateOf<Message?>(null) }
    var loading by remember { mutableStateOf(false) }
    var cursor by remember { mutableStateOf<Long?>(null) }
    var exhausted by remember { mutableStateOf(false) }

    fun loadMore() {
        val live = client ?: return
        val before = cursor ?: oldestArchiveCursor(messages) ?: return
        loading = true
        scope.launch {
            try {
                val page = live.getHistoryPage(room.jid, max = 30, beforeMessageId = before.toString())
                if (page.messages.isNotEmpty()) MessageStore.addMessages(room.jid, page.messages)
                val next = advanceOlderCursor(before, page.ok, page.complete, page.first)
                cursor = next.cursor
                exhausted = next.exhausted
                if (page.ok && page.complete) {
                    RoomStore.getRoomByJid(room.jid)?.let { RoomStore.updateRoom(it.copy(historyComplete = true)) }
                }
            } finally {
                loading = false
            }
        }
    }

    if (files.isEmpty() && !loading) {
        Text(
            t("modal.chatProfile.mediaEmpty"),
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
        )
    }
    MediaTiles(files, onOpen = { opened = it })
    when {
        loading -> Box(Modifier.fillMaxWidth().padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(Modifier.size(22.dp), color = palette.primary, strokeWidth = 2.dp)
        }
        !exhausted && room.historyComplete != true && client != null && messages.isNotEmpty() -> Text(
            t("search.messages.loadMore"),
            color = palette.primary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clickable(onClick = ::loadMore).padding(vertical = 14.dp)
        )
    }
    MediaViewer(opened, files) { opened = null }
}

/** Three square tiles a row; a video shows its preview and a play mark. */
@Composable
internal fun MediaTiles(files: List<Message>, onOpen: (Message) -> Unit) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        files.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { file ->
                    val video = file.mimetype?.startsWith("video/") == true
                    val thumb = rememberSecureFileUrl(if (video) file.locationPreview else file.locationPreview ?: file.location)
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (palette.dark) palette.surfaceSecondary else Color(0xFF1F1F1F))
                            .clickable { onOpen(file) }
                    ) {
                        if (thumb != null) {
                            AsyncImage(coilModelFor(thumb), file.originalName, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                        if (video) {
                            Box(
                                Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(6.dp)
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x8C000000)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(ChatIcons.Play, t("media.videoPlay"), Modifier.size(18.dp), tint = Color.White)
                            }
                        }
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Opens [file] full screen; pictures swipe through the pictures of [files]. */
@Composable
internal fun MediaViewer(file: Message?, files: List<Message>, onDismiss: () -> Unit) {
    if (file == null) return
    val images = files.filter { it.mimetype?.startsWith("image/") == true }.mapNotNull { it.location }
    FilePreviewDialog(
        message = file,
        galleryImageUrls = images,
        galleryInitialIndex = images.indexOf(file.location).coerceAtLeast(0),
        onDismiss = onDismiss
    )
}
