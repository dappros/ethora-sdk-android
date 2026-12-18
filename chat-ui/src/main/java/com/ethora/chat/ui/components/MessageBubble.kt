package com.ethora.chat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.ui.graphics.Color
import coil3.compose.AsyncImage
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.MessageAttachments
import com.ethora.chat.core.models.User
import com.ethora.chat.core.models.withAttachment
import com.ethora.chat.core.store.PendingMediaSendStatus
import com.ethora.chat.ui.styling.LocalChatThemeOverrides
import java.util.regex.Pattern

/**
 * Message bubble component with user avatars and grouping
 */
@Composable
fun MessageBubble(
    message: Message,
    isUser: Boolean,
    parentMessage: Message? = null,
    showAvatar: Boolean = true,
    showUsername: Boolean = true,
    showTimestamp: Boolean = true,
    onMediaClick: ((Message) -> Unit)? = null,
    /**
     * Tap on one file of a message: (message, index in message.attachments).
     * Takes precedence over [onMediaClick] for multi-file messages, so the viewer can
     * swipe across the album.
     */
    onAttachmentClick: ((Message, Int) -> Unit)? = null,
    onLongPress: ((tapX: Float, tapY: Float, boundsLeft: Float, boundsTop: Float, boundsRight: Float, boundsBottom: Float) -> Unit)? = null,
    onFailedClick: ((tapX: Float, tapY: Float, boundsLeft: Float, boundsTop: Float, boundsRight: Float, boundsBottom: Float) -> Unit)? = null,
    onAvatarClick: ((User) -> Unit)? = null,
    /** Tapping the quote of a reply: the parent message (web: jump to the replied message). */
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
    receiptInfo: com.ethora.chat.core.store.ReceiptInfo? = null,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var rowCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var bubbleCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var surfaceCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    // Press-feedback scale. While the finger is down on this bubble, scale
    // up slightly so the user can tell *which* bubble they're holding —
    // resolves the "context menu opens for the wrong message" feel when
    // bubbles are stacked tightly. Spring keeps it cheap and natural.
    var isPressed by remember { mutableStateOf(false) }
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "bubble-press-scale"
    )

    // Long-press dispatcher. The Row's `pointerInput` calls this with the
    // real finger offset; child composables (e.g. the text body) that have
    // their own gesture detectors and would otherwise swallow long-press
    // can call this with `tapOffset = null` to use the bubble centre as
    // the synthetic origin. Either way, the menu lands at sensible
    // coordinates because the bounds come from `surfaceCoordinates`.
    val triggerLongPress: (tapOffset: Offset?) -> Unit = trigger@{ tapOffset ->
        val handler = onLongPress ?: return@trigger
        val rowCoords = rowCoordinates
        val coordsForBounds = surfaceCoordinates ?: bubbleCoordinates ?: rowCoords
        if (coordsForBounds != null) {
            val topLeft = coordsForBounds.localToRoot(Offset(0f, 0f))
            val bottomRight = coordsForBounds.localToRoot(
                Offset(coordsForBounds.size.width.toFloat(), coordsForBounds.size.height.toFloat())
            )
            val tapRoot = if (tapOffset != null && rowCoords != null) {
                rowCoords.localToRoot(tapOffset)
            } else {
                Offset((topLeft.x + bottomRight.x) / 2f, (topLeft.y + bottomRight.y) / 2f)
            }
            handler.invoke(
                tapRoot.x, tapRoot.y,
                topLeft.x, topLeft.y, bottomRight.x, bottomRight.y
            )
        } else if (tapOffset != null) {
            handler.invoke(
                tapOffset.x, tapOffset.y,
                tapOffset.x, tapOffset.y, tapOffset.x, tapOffset.y
            )
        }
    }

    val overrides = LocalChatThemeOverrides.current
    val outgoingBubbleColor = overrides.outgoingBubbleBackground ?: MaterialTheme.colorScheme.primary
    val incomingBubbleColor = overrides.incomingBubbleBackground ?: MaterialTheme.colorScheme.surfaceVariant
    val outgoingTextColor = overrides.outgoingBubbleText ?: MaterialTheme.colorScheme.onPrimary
    val incomingTextColor = overrides.incomingBubbleText ?: MaterialTheme.colorScheme.onSurfaceVariant
    val tsT = com.ethora.chat.ui.i18n.rememberChatTranslator()
    val blockedIds by com.ethora.chat.core.store.BlockedUsers.ids.collectAsState()
    val suspendedPeers by com.ethora.chat.core.store.SuspendedPeers.suspended.collectAsState()
    val senderXmpp = message.user.xmppUsername ?: message.user.id
    // A blocked sender's message is a muted row (web F8); the day separator stays outside.
    if (!isUser && blockedIds.isNotEmpty() && com.ethora.chat.core.store.BlockedUsers.isBlocked(senderXmpp)) {
        Text(
            text = "${tsT("message.blockedUserName")}: ${tsT("message.blockedUser")}",
            style = MaterialTheme.typography.bodySmall,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp)
        )
        return
    }
    val senderSuspended = !isUser && !message.senderMasked &&
        senderXmpp.substringBefore('@') in suspendedPeers

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp)
            .onGloballyPositioned { rowCoordinates = it }
            // Key on body too — after an edit, only `body` changes (id is
            // stable), and without re-keying the gesture detector keeps the
            // original closure with the pre-edit `message`. That stale capture
            // is what caused long-press → Copy to put the OLD text on the
            // clipboard after an edit.
            .pointerInput(message.id, message.body) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        try { tryAwaitRelease() } finally { isPressed = false }
                    },
                    onTap = { offset ->
                        if (sendFailed && onFailedClick != null) {
                            val rowCoords = rowCoordinates
                            val coordsForBounds = surfaceCoordinates ?: bubbleCoordinates ?: rowCoords
                            if (coordsForBounds != null) {
                                val tapRoot = (rowCoords ?: coordsForBounds).localToRoot(Offset(offset.x, offset.y))
                                val topLeft = coordsForBounds.localToRoot(Offset(0f, 0f))
                                val bottomRight = coordsForBounds.localToRoot(Offset(coordsForBounds.size.width.toFloat(), coordsForBounds.size.height.toFloat()))
                                onFailedClick.invoke(
                                    tapRoot.x, tapRoot.y,
                                    topLeft.x, topLeft.y, bottomRight.x, bottomRight.y
                                )
                            }
                        }
                    },
                    onLongPress = { offset -> triggerLongPress(offset) }
                )
            },
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        // Avatar for received messages (left side) - only show for other users
        if (!isUser) {
            if (showAvatar && message.senderMasked) {
                MaskedSenderAvatar(modifier = Modifier.size(40.dp))
                Spacer(modifier = Modifier.width(12.dp))
            } else if (showAvatar) {
                UserAvatar(
                    user = message.user,
                    modifier = Modifier
                        .size(40.dp)
                        .clickable(enabled = onAvatarClick != null && message.user.name != "Deleted User") {
                            onAvatarClick?.invoke(message.user)
                        }
                )
                Spacer(modifier = Modifier.width(12.dp))
            } else {
                Spacer(modifier = Modifier.width(52.dp))
            }
        }
        
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = 280.dp)
                .onGloballyPositioned { bubbleCoordinates = it },
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            // Username - only show if showUsername is true and not from user
            if (!isUser && showUsername) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (message.senderMasked) tsT("user.suspendedAccount") else message.user.fullName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                        modifier = Modifier.padding(start = 8.dp, bottom = 6.dp)
                    )
                    if (senderSuspended) SuspendedBadge(modifier = Modifier.padding(start = 6.dp, bottom = 6.dp))
                }
            }
            
            Surface(
                modifier = Modifier
                    .scale(pressScale)
                    .clip(
                        RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = if (isUser) 20.dp else (if (showAvatar) 4.dp else 20.dp),
                            bottomEnd = if (isUser) (if (showAvatar) 4.dp else 20.dp) else 20.dp
                        )
                    )
                    .onGloballyPositioned { surfaceCoordinates = it },
                // Deleted bubbles render in a neutral, dimmed gray regardless
                // of sender — keeping the full primary colour for a deleted
                // own-message read as a normal active bubble. Match Telegram /
                // WhatsApp style.
                color = if (message.isDeleted == true)
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                else if (isUser)
                    outgoingBubbleColor
                else
                    incomingBubbleColor,
                shadowElevation = if (message.isDeleted == true) 0.dp else if (isUser) 3.dp else 1.dp,
                tonalElevation = 0.dp
            ) {
                // Per-message status indicators. Each MessageBubble renders its
                // OWN marker derived from this bubble's own `message` plus the
                // per-message `sendFailed` / `pendingMediaStatus` props (both
                // resolved at the call site by id-matching the queue, see
                // ChatRoomView). There is NO shared "isSending" flag across
                // bubbles — sending one message must not flip every other own
                // bubble.
                //
                //   pending          → clock icon (in flight)
                //   sendFailed       → error icon + outside "Sending failed" copy
                //   confirmed (sent) → green DoneAll
                //
                // States are mutually exclusive:
                //   isPendingState && !sendFailed && !mediaUploadInProgress
                //   sendFailed (overrides pending)
                //   showSentIcon = own && !pending && !mediaInFlight && !sendFailed
                val mediaInFlight = pendingMediaStatus == PendingMediaSendStatus.QUEUED ||
                    pendingMediaStatus == PendingMediaSendStatus.UPLOADING ||
                    pendingMediaStatus == PendingMediaSendStatus.READY_TO_SEND
                val showSendingIcon = isUser
                    && message.isDeleted != true
                    && !sendFailed
                    && (message.pending == true || mediaInFlight)
                val showFailedIcon = isUser && sendFailed && message.isDeleted != true
                val showSentIcon = isUser
                    && message.pending != true
                    && pendingMediaStatus == null
                    && !sendFailed
                    && message.isDeleted != true
                Column {
                    // Check if message is deleted
                    if (message.isDeleted == true) {
                        // Show deleted message UI (matches web: DeletedMessage component)
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Delete icon container
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Deleted",
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                            }
                            Text(
                                text = "This message was deleted.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                fontStyle = FontStyle.Italic
                            )
                        }
                    } else ModeratedBody(message.moderation ?: com.ethora.chat.core.models.Moderation("none")) {
                        Column {
                            // Show quoted message if it exists
                            parentMessage?.let { parent ->
                                QuotedMessage(
                                    message = parent,
                                    isUser = isUser,
                                    // A quote jumps to the quoted message; without a jump handler it opens the thread.
                                    onClick = onQuoteClick?.let { open -> { open(parent) } } ?: onOpenThread,
                                    modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 8.dp)
                                )
                            }

                            if (message.isMediafile == "true") {
                                // Media: an album for two or more visual files, file rows for the rest,
                                // then the caption typed with them (web MediaCaption).
                                val attachments = remember(message) { MessageAttachments.forMessage(message) }
                                val partition = remember(attachments) { MessageAttachments.partition(attachments) }
                                SensitiveMediaGate(message = message, isOwn = isUser) {
                                Column(
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp, vertical = 8.dp)
                                        .testTag(MessageBubbleTestTags.MEDIA_CONTENT)
                                ) {
                                    if (partition.tiles.isNotEmpty()) {
                                        AlbumGrid(
                                            tiles = partition.tiles,
                                            onTileClick = { index ->
                                                if (onAttachmentClick != null) {
                                                    onAttachmentClick.invoke(message, index)
                                                } else {
                                                    onMediaClick?.invoke(message.withAttachment(attachments[index]))
                                                }
                                            }
                                        )
                                        if (partition.rows.isNotEmpty()) Spacer(modifier = Modifier.height(4.dp))
                                    }
                                    partition.rows.forEachIndexed { rowPosition, row ->
                                        if (rowPosition > 0) Spacer(modifier = Modifier.height(4.dp))
                                        MediaMessage(
                                            message = message.withAttachment(row.attachment),
                                            isUser = isUser,
                                            onMediaClick = { msg ->
                                                if (onAttachmentClick != null) {
                                                    onAttachmentClick.invoke(message, row.index)
                                                } else {
                                                    onMediaClick?.invoke(msg)
                                                }
                                            }
                                        )
                                    }
                                    message.caption?.takeIf { it.isNotBlank() }?.let { caption ->
                                        Text(
                                            text = caption,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isUser) outgoingTextColor else incomingTextColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                }
                            } else {
                                // Show text message with formatting
                                MessageTranslationBlock(
                                    message = message,
                                    isUser = isUser,
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                ) { text ->
                                    FormattedMessageText(
                                        text = text,
                                        modifier = Modifier,
                                        textColor = if (isUser) outgoingTextColor else incomingTextColor,
                                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.4,
                                        onLongPress = { triggerLongPress(null) },
                                        onPressChange = { isPressed = it }
                                    )
                                }
                                val firstUrl = remember(message.body) { extractFirstUrl(message.body) }
                                if (!firstUrl.isNullOrBlank()) {
                                    UrlPreviewCard(
                                        url = firstUrl,
                                        isUser = isUser,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Time renders on every bubble inside, regardless of the
                    // `showTimestamp` grouping flag, so each message carries
                    // its own time + (own-only) sent indicator.
                    Row(
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(end = 10.dp, start = 10.dp, bottom = 6.dp, top = 0.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (message.isEdited == true && message.isDeleted != true) {
                            Text(
                                text = "edited",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUser) outgoingTextColor.copy(alpha = 0.7f) else incomingTextColor.copy(alpha = 0.6f),
                                fontStyle = FontStyle.Italic
                            )
                        }
                        Text(
                            text = formatTime(message.date),
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                message.isDeleted == true ->
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                isUser ->
                                    outgoingTextColor.copy(alpha = 0.7f)
                                else ->
                                    incomingTextColor.copy(alpha = 0.6f)
                            }
                        )
                        if (showSendingIcon) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "Sending",
                                tint = outgoingTextColor.copy(alpha = 0.75f),
                                modifier = Modifier
                                    .size(14.dp)
                                    .testTag(MessageBubbleTestTags.STATUS_SENDING)
                            )
                        }
                        if (showFailedIcon) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = "Send failed",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .size(14.dp)
                                    .testTag(MessageBubbleTestTags.STATUS_FAILED)
                            )
                        }
                        if (showSentIcon) {
                            // Web parity: single grey tick = sent, double grey = delivered,
                            // double brand blue = read.
                            val receiptState = receiptInfo?.state ?: com.ethora.chat.core.store.ReceiptState.SENT
                            Icon(
                                imageVector = if (receiptState == com.ethora.chat.core.store.ReceiptState.SENT) {
                                    Icons.Default.Done
                                } else {
                                    Icons.Default.DoneAll
                                },
                                contentDescription = when (receiptState) {
                                    com.ethora.chat.core.store.ReceiptState.SENT -> "Sent"
                                    com.ethora.chat.core.store.ReceiptState.DELIVERED -> "Delivered"
                                    com.ethora.chat.core.store.ReceiptState.SEEN -> "Read"
                                },
                                tint = if (receiptState == com.ethora.chat.core.store.ReceiptState.SEEN) {
                                    Color(0xFF0052CD)
                                } else {
                                    Color(0xFF8C8C8C)
                                },
                                modifier = Modifier
                                    .size(14.dp)
                                    .testTag(MessageBubbleTestTags.STATUS_SENT)
                            )
                        }
                    }
                }
            }
    
    // Reactions: chips under the bubble (web MessageReaction)
    if (showReactions && message.isDeleted != true) {
        message.reaction?.let { reactions ->
            if (reactions.isNotEmpty()) {
                ReactionsRow(
                    reactions = reactions,
                    isUser = isUser,
                    currentUserLocalPart = currentUserLocalPart,
                    onToggle = onReactionToggle,
                    modifier = Modifier.padding(top = 4.dp, start = 8.dp, end = 8.dp)
                )
            }
        }
    }

    // Thread pill: replies to this message (web thread reply count on the root)
    if (threadReplyCount > 0 && onOpenThread != null && message.isDeleted != true) {
        Text(
            text = if (threadReplyCount == 1) "1 reply" else "$threadReplyCount replies",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 4.dp, start = 12.dp, end = 12.dp)
                .clickable(onClickLabel = "Open thread") { onOpenThread() }
                .padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
            
    // Sending/failed status text stays OUTSIDE the bubble so the longer
            // "Sending failed. Tap to retry or delete." copy doesn't have to
            // squeeze into a small bubble. Timestamp and sent indicator now
            // render inside the bubble (above), WhatsApp-style.
            //
            // NOT gated on `showTimestamp` — every bubble owns its own
            // pending/failed marker. The previous gating dropped the failure
            // copy on any failed message that wasn't the last in a same-sender
            // group, so a failed bubble sandwiched between confirmed messages
            // looked identical to a sent one.
            if (isUser && (message.pending == true || pendingMediaStatus != null || sendFailed)) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (sendFailed && message.failedReason == com.ethora.chat.core.models.Message.FAILED_PEER_SUSPENDED) {
                            tsT("peer.suspended.notDelivered")
                        } else if (sendFailed) {
                            "⚠ Sending failed. Tap to retry or delete."
                        } else {
                            when (pendingMediaStatus) {
                                PendingMediaSendStatus.FAILED_WAITING_RETRY -> "failed, will retry"
                                PendingMediaSendStatus.PERMANENTLY_FAILED -> "failed"
                                PendingMediaSendStatus.READY_TO_SEND -> "retrying..."
                                PendingMediaSendStatus.UPLOADING -> "sending..."
                                PendingMediaSendStatus.QUEUED -> "sending..."
                                PendingMediaSendStatus.SENT,
                                null -> "sending..."
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sendFailed) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        }
                    )
                }
            }
        }

        // No avatar for sent messages (right side) - user's own messages don't show avatar
        if (isUser) {
            Spacer(modifier = Modifier.width(12.dp))
        }
    }
}

/**
 * User avatar component
 */
@Composable
fun UserAvatar(
    user: com.ethora.chat.core.models.User,
    modifier: Modifier = Modifier
) {
    val avatarUrl = user.profileImage
    val initials = remember(user.id, user.firstName, user.lastName, user.name, user.username) {
        val firstName = user.firstName
        val lastName = user.lastName
        val name = user.name
        val username = user.username
        
        when {
            !firstName.isNullOrBlank() -> firstName.first().uppercase()
            !lastName.isNullOrBlank() -> lastName.first().uppercase()
            !name.isNullOrBlank() -> name.first().uppercase()
            !username.isNullOrBlank() -> username.first().uppercase()
            else -> user.id.firstOrNull()?.uppercase() ?: "?"
        }
    }
    
    var imageLoadFailed by remember(avatarUrl) { mutableStateOf(false) }
    
    val hasValidAvatarUrl = avatarUrl != null && 
            avatarUrl.isNotBlank() && 
            avatarUrl != "none" && 
            avatarUrl.isNotEmpty()
    
    val shouldShowImage = hasValidAvatarUrl && !imageLoadFailed
    val shouldShowPlaceholder = !shouldShowImage
    
    android.util.Log.d("UserAvatar", "Rendering avatar for ${user.fullName}, profileImage: ${avatarUrl?.take(50)}, shouldShowImage: $shouldShowImage, shouldShowPlaceholder: $shouldShowPlaceholder, initials: $initials")
    
    Surface(
        modifier = modifier.clip(CircleShape),
        color = MaterialTheme.colorScheme.primaryContainer,
        shadowElevation = 1.dp,
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Show placeholder text when no image or image failed
            if (shouldShowPlaceholder) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            
            // Show image if available and not failed
            if (shouldShowImage) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = user.fullName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    onError = {
                        android.util.Log.w("UserAvatar", "Failed to load image: $avatarUrl, showing placeholder")
                        imageLoadFailed = true
                    },
                    onSuccess = {
                        android.util.Log.d("UserAvatar", "Successfully loaded image: $avatarUrl")
                        imageLoadFailed = false
                    }
                )
            }
        }
    }
}

/**
 * Formatted message text with Markdown and autolink support.
 *
 * Uses plain `Text` + a single `pointerInput` (instead of `ClickableText`)
 * so that long-press anywhere on the bubble's text reaches the bubble-level
 * long-press handler. `ClickableText` registers a `detectTapGestures` block
 * even when only `onTap` is provided, which consumes the full press-and-
 * hold lifecycle and prevents the parent Row's detector from firing — the
 * symptom users reported as "context menu only opens when I long-press the
 * timestamp or the padding, not the text itself."
 */
@Composable
private fun FormattedMessageText(
    text: String,
    modifier: Modifier = Modifier,
    textColor: androidx.compose.ui.graphics.Color,
    lineHeight: androidx.compose.ui.unit.TextUnit,
    onLongPress: (() -> Unit)? = null,
    onPressChange: ((Boolean) -> Unit)? = null
) {
    val uriHandler = LocalUriHandler.current
    val annotatedText = remember(text) {
        buildFormattedText(text, textColor)
    }
    var layoutResult by remember { mutableStateOf<androidx.compose.ui.text.TextLayoutResult?>(null) }

    Text(
        text = annotatedText,
        modifier = modifier.pointerInput(annotatedText, onLongPress, onPressChange) {
            detectTapGestures(
                onPress = {
                    onPressChange?.invoke(true)
                    try { tryAwaitRelease() } finally { onPressChange?.invoke(false) }
                },
                onLongPress = { onLongPress?.invoke() },
                onTap = { tapOffset ->
                    val layout = layoutResult ?: return@detectTapGestures
                    val charOffset = layout.getOffsetForPosition(tapOffset)
                    annotatedText.getStringAnnotations(tag = "URL", start = charOffset, end = charOffset)
                        .firstOrNull()
                        ?.let { annotation ->
                            if (!com.ethora.chat.core.store.ChatLinks.handle(annotation.item)) runCatching { uriHandler.openUri(annotation.item) }
                        }
                }
            )
        },
        style = MaterialTheme.typography.bodyMedium.copy(
            lineHeight = lineHeight,
            color = textColor
        ),
        onTextLayout = { layoutResult = it }
    )
}

/**
 * Data class for text formatting matches
 */
private data class TextMatch(val start: Int, val end: Int, val type: String)

/**
 * Build formatted text with Markdown and autolink
 */
private fun buildFormattedText(text: String, defaultColor: androidx.compose.ui.graphics.Color): AnnotatedString {
    val normalizedText = text
        .lineSequence()
        .joinToString("\n") { line ->
            when {
                line.trimStart().startsWith("- ") || line.trimStart().startsWith("* ") -> {
                    val cleaned = line.trimStart().drop(2)
                    "• $cleaned"
                }
                line.trimStart().startsWith("> ") -> {
                    val cleaned = line.trimStart().drop(2)
                    "❝ $cleaned"
                }
                else -> line
            }
        }

    return buildAnnotatedString {
        // URL pattern (http, https, www)
        val urlPattern = Pattern.compile(
            "(?i)\\b(https?://[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+|www\\.[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+)",
            Pattern.CASE_INSENSITIVE
        )
        
        // Markdown patterns
        val boldPattern = Pattern.compile("\\*\\*(.+?)\\*\\*")
        val italicPattern = Pattern.compile("\\*(.+?)\\*")
        val codePattern = Pattern.compile("`(.+?)`")
        
        val matches = mutableListOf<TextMatch>()
        
        // Find all URLs
        val urlMatcher = urlPattern.matcher(normalizedText)
        while (urlMatcher.find()) {
            matches.add(TextMatch(urlMatcher.start(), urlMatcher.end(), "url"))
        }
        
        // Find Markdown formatting (avoid overlapping with URLs)
        val boldMatcher = boldPattern.matcher(normalizedText)
        while (boldMatcher.find()) {
            val start = boldMatcher.start()
            val end = boldMatcher.end()
            // Check if this overlaps with a URL
            val overlapsUrl = matches.any { it.start < end && it.end > start }
            if (!overlapsUrl) {
                matches.add(TextMatch(start, end, "bold"))
            }
        }
        
        val italicMatcher = italicPattern.matcher(normalizedText)
        while (italicMatcher.find()) {
            val start = italicMatcher.start()
            val end = italicMatcher.end()
            val overlapsUrl = matches.any { it.start < end && it.end > start }
            val overlapsBold = matches.any { it.start < end && it.end > start && it.type == "bold" }
            if (!overlapsUrl && !overlapsBold) {
                matches.add(TextMatch(start, end, "italic"))
            }
        }
        
        val codeMatcher = codePattern.matcher(normalizedText)
        while (codeMatcher.find()) {
            val start = codeMatcher.start()
            val end = codeMatcher.end()
            val overlapsUrl = matches.any { it.start < end && it.end > start }
            if (!overlapsUrl) {
                matches.add(TextMatch(start, end, "code"))
            }
        }
        
        // Sort matches by start position
        matches.sortBy { it.start }
        
        // Build annotated string
        var currentIndex = 0
        for (match in matches) {
            val start = match.start
            val end = match.end
            val type = match.type
            // Add text before match
            if (start > currentIndex) {
                append(normalizedText.substring(currentIndex, start))
            }
            
            // Add formatted text
            when (type) {
                "url" -> {
                    val url = normalizedText.substring(start, end)
                    val fullUrl = if (url.startsWith("www.")) "https://$url" else url
                    withStyle(
                        style = SpanStyle(
                            color = defaultColor.copy(alpha = 0.8f),
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append(url)
                    }
                    addStringAnnotation(
                        tag = "URL",
                        annotation = fullUrl,
                        start = length - (end - start),
                        end = length
                    )
                }
                "bold" -> {
                    val content = normalizedText.substring(start + 2, end - 2) // Remove ** markers
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append(content)
                    }
                }
                "italic" -> {
                    val content = normalizedText.substring(start + 1, end - 1) // Remove * marker
                    withStyle(
                        style = SpanStyle(
                            fontStyle = FontStyle.Italic
                        )
                    ) {
                        append(content)
                    }
                }
                "code" -> {
                    val content = normalizedText.substring(start + 1, end - 1) // Remove ` markers
                    withStyle(
                        style = SpanStyle(
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            background = defaultColor.copy(alpha = 0.2f)
                        )
                    ) {
                        append(content)
                    }
                }
            }
            
            currentIndex = end
        }
        
        // Add remaining text
        if (currentIndex < normalizedText.length) {
            append(normalizedText.substring(currentIndex))
        }
    }
}

private fun extractFirstUrl(text: String): String? {
    val urlPattern = Pattern.compile(
        "(?i)\\b(https?://[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+|www\\.[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+)",
        Pattern.CASE_INSENSITIVE
    )
    val matcher = urlPattern.matcher(text)
    if (!matcher.find()) return null
    val raw = matcher.group()
    return if (raw.startsWith("www.")) "https://$raw" else raw
}

@Composable
private fun UrlPreviewCard(
    url: String,
    isUser: Boolean,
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
    val previewBg = if (com.ethora.chat.ui.styling.isDarkSurface(MaterialTheme.colorScheme.surface)) {
        MaterialTheme.colorScheme.surface
    } else {
        androidx.compose.ui.graphics.Color(0xFFF4F4F6)
    }
    val previewText = MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = modifier.clickable {
            if (!com.ethora.chat.core.store.ChatLinks.handle(url)) runCatching { uriHandler.openUri(url) }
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

/**
 * Quoted message for replies
 */
@Composable
private fun QuotedMessage(
    message: Message,
    isUser: Boolean,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .then(if (onClick != null) Modifier.clickable(onClickLabel = "Open thread") { onClick() } else Modifier),
        color = if (isUser) 
            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.1f) 
        else 
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.05f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Colored vertical bar
            Surface(
                modifier = Modifier
                    .width(3.dp)
                    .height(24.dp),
                shape = RoundedCornerShape(1.5.dp),
                color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
            ) {}
            
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = message.user.fullName,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUser) 
                        MaterialTheme.colorScheme.onPrimary 
                    else 
                        MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text(
                    text = if (message.isDeleted == true) "Message deleted" else message.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isUser) 
                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Reaction chips under a bubble (web MessageReaction): glyph and count per
 * shortcode. A chip I reacted with is highlighted and a tap toggles it. A long
 * press lists the reactors. Read-only when [onToggle] is null.
 */
@Composable
private fun ReactionsRow(
    reactions: Map<String, com.ethora.chat.core.models.ReactionMessage>,
    isUser: Boolean,
    currentUserLocalPart: String?,
    onToggle: ((String) -> Unit)?,
    modifier: Modifier = Modifier
) {
    // Per shortcode: count and reactor names, in first-seen order.
    val counts = LinkedHashMap<String, Int>()
    val reactorNames = LinkedHashMap<String, MutableList<String>>()
    reactions.forEach { (reactorId, reactionMsg) ->
        val name = listOfNotNull(
            reactionMsg.data["senderFirstName"]?.takeIf { it.isNotBlank() },
            reactionMsg.data["senderLastName"]?.takeIf { it.isNotBlank() }
        ).joinToString(" ").ifBlank { reactorId }
        reactionMsg.emoji.forEach { emoji ->
            counts[emoji] = (counts[emoji] ?: 0) + 1
            reactorNames.getOrPut(emoji) { mutableListOf() }.add(name)
        }
    }
    val mineSet: Set<String> = currentUserLocalPart
        ?.let { reactions[it]?.emoji?.toSet() }
        .orEmpty()
    var namesFor by remember { mutableStateOf<String?>(null) }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        counts.forEach { (emoji, count) ->
            val mine = emoji in mineSet
            val chipModifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (mine) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                )
                .border(
                    1.dp,
                    if (mine) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                    RoundedCornerShape(12.dp)
                )
                .combinedClickable(
                    enabled = true,
                    onClickLabel = emoji,
                    onClick = { onToggle?.invoke(emoji) },
                    onLongClickLabel = "Who reacted",
                    onLongClick = { namesFor = emoji }
                )
                .padding(horizontal = 8.dp, vertical = 2.dp)
            Row(
                modifier = chipModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = com.ethora.chat.core.reactions.ReactionEmojis.glyphFor(emoji),
                    fontSize = 14.sp
                )
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    namesFor?.let { emoji ->
        AlertDialog(
            onDismissRequest = { namesFor = null },
            title = {
                Text("${com.ethora.chat.core.reactions.ReactionEmojis.glyphFor(emoji)}  ${counts[emoji] ?: 0}")
            },
            text = {
                Column {
                    reactorNames[emoji].orEmpty().forEach { name ->
                        Text(text = name, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { namesFor = null }) { Text("Close") }
            }
        )
    }
}

private fun formatTime(date: java.util.Date): String {
    val formatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    return formatter.format(date)
}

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
