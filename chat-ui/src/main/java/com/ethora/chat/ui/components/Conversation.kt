package com.ethora.chat.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.e2ee.E2eeRuntime
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.MessageActionsProps
import com.ethora.chat.core.models.MessageAttachments
import com.ethora.chat.core.models.MessageProps
import com.ethora.chat.core.models.User
import com.ethora.chat.core.models.withAttachment
import com.ethora.chat.core.reactions.ReactionEmojis
import com.ethora.chat.core.store.ChatToasts
import com.ethora.chat.core.store.PendingMediaSendStatus
import com.ethora.chat.core.store.ReceiptInfo
import com.ethora.chat.core.threads.ThreadSupport

/** What the chat and its threads do with a message; the same rows and menu serve both. */
internal class ConversationActions(
    val viewModel: ChatRoomViewModel,
    val config: ChatConfig?,
    /** Every loaded message of the room, thread replies included. */
    val allMessages: List<Message>,
    /** My xmpp localpart: whose reactions are "mine". */
    val myLocalPart: String?,
    val isMine: (Message) -> Boolean,
    val receiptOf: (Message) -> ReceiptInfo?,
    val pendingMediaOf: (Message) -> PendingMediaSendStatus?,
    val onOpenFile: (Message) -> Unit,
    val onOpenProfile: (Message, User) -> Unit,
    val onEdit: (Message) -> Unit,
    val onDelete: (Message) -> Unit,
    /** Null inside a thread: a reply has no thread of its own. */
    val onOpenThread: ((Message) -> Unit)?
) {
    val interactive: Boolean = config?.disableInteractions != true
    val reactionsShown: Boolean = config?.disableReactions != true && config?.reactions?.enabled != false
    val canReact: Boolean = reactionsShown && interactive
    val quickReactions: List<String> = config?.reactions?.quickReactions
        ?.filter { it.isNotBlank() }?.take(8)?.takeIf { it.isNotEmpty() }
        ?: ReactionEmojis.DEFAULT_QUICK_REACTIONS
    val pickerEnabled: Boolean = config?.reactions?.picker != false
    val canReply: Boolean = config?.disableReplies != true && interactive && onOpenThread != null

    fun reactionsOfMine(message: Message): Set<String> = message.reaction?.get(myLocalPart)?.emoji?.toSet().orEmpty()

    fun hasFailed(message: Message, upload: PendingMediaSendStatus?): Boolean = isMine(message) && (
        message.sendFailed == true ||
            upload == PendingMediaSendStatus.FAILED_WAITING_RETRY ||
            upload == PendingMediaSendStatus.PERMANENTLY_FAILED
        )
}

/** The message under the long-press menu, and the one the full emoji picker is open for. */
@Stable
internal class MessageMenuState {
    var message by mutableStateOf<Message?>(null)
        private set
    var pickerFor by mutableStateOf<Message?>(null)
    var tap by mutableStateOf(Offset.Zero)
        private set

    /** The bubble, in root coordinates. */
    var bubble by mutableStateOf(Rect.Zero)
        private set

    /** The area the menu is placed in, in root coordinates. */
    var area by mutableStateOf(Rect.Zero)

    fun open(message: Message, tap: Offset, bubble: Rect) {
        this.tap = tap
        this.bubble = bubble
        this.message = message
    }

    fun close() {
        message = null
    }
}

/** One message with its gestures, as the chat and a thread show it. */
@Composable
internal fun ConversationMessage(
    message: Message,
    actions: ConversationActions,
    menu: MessageMenuState,
    parentMessage: Message? = null,
    threadReplies: List<Message> = emptyList(),
    highlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isMine = actions.isMine(message)
    val custom = actions.config?.customComponents?.customMessageComponent
    if (custom != null) {
        custom(MessageProps(message = message, isUser = isMine, isReply = message.isReply == true))
        return
    }
    val focus = LocalFocusManager.current
    val upload = actions.pendingMediaOf(message)
    MessageBubble(
        message = message,
        isUser = isMine,
        parentMessage = parentMessage,
        onMediaClick = actions.onOpenFile,
        onAttachmentClick = { source, index ->
            MessageAttachments.forMessage(source).getOrNull(index)?.let { actions.onOpenFile(source.withAttachment(it)) }
        },
        onLongPress = if (!actions.interactive) null else { x, y, left, top, right, bottom ->
            focus.clearFocus()
            menu.open(message, Offset(x, y), Rect(left, top, right, bottom))
        },
        onAvatarClick = { user -> actions.onOpenProfile(message, user) },
        pendingMediaStatus = upload,
        sendFailed = actions.hasFailed(message, upload),
        showReactions = actions.reactionsShown,
        onReactionToggle = if (actions.canReact) ({ actions.viewModel.toggleReaction(message, it) }) else null,
        currentUserLocalPart = actions.myLocalPart,
        onOpenThread = actions.onOpenThread?.let { open -> { open(message) } },
        threadReplyCount = threadReplies.size,
        threadUsers = threadReplies.map { it.user },
        receiptInfo = if (isMine && message.pending != true) actions.receiptOf(message) else null,
        onRetry = { actions.viewModel.resendMessage(message.id) },
        hidden = menu.message?.id == message.id && actions.config?.customComponents?.customMessageActionsComponent == null,
        highlighted = highlighted,
        modifier = modifier
    )
}

/** The long-press menu and the emoji sheet it leads to. Placed in the box [MessageMenuState.area] describes. */
@Composable
internal fun ConversationMenu(menu: MessageMenuState, actions: ConversationActions) {
    val clipboard = LocalClipboardManager.current
    menu.message?.let { pressed ->
        // The list may have a newer copy (a reaction, the server's echo) than the one pressed.
        val message = actions.allMessages.firstOrNull { it.id == pressed.id } ?: pressed
        val isMine = actions.isMine(message)
        val copy = {
            clipboard.setText(AnnotatedString(copyTextOf(message)))
            ChatToasts.showKey("toast.copied")
        }
        BackHandler { menu.close() }
        val custom = actions.config?.customComponents?.customMessageActionsComponent
        if (custom != null) {
            custom(
                MessageActionsProps(
                    message = message,
                    isUser = isMine,
                    onCopy = copy,
                    onEdit = {
                        actions.onEdit(message)
                        menu.close()
                    },
                    onDelete = {
                        actions.onDelete(message)
                        menu.close()
                    },
                    onDismiss = menu::close
                )
            )
            return@let
        }
        val upload = actions.pendingMediaOf(message)
        val sender = rememberSender(message.user)
        val parent = quotedParent(message, actions).takeIf { actions.onOpenThread != null }
        MessageContextMenu(
            message = message,
            isUser = isMine,
            visible = true,
            tapX = menu.tap.x - menu.area.left,
            tapY = menu.tap.y - menu.area.top,
            boundsLeft = menu.bubble.left - menu.area.left,
            boundsTop = menu.bubble.top - menu.area.top,
            boundsRight = menu.bubble.right - menu.area.left,
            boundsBottom = menu.bubble.bottom - menu.area.top,
            containerWidthPx = menu.area.width,
            containerHeightPx = menu.area.height,
            onDismiss = menu::close,
            onCopy = copy,
            onEdit = { actions.onEdit(message) },
            onDelete = { actions.onDelete(message) },
            onResend = { actions.viewModel.resendMessage(message.id) },
            quickReactions = if (actions.canReact) actions.quickReactions else null,
            myReactions = actions.reactionsOfMine(message),
            pickerEnabled = actions.pickerEnabled,
            onReaction = if (actions.canReact) ({ actions.viewModel.toggleReaction(message, it) }) else null,
            onReply = if (actions.canReply) ({ actions.onOpenThread?.invoke(message) }) else null,
            onOpenPicker = { menu.pickerFor = message },
            canEdit = E2eeRuntime.canEditMessage(message),
            preview = {
                MessageBubbleContent(
                    message = message,
                    isUser = isMine,
                    parentMessage = parent,
                    sender = sender,
                    senderSuspended = false,
                    pendingMediaStatus = upload,
                    sendFailed = actions.hasFailed(message, upload),
                    receiptInfo = if (isMine && message.pending != true) actions.receiptOf(message) else null,
                    isCopy = true
                )
            },
            modifier = Modifier.fillMaxSize()
        )
    }
    menu.pickerFor?.let { message ->
        EmojiPickerSheet(
            mine = actions.reactionsOfMine(message),
            onPick = {
                actions.viewModel.toggleReaction(message, it)
                menu.pickerFor = null
            },
            onDismiss = { menu.pickerFor = null }
        )
    }
}

/** The caption of a file, else the text. A file without a caption gives its name. */
internal fun copyTextOf(message: Message): String =
    message.caption?.takeIf { it.isNotBlank() }
        ?: message.takeIf { it.isMedia() }?.let { it.originalName ?: it.fileName }?.takeIf { it.isNotBlank() }
        ?: message.body

/** The message a reply quotes: the loaded one, else a stub made of the reference it carries. */
internal fun quotedParent(message: Message, actions: ConversationActions): Message? {
    val reference = ThreadSupport.parseMessageReference(message.mainMessage) ?: return null
    val id = reference.id?.takeIf { it.isNotBlank() } ?: return null
    return actions.allMessages.firstOrNull { ThreadSupport.threadKey(it) == id || it.id == id }
        ?: Message(
            id = id,
            user = User(id = id, name = reference.userName),
            date = message.date,
            body = reference.text.orEmpty(),
            roomJid = message.roomJid
        )
}
