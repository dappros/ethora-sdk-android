package com.ethora.chat.ui.components

import com.ethora.chat.core.config.ChatEvent
import com.ethora.chat.core.config.MessageType
import com.ethora.chat.core.config.OutgoingSendInput
import com.ethora.chat.core.config.SendDecision
import com.ethora.chat.core.e2ee.AttachmentRoute
import com.ethora.chat.core.e2ee.E2eeRuntime
import com.ethora.chat.core.e2ee.SealedUpload
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.MessageAttachment
import com.ethora.chat.core.models.MessageAttachments
import com.ethora.chat.core.models.User
import com.ethora.chat.core.networking.AuthAPIHelper
import com.ethora.chat.core.service.LogoutService
import com.ethora.chat.core.store.ChatEventDispatcher
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.MessageStore
import com.ethora.chat.core.store.PendingMediaSend
import com.ethora.chat.core.store.PendingMediaSendQueue
import com.ethora.chat.core.store.PendingMediaSendStatus
import com.ethora.chat.core.store.PendingMediaUploadPayload
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.core.threads.ThreadSupport
import com.ethora.chat.core.xmpp.XMPPClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Collections
import java.util.Date
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * The `mainMessage` JSON a reply carries (web createMainMessageForThread), built
 * from the parent when it is loaded, else from its id alone. Null when not a reply.
 */
internal fun replyMainMessage(roomJid: String, parentId: String?): String? {
    if (parentId == null) return null
    val parent = MessageStore.getMessagesForRoom(roomJid)
        .firstOrNull { ThreadSupport.threadKey(it) == parentId || it.id == parentId }
        ?: Message(id = parentId, user = User(id = ""), date = Date(), body = "", roomJid = roomJid)
    return ThreadSupport.createMainMessageForThread(parent)
}

/**
 * Uploads and sends what waits in [PendingMediaSendQueue], for every room. It belongs to the
 * process, not to a room screen: leaving the room, or never opening it again after a restart, does
 * not stop an upload that was started there.
 */
internal object PendingMediaSender {
    private const val TAG = "PendingMediaSender"
    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
    private val inFlight: MutableSet<String> = Collections.newSetFromMap(ConcurrentHashMap<String, Boolean>())

    fun process(client: XMPPClient) {
        scope.launch { processDue(client) }
    }

    private val heldRooms = HashSet<String>()
    private var holdWatch: kotlinx.coroutines.Job? = null

    /** Goes on with the attachments of [roomJid] once the server has said whether it is encrypted. */
    private fun waitForRoom(roomJid: String) {
        if (!E2eeRuntime.isEnabled()) return
        heldRooms.add(roomJid)
        if (holdWatch?.isActive == true) return
        holdWatch = scope.launch {
            RoomStore.rooms.first { rooms -> rooms.any { it.jid in heldRooms && it.e2eeKnown && !it.isPlaceholder } }
            heldRooms.clear()
            holdWatch = null
            LogoutService.peekXMPPClient()?.let { process(it) }
        }
    }

    /** A caption sent as its own text (`attachments.captionMode = separate`), where its media went. */
    private suspend fun sendCaption(client: XMPPClient, item: PendingMediaSend, caption: String, user: User) {
        val roomJid = item.roomJid
        val mainMessage = replyMainMessage(roomJid, item.replyToMessageId)
        val input = OutgoingSendInput(
            roomJid = roomJid, messageType = MessageType.TEXT, text = caption, parentMessageId = item.replyToMessageId
        )
        val decision = ChatStore.getConfig()?.onBeforeSend?.invoke(input)
        if (decision is SendDecision.Cancel) return
        val text = (decision as? SendDecision.Proceed)?.input?.text ?: caption
        if (text.isBlank()) return
        val id = "send-text-message:${UUID.randomUUID()}"
        val timestamp = maxOf(System.currentTimeMillis(), MessageStore.lastKnownTimestamp(roomJid) + 1)
        if (ChatStore.getConfig()?.disableSentLogic != true) {
            MessageStore.addMessage(
                roomJid,
                Message(
                    id = id, body = text, user = user, date = Date(timestamp), timestamp = timestamp,
                    roomJid = roomJid, pending = true, xmppId = id, xmppFrom = "$roomJid/${user.id}",
                    isReply = item.isReply,
                    mainMessage = mainMessage,
                    showInChannel = if (item.isReply) item.replyShownInChannel.toString() else null
                )
            )
        }
        val sentId = try {
            client.sendMessage(
                roomJID = roomJid,
                messageBody = text,
                firstName = user.firstName,
                lastName = user.lastName,
                photo = user.profileImage,
                walletAddress = user.walletAddress,
                isReply = item.isReply,
                showInChannel = item.replyShownInChannel,
                mainMessage = mainMessage,
                customId = id,
                translateSource = com.ethora.chat.core.store.ReaderLanguageStore
                    .outgoingTranslateSource(ChatStore.getConfig())
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        if (sentId != null) {
            ChatEventDispatcher.emit(ChatEvent.MessageSent(roomJid, id, MessageType.TEXT, user, text = text))
        } else if (MessageStore.markSendFailedIfStillPending(roomJid, id)) {
            ChatEventDispatcher.emit(
                ChatEvent.MessageFailed(
                    roomJid = roomJid,
                    messageType = MessageType.TEXT,
                    text = text,
                    error = IllegalStateException("sendMessage returned null")
                )
            )
        }
    }

    /** Picks up the server's copy of what was just sent, in case the live one was missed. */
    private suspend fun fetchEcho(client: XMPPClient, roomJid: String) {
        if (!client.isFullyConnected()) return
        try {
            client.promoteRoomHistory(roomJid)
            val latest = client.getHistory(roomJid, max = 10, beforeMessageId = null)
            if (latest.isNotEmpty()) MessageStore.addMessages(roomJid, latest)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.w(TAG, "Echo fetch failed", e)
        }
    }

    private suspend fun processDue(client: XMPPClient) {
        val currentUser = UserStore.currentUser.value ?: return
        val token = UserStore.token.value ?: currentUser.token ?: return
        val dueItems = PendingMediaSendQueue.dueItems()

        dueItems.forEach { item ->
            if (!inFlight.add(item.id)) return@forEach
            try {
                val route = E2eeRuntime.attachmentRoute(item.roomJid, item.e2ee)
                if (route == AttachmentRoute.HOLD) {
                    if (!E2eeRuntime.isEnabled()) {
                        // Queued for an encrypted room, and encryption has been turned off since.
                        markPendingMediaFailed(item, IllegalStateException("The room is encrypted and encryption is off"))
                        return@forEach
                    }
                    PendingMediaSendQueue.update(item.id) { it.copy(status = PendingMediaSendStatus.QUEUED) }
                    waitForRoom(item.roomJid)
                    return@forEach
                }
                // In an encrypted room each file is sealed before it leaves the device: the
                // server gets opaque bytes under a random name, the key goes in the stanza body.
                val sealRoom = route == AttachmentRoute.SEALED
                var working = PendingMediaSendQueue.update(item.id) {
                    it.copy(status = PendingMediaSendStatus.UPLOADING, e2ee = if (sealRoom) true else it.e2ee)
                } ?: return@forEach

                // Upload every file that has no payload yet. Each finished upload is saved
                // at once, so a retry after a later failure never uploads a file twice.
                val files = working.effectiveFiles.toMutableList()
                for (index in files.indices) {
                    // An upload in clear is of no use once the room turned out to be encrypted.
                    if (files[index].uploaded != null && (!sealRoom || files[index].sealedKey != null)) continue
                    val file = File(files[index].localFilePath)
                    if (!file.exists() || !file.canRead()) {
                        markPendingMediaFailed(
                            working,
                            IllegalStateException("Queued file is missing or unreadable")
                        )
                        return@forEach
                    }

                    var sealedKey: String? = null
                    val progressKey = files[index].localFilePath
                    val onProgress = { fraction: Float ->
                        com.ethora.chat.core.media.UploadProgress.set(progressKey, fraction)
                    }
                    val uploadResult = try { withContext(Dispatchers.IO) {
                        if (sealRoom) {
                            val sealed = try {
                                SealedUpload.seal(
                                    source = file,
                                    mimetype = files[index].mimeType,
                                    originalName = files[index].fileName,
                                    outDir = File(appCacheDir(), "sealed")
                                )
                            } catch (e: Exception) {
                                android.util.Log.e(TAG, "Sealing the attachment failed", e)
                                return@withContext null
                            }
                            try {
                                sealedKey = sealed.keyMaterial
                                AuthAPIHelper.uploadFile(
                                    file = sealed.file,
                                    mimeType = SealedUpload.SEALED_MIMETYPE,
                                    token = token,
                                    baseUrl = ChatStore.getEffectiveBaseUrl(),
                                    chatName = working.roomJid.substringBefore('@'),
                                    clientEncrypted = true,
                                    onProgress = onProgress
                                )
                            } finally {
                                sealed.file.delete()
                            }
                        } else {
                            AuthAPIHelper.uploadFile(
                                file = file,
                                mimeType = files[index].mimeType,
                                token = token,
                                baseUrl = ChatStore.getEffectiveBaseUrl(),
                                chatName = working.roomJid.substringBefore('@'),
                                onProgress = onProgress
                            )
                        }
                    } } catch (blocked: com.ethora.chat.core.networking.UploadBlockedSensitiveException) {
                        withdrawBlockedMedia(working, blocked)
                        return@forEach
                    } finally {
                        com.ethora.chat.core.media.UploadProgress.clear(progressKey)
                    }
                    if (uploadResult == null) {
                        markPendingMediaFailed(working, IllegalStateException("Upload failed"))
                        ChatEventDispatcher.emit(
                            ChatEvent.MediaUploadResult(
                                roomJid = working.roomJid,
                                fileName = working.fileName,
                                mimeType = working.mimeType,
                                success = false,
                                error = IllegalStateException("Upload failed")
                            )
                        )
                        return@forEach
                    }

                    ChatEventDispatcher.emit(
                        ChatEvent.MediaUploadResult(
                            roomJid = working.roomJid,
                            fileName = uploadResult.filename,
                            mimeType = uploadResult.mimetype,
                            success = true
                        )
                    )
                    files[index] = files[index].copy(
                        uploaded = PendingMediaUploadPayload.from(uploadResult),
                        sealedKey = sealedKey
                    )
                    working = PendingMediaSendQueue.update(working.id) {
                        it.withFiles(files.toList()).copy(nextRetryAt = 0L)
                    } ?: return@forEach
                }

                val uploadResults = files.map { file ->
                    val uploaded = checkNotNull(file.uploaded).toFileUploadResult()
                    // What the recorder measured wins: the server does not probe sealed or m4a files.
                    uploaded.copy(
                        duration = file.duration ?: uploaded.duration,
                        waveForm = file.waveForm ?: uploaded.waveForm
                    )
                }
                working = PendingMediaSendQueue.update(working.id) {
                    it.copy(status = PendingMediaSendStatus.READY_TO_SEND, nextRetryAt = 0L)
                } ?: return@forEach

                // A sealed upload is ciphertext: the bubble keeps the local picture until the echo.
                if (!sealRoom) updateOptimisticMediaMessage(working, uploadResults)

                if (!client.isFullyConnected() && !client.ensureConnected(15_000)) {
                    markPendingMediaFailed(working, IllegalStateException("XMPP not connected"))
                    return@forEach
                }

                // Entries queued before the caption moved onto the media message still send it
                // as a follow-up text (captionMessageId is set only for those).
                // attachments.captionMode: inline (default) rides on the media; separate follows as text.
                val inlineCaption = ChatStore.getConfig()?.attachments?.captionMode !=
                    com.ethora.chat.core.config.AttachmentsConfig.CAPTION_SEPARATE
                val mediaCaption = if (working.captionMessageId == null && inlineCaption) working.caption else null
                val sealedKeys = files.mapNotNull { it.sealedKey }
                // The upload took a while: the room may be known better by now.
                if (E2eeRuntime.attachmentRoute(working.roomJid, working.e2ee) != route) {
                    PendingMediaSendQueue.update(working.id) { it.copy(status = PendingMediaSendStatus.QUEUED) }
                    // After this pass has let go of the item.
                    scope.launch {
                        kotlinx.coroutines.yield()
                        process(client)
                    }
                    return@forEach
                }
                val sealed = sealRoom
                if (sealed && sealedKeys.size != files.size) {
                    // A clear file in an encrypted room would leak it: never send.
                    markPendingMediaFailed(working, IllegalStateException("Attachment is not sealed"))
                    return@forEach
                }
                val mediaData = buildMediaData(working.roomJid, uploadResults, currentUser, mediaCaption, working.replyToMessageId, working.threadOnly)
                    .let { data -> if (sealed) data + ("e2eeKeys" to sealedKeys) else data }
                val sent = try {
                    client.sendMediaMessage(working.roomJid, mediaData, working.messageId)
                } catch (e: Exception) {
                    android.util.Log.e(TAG, "Error sending queued media message via XMPP", e)
                    false
                }

                // Separate caption: sent once, after the media send settled, whatever the outcome.
                val separateCaption = working.caption?.takeIf {
                    !inlineCaption && it.isNotBlank() && working.captionMessageId == null
                }
                if (separateCaption != null) {
                    PendingMediaSendQueue.update(working.id) { it.copy(caption = null) }
                    working = working.copy(caption = null)
                    sendCaption(client, working, separateCaption, currentUser)
                }
                if (sent) {
                    // Dispatch any companion caption text BEFORE removing the
                    // queue entry, so that if the dispatch throws / the
                    // ViewModel is cancelled, the caption isn't silently lost.
                    val pendingCaption = working.caption
                    val pendingReply = working.replyToMessageId
                    val pendingCaptionId = working.captionMessageId
                    PendingMediaSendQueue.remove(working.id, deleteLocalFile = true)
                    if (!pendingCaption.isNullOrBlank() && !pendingCaptionId.isNullOrBlank()) {
                        // Legacy entry: the optimistic caption bubble was added at send time.
                        // Send the text with customId so the echo merges into that row.
                        scope.launch {
                            val sentId = try {
                                client.sendMessage(
                                    roomJID = working.roomJid,
                                    messageBody = pendingCaption,
                                    firstName = currentUser.firstName,
                                    lastName = currentUser.lastName,
                                    photo = currentUser.profileImage,
                                    walletAddress = currentUser.walletAddress,
                                    isReply = working.isReply,
                                    showInChannel = working.replyShownInChannel,
                                    mainMessage = replyMainMessage(working.roomJid, pendingReply),
                                    customId = pendingCaptionId
                                )
                            } catch (e: Exception) {
                                android.util.Log.e(
                                    TAG,
                                    "Caption send threw after media XMPP send succeeded",
                                    e
                                )
                                null
                            }
                            if (sentId == null) {
                                // Downgrade-safe flip — if the server already
                                // echoed this caption while we were awaiting
                                // `sendMessage`, the helper returns false and
                                // we leave the row in its confirmed state.
                                MessageStore.markSendFailedIfStillPending(
                                    working.roomJid,
                                    pendingCaptionId
                                )
                            }
                        }
                    }
                    scope.launch { fetchEcho(client, working.roomJid) }
                    ChatEventDispatcher.emit(
                        ChatEvent.MessageSent(
                            roomJid = working.roomJid,
                            messageId = working.messageId,
                            messageType = MessageType.MEDIA,
                            user = currentUser,
                            metadata = mapOf(
                                "location" to uploadResults.first().location,
                                "mimetype" to uploadResults.first().mimetype
                            )
                        )
                    )
                } else {
                    markPendingMediaFailed(working, IllegalStateException("Failed to send media message via XMPP"))
                }
            } finally {
                inFlight.remove(item.id)
            }
        }
    }

    /**
     * The server refused a file as explicit content (web F1): never retried, the message is
     * withdrawn entirely (no tombstone) and the sender is told why.
     */
    private fun withdrawBlockedMedia(item: PendingMediaSend, error: Throwable) {
        PendingMediaSendQueue.remove(item.id, deleteLocalFile = true)
        MessageStore.removeMessage(item.roomJid, item.messageId)
        com.ethora.chat.core.store.ChatToasts.showKey(
            "ts.upload.blocked", isError = true, titleKey = "ts.upload.blockedTitle", long = true
        )
        ChatEventDispatcher.emit(
            ChatEvent.MessageFailed(
                roomJid = item.roomJid,
                messageType = MessageType.MEDIA,
                error = error,
                metadata = mapOf("fileName" to item.fileName, "mimeType" to item.mimeType)
            )
        )
    }

    /** On Android `java.io.tmpdir` is the app's cache directory. */
    private fun appCacheDir(): File = File(System.getProperty("java.io.tmpdir") ?: ".")

    private fun markPendingMediaFailed(item: PendingMediaSend, error: Throwable) {
        // Honor RetryConfig: when autoRetry is false (default) the item goes
        // straight to PERMANENTLY_FAILED and we never schedule a delayed retry.
        // The in-flight send that just failed is allowed to complete naturally
        // (we are inside its finally block); future scheduling is suppressed.
        val retryCfg = ChatStore.getConfig()?.retryConfig
            ?: com.ethora.chat.core.config.RetryConfig()
        val failed = PendingMediaSendQueue.update(item.id) {
            it.failedForRetry(
                autoRetry = retryCfg.autoRetry,
                maxAttempts = retryCfg.maxAttempts
            )
        }
        ChatEventDispatcher.emit(
            ChatEvent.MessageFailed(
                roomJid = item.roomJid,
                messageType = MessageType.MEDIA,
                error = error,
                metadata = mapOf("fileName" to item.fileName, "mimeType" to item.mimeType)
            )
        )
        if (!retryCfg.autoRetry) return
        failed?.let { failedItem ->
            // Only schedule a follow-up if the item is still in the retry
            // window. PERMANENTLY_FAILED items are user-action only.
            if (failedItem.status != PendingMediaSendStatus.FAILED_WAITING_RETRY) return
            scope.launch {
                val delayMs = (failedItem.nextRetryAt - System.currentTimeMillis()).coerceAtLeast(0L)
                kotlinx.coroutines.delay(delayMs)
                LogoutService.peekXMPPClient()?.let { process(it) }
            }
        }
    }

    private fun updateOptimisticMediaMessage(
        item: PendingMediaSend,
        uploadResults: List<com.ethora.chat.core.networking.FileUploadResult>
    ) {
        val existing = MessageStore.getMessagesForRoom(item.roomJid)
            .firstOrNull { it.id == item.messageId }
        val first = uploadResults.first()
        val updated = existing?.copy(
            location = first.location,
            locationPreview = first.locationPreview,
            fileName = first.filename,
            mimetype = first.mimetype,
            originalName = first.originalName,
            size = first.size,
            attachments = if (uploadResults.size > 1) uploadResults.map { it.toMessageAttachment() } else null,
            pending = true
        ) ?: return
        MessageStore.updateMessage(item.roomJid, updated)
    }

    private fun com.ethora.chat.core.networking.FileUploadResult.toMessageAttachment(): MessageAttachment =
        MessageAttachment(
            attachmentId = attachmentId,
            location = location,
            locationPreview = locationPreview,
            mimetype = mimetype,
            originalName = originalName,
            fileName = filename,
            size = size,
            duration = duration
        )

    private fun buildMediaData(
        roomJid: String,
        uploadResults: List<com.ethora.chat.core.networking.FileUploadResult>,
        currentUser: com.ethora.chat.core.models.User,
        caption: String?,
        replyToMessageId: String? = null,
        threadOnly: Boolean = false
    ): Map<String, Any> {
        val uploadResult = uploadResults.first()
        val xmppHost = ChatStore.getEffectiveXmppSettings().host
        val senderJID = currentUser.xmppUsername?.let { "$it@$xmppHost" } ?: ""
        return buildMap {
            put("senderJID", senderJID)
            put("senderFirstName", currentUser.firstName ?: "")
            put("senderLastName", currentUser.lastName ?: "")
            put("senderWalletAddress", currentUser.walletAddress ?: "")
            put("isSystemMessage", "false")
            put("tokenAmount", "0")
            put("receiverMessageId", "0")
            put("mucname", RoomStore.getRoomByJid(roomJid)?.name ?: "")
            put("photoURL", currentUser.profileImage ?: "")
            put("isMediafile", "true")
            put("createdAt", uploadResult.createdAt)
            put("expiresAt", uploadResult.expiresAt ?: "")
            put("fileName", uploadResult.filename)
            put("isVisible", uploadResult.isVisible?.toString() ?: "true")
            put("location", uploadResult.location)
            put("locationPreview", uploadResult.locationPreview ?: "")
            put("mimetype", uploadResult.mimetype)
            put("originalName", uploadResult.originalName)
            put("ownerKey", uploadResult.ownerKey ?: "")
            put("size", uploadResult.size)
            put("duration", uploadResult.duration ?: "")
            put("updatedAt", uploadResult.updatedAt ?: "")
            put("userId", uploadResult.userId ?: currentUser.id)
            put("waveForm", uploadResult.waveForm ?: "")
            put("attachmentId", uploadResult.attachmentId ?: "")
            // Web: `attachments` only when there is more than one file; the flat
            // fields above describe the first file for readers that predate it.
            if (uploadResults.size > 1) {
                put("attachments", MessageAttachments.serialize(uploadResults.map { it.toMessageAttachment() }))
            }
            if (!caption.isNullOrBlank()) put("caption", caption)
            // Trust & Safety: only when a file was flagged, so other stanzas stay byte-identical.
            uploadResults.firstOrNull { it.sensitive }?.let { flagged ->
                put("isSensitive", "true")
                flagged.sensitiveCategory?.takeIf { it.isNotBlank() }?.let { put("sensitiveCategory", it) }
            }
            // Web parity: a reply to a message carries the parent reference JSON.
            put("isReply", (replyToMessageId != null).toString())
            put("showInChannel", (!threadOnly).toString())
            put("mainMessage", replyMainMessage(roomJid, replyToMessageId) ?: "")
            put("roomJid", roomJid)
            put("push", "true")
        }
    }
}
