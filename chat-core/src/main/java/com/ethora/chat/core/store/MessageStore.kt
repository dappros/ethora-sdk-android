package com.ethora.chat.core.store

import com.ethora.chat.core.models.Message
import com.ethora.chat.core.persistence.MessageCache
import com.ethora.chat.core.xmpp.TimestampUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Message store for managing messages state
 * Persists messages to Room Database (matches web: redux-persist with localStorage)
 */
object MessageStore {
    // -------- Ordering: port of web's `compareMessageOrder` (roomsSlice.ts) --------

    /** Matches web's getMessageTimestampValue — 4-source fallback using
     *  TimestampUtils.getTimestampFromUnknown so numeric chunks inside id
     *  strings ("send-text-message-1704067200000") still resolve. */
    private fun messageTimestampValue(m: Message): Long {
        val stored = m.timestamp ?: 0L
        if (stored > 0) return stored
        return TimestampUtils.getTimestampFromUnknown(m.date).takeIf { it > 0 }
            ?: TimestampUtils.getTimestampFromUnknown(m.xmppId).takeIf { it > 0 }
            ?: TimestampUtils.getTimestampFromUnknown(m.id).takeIf { it > 0 }
            ?: m.date.time
    }

    /** Web's compareMessageOrder: ts asc → pending last → stable key → body. */
    private val messageOrder: Comparator<Message> = Comparator { a, b ->
        val tsA = messageTimestampValue(a)
        val tsB = messageTimestampValue(b)
        if (tsA != tsB) return@Comparator tsA.compareTo(tsB)
        val pendingA = if (a.pending == true) 1 else 0
        val pendingB = if (b.pending == true) 1 else 0
        if (pendingA != pendingB) return@Comparator pendingA.compareTo(pendingB)
        val keyA = (a.xmppId ?: a.id)
        val keyB = (b.xmppId ?: b.id)
        if (keyA != keyB) return@Comparator keyA.compareTo(keyB)
        a.body.compareTo(b.body)
    }

    private fun List<Message>.sortedForUi(): List<Message> = sortedWith(messageOrder)

    // "New messages" delimiter — synthetic Message with id "delimiter-new",
    // inserted at the first unread anchor, stripped when the room is active
    // or lastViewed<=0. Runtime-only; persistence paths strip it.
    private fun normalizeDelimiterPosition(
        messages: List<Message>,
        lastViewed: Long,
        skipDelimiter: Boolean,
        roomJid: String
    ): List<Message> {
        val stripped = messages.filterNot { it.id == "delimiter-new" }
        if (skipDelimiter || lastViewed <= 0L || stripped.isEmpty()) return stripped
        val firstUnreadIndex = stripped.indexOfFirst { msg ->
            if (msg.pending == true) return@indexOfFirst false
            val ts = messageTimestampValue(msg)
            ts > lastViewed
        }
        if (firstUnreadIndex < 0) return stripped
        val delimiter = Message(
            id = "delimiter-new",
            user = com.ethora.chat.core.models.User(id = "system", name = "system"),
            date = java.util.Date(lastViewed),
            body = "New Messages",
            roomJid = roomJid,
            timestamp = lastViewed,
            isSystemMessage = "true"
        )
        return stripped.toMutableList().apply { add(firstUnreadIndex, delimiter) }
    }

    private fun skipDelimiterFor(roomJid: String): Boolean =
        roomJid == RoomStore.currentRoom.value?.jid

    /** Re-insert / strip the delimiter for [roomJid] based on current
     *  lastViewed + active state. No-op when the id sequence is unchanged. */
    fun renormalizeRoomDelimiter(roomJid: String?) {
        if (roomJid.isNullOrBlank()) return
        val current = _messages.value[roomJid] ?: return
        if (current.isEmpty()) return
        val room = RoomStore.getRoomByJid(roomJid) ?: return
        val lastViewed = room.lastViewedTimestamp ?: 0L
        val normalized = normalizeDelimiterPosition(
            messages = current,
            lastViewed = lastViewed,
            skipDelimiter = skipDelimiterFor(roomJid),
            roomJid = roomJid
        )
        val sameIds = normalized.size == current.size &&
            normalized.zip(current).all { (a, b) -> a.id == b.id }
        if (sameIds) return
        _messages.value = _messages.value.toMutableMap().apply {
            this[roomJid] = normalized
        }
    }

    /** Apply delimiter normalisation to a freshly-sorted list. */
    private fun withDelimiter(roomJid: String, sorted: List<Message>): List<Message> {
        // Every write path funnels through here, so stored reactions (including
        // ones that arrived before their target message) land on every copy.
        val stamped = UserDirectory.withKnownSenders(roomJid, applyStoredReactions(roomJid, sorted))
        val room = RoomStore.getRoomByJid(roomJid) ?: return stamped
        val lastViewed = room.lastViewedTimestamp ?: 0L
        return normalizeDelimiterPosition(
            messages = stamped,
            lastViewed = lastViewed,
            skipDelimiter = skipDelimiterFor(roomJid),
            roomJid = roomJid
        )
    }

    /**
     * Most recent known server-side timestamp across a room. Optimistic
     * messages set their own `timestamp` to `max(now, last + 1)` using this
     * so they never sort before a server message with a slightly drifted
     * clock. Public helper because `ChatRoomViewModel` needs it at send time.
     */
    fun lastKnownTimestamp(roomJid: String): Long {
        val list = _messages.value[roomJid] ?: return 0L
        return list.maxOfOrNull { messageTimestampValue(it) } ?: 0L
    }

    private val _messages = MutableStateFlow<Map<String, List<Message>>>(emptyMap())
    val messages: StateFlow<Map<String, List<Message>>> = _messages.asStateFlow()

    // Normalise an id/xmppId for correlation: blanks and the backend's
    // constant broadcast id "id" are NOT unique handles and must never match
    // two distinct messages (every broadcast / system message ships with
    // stanza id="id"). Used by both addMessage and addMessages so a stream of
    // broadcasts doesn't collapse onto a single row — the reported "latest
    // broadcast shows, previous disappears".
    private fun corr(v: String?): String? =
        v?.takeIf { it.isNotBlank() && it != com.ethora.chat.core.xmpp.BROADCAST_PLACEHOLDER_ID }
    
    // Message cache for persistence
    private var messageCache: MessageCache? = null
    private val persistenceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val pendingScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val persistenceMutex = Mutex()
    
    /**
     * Initialize with MessageCache for persistence
     */
    @Synchronized
    fun initialize(cache: MessageCache) {
        if (messageCache === cache) {
            android.util.Log.d("MessageStore", "↻ MessageStore already initialized with this MessageCache")
            return
        }
        messageCache = cache
        android.util.Log.d("MessageStore", "✅ MessageStore initialized with MessageCache")
    }
    
    // Per-room persistence cap.
    private const val PERSIST_LIMIT_PER_ROOM = 100

    /**
     * Load messages from persistence for a room
     */
    suspend fun loadMessagesFromPersistence(roomJid: String): List<Message> {
        return try {
            val cache = messageCache
            if (cache != null) {
                val persistedMessages = cache.getLatestMessages(roomJid, PERSIST_LIMIT_PER_ROOM)
                android.util.Log.d("MessageStore", "📂 Loaded ${persistedMessages.size} messages from persistence for $roomJid")
                // Sort by timestamp (oldest first) to match store expectations and ensure takeLast() works correctly
                // Whatever came since these were stored is not loaded yet.
                IncrementalHistoryLoader.captureAnchor(roomJid, persistedMessages)
                persistedMessages.sortedForUi()
            } else {
                android.util.Log.w("MessageStore", "⚠️ MessageCache not initialized, cannot load from persistence")
                emptyList()
            }
        } catch (e: Exception) {
            android.util.Log.e("MessageStore", "❌ Error loading messages from persistence", e)
            emptyList()
        }
    }
    
    /** Persist message (background). Strips the runtime-only delimiter. */
    private fun persistMessage(roomJid: String, message: Message) {
        if (message.id == "delimiter-new") return
        val cache = messageCache ?: return
        persistenceScope.launch {
            persistenceMutex.withLock {
                try {
                    // Keep writes lightweight and serialized to avoid Room/SQLite OOM
                    // when many messages arrive right after login.
                    cache.saveMessage(message)
                } catch (e: Exception) {
                    android.util.Log.e("MessageStore", "❌ Error persisting message", e)
                }
            }
        }
    }

    /** Persist messages (background). Strips the runtime-only delimiter. */
    private fun persistMessages(roomJid: String, messages: List<Message>) {
        val cache = messageCache ?: return
        persistenceScope.launch {
            persistenceMutex.withLock {
                try {
                    val filtered = messages.filterNot { it.id == "delimiter-new" }
                    val messagesToSave = if (filtered.size > PERSIST_LIMIT_PER_ROOM) {
                        filtered.takeLast(PERSIST_LIMIT_PER_ROOM)
                    } else {
                        filtered
                    }
                    cache.saveMessages(messagesToSave)
                } catch (e: Exception) {
                    android.util.Log.e("MessageStore", "❌ Error persisting messages", e)
                }
            }
        }
    }

    /**
     * Get messages for room
     */
    fun getMessagesForRoom(roomJid: String): List<Message> {
        return _messages.value[roomJid] ?: emptyList()
    }

    /**
     * Set messages for room.
     * Updates room's last message in RoomStore so chat list shows preview on first load.
     */
    fun setMessagesForRoom(roomJid: String, messages: List<Message>) {
        val currentMessages = _messages.value.toMutableMap()
        val normalized = withDelimiter(roomJid, messages.filterNot { it.id == "delimiter-new" })
        currentMessages[roomJid] = normalized
        _messages.value = currentMessages
        if (normalized.isNotEmpty()) {
            updateRoomLastMessage(roomJid, normalized)
        }
    }

    /** [messages] become all there is of the room, on disk too: rows below a skipped gap must not come back. */
    internal fun replaceHistory(roomJid: String, messages: List<Message>) {
        setMessagesForRoom(roomJid, messages)
        val cache = messageCache ?: return
        persistenceScope.launch {
            persistenceMutex.withLock {
                try {
                    cache.clearMessagesForRoom(roomJid)
                    cache.saveMessages(messages.filterNot { it.id == "delimiter-new" }.takeLast(PERSIST_LIMIT_PER_ROOM))
                } catch (e: Exception) {
                    android.util.Log.e("MessageStore", "❌ Error replacing persisted messages", e)
                }
            }
        }
    }

    /**
     * Add message to room
     * Matches web: bidirectional ID matching (msg.id === message.id || message.xmppId === msg.id || msg.xmppId === message.id)
     * Returns true if a pending message was matched and updated, false otherwise
     */
    fun addMessage(roomJid: String, incomingMessage: Message): Boolean {
        val message = withBufferedTranslation(roomJid, incomingMessage)
        val currentMessages = _messages.value.toMutableMap()
        val roomMessages = currentMessages[roomJid]?.toMutableList() ?: mutableListOf()
        
        // Match web: bidirectional ID matching for pending messages
        // Check: msg.id === message.id || (message.xmppId && msg.id === message.xmppId) || (msg.xmppId && msg.xmppId === message.id)
        //
        // `corr` (see member helper) normalises away the constant broadcast
        // id "id" so distinct broadcasts never collapse onto one another.
        val msgId = corr(message.id)
        val msgXmppId = corr(message.xmppId)
        val existingIndex = roomMessages.indexOfFirst { existing ->
            val exId = corr(existing.id)
            val exXmppId = corr(existing.xmppId)
            val exactIdMatch = msgId != null && exId == msgId
            val incomingXmppIdMatchesExistingId = msgXmppId != null && exId == msgXmppId
            val existingXmppIdMatchesIncomingId = exXmppId != null && exXmppId == msgId
            val xmppIdMatch = exXmppId != null && msgXmppId != null && exXmppId == msgXmppId

            exactIdMatch || incomingXmppIdMatchesExistingId || existingXmppIdMatchesIncomingId || xmppIdMatch
        }
        
        if (existingIndex >= 0) {
            val existingMessage = roomMessages[existingIndex]

            // A row flagged `sendFailed = true` (the 6 s pending-timeout
            // already ran, or the transport returned null on first attempt)
            // is treated like a pending row for the purposes of the server
            // echo: when the auto-retry path or a late server echo finally
            // arrives, replace the row in place and clear the failure flag.
            // Without this, the failed bubble lives forever in the UI even
            // though the message was actually delivered — that's the
            // "stale bad copy after retry" bug.
            // If it's a pending message, update it and clear pending state
            if (existingMessage.pending == true || existingMessage.sendFailed == true) {
                // Deep merge: prefer the incoming server echo but fall back to every
                // upload-side field the client set locally before the server was
                // asked to echo it. Missing ANY of these (isMediafile/originalName/
                // body) causes the UI to render the message as plain text because
                // MessageBubble gates on `isMediafile == "true"`.
                //
                // BUT: if the user deleted the row locally while it was still
                // pending (markMessageAsDeleted set isDeleted=true + replaced
                // body with the tombstone string), the echo must NOT re-add
                // the original body/media. Preserve the deletion state and
                // skip the per-field overwrite. Without this guard the echo
                // arrives, the merge takes incoming.body (= original text)
                // and resets isDeleted, "resurrecting" the deleted message —
                // exactly the field-reported "deletion stopped working when
                // I delete right after sending" regression.
                val updatedMessage = if (existingMessage.isDeleted == true) {
                    existingMessage.copy(
                        pending = false,
                        sendFailed = null
                    )
                } else {
                    message.copy(
                        id = existingMessage.id, // Keep original optimistic ID
                        pending = false,
                        sendFailed = null, // Echo arrived — clear any prior failure flag.
                        body = if (message.body.isNotBlank()) message.body else existingMessage.body,
                        isMediafile = message.isMediafile ?: existingMessage.isMediafile,
                        location = message.location?.takeIf { it.isNotBlank() } ?: existingMessage.location,
                        locationPreview = message.locationPreview?.takeIf { it.isNotBlank() } ?: existingMessage.locationPreview,
                        fileName = message.fileName ?: existingMessage.fileName,
                        mimetype = message.mimetype ?: existingMessage.mimetype,
                        originalName = message.originalName ?: existingMessage.originalName,
                        size = message.size ?: existingMessage.size,
                        waveForm = message.waveForm ?: existingMessage.waveForm,
                        duration = message.duration ?: existingMessage.duration,
                        caption = message.caption?.takeIf { it.isNotBlank() } ?: existingMessage.caption,
                        attachments = message.attachments?.takeIf { it.isNotEmpty() } ?: existingMessage.attachments
                    )
                }
                roomMessages[existingIndex] = updatedMessage
                android.util.Log.d("MessageStore", "✅ Updated pending message ${existingMessage.id} (matched by ID/xmppId)")

                val sorted = withDelimiter(roomJid, roomMessages.filterNot { it.id == "delimiter-new" }.sortedForUi())
                currentMessages[roomJid] = sorted
                _messages.value = currentMessages

                persistMessage(roomJid, updatedMessage)
                updateRoomLastMessage(roomJid, sorted)
                com.ethora.chat.core.store.RoomStore.updatePendingCount(roomJid, sorted)
                return true
            } else {
                // Message already exists and is not pending - skip duplicate
                android.util.Log.d("MessageStore", "⚠️ Message ${message.id} already exists (not pending), skipping")
                return false
            }
        }

        // No match, add as new message
        roomMessages.add(message)
        android.util.Log.d("MessageStore", "✅ Added new message ${message.id}")

        val sorted = withDelimiter(roomJid, roomMessages.filterNot { it.id == "delimiter-new" }.sortedForUi())
        currentMessages[roomJid] = sorted
        _messages.value = currentMessages

        persistMessage(roomJid, message)
        updateRoomLastMessage(roomJid, sorted)
        com.ethora.chat.core.store.RoomStore.updatePendingCount(roomJid, sorted)
        if (message.pending == true) {
            schedulePendingTimeout(roomJid, message.id)
        }
        return false
    }

    // Tracks ids that already have a pending timeout scheduled so re-entering
    // `addMessage`/`updateMessage` with the same pending message doesn't spawn
    // a pile of parallel timers.
    private val pendingTimeoutScheduled = java.util.Collections.newSetFromMap(
        java.util.concurrent.ConcurrentHashMap<String, Boolean>()
    )

    /**
     * Default pending-timeout window before flipping a stuck optimistic row
     * to `sendFailed = true`. Bumped from 6 s to 30 s after field reports of
     * "message goes red, then becomes sent ~10–15 s later" on slow / lossy
     * networks. At 6 s the timer was firing well before the server-side
     * MAM index had a chance to surface the message, so the bubble flashed
     * "Sending failed" and only the next echo (real-time or a triggered
     * MAM fetch) could clear it. 30 s tolerates a degraded transport
     * round-trip while still giving the user a definitive failure signal
     * when the message truly never lands.
     *
     * The companion `schedulePendingFallback` deadline in
     * `ChatRoomViewModel` is sized to match so polling stays alive across
     * the same window — if these drift apart, "messages stuck on sending"
     * regressions re-appear.
     */
    private fun schedulePendingTimeout(roomJid: String, messageId: String, timeoutMs: Long = 30_000L) {
        val key = "$roomJid|$messageId"
        if (!pendingTimeoutScheduled.add(key)) return
        pendingScope.launch {
            kotlinx.coroutines.delay(timeoutMs)
            val currentMessages = _messages.value.toMutableMap()
            val roomMessages = currentMessages[roomJid]?.toMutableList()
            if (roomMessages == null) {
                pendingTimeoutScheduled.remove(key)
                return@launch
            }
            val index = roomMessages.indexOfFirst { it.id == messageId && it.pending == true }
            // A text send under the resend watchdog fails there (60 s), not on this 30 s backstop.
            if (index >= 0 && com.ethora.chat.core.xmpp.SendWatchdog.isAwaiting(messageId)) {
                pendingTimeoutScheduled.remove(key)
                return@launch
            }
            if (index >= 0) {
                // Pending didn't transition out within the timeout window — the
                // server never echoed this message. Clear `pending` so the
                // "sending..." indicator stops, but flag `sendFailed = true` so
                // the bubble persists in the failed UX state until the user
                // taps Retry or Delete. Previously the message was silently
                // marked as "delivered" which lost the failure entirely.
                val updated = roomMessages[index].copy(pending = false, sendFailed = true)
                roomMessages[index] = updated
                val sorted = withDelimiter(roomJid, roomMessages.filterNot { it.id == "delimiter-new" }.sortedForUi())
                currentMessages[roomJid] = sorted
                _messages.value = currentMessages
                persistMessage(roomJid, updated)
                updateRoomLastMessage(roomJid, sorted)
                com.ethora.chat.core.store.RoomStore.updatePendingCount(roomJid, sorted)
                android.util.Log.w("MessageStore", "⏱️ Pending timeout marked sendFailed=$messageId in $roomJid")
            }
            pendingTimeoutScheduled.remove(key)
        }
    }
    
    /**
     * Find and update pending message by matching content and user
     * Matches Swift: aggressive matching for messages from current user
     * - For text: match by body + user + timestamp window
     * - For media: match by location/fileName + user + timestamp window
     * Returns true if a pending message was matched and updated, false otherwise
     */
    fun updatePendingMessage(roomJid: String, receivedMessage: Message): Boolean {
        val currentMessages = _messages.value.toMutableMap()
        val roomMessages = currentMessages[roomJid]?.toMutableList() ?: mutableListOf()
        
        val now = System.currentTimeMillis()
        val currentUser = com.ethora.chat.core.store.UserStore.currentUser.value
        val isFromCurrentUser = currentUser != null && (
            receivedMessage.user.id == currentUser.id ||
            receivedMessage.user.xmppUsername == currentUser.xmppUsername ||
            receivedMessage.user.id == currentUser.xmppUsername ||
            receivedMessage.user.xmppUsername == currentUser.id
        )
        
        // Find pending message - match by content (text or media)
        val pendingIndex = roomMessages.indexOfFirst { existing ->
            if (existing.pending != true) return@indexOfFirst false
            val existingIsMedia = existing.isMediafile == "true" || existing.location != null || existing.fileName != null || existing.body == "media"
            val windowMs = if (existingIsMedia) 60_000L else 30_000L
            if ((now - existing.date.time) > windowMs) return@indexOfFirst false
            
            // Match by user (more flexible matching)
            val existingUserId = existing.user.id.lowercase()
            val receivedUserId = receivedMessage.user.id.lowercase()
            val existingXmpp = existing.user.xmppUsername?.split("@")?.firstOrNull()?.lowercase()
            val receivedXmpp = receivedMessage.user.xmppUsername?.split("@")?.firstOrNull()?.lowercase()
            
            val userMatch = existingUserId == receivedUserId ||
                          (existingXmpp != null && existingXmpp == receivedXmpp) ||
                          (existingXmpp != null && existingXmpp == receivedUserId) ||
                          (receivedXmpp != null && receivedXmpp == existingUserId)
            
            if (!userMatch) return@indexOfFirst false
            
            // For media messages: match by location or fileName
            val isMedia = existing.isMediafile == "true" || existing.location != null || existing.fileName != null || existing.body == "media"
            val receivedIsMedia = receivedMessage.isMediafile == "true" || receivedMessage.location != null || receivedMessage.fileName != null || receivedMessage.body == "media"
            
            if (isMedia || receivedIsMedia) {
                // Media matching: check location, locationPreview, or fileName
                // Also match if both have "media" body and same user
                val normalizeForMatch: (String?) -> String? = { value ->
                    value
                        ?.replace("&amp;", "&")
                        ?.replace("&lt;", "<")
                        ?.replace("&gt;", ">")
                        ?.replace("&quot;", "\"")
                        ?.replace("&apos;", "'")
                        ?.trim()
                        ?.takeIf { it.isNotBlank() }
                }
                val existingLocation = normalizeForMatch(existing.location)
                val receivedLocation = normalizeForMatch(receivedMessage.location)
                val existingPreview = normalizeForMatch(existing.locationPreview)
                val receivedPreview = normalizeForMatch(receivedMessage.locationPreview)
                val locationMatch = existing.location != null && 
                                   receivedMessage.location != null && 
                                   existingLocation == receivedLocation
                val locationPreviewMatch = existing.locationPreview != null && 
                                          receivedMessage.locationPreview != null && 
                                          existingPreview == receivedPreview
                val fileNameMatch = existing.fileName != null && 
                                   receivedMessage.fileName != null && 
                                   existing.fileName == receivedMessage.fileName
                val originalNameMatch = existing.originalName != null &&
                    receivedMessage.originalName != null &&
                    existing.originalName == receivedMessage.originalName
                val mediaBodyMatch = existing.body == "media" && receivedMessage.body == "media"
                
                locationMatch || locationPreviewMatch || fileNameMatch || originalNameMatch || mediaBodyMatch
            } else {
                // Text matching: match by body content
                existing.body == receivedMessage.body
            }
        }
        
        if (pendingIndex >= 0) {
            val pendingMessage = roomMessages[pendingIndex]
            
            // Check if receivedMessage was already added by addMessage (different ID)
            // If so, remove it to avoid duplicate
            val duplicateIndex = roomMessages.indexOfFirst { it.id == receivedMessage.id && it.id != pendingMessage.id }
            if (duplicateIndex >= 0) {
                android.util.Log.d("MessageStore", "🗑️ Removing duplicate message ${receivedMessage.id} that was added before matching pending message")
                roomMessages.removeAt(duplicateIndex)
            }
            
            // Update pending message with received message data, keeping the original ID.
            // Must preserve every upload-side attribute the client already set — missing
            // any one (isMediafile in particular) causes the UI to treat the message as
            // plain text and drop the photo.
            //
            // Delete-while-pending guard: same rationale as `addMessage` / `addMessages`.
            // If the user already tombstoned the row locally, do NOT let the content-
            // matched echo resurrect the body/media; just clear the in-flight flags.
            val updatedMessage = if (pendingMessage.isDeleted == true) {
                pendingMessage.copy(pending = false, sendFailed = null)
            } else {
                receivedMessage.copy(
                    id = pendingMessage.id, // Keep original optimistic ID
                    pending = false,
                    body = if (receivedMessage.body.isNotBlank()) receivedMessage.body else pendingMessage.body,
                    isMediafile = receivedMessage.isMediafile ?: pendingMessage.isMediafile,
                    location = receivedMessage.location?.takeIf { it.isNotBlank() } ?: pendingMessage.location,
                    locationPreview = receivedMessage.locationPreview?.takeIf { it.isNotBlank() } ?: pendingMessage.locationPreview,
                    fileName = receivedMessage.fileName ?: pendingMessage.fileName,
                    mimetype = receivedMessage.mimetype ?: pendingMessage.mimetype,
                    originalName = receivedMessage.originalName ?: pendingMessage.originalName,
                    size = receivedMessage.size ?: pendingMessage.size,
                    waveForm = receivedMessage.waveForm ?: pendingMessage.waveForm,
                    duration = receivedMessage.duration ?: pendingMessage.duration,
                    caption = receivedMessage.caption?.takeIf { it.isNotBlank() } ?: pendingMessage.caption,
                    attachments = receivedMessage.attachments?.takeIf { it.isNotEmpty() } ?: pendingMessage.attachments
                )
            }
            roomMessages[pendingIndex] = updatedMessage
            android.util.Log.d("MessageStore", "✅ Matched pending message ${pendingMessage.id} with received message ${receivedMessage.id} (${if (isFromCurrentUser) "current user" else "content match"})")

            val sorted = withDelimiter(roomJid, roomMessages.filterNot { it.id == "delimiter-new" }.sortedForUi())
            currentMessages[roomJid] = sorted
            _messages.value = currentMessages
            
            persistMessage(roomJid, updatedMessage)
            updateRoomLastMessage(roomJid, sorted)
            com.ethora.chat.core.store.RoomStore.updatePendingCount(roomJid, sorted)
            return true
        } else {
            // No matching pending message found
            // Don't add as new here - addMessage should have already handled that
            // This prevents duplicates when addMessage adds the message but matching fails
            android.util.Log.d("MessageStore", "⚠️ No pending message matched for ${receivedMessage.id}, message should have been added by addMessage")
            return false
        }
    }

    /**
     * Add multiple messages to room.
     * Dedups by id/xmppId AND performs pending reconciliation for any incoming
     * message that content-matches a still-pending optimistic one. This makes
     * MAM fetches after send (fast-ack) correctly clear the pending flag even
     * when the server echo was missed by the real-time stanza router.
     */
    fun addMessages(roomJid: String, newMessages: List<Message>) {
        val currentMessages = _messages.value.toMutableMap()
        val roomMessages = currentMessages[roomJid]?.toMutableList() ?: mutableListOf()

        val messagesToAdd = mutableListOf<Message>()
        val pendingResolved = mutableListOf<Message>()

        for (rawIncoming in newMessages) {
            val incoming = withBufferedTranslation(roomJid, rawIncoming)
            // Exact id/xmppId dedup against current list. When the existing
            // row is sendFailed (auto-retry path: the row was timed out, but
            // the auto-retry succeeded and the server echo just arrived via
            // MAM), do NOT skip — fall through and treat it as a pending
            // reconciliation so the failed flag gets cleared.
            // `corr` normalises away the constant broadcast id "id" (and
            // blanks) so distinct broadcasts in a history page don't collapse
            // onto each other or onto an already-loaded copy. See addMessage.
            val inId = corr(incoming.id)
            val inXmppId = corr(incoming.xmppId)
            val matchIdx = roomMessages.indexOfFirst { existing ->
                val exId = corr(existing.id)
                val exXmppId = corr(existing.xmppId)
                val exactIdMatch = inId != null && exId == inId
                val incomingXmppIdMatchesExistingId = inXmppId != null && exId == inXmppId
                val existingXmppIdMatchesIncomingId = exXmppId != null && exXmppId == inId
                val xmppIdMatch = exXmppId != null && inXmppId != null && exXmppId == inXmppId
                exactIdMatch || incomingXmppIdMatchesExistingId || existingXmppIdMatchesIncomingId || xmppIdMatch
            }
            if (matchIdx >= 0) {
                val matched = roomMessages[matchIdx]
                // Reconcile when the local row is still in flight — either
                // `pending = true` (the 700 ms ack-catchup poll is racing the
                // 6 s pending-timeout) or `sendFailed = true` (the timeout
                // already fired or the transport returned null). Both branches
                // must clear the in-flight flags, otherwise:
                //   • a still-pending row stays pending until the 6 s timer
                //     flips it to `sendFailed`, even though MAM proved the
                //     message is delivered — visible as "stuck on sending /
                //     eventually shows 'Sending failed' for a delivered msg",
                //   • a `sendFailed` row stays failed forever if the catchup
                //     window already closed before the echo arrived.
                // Confirmed rows (pending=false, sendFailed=null) are still
                // a no-op: we never downgrade sent → error on a late echo.
                if (matched.pending == true || matched.sendFailed == true) {
                    // Same delete-while-pending guard as `addMessage` (see the
                    // big comment there). If the user already marked the row
                    // deleted locally, just clear the in-flight flags — do
                    // NOT re-introduce the original body/media from the echo.
                    val cleared = if (matched.isDeleted == true) {
                        matched.copy(pending = false, sendFailed = null)
                    } else {
                        incoming.copy(
                            id = matched.id,
                            pending = false,
                            sendFailed = null,
                            body = if (incoming.body.isNotBlank()) incoming.body else matched.body,
                            isMediafile = incoming.isMediafile ?: matched.isMediafile,
                            location = incoming.location?.takeIf { it.isNotBlank() } ?: matched.location,
                            locationPreview = incoming.locationPreview?.takeIf { it.isNotBlank() } ?: matched.locationPreview,
                            fileName = incoming.fileName ?: matched.fileName,
                            mimetype = incoming.mimetype ?: matched.mimetype,
                            originalName = incoming.originalName ?: matched.originalName,
                            size = incoming.size ?: matched.size,
                            waveForm = incoming.waveForm ?: matched.waveForm,
                            duration = incoming.duration ?: matched.duration,
                            caption = incoming.caption?.takeIf { it.isNotBlank() } ?: matched.caption,
                            attachments = incoming.attachments?.takeIf { it.isNotEmpty() } ?: matched.attachments
                        )
                    }
                    roomMessages[matchIdx] = cleared
                    pendingResolved.add(cleared)
                }
                // Either we cleared the in-flight state or the row is already
                // a confirmed duplicate — in both cases skip the "add as new".
                continue
            }

            // Pending reconciliation: if a local optimistic message content-matches this incoming,
            // replace it in place instead of adding a new row. Covers both
            // `pending = true` and `sendFailed = true` locals — the latter
            // for the "row timed out before the echo got here" path.
            val pendingIdx = findMatchingPending(roomMessages, incoming)
            if (pendingIdx >= 0) {
                val pending = roomMessages[pendingIdx]
                // Same delete-while-pending guard as the id-match branch.
                val merged = if (pending.isDeleted == true) {
                    pending.copy(pending = false, sendFailed = null)
                } else {
                    incoming.copy(
                        id = pending.id, // keep original optimistic ID for any callers that held onto it
                        pending = false,
                        sendFailed = null,
                        body = if (incoming.body.isNotBlank()) incoming.body else pending.body,
                        isMediafile = incoming.isMediafile ?: pending.isMediafile,
                        location = incoming.location?.takeIf { it.isNotBlank() } ?: pending.location,
                        locationPreview = incoming.locationPreview?.takeIf { it.isNotBlank() } ?: pending.locationPreview,
                        fileName = incoming.fileName ?: pending.fileName,
                        mimetype = incoming.mimetype ?: pending.mimetype,
                        originalName = incoming.originalName ?: pending.originalName,
                        size = incoming.size ?: pending.size,
                        waveForm = incoming.waveForm ?: pending.waveForm,
                        duration = incoming.duration ?: pending.duration,
                        caption = incoming.caption?.takeIf { it.isNotBlank() } ?: pending.caption,
                        attachments = incoming.attachments?.takeIf { it.isNotEmpty() } ?: pending.attachments
                    )
                }
                roomMessages[pendingIdx] = merged
                pendingResolved.add(merged)
            } else {
                messagesToAdd.add(incoming)
            }
        }

        if (messagesToAdd.isEmpty() && pendingResolved.isEmpty()) return

        roomMessages.addAll(messagesToAdd)
        // Sort ascending; newest ends up at the tail (reverseLayout=false).
        val sorted = withDelimiter(roomJid, roomMessages.filterNot { it.id == "delimiter-new" }.sortedForUi())
        currentMessages[roomJid] = sorted
        _messages.value = currentMessages

        persistMessages(roomJid, sorted)
        updateRoomLastMessage(roomJid, sorted)
        com.ethora.chat.core.store.RoomStore.updatePendingCount(roomJid, sorted)
    }

    private fun findMatchingPending(roomMessages: List<Message>, incoming: Message): Int {
        // [roomMessages] is the post-`sortedForUi` list (timestamp ascending
        // with pending-last tiebreaker). `indexOfFirst` therefore returns
        // the OLDEST still-in-flight match — the deterministic policy under
        // duplicate-body spam (10 × "q" send in 2 s): the first echo lands
        // on the oldest pending row, the second echo lands on the next, and
        // so on. Bodies are identical, so the visible chat is unchanged
        // even if echoes arrive out of order; we only rely on this fallback
        // when id/xmppId correlation has already failed (origin-id stripped
        // by a non-conformant server).
        val now = System.currentTimeMillis()
        return roomMessages.indexOfFirst { existing ->
            // Reconcile both still-pending rows AND already-failed rows.
            // The failed case is the "late echo for a row that timed out
            // and was flipped to sendFailed=true" path (see Bug F + the
            // explicit MessageStoreReconciliationTest contract): the echo
            // may carry a fresh server-assigned id, so id-dedup misses
            // and we have to fall back to content matching.
            if (existing.pending != true && existing.sendFailed != true) return@indexOfFirst false
            val isMedia = existing.isMediafile == "true" || existing.location != null ||
                existing.fileName != null || existing.body == "media"
            val windowMs = if (isMedia) 120_000L else 60_000L
            if ((now - existing.date.time) > windowMs) return@indexOfFirst false

            val existingUserId = existing.user.id.lowercase()
            val incomingUserId = incoming.user.id.lowercase()
            val existingXmpp = existing.user.xmppUsername?.split("@")?.firstOrNull()?.lowercase()
            val incomingXmpp = incoming.user.xmppUsername?.split("@")?.firstOrNull()?.lowercase()
            val userMatch = existingUserId == incomingUserId ||
                (existingXmpp != null && existingXmpp == incomingXmpp) ||
                (existingXmpp != null && existingXmpp == incomingUserId) ||
                (incomingXmpp != null && incomingXmpp == existingUserId)
            if (!userMatch) return@indexOfFirst false

            val incomingIsMedia = incoming.isMediafile == "true" || incoming.location != null ||
                incoming.fileName != null || incoming.body == "media"
            if (isMedia || incomingIsMedia) {
                val locationMatch = !existing.location.isNullOrBlank() && existing.location == incoming.location
                val fileNameMatch = !existing.fileName.isNullOrBlank() && existing.fileName == incoming.fileName
                val originalNameMatch = !existing.originalName.isNullOrBlank() && existing.originalName == incoming.originalName
                val mediaBodyMatch = existing.body == "media" && incoming.body == "media"
                locationMatch || fileNameMatch || originalNameMatch || mediaBodyMatch
            } else {
                existing.body == incoming.body
            }
        }
    }
    
    /**
     * Update room's last message based on messages in store
     * Skip deleted messages when determining last message
     */
    private fun updateRoomLastMessage(roomJid: String, messages: List<Message>) {
        if (messages.isEmpty()) {
            android.util.Log.d("MessageStore", "   ⚠️ No messages to update last message for $roomJid")
            return
        }
        
        // Get the last non-deleted message (newest) - in sorted list, last item is newest
        val lastMessage = messages.lastOrNull { it.isDeleted != true } 
            ?: messages.lastOrNull() // Fallback to last message if all are deleted
        
        if (lastMessage == null) {
            android.util.Log.d("MessageStore", "   ⚠️ No valid last message for $roomJid")
            return
        }
        
        // Create LastMessage from Message
        val lastMessageModel = com.ethora.chat.core.models.LastMessage(
            body = lastMessage.body,
            date = lastMessage.date,
            emoji = lastMessage.reaction?.values?.firstOrNull()?.emoji?.firstOrNull(),
            locationPreview = lastMessage.locationPreview,
            filename = lastMessage.fileName,
            mimetype = lastMessage.mimetype,
            originalName = lastMessage.originalName
        )
        
        // Update room in RoomStore
        val room = com.ethora.chat.core.store.RoomStore.getRoomByJid(roomJid)
        
        room?.let {
            val updatedRoom = it.copy(
                lastMessage = lastMessageModel,
                lastMessageTimestamp = lastMessage.timestamp ?: lastMessage.date.time
            )
            com.ethora.chat.core.store.RoomStore.updateRoom(updatedRoom)
            android.util.Log.d("MessageStore", "   ✅ Updated last message for room $roomJid: ${lastMessage.body.take(50)}")
            
            // Update unread count for this room
            com.ethora.chat.core.store.RoomStore.updateUnreadCount(roomJid, messages)
        } ?: run {
            android.util.Log.w("MessageStore", "   ⚠️ Room not found for JID: $roomJid")
        }
    }

    /**
     * Flip [messageId] in [roomJid] to `sendFailed = true` only when the row is
     * still in flight. Used by the transport-level failure paths
     * (`xmppClient.sendMessage(...)` returning null, caption follow-up reject,
     * media upload error). Critical guard rail per the bug spec:
     *
     *   "If message is already sent/delivered/read: do nothing.
     *    A delayed timeout must never override a successful send confirmation."
     *
     * Returns `true` if the row was flipped, `false` if it was already a
     * confirmed bubble (pending=false, sendFailed=null) — in which case the
     * caller's signal arrived AFTER the server echo and must be discarded.
     */
    /** True while the row with [messageId] (id or xmppId) is still waiting for its echo. */
    fun isPending(roomJid: String, messageId: String): Boolean =
        _messages.value[roomJid].orEmpty().any { (it.id == messageId || it.xmppId == messageId) && it.pending == true }

    /**
     * Server dedup answered `<conflict/>` for a resent copy (web `confirmMessageDelivered`):
     * the server already has it, so it is delivered. Returns false when no row has that id.
     */
    fun confirmDelivered(roomJid: String, messageId: String): Boolean {
        val currentMessages = _messages.value.toMutableMap()
        val roomMessages = currentMessages[roomJid]?.toMutableList() ?: return false
        var matched = false
        for (i in roomMessages.indices) {
            val m = roomMessages[i]
            if (m.id != messageId && m.xmppId != messageId) continue
            matched = true
            if (m.pending == true || m.sendFailed == true) {
                roomMessages[i] = m.copy(pending = false, sendFailed = false)
                persistMessage(roomJid, roomMessages[i])
            }
        }
        if (!matched) return false
        val sorted = withDelimiter(roomJid, roomMessages.filterNot { it.id == "delimiter-new" }.sortedForUi())
        currentMessages[roomJid] = sorted
        _messages.value = currentMessages
        updateRoomLastMessage(roomJid, sorted)
        com.ethora.chat.core.store.RoomStore.updatePendingCount(roomJid, sorted)
        return true
    }

    fun markSendFailedIfStillPending(roomJid: String, messageId: String): Boolean {
        val currentMessages = _messages.value.toMutableMap()
        val roomMessages = currentMessages[roomJid]?.toMutableList() ?: return false
        val index = roomMessages.indexOfFirst { it.id == messageId }
        if (index < 0) return false
        val existing = roomMessages[index]
        // Already-confirmed row: never downgrade. The server has the message;
        // the local failure signal is stale.
        if (existing.pending != true && existing.sendFailed != true) {
            android.util.Log.d(
                "MessageStore",
                "🛡️ Skip sendFailed flip for $messageId in $roomJid — row already confirmed"
            )
            return false
        }
        // Idempotent flip — pending → failed, or refresh an already-failed row.
        val updated = existing.copy(pending = false, sendFailed = true)
        roomMessages[index] = updated
        val sorted = withDelimiter(roomJid, roomMessages.filterNot { it.id == "delimiter-new" }.sortedForUi())
        currentMessages[roomJid] = sorted
        _messages.value = currentMessages
        persistMessage(roomJid, updated)
        updateRoomLastMessage(roomJid, sorted)
        com.ethora.chat.core.store.RoomStore.updatePendingCount(roomJid, sorted)
        return true
    }

    /**
     * Update message
     */
    fun updateMessage(roomJid: String, message: Message) {
        val currentMessages = _messages.value.toMutableMap()
        val roomMessages = currentMessages[roomJid]?.toMutableList() ?: mutableListOf()
        val index = roomMessages.indexOfFirst { it.id == message.id }
        if (index >= 0) {
            roomMessages[index] = message
            val sorted = withDelimiter(roomJid, roomMessages.filterNot { it.id == "delimiter-new" }.sortedForUi())
            currentMessages[roomJid] = sorted
            _messages.value = currentMessages
            persistMessage(roomJid, message)
            updateRoomLastMessage(roomJid, sorted)
            com.ethora.chat.core.store.RoomStore.updatePendingCount(roomJid, sorted)
            // If the caller is keeping the message in pending state (e.g. after a
            // media upload completes while we wait for server echo), make sure a
            // timeout is scheduled. The ConcurrentHashMap-guarded helper dedups
            // so we don't spawn duplicate timers.
            if (message.pending == true) {
                schedulePendingTimeout(roomJid, message.id)
            }
        }
    }

    /**
     * Remove message
     */
    fun removeMessage(roomJid: String, messageId: String) {
        val currentMessages = _messages.value.toMutableMap()
        val roomMessages = currentMessages[roomJid]?.toMutableList() ?: mutableListOf()
        roomMessages.removeAll { it.id == messageId }
        currentMessages[roomJid] = roomMessages
        _messages.value = currentMessages
    }

    /**
     * Clear messages for room
     */
    /** Rewrites the senders [change] returns a new message for; null leaves the message as it is. */
    internal fun applySenderProfiles(change: (Message) -> Message?) {
        _messages.update { byRoom ->
            var changed = false
            val next = byRoom.mapValues { (_, list) ->
                var touched = false
                val updated = list.map { message ->
                    change(message)?.takeIf { it != message }?.also { touched = true } ?: message
                }
                if (touched) changed = true
                if (touched) updated else list
            }
            if (changed) next else byRoom
        }
    }

    fun clearMessagesForRoom(roomJid: String) {
        IncrementalHistoryLoader.forget(roomJid)
        reactionStamps.remove(roomJid)
        val currentMessages = _messages.value.toMutableMap()
        currentMessages.remove(roomJid)
        _messages.value = currentMessages
        // Drop any scheduled pending-timeout entries for this room. The dedup
        // keys are formed as "$roomJid|$messageId", so a prefix match
        // isolates the room. Without this, the set grew across leave/clear
        // cycles and could refuse to re-arm a timer for a re-sent message id.
        val prefix = "$roomJid|"
        pendingTimeoutScheduled.removeIf { it.startsWith(prefix) }
    }

    /**
     * Clear all messages
     */
    fun clear() {
        IncrementalHistoryLoader.forget()
        reactionStamps.clear()
        _messages.value = emptyMap()
        // Reset the pending-timeout dedup set so a fresh login can re-arm
        // timers cleanly even if the previous session left stale entries.
        pendingTimeoutScheduled.clear()
        com.ethora.chat.core.xmpp.SendWatchdog.clear()
        bufferedTranslations.clear()
        com.ethora.chat.core.i18n.OnDemandTranslation.reset()
        // Clear persistence (background)
        persistenceScope.launch {
            messageCache?.clearAllMessages()
        }
    }
    
    /**
     * Get message cache (for LogoutService)
     */
    internal fun getMessageCache(): MessageCache? {
        return messageCache
    }
    
    /**
     * Sync last messages for all rooms that have messages
     * Call this after initial history load to update room list
     */
    fun syncLastMessagesForAllRooms() {
        android.util.Log.d("MessageStore", "🔄 Syncing last messages for all rooms...")
        _messages.value.forEach { (roomJid, messages) ->
            if (messages.isNotEmpty()) {
                updateRoomLastMessage(roomJid, messages)
            }
        }
    }
    
    /**
     * Edit message
     * Matches web: editRoomMessage action
     */
    fun editMessage(roomJid: String, messageId: String, newText: String) {
        val currentMessages = _messages.value.toMutableMap()
        val roomMessages = currentMessages[roomJid]?.toMutableList() ?: mutableListOf()
        val index = roomMessages.indexOfFirst { it.id == messageId }
        if (index >= 0) {
            val originalMessage = roomMessages[index]
            // Old translations belong to the old text (web editRoomMessage); the relay brings new ones.
            val updatedMessage = originalMessage.copy(
                body = newText,
                isEdited = true,
                translations = null,
                translationPending = false,
                translationPendingSince = null
            )
            roomMessages[index] = updatedMessage
            val sorted = withDelimiter(roomJid, roomMessages.filterNot { it.id == "delimiter-new" }.sortedForUi())
            currentMessages[roomJid] = sorted
            _messages.value = currentMessages
            android.util.Log.d("MessageStore", "✏️ Edited message $messageId in $roomJid")
            
            // Persist to Room Database (background)
            persistMessage(roomJid, updatedMessage)
            
            updateRoomLastMessage(roomJid, sorted)
        } else {
            android.util.Log.w("MessageStore", "⚠️ Message $messageId not found in $roomJid to edit")
        }
    }
    
    /**
     * The edit relay carried new translations (sync server) or a pending mark (async server).
     * Applied after [editMessage], which already dropped the old ones.
     */
    fun applyEditTranslations(
        roomJid: String,
        messageId: String,
        translations: Map<String, com.ethora.chat.core.models.MessageTranslation>?,
        pending: Boolean,
        now: Long = System.currentTimeMillis()
    ) {
        mapRoomMessages(roomJid, { it.id == messageId || it.xmppId == messageId }) {
            it.copy(
                translations = translations,
                translationPending = translations == null && pending,
                translationPendingSince = if (translations == null && pending) now else null
            )
        }
    }

    /**
     * `<translation-update>` or an on-demand answer (web `applyTranslationUpdate`): sets the
     * translations on every copy whose id or xmppId is in [ids] and always clears the pending
     * mark. An update for a message not loaded yet is kept for a while (RN `pendingTranslations`).
     */
    fun applyTranslationUpdate(
        roomJid: String,
        ids: List<String>,
        translations: Map<String, com.ethora.chat.core.models.MessageTranslation>?,
        now: Long = System.currentTimeMillis()
    ) {
        if (ids.isEmpty()) return
        val matched = mapRoomMessages(roomJid, { it.id in ids || it.xmppId in ids }) {
            it.copy(
                translations = translations ?: it.translations,
                translationPending = false,
                translationPendingSince = null
            )
        }
        if (matched || translations == null) return
        val buffer = bufferedTranslations.getOrPut(roomJid) { java.util.concurrent.ConcurrentHashMap() }
        buffer.entries.removeIf { now - it.value.second > PENDING_TRANSLATION_TTL_MS }
        for (id in ids) {
            if (buffer.size >= PENDING_TRANSLATIONS_PER_ROOM) break
            buffer[id] = translations to now
        }
    }

    /** On-demand request queued: the bubble shows "Translating..." (web `markTranslationRequested`). */
    fun markTranslationRequested(roomJid: String, messageId: String, now: Long = System.currentTimeMillis()) {
        mapRoomMessages(roomJid, { it.id == messageId || it.xmppId == messageId }) {
            it.copy(translationPending = true, translationPendingSince = now)
        }
    }

    /**
     * Live moderation notice (web `applyModerationNotice`, F4). Targets by stanza-id/origin-id,
     * else every message of the sender `user`. Never a chat row, never unread.
     */
    fun applyModerationNotice(roomJid: String, notice: com.ethora.chat.core.xmpp.TrustSafetyXml.Notice) {
        val ids = listOfNotNull(notice.stanzaId, notice.originId)
        val user = notice.user?.lowercase()
        val match: (Message) -> Boolean = { m ->
            if (ids.isNotEmpty()) m.id in ids || m.xmppId in ids || m.archiveId in ids
            else user != null && senderLocal(m) == user
        }
        val moderation = com.ethora.chat.core.models.Moderation(notice.action, notice.category, notice.by)
        val masked = notice.maskName || notice.action == com.ethora.chat.core.models.Moderation.MASKED
        mapRoomMessages(roomJid, match) { m ->
            val base = if (masked) m.copy(senderMasked = true) else m
            when (notice.action) {
                com.ethora.chat.core.models.Moderation.RESTORE -> base.copy(
                    moderation = base.moderation?.takeUnless { it.action == com.ethora.chat.core.models.Moderation.BLUR },
                    senderMasked = false
                )
                com.ethora.chat.core.models.Moderation.DELETED -> base.copy(
                    isDeleted = true, body = "", isMediafile = null, location = null, locationPreview = null,
                    mimetype = null, fileName = null, attachments = null, reaction = null, moderation = moderation
                )
                com.ethora.chat.core.models.Moderation.HIDDEN -> base.copy(
                    body = "", isMediafile = null, location = null, locationPreview = null, mimetype = null,
                    fileName = null, originalName = null, attachments = null, caption = null, translations = null,
                    isSensitive = false, moderation = moderation
                )
                com.ethora.chat.core.models.Moderation.BLUR -> base.copy(moderation = moderation)
                else -> base
            }
        }
        _messages.value[roomJid]?.let { updateRoomLastMessage(roomJid, it) }
    }

    private fun senderLocal(m: Message): String =
        (m.user.xmppUsername ?: m.user.id).substringBefore('@').substringAfterLast('/').lowercase()

    /** A send bounced because the recipient is suspended: failed for good, no Retry (F6). */
    fun markPeerSuspended(messageId: String, roomJid: String?) {
        val rooms = roomJid?.let { listOf(it) } ?: _messages.value.keys.toList()
        for (room in rooms) {
            mapRoomMessages(room, { it.id == messageId || it.xmppId == messageId }) {
                it.copy(pending = false, sendFailed = true, failedReason = Message.FAILED_PEER_SUSPENDED)
            }
        }
    }

    /** A translation that arrived before its message: attach it on insert. */
    private fun withBufferedTranslation(roomJid: String, message: Message): Message {
        val buffer = bufferedTranslations[roomJid] ?: return message
        if (buffer.isEmpty()) return message
        val hit = listOfNotNull(message.id, message.xmppId).firstNotNullOfOrNull { buffer.remove(it) } ?: return message
        if (System.currentTimeMillis() - hit.second > PENDING_TRANSLATION_TTL_MS) return message
        return message.copy(translations = hit.first, translationPending = false, translationPendingSince = null)
    }

    private const val PENDING_TRANSLATION_TTL_MS = 300_000L
    private const val PENDING_TRANSLATIONS_PER_ROOM = 200
    private val bufferedTranslations =
        java.util.concurrent.ConcurrentHashMap<String, java.util.concurrent.ConcurrentHashMap<String, Pair<Map<String, com.ethora.chat.core.models.MessageTranslation>, Long>>>()

    /** Rewrites the matching rows of a room in place. Returns true when any row matched. */
    private fun mapRoomMessages(roomJid: String, match: (Message) -> Boolean, transform: (Message) -> Message): Boolean {
        val currentMessages = _messages.value.toMutableMap()
        val roomMessages = currentMessages[roomJid] ?: return false
        var matched = false
        val updated = roomMessages.map { m ->
            if (m.id != "delimiter-new" && match(m)) {
                matched = true
                transform(m)
            } else {
                m
            }
        }
        if (!matched) return false
        currentMessages[roomJid] = updated
        _messages.value = currentMessages
        return true
    }

    /**
     * XEP-0184 delivery receipt from [fromXmppUsername] for [messageId].
     * Matches web setReceivedReceipt. Session-only: receivedBy is not persisted.
     */
    fun applyReceivedReceipt(roomJid: String, messageId: String, fromXmppUsername: String, timestamp: Long) {
        if (messageId.isBlank() || fromXmppUsername.isBlank()) return
        val currentMessages = _messages.value.toMutableMap()
        val roomMessages = currentMessages[roomJid]?.toMutableList() ?: return
        val index = roomMessages.indexOfFirst { it.id == messageId || it.archiveId == messageId }
        if (index < 0) return
        val original = roomMessages[index]
        val receipts = (original.receivedBy ?: emptyMap()) + (fromXmppUsername to timestamp)
        roomMessages[index] = original.copy(receivedBy = receipts)
        currentMessages[roomJid] = roomMessages
        _messages.value = currentMessages
    }

    /**
     * One reactor's latest reaction on one target message. An empty [emoji] list
     * is a removal marker: it is kept so an older reaction replayed later cannot
     * bring the removed emoji back.
     */
    private data class ReactionStamp(
        val emoji: List<String>,
        val data: Map<String, String>,
        val ts: Long
    )

    /**
     * room -> target message id (archive id) -> reactor localpart -> stamp.
     * Lives beside the message rows, so a reaction whose target is not loaded
     * yet waits here and is applied when the target arrives (web parity for MAM
     * pages, where a reaction can land before the message it reacts to).
     */
    private val reactionStamps = HashMap<String, HashMap<String, HashMap<String, ReactionStamp>>>()

    /**
     * Applies one reactor's reaction set to a target message.
     * Newest stamp wins: an older replay never overwrites a newer reaction from
     * the same reactor. Matches web `setReactions` / `reactionsMiddleware`, with
     * the timestamp check web does not do on its own.
     *
     * [timestamp] is the server `<stanza-id>` value (archive microseconds). Use 0
     * when unknown.
     */
    fun setReaction(
        roomJid: String,
        targetId: String,
        reactorId: String,
        emoji: List<String>,
        data: Map<String, String>,
        timestamp: Long = 0L
    ) {
        if (roomJid.isBlank() || targetId.isBlank() || reactorId.isBlank()) return
        val byTarget = reactionStamps.getOrPut(roomJid) { HashMap() }
        val byReactor = byTarget.getOrPut(targetId) { HashMap() }
        val existing = byReactor[reactorId]
        if (existing != null && existing.ts > timestamp) {
            android.util.Log.d("MessageStore", "Ignoring older reaction from $reactorId on $targetId")
            return
        }
        byReactor[reactorId] = ReactionStamp(emoji = emoji, data = data, ts = timestamp)

        val currentMessages = _messages.value.toMutableMap()
        val roomMessages = currentMessages[roomJid] ?: return
        if (applyStoredReactions(roomJid, roomMessages) == roomMessages) return
        val updated = withDelimiter(roomJid, roomMessages.filterNot { it.id == "delimiter-new" }.sortedForUi())
        currentMessages[roomJid] = updated
        _messages.value = currentMessages
        persistMessages(roomJid, updated)
        android.util.Log.d("MessageStore", "Updated reaction from $reactorId on $targetId in $roomJid: $emoji")
    }

    /**
     * Legacy entry point, kept for existing callers. Same as [setReaction] with
     * an unknown timestamp.
     */
    fun updateReaction(roomJid: String, messageId: String, from: String, reactions: List<String>, data: Map<String, String>) {
        setReaction(
            roomJid = roomJid,
            targetId = messageId,
            reactorId = from.substringBefore('@'),
            emoji = reactions,
            data = data,
            timestamp = 0L
        )
    }

    /** Stored reactions applied to the rows of one room (no-op when the room has none). */
    private fun applyStoredReactions(roomJid: String, messages: List<Message>): List<Message> {
        val byTarget = reactionStamps[roomJid]
        if (byTarget.isNullOrEmpty()) return messages
        return messages.map { message ->
            if (message.isDeleted == true) return@map message
            val stamps = message.archiveId?.let { byTarget[it] } ?: byTarget[message.id] ?: return@map message
            val merged = mergeStamps(message.reaction, stamps)
            if (merged == message.reaction) message else message.copy(reaction = merged)
        }
    }

    private fun mergeStamps(
        current: Map<String, com.ethora.chat.core.models.ReactionMessage>?,
        stamps: Map<String, ReactionStamp>
    ): Map<String, com.ethora.chat.core.models.ReactionMessage>? {
        val result = LinkedHashMap<String, com.ethora.chat.core.models.ReactionMessage>(current ?: emptyMap())
        for ((reactor, stamp) in stamps) {
            if (stamp.emoji.isEmpty()) {
                result.remove(reactor)
            } else {
                result[reactor] = com.ethora.chat.core.models.ReactionMessage(
                    emoji = stamp.emoji,
                    data = stamp.data
                )
            }
        }
        return result.ifEmpty { null }
    }

    /**
     * Mark message as deleted
     * Matches web: deleteRoomMessage action (but we keep the message with isDeleted flag)
     */
    fun markMessageAsDeleted(roomJid: String, messageId: String) {
        val currentMessages = _messages.value.toMutableMap()
        val roomMessages = currentMessages[roomJid]?.toMutableList() ?: mutableListOf()
        val index = roomMessages.indexOfFirst { it.id == messageId }
        if (index >= 0) {
            val originalMessage = roomMessages[index]
            val updatedMessage = originalMessage.copy(
                body = "This message was deleted.", // Update body for UI
                isDeleted = true,
                isMediafile = null, // Clear media info
                location = null,
                locationPreview = null,
                fileName = null,
                mimetype = null,
                originalName = null,
                reaction = null, // Clear reactions
                reply = null // Clear replies
            )
            reactionStamps[roomJid]?.remove(messageId)
            roomMessages[index] = updatedMessage
            currentMessages[roomJid] = roomMessages
            _messages.value = currentMessages
            android.util.Log.d("MessageStore", "🗑️ Marked message $messageId in $roomJid as deleted.")
            
            // Persist to Room Database (background)
            persistMessage(roomJid, updatedMessage)
            
            updateRoomLastMessage(roomJid, roomMessages) // Update last message in room list
        } else {
            android.util.Log.w("MessageStore", "⚠️ Message $messageId not found in $roomJid to mark as deleted.")
        }
    }
}
