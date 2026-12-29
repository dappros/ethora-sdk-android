package com.ethora.chat.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import com.ethora.chat.core.e2ee.OmemoStanzas
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.MessageAttachments
import com.ethora.chat.core.models.Moderation
import com.ethora.chat.core.models.ReactionMessage
import com.ethora.chat.core.models.User
import com.ethora.chat.core.models.withAttachment
import com.ethora.chat.core.reactions.ReactionEmojis
import com.ethora.chat.core.store.BlockedUsers
import com.ethora.chat.core.store.ChatLinks
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.PendingMediaSendStatus
import com.ethora.chat.core.store.ReceiptInfo
import com.ethora.chat.core.store.ReceiptState
import com.ethora.chat.core.store.SenderDirectory
import com.ethora.chat.core.store.SuspendedPeers
import com.ethora.chat.core.text.MessageMarkdown
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import com.ethora.chat.ui.styling.isDarkSurface
import java.util.Date
import kotlin.math.roundToInt

private const val LONG_PRESS_MS = 350L
private const val BUBBLE_MAX_SHARE = 0.85f
private const val BUBBLE_MIN_SHARE = 0.3f

/** Who wrote [user]'s messages, by the room directory. [resolved] is false while only an id is known. */
internal class Sender(val name: String, val photo: String?, val resolved: Boolean)

@Composable
internal fun rememberSender(user: User): Sender {
    val people by SenderDirectory.people.collectAsState()
    val t = rememberChatTranslator()
    val name = remember(user, people) { SenderDirectory.nameOf(user, people) }
    val key = SenderDirectory.keyOf(user.xmppUsername ?: user.id)
    val photo = key?.let { people[it]?.photo }?.takeIf { it.isNotBlank() && it != "none" } ?: user.profileImage
    return Sender(name ?: t("user.unknown"), photo, name != null)
}

/**
 * One message of a conversation: the sender's picture, the bubble, its reactions and thread pill.
 * Same look and gestures as RN `Message`.
 */
@Composable
fun MessageBubble(
    message: Message,
    isUser: Boolean,
    parentMessage: Message? = null,
    showAvatar: Boolean = true,
    showUsername: Boolean = true,
    /** Unused: every bubble shows its time. Kept for callers. */
    @Suppress("UNUSED_PARAMETER") showTimestamp: Boolean = true,
    onMediaClick: ((Message) -> Unit)? = null,
    /**
     * Tap on one file of a media message, with its index in the message's attachments.
     * Falls back to [onMediaClick] when null.
     */
    onAttachmentClick: ((Message, Int) -> Unit)? = null,
    onLongPress: ((tapX: Float, tapY: Float, boundsLeft: Float, boundsTop: Float, boundsRight: Float, boundsBottom: Float) -> Unit)? = null,
    /** Tap on the failed status, with the bubble's bounds. [onRetry] wins when both are set. */
    onFailedClick: ((tapX: Float, tapY: Float, boundsLeft: Float, boundsTop: Float, boundsRight: Float, boundsBottom: Float) -> Unit)? = null,
    onAvatarClick: ((User) -> Unit)? = null,
    /** Tap on the quote of a reply. Null opens the thread ([onOpenThread]). */
    onQuoteClick: ((Message) -> Unit)? = null,
    pendingMediaStatus: PendingMediaSendStatus? = null,
    sendFailed: Boolean = false,
    /** Reaction chips under the bubble. False hides the row (web `disableReactions`). */
    showReactions: Boolean = true,
    /** Toggles my reaction from a chip. Null makes the chips read-only (web `disableInteractions`). */
    onReactionToggle: ((String) -> Unit)? = null,
    /** My xmpp localpart, used for the "mine" highlight on chips. */
    currentUserLocalPart: String? = null,
    /** Opens this message's thread: the quote tap and the reply count pill. */
    onOpenThread: (() -> Unit)? = null,
    /** Replies that belong to this message's thread, shown as a pill under a root. */
    threadReplyCount: Int = 0,
    /** Delivery/read state for own messages (web tickInfo). Null renders plain "sent". */
    receiptInfo: ReceiptInfo? = null,
    modifier: Modifier = Modifier,
    /** Sends a failed message again. */
    onRetry: (() -> Unit)? = null,
    /** People in the thread, for the pictures on its pill. */
    threadUsers: List<User> = emptyList(),
    /** Not drawn but still laid out: the long-press menu shows a copy instead. */
    hidden: Boolean = false,
    /** Flashes a ring around the bubble: the message a jump landed on. */
    highlighted: Boolean = false
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val blockedIds by BlockedUsers.ids.collectAsState()
    val suspendedPeers by SuspendedPeers.suspended.collectAsState()
    val senderXmpp = message.user.xmppUsername ?: message.user.id
    // A blocked sender's message is a muted row (web F8); the day separator stays outside.
    if (!isUser && blockedIds.isNotEmpty() && BlockedUsers.isBlocked(senderXmpp)) {
        Text(
            text = "${t("message.blockedUserName")}: ${t("message.blockedUser")}",
            fontSize = 12.sp,
            fontStyle = FontStyle.Italic,
            color = palette.textMuted,
            modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp)
        )
        return
    }

    val sender = rememberSender(message.user)
    val deleted = message.isDeleted == true
    val bubble = remember { arrayOfNulls<LayoutCoordinates>(1) }
    fun withBounds(tap: Offset?, handler: (Float, Float, Float, Float, Float, Float) -> Unit) {
        val at = bubble[0]?.takeIf { it.isAttached } ?: return
        val topLeft = at.localToRoot(Offset.Zero)
        val end = at.localToRoot(Offset(at.size.width.toFloat(), at.size.height.toFloat()))
        val finger = tap?.let { at.localToRoot(it) } ?: Offset((topLeft.x + end.x) / 2, (topLeft.y + end.y) / 2)
        handler(finger.x, finger.y, topLeft.x, topLeft.y, end.x, end.y)
    }

    Row(
        modifier = modifier.fillMaxWidth().padding(10.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser && showAvatar) {
            if (message.senderMasked) {
                MaskedSenderAvatar(Modifier.size(40.dp))
            } else {
                ChatAvatar(
                    name = sender.name,
                    imageUrl = sender.photo,
                    size = 40.dp,
                    onClick = onAvatarClick?.takeIf { message.user.name != "Deleted User" }?.let { open -> { open(message.user) } }
                )
            }
            Spacer(Modifier.width(10.dp))
        }
        Column(
            modifier = Modifier.weight(1f, fill = false),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            MessageBubbleContent(
                message = message,
                isUser = isUser,
                parentMessage = parentMessage,
                sender = sender.takeIf { showUsername },
                senderSuspended = !isUser && !message.senderMasked && senderXmpp.substringBefore('@') in suspendedPeers,
                pendingMediaStatus = pendingMediaStatus,
                sendFailed = sendFailed,
                receiptInfo = receiptInfo,
                onAttachmentClick = { msg, index ->
                    if (onAttachmentClick != null) {
                        onAttachmentClick(msg, index)
                    } else {
                        MessageAttachments.forMessage(msg).getOrNull(index)?.let { onMediaClick?.invoke(msg.withAttachment(it)) }
                    }
                },
                onOpenedFileClick = onMediaClick,
                onQuoteClick = parentMessage?.let { parent -> onQuoteClick?.let { open -> { open(parent) } } } ?: onOpenThread,
                onRetry = onRetry ?: onFailedClick?.let { handler -> { withBounds(null, handler) } },
                modifier = Modifier
                    .onGloballyPositioned { bubble[0] = it }
                    .alpha(if (hidden) 0f else 1f)
                    .highlightRing(highlighted, palette.primary)
                    .bubbleGestures(onLongPress?.takeIf { !deleted }?.let { handler -> { tap -> withBounds(tap, handler) } })
            )
            val reactions = message.reaction.orEmpty().takeIf { showReactions && !deleted }.orEmpty()
            val hasThread = threadReplyCount > 0 && onOpenThread != null && !deleted
            if (reactions.isNotEmpty() || hasThread) {
                ReactionsRow(
                    reactions = reactions,
                    isUser = isUser,
                    currentUserLocalPart = currentUserLocalPart,
                    onToggle = onReactionToggle,
                    threadReplyCount = if (hasThread) threadReplyCount else 0,
                    threadUsers = threadUsers,
                    onOpenThread = onOpenThread
                )
            }
        }
    }
}

/** Shows in 150 ms and fades over the rest of the second. */
private fun Modifier.highlightRing(active: Boolean, color: Color): Modifier = composed {
    val strength = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        strength.animateTo(1f, tween(150))
        strength.animateTo(0f, tween(850))
    }
    drawWithContent {
        drawContent()
        if (strength.value > 0f) {
            val radius = CornerRadius(10.dp.toPx())
            drawRoundRect(color.copy(alpha = 0.13f * strength.value), cornerRadius = radius)
            drawRoundRect(color.copy(alpha = strength.value), cornerRadius = radius, style = Stroke(2.dp.toPx()))
        }
    }
}

/** Width of a bubble: from [minShare] to 85% of the space it is given. */
internal fun Modifier.bubbleWidth(minShare: Float = BUBBLE_MIN_SHARE): Modifier = layout { measurable, constraints ->
    val max = (constraints.maxWidth * BUBBLE_MAX_SHARE).roundToInt()
    val placeable = measurable.measure(
        constraints.copy(minWidth = (constraints.maxWidth * minShare).roundToInt().coerceAtMost(max), maxWidth = max)
    )
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}

/**
 * Long press anywhere on the bubble, links and media included, and a tap that closes the keyboard.
 * It watches the touch before the children do and, once it fires, takes the rest of it from them,
 * so nothing under the finger is also tapped.
 */
private fun Modifier.bubbleGestures(onLongPress: ((Offset) -> Unit)?): Modifier = composed {
    val haptic = LocalHapticFeedback.current
    val focus = LocalFocusManager.current
    val latest by rememberUpdatedState(onLongPress)
    pointerInput(Unit) { detectTapGestures { focus.clearFocus() } }
        .pointerInput(Unit) {
            val slop = 12.dp.toPx()
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                if (latest == null) return@awaitEachGesture
                try {
                    withTimeout(LONG_PRESS_MS) {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (event.changes.size > 1 || change == null || change.changedToUp() ||
                                (change.position - down.position).getDistance() > slop
                            ) return@withTimeout
                        }
                    }
                } catch (_: PointerEventTimeoutCancellationException) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    latest?.invoke(down.position)
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        event.changes.forEach { it.consume() }
                    } while (event.changes.any { it.pressed })
                }
            }
        }
}

/** The bubble alone. The long-press menu draws a second one over its scrim. */
@Composable
internal fun MessageBubbleContent(
    message: Message,
    isUser: Boolean,
    parentMessage: Message?,
    /** Whose name to write on top; null hides it. */
    sender: Sender?,
    senderSuspended: Boolean,
    pendingMediaStatus: PendingMediaSendStatus?,
    sendFailed: Boolean,
    receiptInfo: ReceiptInfo?,
    modifier: Modifier = Modifier,
    onAttachmentClick: (Message, Int) -> Unit = { _, _ -> },
    onOpenedFileClick: ((Message) -> Unit)? = null,
    onQuoteClick: (() -> Unit)? = null,
    onRetry: (() -> Unit)? = null,
    /** The copy in the long-press menu: it fills the width measured for the original. */
    isCopy: Boolean = false
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val deleted = message.isDeleted == true
    val isMedia = message.isMediafile == "true" && !deleted
    val ink = if (isUser) palette.messageTextUser else palette.messageText
    Column(
        modifier = modifier
            .then(if (isCopy) Modifier.fillMaxWidth() else Modifier.bubbleWidth(if (isMedia) 0f else BUBBLE_MIN_SHARE))
            .clip(
                RoundedCornerShape(
                    topStart = 10.dp, topEnd = 10.dp,
                    bottomStart = if (isUser) 10.dp else 0.dp,
                    bottomEnd = if (isUser) 0.dp else 10.dp
                )
            )
            .background(
                when {
                    deleted -> palette.systemMessageBackground
                    isUser -> palette.messageBackgroundUser
                    else -> palette.messageBackground
                }
            )
            .then(if (isMedia) Modifier.padding(bottom = 6.dp) else Modifier.padding(10.dp))
    ) {
        if (!isUser && sender != null && (sender.resolved || message.senderMasked)) {
            Row(
                modifier = if (isMedia) Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp) else Modifier.padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (message.senderMasked) t("user.suspendedAccount") else sender.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.senderName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (senderSuspended) SuspendedBadge()
            }
        }
        if (deleted) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(ChatIcons.Delete, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(18.dp))
                Text(t("message.deletedNotice"), fontSize = 14.sp, fontStyle = FontStyle.Italic, color = palette.textMuted)
            }
        } else ModeratedBody(message.moderation ?: Moderation("none")) {
            Column {
                if (parentMessage != null) {
                    QuotedMessage(
                        parentMessage, isUser, onQuoteClick,
                        if (isMedia) Modifier.padding(start = 8.dp, end = 8.dp, top = 8.dp) else Modifier
                    )
                }
                if (isMedia) {
                    MediaBody(message, isUser, ink, onAttachmentClick, onOpenedFileClick, onRetry)
                } else {
                    TextBody(message, isUser, ink)
                }
            }
        }
        StatusRow(
            message = message,
            isUser = isUser,
            pendingMediaStatus = pendingMediaStatus,
            sendFailed = sendFailed,
            receiptInfo = receiptInfo,
            onRetry = onRetry,
            modifier = Modifier.padding(top = 4.dp, start = if (isMedia) 10.dp else 0.dp, end = if (isMedia) 10.dp else 0.dp)
        )
    }
}

@Composable
private fun TextBody(message: Message, isUser: Boolean, ink: Color) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val undecryptable = OmemoStanzas.placeholderKey(message)
    if (undecryptable != null) {
        Row(Modifier.widthIn(max = 260.dp), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
            Icon(ChatIcons.Lock, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(15.dp))
            Text(t(undecryptable), fontSize = 15.sp, fontStyle = FontStyle.Italic, color = palette.textMuted)
        }
        return
    }
    val config by ChatStore.config.collectAsState()
    MessageTranslationBlock(message = message, isUser = isUser, accentColor = palette.primary) { text ->
        val shown = remember(text, config) { com.ethora.chat.core.util.MessageTextFilter.apply(text, config) }
        MessageBodyText(shown, ink)
    }
    val firstUrl = remember(message.body) { MessageMarkdown.firstUrl(message.body) }
    if (firstUrl != null) UrlPreviewCard(url = firstUrl, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun MediaBody(
    message: Message,
    isUser: Boolean,
    ink: Color,
    onAttachmentClick: (Message, Int) -> Unit,
    onOpenedFileClick: ((Message) -> Unit)?,
    onRetry: (() -> Unit)?
) {
    val attachments = remember(message) { MessageAttachments.forMessage(message) }
    val partition = remember(attachments) { MessageAttachments.partition(attachments) }
    val uploads = rememberUploads(message)
    SensitiveMediaGate(message = message, isOwn = isUser) {
        Column(Modifier.testTag(MessageBubbleTestTags.MEDIA_CONTENT), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // An own upload still shows the picked file; only the echoed message is ciphertext.
            if (message.isSealed() && message.pending != true && message.sendFailed != true) {
                SealedAttachments(message, isUser) { onOpenedFileClick?.invoke(it) }
            } else {
                if (partition.tiles.isNotEmpty()) {
                    AlbumGrid(
                        tiles = partition.tiles,
                        onTileClick = { onAttachmentClick(message, it) },
                        uploads = uploads,
                        onRetry = onRetry
                    )
                }
                partition.rows.forEach { row ->
                    MediaMessage(
                        message = message.withAttachment(row.attachment),
                        isUser = isUser,
                        onMediaClick = { onAttachmentClick(message, row.index) },
                        upload = uploads.getOrNull(row.index),
                        onRetry = onRetry
                    )
                }
            }
        }
    }
    message.caption?.takeIf { it.isNotBlank() }?.let { caption ->
        // A caption may not widen the bubble past the pictures.
        MessageBodyText(caption, ink, Modifier.widthIn(max = 284.dp).padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 2.dp))
    }
}

/** Edited mark, encryption warning, time and, on own messages, the delivery state. */
@Composable
private fun ColumnScope.StatusRow(
    message: Message,
    isUser: Boolean,
    pendingMediaStatus: PendingMediaSendStatus?,
    sendFailed: Boolean,
    receiptInfo: ReceiptInfo?,
    onRetry: (() -> Unit)?,
    modifier: Modifier
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val config by ChatStore.config.collectAsState()
    val deleted = message.isDeleted == true
    var alert by remember(message.id) { mutableStateOf<Pair<String, String?>?>(null) }
    val uploadStopped = pendingMediaStatus == PendingMediaSendStatus.PERMANENTLY_FAILED
    val showsState = isUser && !deleted && config?.disableSentLogic != true
    val failed = showsState && (sendFailed || uploadStopped)
    val pending = showsState && !failed && (message.pending == true || pendingMediaStatus != null)
    Row(
        modifier = modifier.align(Alignment.End),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (failed && message.failedReason == Message.FAILED_PEER_SUSPENDED) {
            StatusText(
                t("peer.suspended.notDelivered"), palette.danger, FontWeight.SemiBold,
                Modifier.weight(1f, fill = false).testTag(MessageBubbleTestTags.STATUS_FAILED)
            )
        } else if (failed) {
            val label = t("message.retryAriaLabel")
            StatusText(
                t("message.failedRetry"), palette.danger, FontWeight.SemiBold,
                Modifier
                    .weight(1f, fill = false)
                    .testTag(MessageBubbleTestTags.STATUS_FAILED)
                    .clickable(enabled = onRetry != null, onClickLabel = label) { onRetry?.invoke() }
            )
        } else if (pending) {
            StatusText(t("message.sending"), palette.textMuted, modifier = Modifier.testTag(MessageBubbleTestTags.STATUS_SENDING))
        }
        if (message.isEdited == true && !deleted) {
            Text(
                t("message.edited"), fontSize = 11.sp, lineHeight = 16.sp, fontStyle = FontStyle.Italic,
                color = palette.textMuted, modifier = Modifier.padding(end = 2.dp)
            )
        }
        if (message.unencrypted == true && !deleted) {
            Icon(
                ChatIcons.LockOff,
                contentDescription = t("e2ee.notEncrypted"),
                tint = palette.danger,
                modifier = Modifier.size(13.dp).clickable { alert = t("e2ee.notEncrypted") to t("e2ee.notEncryptedHint") }
            )
        }
        StatusText(formatTime(message.date), palette.textMuted)
        if (showsState && !failed && !pending) {
            val state = receiptInfo?.state ?: ReceiptState.SENT
            val label = receiptLabel(receiptInfo)
            Icon(
                imageVector = if (state == ReceiptState.SENT) ChatIcons.SingleTick else ChatIcons.DoubleTick,
                contentDescription = label,
                tint = if (state == ReceiptState.SEEN) palette.primary else palette.textMuted,
                modifier = Modifier.testTag(MessageBubbleTestTags.STATUS_SENT).clickable { alert = label to null }
            )
        }
    }
    alert?.let { (title, text) ->
        AlertDialog(
            onDismissRequest = { alert = null },
            title = if (text != null) ({ Text(title) }) else null,
            text = { Text(text ?: title) },
            confirmButton = { TextButton(onClick = { alert = null }) { Text(t("action.close")) } }
        )
    }
}

@Composable
private fun StatusText(text: String, color: Color, weight: FontWeight = FontWeight.Normal, modifier: Modifier = Modifier) {
    Text(text, modifier, color = color, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = weight)
}

/** "Read by Ann, Bob" where names are known, else the plain state. */
@Composable
private fun receiptLabel(info: ReceiptInfo?): String {
    val t = rememberChatTranslator()
    val people by SenderDirectory.people.collectAsState()
    fun names(ids: Collection<String>) = ids.mapNotNull { people[SenderDirectory.keyOf(it)]?.name }.joinToString(", ")
    return when (info?.state) {
        ReceiptState.SEEN -> names(info.seenBy).let { if (it.isEmpty()) t("message.receipt.read") else t("message.receipt.readBy", mapOf("names" to it)) }
        ReceiptState.DELIVERED -> names(info.receivedBy).let { if (it.isEmpty()) t("message.receipt.delivered") else t("message.receipt.deliveredTo", mapOf("names" to it)) }
        else -> t("message.receipt.sent")
    }
}

/** The picture of a user, or their initials. */
@Composable
fun UserAvatar(user: User, modifier: Modifier = Modifier) {
    val sender = rememberSender(user)
    androidx.compose.foundation.layout.BoxWithConstraints(modifier) {
        val size: Dp = minOf(maxWidth, maxHeight).let { if (it.value.isFinite()) it else 40.dp }
        ChatAvatar(name = sender.name, imageUrl = sender.photo, size = size)
    }
}

/** What a quote or a list row says about a message: its caption, body or file name. */
@Composable
internal fun messagePreviewText(message: Message): String {
    val t = rememberChatTranslator()
    if (message.isDeleted == true) return t("message.deleted")
    OmemoStanzas.placeholderKey(message)?.let { return t(it) }
    if (!message.isMedia()) return MessageMarkdown.decodeEntities(message.body)
    return message.caption?.takeIf { it.isNotBlank() }
        ?: message.originalName?.takeIf { it.isNotBlank() && !message.isSealed() }
        ?: if (message.isSealed()) t("media.sealedFile") else message.fileName ?: message.body
}

@Composable
private fun QuotedMessage(message: Message, isUser: Boolean, onClick: (() -> Unit)?, modifier: Modifier) {
    val palette = chatPalette()
    Row(
        modifier = modifier
            .padding(bottom = 8.dp)
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isUser) Color.Black.copy(alpha = 0.12f) else palette.surfaceSecondary)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(palette.primary))
        Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(
                rememberSender(message.user).name,
                fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.primary,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(bottom = 2.dp)
            )
            Text(
                messagePreviewText(message),
                fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
                color = if (isUser) palette.messageTextUser else palette.messageText
            )
        }
    }
}

/**
 * Reactions and the thread pill, pulled up over the bubble's lower edge. A tap on a chip toggles
 * my reaction, a long press names who reacted. Read-only when [onToggle] is null.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReactionsRow(
    reactions: Map<String, ReactionMessage>,
    isUser: Boolean,
    currentUserLocalPart: String?,
    onToggle: ((String) -> Unit)?,
    threadReplyCount: Int,
    threadUsers: List<User>,
    onOpenThread: (() -> Unit)?
) {
    val palette = chatPalette()
    val people by SenderDirectory.people.collectAsState()
    val t = rememberChatTranslator()
    // Per shortcode: who reacted, in first-seen order.
    val reactors = remember(reactions, people) {
        val out = LinkedHashMap<String, MutableList<String>>()
        reactions.forEach { (id, reaction) ->
            val name = people[SenderDirectory.keyOf(id)]?.name
                ?: listOfNotNull(reaction.data["senderFirstName"], reaction.data["senderLastName"])
                    .filter { it.isNotBlank() }.joinToString(" ").ifBlank { t("user.unknown") }
            reaction.emoji.forEach { out.getOrPut(it) { mutableListOf() }.add(name) }
        }
        out
    }
    val mine = currentUserLocalPart?.let { reactions[it]?.emoji?.toSet() }.orEmpty()
    var namesFor by remember { mutableStateOf<String?>(null) }

    FlowRow(
        modifier = Modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val lift = 10.dp.roundToPx()
                layout(placeable.width, (placeable.height - lift).coerceAtLeast(0)) { placeable.place(0, -lift) }
            }
            .padding(start = if (isUser) 0.dp else 8.dp, end = if (isUser) 8.dp else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (threadReplyCount > 0) ThreadPill(threadReplyCount, threadUsers) { onOpenThread?.invoke() }
        reactors.forEach { (shortcode, names) ->
            val own = shortcode in mine
            val shape = RoundedCornerShape(14.dp)
            val description = t(
                if (own) "reaction.aria.mine" else "reaction.aria.theirs",
                mapOf("emoji" to ReactionEmojis.glyphFor(shortcode), "count" to names.size)
            )
            Box {
                Row(
                    modifier = Modifier
                        .shadow(1.dp, shape)
                        .background(
                            if (own) palette.primary.copy(alpha = 0.15f).compositeOver(palette.surface) else palette.surface, shape
                        )
                        .border(0.5.dp, if (own) palette.primary else palette.border, shape)
                        .clip(shape)
                        .combinedClickable(
                            onLongClick = { namesFor = shortcode },
                            onClick = { if (onToggle != null) onToggle(shortcode) else namesFor = shortcode }
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                        .semantics { contentDescription = description },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(ReactionEmojis.glyphFor(shortcode), fontSize = 16.sp, modifier = Modifier.padding(end = 4.dp))
                    Text(
                        names.size.toString(), fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        color = if (own) palette.primary else palette.textSecondary
                    )
                }
                if (namesFor == shortcode) {
                    Popup(popupPositionProvider = AboveAnchor, onDismissRequest = { namesFor = null }) {
                        Text(
                            names.joinToString(", "),
                            fontSize = 12.sp,
                            color = palette.surface,
                            modifier = Modifier
                                .widthIn(max = 220.dp)
                                .background(palette.text, RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

private object AboveAnchor : PopupPositionProvider {
    private const val GAP = 8

    override fun calculatePosition(
        anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize
    ): IntOffset = IntOffset(
        (anchorBounds.center.x - popupContentSize.width / 2).coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)),
        (anchorBounds.top - popupContentSize.height - GAP).let { if (it < 0) anchorBounds.bottom + GAP else it }
    )
}

@Composable
private fun ThreadPill(count: Int, users: List<User>, onClick: () -> Unit) {
    val palette = chatPalette()
    val shape = RoundedCornerShape(14.dp)
    val distinct = users.distinctBy { it.xmppUsername ?: it.id }
    Row(
        modifier = Modifier
            .background(palette.surface, shape)
            .border(0.5.dp, palette.border, shape)
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (distinct.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                distinct.take(3).forEach { user ->
                    val sender = rememberSender(user)
                    ChatAvatar(sender.name, sender.photo, 24.dp)
                }
                if (distinct.size > 3) {
                    Box(Modifier.size(24.dp).background(palette.surfaceSecondary, CircleShape), Alignment.Center) {
                        Text("+${distinct.size - 3}", fontSize = 10.sp, color = palette.textSecondary)
                    }
                }
            }
        }
        Text(
            if (count == 1) "1 reply" else "$count replies",
            fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.primary
        )
    }
}

@Composable
private fun UrlPreviewCard(
    url: String,
    modifier: Modifier = Modifier
) {
    val previews by UrlPreviewStore.previews.collectAsState()
    val uriHandler = LocalUriHandler.current
    val preview = previews[url]

    LaunchedEffect(url) {
        UrlPreviewStore.prefetch(url)
    }

    // Opaque gray-white surface regardless of own/received — 12% alpha over
    // the primary colour of an own bubble made the card read as "dimmed /
    // disabled". Keep the preview visually prominent so the URL is actually
    // readable against both purple (user) and light-gray (other) backgrounds.
    // Light: soft gray-white. Dark: the scheme's surface, so the dark text reads on it.
    val previewBg = if (isDarkSurface(MaterialTheme.colorScheme.surface)) {
        MaterialTheme.colorScheme.surface
    } else {
        Color(0xFFF4F4F6)
    }
    val previewText = MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = modifier.clickable {
            if (!ChatLinks.handle(url)) runCatching { uriHandler.openUri(url) }
        },
        shape = RoundedCornerShape(12.dp),
        color = previewBg
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            val title = preview?.title?.takeIf { it.isNotBlank() } ?: url
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 2,
                color = previewText
            )
            val description = preview?.description?.takeIf { it.isNotBlank() }
            if (description != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                    color = previewText.copy(alpha = 0.75f)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = preview?.host ?: url,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun formatTime(date: Date): String =
    java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(date)

/**
 * Stable testTag identifiers exposed by [MessageBubble] for UI tests.
 * See [ChatInputTestTags] for the rationale; both layers (Compose UI
 * tests in this repo + Maestro flows in `ethora-sample-android`)
 * resolve nodes by these tags.
 *
 * The STATUS_* tags are scoped per-bubble: each MessageBubble emits at
 * most ONE of {sending, failed, sent} on its own status row. UI tests
 * use these to confirm that the per-message marker on a specific
 * bubble matches the message's own state and is not driven by any
 * cross-bubble / global flag.
 */
object MessageBubbleTestTags {
    const val MEDIA_CONTENT = "chat_message_image"
    const val STATUS_SENDING = "chat_message_status_sending"
    const val STATUS_FAILED = "chat_message_status_failed"
    const val STATUS_SENT = "chat_message_status_sent"
}
