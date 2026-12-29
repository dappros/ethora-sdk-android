package com.ethora.chat.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.store.PendingJumpPreview
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import java.text.DateFormat
import java.util.Date

/**
 * The composer's dock: the surface that runs to the bottom edge and rises with the keyboard, with
 * a rounded top and a soft shadow over the list.
 */
@Composable
internal fun ChatDock(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val palette = chatPalette()
    val shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    Column(
        modifier
            .fillMaxWidth()
            .shadow(8.dp, shape, clip = false, ambientColor = palette.shadow, spotColor = palette.shadow)
            .background(palette.surface, shape)
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)),
        content = content
    )
}

/** Shown instead of the composer in an encrypted chat while this app has encryption off. */
@Composable
internal fun EncryptedSendNotice() {
    val palette = chatPalette()
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(ChatIcons.Lock, null, Modifier.size(18.dp), tint = palette.textSecondary)
        Text(rememberChatTranslator()("e2ee.sendUnavailable"), color = palette.textSecondary, fontSize = 14.sp, lineHeight = 19.sp)
    }
}

/** A picture with a title and a hint: an empty chat, or no chat chosen. */
@Composable
internal fun ChatPlaceholder(titleKey: String, hintKey: String, modifier: Modifier = Modifier) {
    val t = rememberChatTranslator()
    val muted = Color(0xFFA3A3A3)
    Column(
        modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(ChatIcons.NoMessages, null, Modifier.size(240.dp, 153.dp), tint = chatPalette().icon)
        Text(
            t(titleKey), color = muted, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(t(hintKey), color = muted, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
    }
}

/** Round button to the newest message, with the number that arrived meanwhile. */
@Composable
internal fun ScrollToBottomButton(visible: Boolean, unread: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = chatPalette()
    AnimatedVisibility(visible, modifier, enter = fadeIn() + scaleIn(initialScale = 0.8f), exit = fadeOut() + scaleOut(targetScale = 0.8f)) {
        // Room for the badge, which hangs over the corner.
        Box(Modifier.padding(6.dp)) {
            Box(
                Modifier
                    .shadow(4.dp, CircleShape)
                    .size(40.dp)
                    .background(palette.surface, CircleShape)
                    .clip(CircleShape)
                    .clickable(onClick = onClick),
                Alignment.Center
            ) {
                Icon(ChatIcons.ArrowDown, rememberChatTranslator()("action.scrollToBottom"), Modifier.size(24.dp), tint = palette.icon)
            }
            if (unread > 0) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-6).dp)
                        .heightIn(min = 20.dp)
                        .widthIn(min = 20.dp)
                        .background(palette.danger, CircleShape)
                        .border(2.dp, palette.surface, CircleShape)
                        .padding(horizontal = 5.dp),
                    Alignment.Center
                ) {
                    Text(
                        if (unread > 99) "99+" else unread.toString(),
                        color = Color.White, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/** Leaves the part of the history a jump opened and returns to the newest messages. */
@Composable
internal fun JumpToLatestButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = chatPalette()
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier
            .shadow(4.dp, shape)
            .height(40.dp)
            .background(palette.surface, shape)
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(ChatIcons.ArrowDown, null, Modifier.size(18.dp), tint = palette.icon)
        Text(rememberChatTranslator()("action.jumpToLatest"), color = palette.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** A found message that is older than the history the chat can show (RN `ArchivedMessageCard`). */
@Composable
internal fun ArchivedMessageCard(message: PendingJumpPreview, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    BackHandler(onBack = onClose)
    Box(
        modifier
            .fillMaxSize()
            .background(palette.overlay)
            .pointerInput(onClose) { detectTapGestures { onClose() } }
            .padding(16.dp),
        Alignment.Center
    ) {
        val shape = RoundedCornerShape(16.dp)
        Column(
            Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .shadow(8.dp, shape)
                .background(palette.surface, shape)
                // A tap on the card itself must not close it.
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    message.sender.ifBlank { t("search.messages.someone") },
                    color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                )
                val sentAt = remember(message.createdAt, t.locale) {
                    runCatching {
                        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, t.dateLocale)
                            .format(Date(java.time.Instant.parse(message.createdAt).toEpochMilli()))
                    }.getOrDefault("")
                }
                Text(sentAt, color = palette.textSecondary, fontSize = 12.sp)
            }
            SelectionContainer {
                Text(
                    message.body, color = palette.text, fontSize = 14.sp, lineHeight = 21.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                        .background(palette.surfaceSecondary, RoundedCornerShape(12.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp)
                )
            }
            Text(t("search.messages.archivedNote"), color = palette.textSecondary, fontSize = 12.sp)
            Text(
                t("action.close"),
                color = palette.text,
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.End)
                    .clip(CircleShape)
                    .border(1.dp, palette.border, CircleShape)
                    .clickable(onClick = onClose)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }
    }
}

/** Asks before a message is deleted for everyone. */
@Composable
internal fun DeleteMessageDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val t = rememberChatTranslator()
    ChatConfirmDialog(
        title = t("modal.deleteMessage.title"),
        message = t("modal.deleteMessage.description"),
        confirmText = t("action.delete"),
        danger = true,
        onConfirm = {
            onConfirm()
            onDismiss()
        },
        onDismiss = onDismiss
    )
}

/** A tap on an empty part of the list puts the keyboard away. */
@Composable
internal fun Modifier.hideKeyboardOnTap(): Modifier {
    val focus = LocalFocusManager.current
    return pointerInput(focus) { detectTapGestures { focus.clearFocus() } }
}
