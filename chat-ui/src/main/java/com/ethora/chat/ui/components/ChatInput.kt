package com.ethora.chat.ui.components

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.ethora.chat.core.config.AttachmentsConfig
import com.ethora.chat.core.media.AudioWaveform
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.ChatToasts
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import com.ethora.chat.ui.styling.chatThemeOverrides
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * The composer: attach button, text field and one round button on the right that is the microphone
 * while there is nothing to send, and Send otherwise. Same layout and behaviour as RN `SendInput`.
 *
 * It draws no background of its own: the dock it sits in carries the surface and rounded top.
 */
@Composable
fun ChatInput(
    onSendMessage: (String, String?) -> Unit,
    onSendMedia: ((File, String) -> Unit)? = null,
    /**
     * Optional combo send. When the user types a caption alongside an
     * attachment and taps Send, this lambda receives the file, mime type,
     * caption, and reply target as a single dispatch — the SDK then
     * uploads the media first and only sends the caption text once the
     * media's XMPP stanza has been accepted. Hosts that wire this in get
     * "image + caption" ordering for free; hosts that don't fall back to
     * the old parallel-dispatch behavior (one `onSendMedia` + one
     * `onSendMessage`) without any code change.
     */
    onSendMediaWithCaption: ((File, String, String, String?) -> Unit)? = null,
    /**
     * Multi-file send: every selected file in one message, with the caption and the reply
     * target. Preferred over [onSendMedia] / [onSendMediaWithCaption] when wired.
     */
    onSendMediaBatch: ((List<Pair<File, String>>, String?, String?) -> Unit)? = null,
    onStartTyping: (() -> Unit)? = null,
    onStopTyping: (() -> Unit)? = null,
    editText: String? = null,
    onEditCancel: (() -> Unit)? = null,
    replyingToMessage: Message? = null,
    onReplyCancel: (() -> Unit)? = null,
    canSendMessage: Boolean = true,
    modifier: Modifier = Modifier,
    /** Sends a recorded voice message. The microphone shows when this is wired and `enableAudio` is on. */
    onSendVoice: ((VoiceClip) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val limits = remember { ChatStore.getConfig()?.attachments ?: AttachmentsConfig() }
    val voiceEnabled = onSendVoice != null && ChatStore.getConfig()?.enableAudio == true

    var text by remember { mutableStateOf(editText ?: "") }
    var files by remember { mutableStateOf<List<Pair<File, String>>>(emptyList()) }
    var isFocused by remember { mutableStateOf(false) }
    var showAttachSheet by remember { mutableStateOf(false) }
    var deniedKey by remember { mutableStateOf<String?>(null) }
    var previewVideo by remember { mutableStateOf<File?>(null) }
    val recorder = remember { VoiceRecorder(context.applicationContext, scope) }

    // One "composing" per typing session, one "paused" on blur, send or 3 s without typing.
    var idleTypingJob by remember { mutableStateOf<Job?>(null) }
    var composingSent by remember { mutableStateOf(false) }
    val stopTyping by rememberUpdatedState(onStopTyping)

    fun sendStop() {
        idleTypingJob?.cancel()
        if (composingSent) {
            composingSent = false
            stopTyping?.invoke()
        }
    }

    fun noteTyping() {
        if (editText != null) return
        if (!composingSent) {
            composingSent = true
            onStartTyping?.invoke()
        }
        idleTypingJob?.cancel()
        idleTypingJob = scope.launch {
            delay(3_000)
            composingSent = false
            stopTyping?.invoke()
        }
    }

    // Entering edit mode fills the field; leaving it clears what was being edited.
    var editedText by remember { mutableStateOf(editText) }
    LaunchedEffect(editText) {
        if (editText != editedText) {
            text = editText ?: ""
            editedText = editText
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            idleTypingJob?.cancel()
            if (composingSent) stopTyping?.invoke()
            // Never leave the microphone open behind a closed chat.
            recorder.cancel()
        }
    }

    fun limitReached() =
        ChatToasts.showKey("attachment.limit", isError = true, vars = mapOf("count" to limits.effectiveMaxFiles))

    fun addFiles(incoming: List<Pair<File, String>>) {
        val (fitting, tooLarge) = incoming.partition { it.first.length() <= limits.effectiveMaxFileBytes }
        tooLarge.forEach { (file, _) ->
            ChatToasts.showKey(
                "attachment.tooLarge",
                isError = true,
                vars = mapOf("name" to file.name, "max" to ComposerMedia.formatLimit(limits.effectiveMaxFileBytes))
            )
            file.delete()
        }
        val room = (limits.effectiveMaxFiles - files.size).coerceAtLeast(0)
        if (fitting.size > room) {
            limitReached()
            fitting.drop(room).forEach { it.first.delete() }
        }
        files = files + fitting.take(room)
    }

    fun importUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        scope.launch {
            val imported = withContext(Dispatchers.IO) { uris.map { ComposerMedia.importUri(context, it) } }
            if (imported.any { it == null }) ChatToasts.showKey("attachment.uploadFailed", isError = true)
            addFiles(imported.filterNotNull())
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(limits.effectiveMaxFiles.coerceAtLeast(2))
    ) { importUris(it) }
    val documentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { importUris(it) }

    // The camera app may outlive this process: the target path is saved.
    var cameraPath by rememberSaveable { mutableStateOf<String?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        val shot = cameraPath?.let(::File)
        cameraPath = null
        if (shot != null) {
            if (taken && shot.length() > 0) addFiles(listOf(shot to "image/jpeg")) else shot.delete()
        }
    }

    fun launchCamera() {
        val target = ComposerMedia.newCameraFile(context)
        cameraPath = target.absolutePath
        runCatching { cameraLauncher.launch(ComposerMedia.shareableUri(context, target)) }.onFailure {
            android.util.Log.e("ChatInput", "Could not open the camera", it)
            cameraPath = null
            target.delete()
        }
    }

    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) launchCamera() else deniedKey = "permission.camera"
    }
    val microphonePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) recorder.start() else deniedKey = "permission.microphone"
    }
    // Whatever the answer, the sheet opens: without library access it has no recents strip.
    val libraryPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { showAttachSheet = true }
    var libraryAsked by rememberSaveable { mutableStateOf(false) }

    fun onAttachClick() {
        if (files.size >= limits.effectiveMaxFiles) return limitReached()
        val permission = ComposerMedia.libraryPermission(context)
        if (libraryAsked || permission == null || ComposerMedia.canReadLibrary(context)) {
            showAttachSheet = true
        } else {
            libraryAsked = true
            libraryPermission.launch(arrayOf(permission))
        }
    }

    fun onCameraClick() {
        // Android refuses the camera intent when the app declares CAMERA but does not hold it.
        if (ComposerMedia.isDeclared(context, Manifest.permission.CAMERA) &&
            !ComposerMedia.isGranted(context, Manifest.permission.CAMERA)
        ) {
            cameraPermission.launch(Manifest.permission.CAMERA)
        } else {
            launchCamera()
        }
    }

    fun onMicClick() {
        if (!canSendMessage) return
        sendStop()
        if (ComposerMedia.isGranted(context, Manifest.permission.RECORD_AUDIO)) {
            recorder.start()
        } else {
            microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun onSendClick() {
        if (!canSendMessage) return
        sendStop()
        // Taken and cleared in one step, so a second tap has nothing left to send.
        val pendingFiles = files
        val pendingText = text.trim().takeIf { it.isNotEmpty() }
        val replyId = replyingToMessage?.id
        if (editText != null) {
            if (pendingText != null) {
                text = ""
                onSendMessage(pendingText, replyId)
            }
            return
        }
        if (pendingFiles.isEmpty() && pendingText == null) return
        files = emptyList()
        text = ""
        val single = pendingFiles.singleOrNull()
        when {
            pendingFiles.isEmpty() -> onSendMessage(pendingText!!, replyId)
            onSendMediaBatch != null -> onSendMediaBatch(pendingFiles, pendingText, replyId)
            single != null && pendingText != null && onSendMediaWithCaption != null ->
                onSendMediaWithCaption(single.first, single.second, pendingText, replyId)
            else -> {
                pendingFiles.forEach { onSendMedia?.invoke(it.first, it.second) }
                if (pendingText != null) onSendMessage(pendingText, replyId)
            }
        }
    }

    val canAttach = onSendMedia != null || onSendMediaBatch != null
    val hasContent = text.isNotBlank() || files.isNotEmpty()

    Column(modifier = modifier.fillMaxWidth()) {
        if (editText != null && onEditCancel != null) EditBanner(editText, onEditCancel)
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)) {
            replyingToMessage?.let { ReplyBanner(it) { onReplyCancel?.invoke() } }
            if (files.isNotEmpty()) {
                MediaTray(
                    files = files,
                    onRemove = { index ->
                        files[index].first.delete()
                        files = files.filterIndexed { i, _ -> i != index }
                    },
                    onOpenVideo = { previewVideo = it }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (recorder.isRecording) {
                    RecordingBar(recorder.elapsedSeconds, onCancel = recorder::cancel)
                } else {
                    if (canAttach && editText == null) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .testTag(ChatInputTestTags.ATTACH_BUTTON)
                                .clickable(role = Role.Button, onClick = ::onAttachClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(ChatIcons.Attach, t("action.attachFile"), Modifier.size(40.dp), tint = palette.icon)
                        }
                    }
                    MessageField(
                        value = text,
                        onValueChange = {
                            text = it
                            if (it.isBlank()) sendStop() else if (isFocused) noteTyping()
                        },
                        focused = isFocused,
                        onFocusChange = { focused ->
                            isFocused = focused
                            if (!focused) sendStop() else if (text.isNotBlank()) noteTyping()
                        },
                        placeholder = t("input.placeholder")
                    )
                }
                val showMic = voiceEnabled && !recorder.isRecording && !hasContent && editText == null
                when {
                    recorder.isRecording -> RoundActionButton(
                        icon = ChatIcons.Send,
                        iconSize = 40,
                        label = t("action.sendRecording"),
                        tag = ChatInputTestTags.SEND_BUTTON,
                        filled = true,
                        onClick = { recorder.stop()?.let { onSendVoice?.invoke(it) } }
                    )
                    showMic -> RoundActionButton(
                        icon = ChatIcons.Record,
                        iconSize = 22,
                        label = t("action.startRecording"),
                        tag = ChatInputTestTags.RECORD_BUTTON,
                        filled = true,
                        onClick = ::onMicClick
                    )
                    else -> RoundActionButton(
                        icon = ChatIcons.Send,
                        iconSize = 40,
                        label = t("action.send"),
                        tag = ChatInputTestTags.SEND_BUTTON,
                        filled = hasContent && canSendMessage,
                        onClick = ::onSendClick
                    )
                }
            }
        }
    }

    if (showAttachSheet && canAttach && editText == null) {
        AttachSheet(
            onClose = { showAttachSheet = false },
            onCamera = ::onCameraClick,
            onGallery = {
                galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
            },
            onDocument = { documentLauncher.launch(arrayOf("*/*")) },
            onPickRecent = { importUris(listOf(it)) }
        )
    }

    deniedKey?.let { key ->
        AlertDialog(
            onDismissRequest = { deniedKey = null },
            title = { Text(t("permission.requiredTitle")) },
            text = { Text(t(key)) },
            confirmButton = {
                TextButton(onClick = {
                    deniedKey = null
                    runCatching { context.startActivity(ComposerMedia.appSettingsIntent(context)) }
                }) { Text(t("action.openSettings")) }
            },
            dismissButton = { TextButton(onClick = { deniedKey = null }) { Text(t("action.cancel")) } }
        )
    }

    previewVideo?.let { file ->
        Dialog(
            onDismissRequest = { previewVideo = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                VideoPlayerView(
                    videoUrl = Uri.fromFile(file).toString(),
                    modifier = Modifier.align(Alignment.Center).fillMaxWidth().fillMaxHeight(0.7f)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(20.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                        .clickable(role = Role.Button) { previewVideo = null }
                        .semantics { contentDescription = t("action.close") },
                    contentAlignment = Alignment.Center
                ) { Text("✕", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

@Composable
private fun RowScope.MessageField(
    value: String,
    onValueChange: (String) -> Unit,
    focused: Boolean,
    onFocusChange: (Boolean) -> Unit,
    placeholder: String
) {
    val palette = chatPalette()
    val shape = RoundedCornerShape(20.dp)
    val textColor = chatThemeOverrides().inputTextColor ?: palette.text
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .weight(1f)
            .testTag(ChatInputTestTags.INPUT_FIELD)
            .onFocusChanged { onFocusChange(it.isFocused) },
        textStyle = LocalTextStyle.current.copy(color = textColor, fontSize = 16.sp),
        cursorBrush = SolidColor(palette.primary),
        decorationBox = { field ->
            Box(
                modifier = Modifier
                    .heightIn(min = 40.dp, max = 120.dp)
                    .clip(shape)
                    .background(palette.surfaceSecondary)
                    .border(1.dp, if (focused) palette.primary else Color.Transparent, shape)
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(placeholder, color = palette.textMuted, fontSize = 16.sp, maxLines = 1)
                }
                field()
            }
        }
    )
}

@Composable
private fun RoundActionButton(
    icon: ImageVector,
    iconSize: Int,
    label: String,
    tag: String,
    filled: Boolean,
    onClick: () -> Unit
) {
    val palette = chatPalette()
    Box(
        modifier = Modifier
            .size(40.dp)
            .alpha(if (filled) 1f else 0.5f)
            .clip(CircleShape)
            .background(if (filled) palette.icon else Color.Transparent)
            .testTag(tag)
            .clickable(enabled = filled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, label, Modifier.size(iconSize.dp), tint = if (filled) palette.textOnPrimary else palette.textMuted)
    }
}

/** Discard button, red dot, elapsed time: takes the field's place while the microphone is on. */
@Composable
private fun RowScope.RecordingBar(elapsedSeconds: Int, onCancel: () -> Unit) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (palette.dark) palette.surfaceSecondary else Color(0xFFFEE2E2))
            .testTag(ChatInputTestTags.RECORD_CANCEL)
            .clickable(role = Role.Button, onClick = onCancel)
            .semantics { contentDescription = t("action.stopRecording") },
        contentAlignment = Alignment.Center
    ) {
        Text(
            "×",
            color = if (palette.dark) palette.danger else Color(0xFFB91C1C),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
    Row(
        modifier = Modifier.weight(1f).heightIn(min = 40.dp).padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (palette.dark) palette.danger else Color(0xFFEF4444))
        )
        Text(
            AudioWaveform.formatClipTime(elapsedSeconds * 1000L),
            color = palette.text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Text(t("input.recording"), color = palette.textSecondary, fontSize = 13.sp, maxLines = 1)
    }
}

/** Picked files waiting to be sent: 70 dp tiles in one row that scrolls sideways. */
@Composable
private fun MediaTray(files: List<Pair<File, String>>, onRemove: (Int) -> Unit, onOpenVideo: (File) -> Unit) {
    val t = rememberChatTranslator()
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            // Room for the remove buttons that stick out of the tiles.
            .padding(top = 4.dp, bottom = 8.dp, end = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        files.forEachIndexed { index, (file, mimeType) ->
            Box(Modifier.size(70.dp)) {
                when {
                    mimeType.startsWith("image/") -> AsyncImage(
                        model = file,
                        contentDescription = file.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(shape)
                    )
                    mimeType.startsWith("video/") -> VideoTile(
                        file = file,
                        modifier = Modifier.fillMaxSize().clip(shape).clickable { onOpenVideo(file) }
                    )
                    else -> Icon(ChatIcons.File, file.name, Modifier.fillMaxSize(), tint = Color.Unspecified)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable(role = Role.Button) { onRemove(index) }
                        .semantics { contentDescription = t("attachment.remove") },
                    contentAlignment = Alignment.Center
                ) {
                    Text("×", color = Color.White, fontSize = 12.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun VideoTile(file: File, modifier: Modifier) {
    val frame by produceState<android.graphics.Bitmap?>(null, file) {
        value = withContext(Dispatchers.IO) { ComposerMedia.videoFrame(file) }
    }
    Box(modifier.background(Color(0xFF1A1A1A)), contentAlignment = Alignment.Center) {
        frame?.let {
            androidx.compose.foundation.Image(
                bitmap = remember(it) { it.asImageBitmap() },
                contentDescription = file.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)))
        Text("▶", color = Color.White, fontSize = 24.sp)
    }
}

/** "Edit Message" strip above the composer, with the original text and a close button. */
@Composable
private fun EditBanner(text: String, onClose: () -> Unit) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.icon.copy(alpha = 0.05f), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(Modifier.weight(1f).height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            Icon(ChatIcons.Edit, null, Modifier.size(24.dp), tint = palette.icon)
            Box(Modifier.padding(horizontal = 20.dp).width(1.dp).fillMaxHeight().background(palette.icon))
            Column {
                Text(t("message.editTitle"), color = palette.textSecondary, fontSize = 12.sp)
                Text(text, color = palette.text, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        BannerClose(t("action.cancel"), onClose)
    }
}

@Composable
private fun ReplyBanner(message: Message, onClose: () -> Unit) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(palette.surfaceSecondary)
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(palette.primary))
        Column(Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(message.user.fullName, color = palette.senderName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(message.body, color = palette.text, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        BannerClose(t("action.cancel"), onClose)
    }
}

@Composable
private fun BannerClose(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) { Text("×", color = Color(0xFF888888), fontSize = 24.sp) }
}

/**
 * Stable testTag identifiers for [ChatInput]'s child affordances.
 *
 * Compose UI tests in this repo and Maestro flows in the host
 * sample app (`ethora-sample-android/.maestro/`) resolve UI nodes
 * by these tags, so renaming a tag breaks tests in both layers.
 * Do not change a value without updating both consumers.
 */
object ChatInputTestTags {
    const val INPUT_FIELD = "chat_input"
    const val SEND_BUTTON = "chat_send_button"
    const val ATTACH_BUTTON = "chat_attach_button"
    const val RECORD_BUTTON = "chat_record_button"
    const val RECORD_CANCEL = "chat_record_cancel"
}
