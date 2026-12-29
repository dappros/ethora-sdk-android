package com.ethora.chat.core.xmpp

import kotlin.jvm.Volatile
import android.util.Log
import com.ethora.chat.core.config.XMPPSettings
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.MessageAttachments
import com.ethora.chat.core.models.User
import com.ethora.chat.core.networking.XmppCredentialRecovery
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.MessageStore
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.LogStore
import kotlinx.coroutines.*
import org.jivesoftware.smack.*
import org.jivesoftware.smack.chat2.Chat
import org.jivesoftware.smack.chat2.ChatManager
import org.jivesoftware.smack.packet.Presence
import org.jivesoftware.smack.packet.Stanza
import org.jivesoftware.smack.roster.Roster
import org.jivesoftware.smack.roster.RosterListener
import org.jivesoftware.smack.tcp.XMPPTCPConnection
import org.jivesoftware.smack.tcp.XMPPTCPConnectionConfiguration
import okhttp3.*
import okio.ByteString
import java.util.concurrent.TimeUnit
import org.jivesoftware.smackx.muc.MultiUserChat
import org.jivesoftware.smackx.muc.MultiUserChatManager
import org.jivesoftware.smackx.ping.PingManager
import org.jxmpp.jid.EntityBareJid
import org.jxmpp.jid.impl.JidCreate
import org.jxmpp.jid.parts.Resourcepart
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArraySet
import java.util.PriorityQueue
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * XMPP Client implementation using Smack library
 */
class XMPPClient(
    private var username: String,
    private var password: String,
    private val settings: XMPPSettings? = null,
    /** DNS fallback overrides (host -> IP). Pass from ChatConfig so XMPP uses same overrides without relying on ChatStore at build time. */
    private val dnsFallbackOverrides: Map<String, String>? = null
) : HistoryWindowClient {
    private val resolvedSettings: XMPPSettings = settings
        ?: throw IllegalArgumentException("ChatConfig.xmppSettings is required")

    init {
        // The latest client answers on-demand translation requests for the session.
        com.ethora.chat.core.i18n.OnDemandTranslation.requester = { room, id, lang -> requestTranslation(room, id, lang) }
    }

    private enum class HistoryPriority(val weight: Int) {
        ACTIVE(3),
        SEND_ACK(2),
        BACKGROUND(1)
    }

    private data class HistoryRequest(
        val roomJid: String,
        val max: Int,
        val beforeMessageId: String?,
        val priority: HistoryPriority,
        val createdAt: Long,
        val deferred: CompletableDeferred<HistoryPage>
    )

    private val TAG = "XMPPClient"

    private var delegate: XMPPClientDelegate? = null
    private var connection: XMPPTCPConnection? = null
    private var webSocketConnection: XMPPWebSocketConnection? = null
    private val historyReceiptAckedKeys = java.util.LinkedHashSet<String>()
    private var chatManager: ChatManager? = null
    private var mucManager: MultiUserChatManager? = null

    private val devServer: String = resolvedSettings.devServer.takeIf { it.isNotBlank() }
        ?: throw IllegalArgumentException("ChatConfig.xmppSettings.xmppServerUrl is required")
    private val host: String = resolvedSettings.host.takeIf { it.isNotBlank() }
        ?: throw IllegalArgumentException("ChatConfig.xmppSettings.host is required")
    private val conference: String = resolvedSettings.conference.takeIf { it.isNotBlank() }
        ?: throw IllegalArgumentException("ChatConfig.xmppSettings.conference is required")
    // Use per-client resource so same account can stay online across multiple sessions/devices.
    private val resource: String = "android-${UUID.randomUUID().toString().take(8)}"
    
    // Use WebSocket by default if URL starts with ws:// or wss://
    private val useWebSocket: Boolean = devServer.startsWith("ws://") || devServer.startsWith("wss://")

    @Volatile
    private var status: ConnectionStatus = ConnectionStatus.OFFLINE
    private var presencesReady: Boolean = false

    // Reconnection
    private var reconnectAttempts: Int = 0
    private val reconnectLock = Any()
    private var reconnectJob: Job? = null
    private var lastForcedReconnectAt: Long = 0L
    private var watchdogJob: Job? = null
    @Volatile private var connectingSince: Long = 0L

    /** Set by disconnect(), a lost session and background suspension: nothing may reopen the socket. */
    @Volatile private var suppressReconnect: Boolean = false
    @Volatile private var suspendedForBackground: Boolean = false
    private var authRecoveryFailures: Int = 0

    /** Bumped whenever the stream is replaced or lost, so a join from the old stream marks nothing. */
    private val connectionEpoch = java.util.concurrent.atomic.AtomicInteger(0)
    private val flushMutex = Mutex()
    /** Keeps a background suspension and a reconnect from tearing down each other's socket. */
    private val streamMutex = Mutex()
    private var joinSweepJob: Job? = null

    // Ping/Pong
    private var pingJob: Job? = null
    private val pingIntervalMs: Long = 60000L
    private var pingInFlight: Boolean = false

    // Message Queue
    private val messageQueue = mutableListOf<suspend () -> Boolean>()
    private val inFlightIds = CopyOnWriteArraySet<String>()
    private var processingQueue: Boolean = false

    // Track rooms that have received presence responses
    private val roomsWithPresenceResponse = CopyOnWriteArraySet<String>()
    private val roomPresenceInFlight = ConcurrentHashMap<String, Deferred<Boolean>>()
    private val roomPresenceBlockedUntil = ConcurrentHashMap<String, Long>()
    private val presenceFailureBackoffMs: Long = resolvedSettings.historyQoS.presenceFailureBackoffMs

    // Active MUCs
    private val activeMUCs = ConcurrentHashMap<String, MultiUserChat>()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val historyQoS = resolvedSettings.historyQoS
    private val historyQueueMutex = Mutex()
    private val historyQueue = PriorityQueue<HistoryRequest> { a, b ->
        if (a.priority.weight != b.priority.weight) {
            b.priority.weight - a.priority.weight
        } else {
            a.createdAt.compareTo(b.createdAt)
        }
    }
    private var historyProcessorJob: Job? = null
    private var historyInFlightCount: Int = 0
    private val historyRequestInFlight = ConcurrentHashMap<String, Deferred<HistoryPage>>()
    private val activeRoomBoostUntil = ConcurrentHashMap<String, Long>()
    private val sentMessageAtMs = ConcurrentHashMap<String, Long>()
    @Volatile
    private var lastCriticalSendAtMs: Long = 0L

    /**
     * Set delegate
     */
    fun setDelegate(delegate: XMPPClientDelegate?) {
        this.delegate = delegate
    }

    /**
     * Check if client is online
     */
    fun checkOnline(): Boolean {
        // `connection` is the TCP transport — in WebSocket mode it stays null,
        // so the TCP-only check reported a healthy WS client as offline.
        val transportConnected = if (useWebSocket) {
            webSocketConnection?.isFullyConnected() == true
        } else {
            connection?.isConnected == true
        }
        return status == ConnectionStatus.ONLINE && transportConnected
    }

    /**
     * Check if client is fully connected and ready to send messages
     */
    fun isFullyConnected(): Boolean {
        val isOnline = status == ConnectionStatus.ONLINE
        val isWsConnected = if (useWebSocket) webSocketConnection?.isFullyConnected() == true else false
        val isTcpConnected = if (!useWebSocket) connection?.isConnected == true else false
        
        val connected = if (useWebSocket) {
            isOnline && isWsConnected
        } else {
            isOnline && isTcpConnected
        }
        if (connected) {
            resetReconnectAttempts("fully connected")
        }
        return connected
    }

    fun resetReconnectAttempts(reason: String) {
        if (reconnectAttempts != 0) {
            Log.d(TAG, "Reset reconnectAttempts=0 ($reason)")
        }
        reconnectAttempts = 0
    }

    /**
     * Check if client is currently connecting
     */
    fun checkConnecting(): Boolean {
        return status == ConnectionStatus.CONNECTING
    }

    /**
     * Wait for XMPP to be fully connected (like web ensureConnected).
     * Polls until isFullyConnected() or timeout. Used before sending media.
     */
    suspend fun ensureConnected(timeoutMs: Long = 15000): Boolean {
        if (isFullyConnected()) return true
        // ERROR is terminal — don't burn the timeout waiting for a state the
        // client won't reach on its own. OFFLINE is NOT terminal during the
        // bootstrap: `initializeClient()` is launched on a separate coroutine
        // and `ensureConnected` is called immediately after, so we frequently
        // hit OFFLINE before the connect transition has happened. Poll
        // through it — if no transition occurs the timeout will still catch
        // a truly stuck client.
        if (status == ConnectionStatus.ERROR) {
            Log.w(TAG, "ensureConnected: status=$status (terminal), cannot wait")
            return false
        }
        val start = System.currentTimeMillis()
        while (System.currentTimeMillis() - start < timeoutMs) {
            if (isFullyConnected()) {
                Log.d(TAG, "ensureConnected: ready after ${System.currentTimeMillis() - start}ms")
                return true
            }
            if (status == ConnectionStatus.ERROR) {
                Log.w(TAG, "ensureConnected: status transitioned to ERROR, giving up")
                return false
            }
            kotlinx.coroutines.delay(300)
        }
        Log.e(TAG, "ensureConnected: timeout after ${timeoutMs}ms, isFullyConnected=${isFullyConnected()}")
        return isFullyConnected()
    }

    /**
     * Check if a room has already received a presence response
     */
    fun hasPresenceResponseForRoom(roomJID: String): Boolean {
        val bareRoomJID = roomJID.split("/").firstOrNull() ?: roomJID
        return roomsWithPresenceResponse.contains(bareRoomJID)
    }

    /**
     * Mark a room as having received a presence response
     */
    fun markPresenceResponseReceived(roomJID: String) {
        val bareRoomJID = roomJID.split("/").firstOrNull() ?: roomJID
        roomsWithPresenceResponse.add(bareRoomJID)
        roomPresenceBlockedUntil.remove(bareRoomJID)
        roomPresenceInFlight.remove(bareRoomJID)
        LogStore.success(TAG, "Presence acknowledged for $bareRoomJID", category = "presence")
    }

    /**
     * Clear presence response tracking
     */
    fun clearPresenceResponseTracking() {
        roomsWithPresenceResponse.clear()
        roomPresenceInFlight.clear()
        roomPresenceBlockedUntil.clear()
    }

    suspend fun ensureRoomPresence(
        roomJID: String,
        timeoutMs: Long = 2_000L,
        waitForJoin: Boolean = true,
        source: String = "other"
    ): Boolean {
        val bareRoomJid = roomJID.substringBefore("/")
        if (bareRoomJid.isBlank()) return true
        if (hasPresenceResponseForRoom(bareRoomJid)) return true

        val blockedUntil = roomPresenceBlockedUntil[bareRoomJid] ?: 0L
        if (System.currentTimeMillis() < blockedUntil) {
            LogStore.warning(TAG, "Presence temporarily blocked for $bareRoomJid from $source", category = "presence")
            return false
        }

        roomPresenceInFlight[bareRoomJid]?.let { existing ->
            return if (waitForJoin) {
                runCatching { existing.await() }.getOrDefault(false)
            } else {
                true
            }
        }

        val joinEpoch = connectionEpoch.get()
        // An outcome from a stream that is gone must not block the room on the new one.
        fun block() {
            if (joinEpoch == connectionEpoch.get()) {
                roomPresenceBlockedUntil[bareRoomJid] = System.currentTimeMillis() + presenceFailureBackoffMs
            }
        }
        val deferred = scope.async {
            try {
                LogStore.info(TAG, "Presence send start room=$bareRoomJid source=$source", category = "presence")
                val sent = sendPresenceInRoom(bareRoomJid)
                if (!sent) {
                    block()
                    LogStore.warning(TAG, "Presence send failed room=$bareRoomJid source=$source", category = "presence")
                    return@async false
                }

                val startedAt = System.currentTimeMillis()
                while (System.currentTimeMillis() - startedAt < timeoutMs) {
                    if (hasPresenceResponseForRoom(bareRoomJid)) {
                        LogStore.success(TAG, "Presence ack room=$bareRoomJid source=$source", category = "presence")
                        return@async true
                    }
                    delay(100)
                }

                block()
                LogStore.warning(TAG, "Presence timeout room=$bareRoomJid source=$source timeoutMs=$timeoutMs", category = "presence")
                false
            } catch (e: Exception) {
                block()
                LogStore.error(TAG, "Presence error room=$bareRoomJid source=$source error=${e.message}", category = "presence")
                false
            } finally {
                roomPresenceInFlight.remove(bareRoomJid)
            }
        }
        roomPresenceInFlight[bareRoomJid] = deferred

        return if (waitForJoin) {
            runCatching { deferred.await() }.getOrDefault(false)
        } else {
            true
        }
    }

    /**
     * Replace the credentials used by the next connect. Called after a SASL
     * `not-authorized` recovery.
     */
    fun updateCredentials(newUsername: String, newPassword: String) {
        username = newUsername
        password = newPassword
    }

    /**
     * Source of fresh credentials after a SASL failure. Defaults to
     * [XmppCredentialRecovery.recover]. Pass null to disable recovery.
     */
    fun setCredentialsProvider(provider: (suspend () -> Pair<String, String>?)?) {
        credentialsProvider = provider
    }

    private var credentialsProvider: (suspend () -> Pair<String, String>?)? = { XmppCredentialRecovery.recover() }

    /**
     * Initialize and connect XMPP client
     * Note: This is a simplified implementation. For WebSocket support, 
     * you may need to use Smack's WebSocket extension or a different library.
     */
    suspend fun initializeClient() {
        // Only this explicit call lifts the block set by disconnect() or a lost session.
        synchronized(reconnectLock) { if (!suspendedForBackground) suppressReconnect = false }
        openStream()
    }

    /** Every connect goes through here, one at a time. [replaceSince]: when a forced reconnect was asked for. */
    private suspend fun openStream(replaceSince: Long? = null) = streamMutex.withLock {
        val claimed = synchronized(reconnectLock) {
            val now = System.currentTimeMillis()
            val allowed = ReconnectPolicy.mayOpen(
                status = status,
                connectingForMs = now - connectingSince,
                suppressed = suppressReconnect || suspendedForBackground,
                replace = replaceSince != null,
                openedSinceRequest = replaceSince != null && connectingSince >= replaceSince
            )
            if (allowed) {
                status = ConnectionStatus.CONNECTING
                connectingSince = now
            }
            allowed
        }
        if (!claimed) {
            Log.d(TAG, "Connect skipped: status=$status suppressed=$suppressReconnect suspended=$suspendedForBackground")
            return@withLock
        }
        if (replaceSince != null) resetStreamState()
        connectClaimed()
    }

    private suspend fun connectClaimed() {
        Log.d(TAG, "Starting XMPP client initialization...")
        Log.d(TAG, "Connection details:")
        Log.d(TAG, "  - WebSocket URL: $devServer")
        Log.d(TAG, "  - Host: $host")
        Log.d(TAG, "  - Conference: $conference")
        Log.d(TAG, "  - Username: $username")
        
        delegate?.onStatusChanged(this, ConnectionStatus.CONNECTING)
        startWatchdog()

        try {
            // Disconnect existing connections if any
            connection?.disconnect()
            webSocketConnection?.disconnect()
            Log.d(TAG, "Disconnected any existing connections")
            // Nothing can arrive now, so what is cached ends where the gap begins.
            com.ethora.chat.core.store.IncrementalHistoryLoader.captureAnchors()

            if (useWebSocket) {
                // Use WebSocket connection
                Log.d(TAG, "Using WebSocket connection")
                val ws = XMPPWebSocketConnection(
                    wsUrl = devServer,
                    username = username,
                    password = password,
                    host = host,
                    conference = conference,
                    resource = resource,
                    dnsFallbackOverrides = dnsFallbackOverrides
                )
                webSocketConnection = ws
                ws.setClientWrapper(this@XMPPClient)
                ws.credentialsProvider = {
                    val fresh = credentialsProvider?.invoke()
                    if (fresh != null) updateCredentials(fresh.first, fresh.second)
                    fresh
                }
                ws.joinHistoryStanzas = historyQoS.joinHistoryStanzas
                ws.onAuthRecoveryExhausted = { if (webSocketConnection === ws) onAuthRecoveryExhausted() }
                ws.onAuthRecoveryUnavailable = { if (webSocketConnection === ws) onAuthRecoveryUnavailable() }
                ws.setDelegate(object : XMPPClientDelegate {
                    override fun onXMPPClientConnected(client: XMPPClient) {
                        // A replaced stream has no say any more.
                        if (webSocketConnection !== ws) return
                        reconnectAttempts = 0
                        authRecoveryFailures = 0
                        resetStreamState()
                        setStatus(ConnectionStatus.ONLINE)
                        startJoinSweep()
                        flushOutboundSends()
                        scope.launch { com.ethora.chat.core.store.InitBeforeLoadFlow.refreshOnOnline(this@XMPPClient) }
                        delegate?.onXMPPClientConnected(this@XMPPClient)
                    }
                    
                    override fun onXMPPClientDisconnected(client: XMPPClient) {
                        if (webSocketConnection !== ws) return
                        resetStreamState()
                        setStatus(ConnectionStatus.OFFLINE)
                        delegate?.onXMPPClientDisconnected(this@XMPPClient)
                        scheduleReconnect()
                    }
                    
                    override fun onMessageReceived(client: XMPPClient, message: Message) {
                        maybeLogSendEchoLatency(message)
                        delegate?.onMessageReceived(this@XMPPClient, message)
                    }
                    
                    override fun onStanzaReceived(client: XMPPClient, stanza: XMPPStanza) {
                        delegate?.onStanzaReceived(this@XMPPClient, stanza)
                    }
                    
                    override fun onStatusChanged(client: XMPPClient, status: ConnectionStatus) {
                        if (webSocketConnection !== ws) return
                        setStatus(status)
                        delegate?.onStatusChanged(this@XMPPClient, status)
                    }
                    
                    override fun onComposingReceived(client: XMPPClient, roomJid: String, isComposing: Boolean, composingList: List<String>) {
                        delegate?.onComposingReceived(this@XMPPClient, roomJid, isComposing, composingList)
                    }
                    
                    override fun onMessageEdited(client: XMPPClient, roomJid: String, messageId: String, newText: String) {
                        delegate?.onMessageEdited(this@XMPPClient, roomJid, messageId, newText)
                    }
                    
                    override fun onReactionReceived(client: XMPPClient, roomJid: String, messageId: String, from: String, reactions: List<String>, data: Map<String, String>) {
                        delegate?.onReactionReceived(this@XMPPClient, roomJid, messageId, from, reactions, data)
                    }
                })
                
                Log.d(TAG, "Attempting WebSocket connection...")
                ws.connect()
                // A logout or a suspension that came while the socket was being created.
                if (suppressReconnect) ws.disconnect()
                
            } else {
                // Use TCP connection (fallback)
                Log.d(TAG, "Using TCP connection (fallback)")
                Log.d(TAG, "Attempting TCP connection to XMPP server...")
                
                // Parse URL to get host and port
                val url = devServer.replace("wss://", "").replace("ws://", "")
                val parts = url.split(":")
                val serverHost = parts[0]
                val serverPort = parts.getOrNull(1)?.toIntOrNull() ?: 5222

                Log.d(TAG, "Creating XMPP connection configuration...")
                Log.d(TAG, "  - Server: $serverHost:$serverPort")
                Log.d(TAG, "  - Domain: $host")
                
                val config = XMPPTCPConnectionConfiguration.builder()
                    .setHost(serverHost)
                    .setPort(serverPort)
                    .setXmppDomain(host)
                    .setUsernameAndPassword(username, password)
                    .setResource(Resourcepart.from(resource))
                    .setSecurityMode(ConnectionConfiguration.SecurityMode.ifpossible)
                    .build()

                connection = XMPPTCPConnection(config)
                connection?.addConnectionListener(createConnectionListener())
                Log.d(TAG, "Connection configuration created")

                // Connect
                Log.d(TAG, "Attempting to connect...")
                withContext(Dispatchers.IO) {
                    try {
                        Log.d(TAG, "Calling connection.connect()...")
                        connection?.connect()
                        Log.d(TAG, "TCP connection established!")
                        
                        Log.d(TAG, "Attempting to login...")
                        connection?.login()
                        Log.d(TAG, "Login successful!")
                    } catch (e: Exception) {
                        Log.e(TAG, "Connection error during connect/login: ${e.message}", e)
                        throw e
                    }
                }

                // Initialize managers
                Log.d(TAG, "🔧 Initializing managers...")
                chatManager = ChatManager.getInstanceFor(connection)
                mucManager = MultiUserChatManager.getInstanceFor(connection)
                Log.d(TAG, "Managers initialized")

                // Set up chat listener
                Log.d(TAG, "Setting up message listeners...")
                chatManager?.addIncomingListener { from, message, _ ->
                    Log.d(TAG, "Incoming message from: $from")
                    handleIncomingMessage(message, from)
                }

                // Set up presence listener
                setupPresenceListener()
                Log.d(TAG, "Listeners set up")

                // Start ping
                Log.d(TAG, "Starting ping manager...")
                val pingManager = PingManager.getInstanceFor(connection)
                if (pingManager != null) {
                    startPing()
                    Log.d(TAG, "Ping manager started")
                } else {
                    Log.w(TAG, "Ping manager not available")
                }

                setStatus(ConnectionStatus.ONLINE)
                scope.launch {
                    try {
                        sendAllPresencesAndMarkReady()
                    } catch (e: Exception) {
                        Log.e(TAG, "Error sending presences on connect", e)
                        presencesReady = true
                    }
                }
                delegate?.onXMPPClientConnected(this)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to connect XMPP client", e)
            Log.e(TAG, "  Error type: ${e.javaClass.simpleName}")
            Log.e(TAG, "  Error message: ${e.message}")
            e.printStackTrace()
            setStatus(ConnectionStatus.ERROR)
            scheduleReconnect()
        }
    }

    /**
     * Disconnect XMPP client
     */
    fun disconnect() {
        synchronized(reconnectLock) {
            suppressReconnect = true
            // Or a later resume() would bring the signed-out account back.
            suspendedForBackground = false
        }
        cancelScheduledReconnect()
        // At once, not only in the coroutine below, which cleanup() may cancel.
        webSocketConnection?.disconnect()
        watchdogJob?.cancel()
        watchdogJob = null
        joinSweepJob?.cancel()
        connectionEpoch.incrementAndGet()
        setStatus(ConnectionStatus.DISCONNECTING)
        scope.launch { finishDisconnect() }
    }

    private suspend fun finishDisconnect() {
        streamMutex.withLock {
            // An explicit connect came after the disconnect: the stream is that one's now.
            if (!suppressReconnect) return@withLock
            try {
                stopPing()
                if (useWebSocket) {
                    webSocketConnection?.disconnect()
                } else {
                    connection?.disconnect()
                }
                setStatus(ConnectionStatus.OFFLINE)
                presencesReady = false
                clearPresenceResponseTracking()
                activeMUCs.clear()
                historyQueueMutex.withLock {
                    historyQueue.clear()
                    historyInFlightCount = 0
                }
                historyRequestInFlight.clear()
                activeRoomBoostUntil.clear()
                sentMessageAtMs.clear()
                historyProcessorJob?.cancel()
                historyProcessorJob = null
                delegate?.onXMPPClientDisconnected(this@XMPPClient)
            } catch (e: Exception) {
                Log.e(TAG, "Error disconnecting", e)
            }
        }
    }

    /**
     * Send a message to a room
     * Matches web: sendMessage
     * Returns the message ID that was sent, or null if failed
     * Ensures presence is sent before sending message (XMPP requirement)
     */
    suspend fun sendMessage(
        roomJID: String, 
        messageBody: String,
        firstName: String? = null,
        lastName: String? = null,
        photo: String? = null,
        walletAddress: String? = null,
        isReply: Boolean = false,
        showInChannel: Boolean = false,
        mainMessage: String? = null,
        customId: String? = null,
        translateSource: String? = null,
        /** SDK-internal: this call replays a buffered send. */
        fromQueue: Boolean = false
    ): String? {
        return try {
            onCriticalSend()
            val sendStartedAt = System.currentTimeMillis()
            // No live stream, or older sends are still waiting their turn: buffer and replay in order.
            if (!fromQueue && (!isFullyConnected() || OutboundSendQueue.size() > 0 || flushMutex.isLocked)) {
                val id = customId ?: "send-text-message-${System.currentTimeMillis()}"
                enqueueOutboundSend(id, roomJID) { client ->
                    client.sendMessage(
                        roomJID, messageBody, firstName, lastName, photo, walletAddress,
                        isReply, showInChannel, mainMessage, id, translateSource, fromQueue = true
                    )
                }
                return id
            }
            if (!isFullyConnected()) {
                LogStore.error(TAG, "Send blocked: XMPP not fully connected for $roomJID", category = "xmpp-send")
                Log.e(TAG, "Cannot send message: not fully connected")
                return null
            }

            val joined = ensureRoomPresence(roomJID, timeoutMs = 900, waitForJoin = true, source = "send")
            if (!joined) {
                ensureRoomPresence(roomJID, timeoutMs = 900, waitForJoin = false, source = "send_background")
            }

            if (useWebSocket && webSocketConnection != null) {
                val wsConnection = webSocketConnection
                if (wsConnection != null) {
                    val sentId = wsConnection.sendMessage(
                        roomJID, 
                        messageBody,
                        firstName,
                        lastName,
                        photo,
                        walletAddress,
                        isReply,
                        showInChannel,
                        mainMessage,
                        customId,
                        translateSource
                    )
                    if (!sentId.isNullOrBlank()) {
                        sentMessageAtMs[sentId] = sendStartedAt
                        LogStore.success(TAG, "Send transport accepted room=$roomJID id=$sentId", category = "xmpp-send")
                    }
                    if (!customId.isNullOrBlank()) {
                        sentMessageAtMs[customId] = sendStartedAt
                    }
                    return sentId
                }
            } else if (connection != null) {
                val muc = getOrCreateMUC(roomJID)
                val messageId = customId ?: "msg_${System.currentTimeMillis()}"
                muc.sendMessage(messageBody)
                sentMessageAtMs[messageId] = sendStartedAt
                LogStore.success(TAG, "Send transport accepted room=$roomJID id=$messageId", category = "xmpp-send")
                return messageId
            }
            LogStore.error(TAG, "Send failed: no transport available room=$roomJID", category = "xmpp-send")
            null
        } catch (e: Exception) {
            LogStore.error(TAG, "Send failed room=$roomJID error=${e.message}", category = "xmpp-send")
            Log.e(TAG, "Failed to send message", e)
            null
        }
    }
    
    /**
     * Send media message.
     * Like web: wrapWithConnectionCheck -> ensureConnected() then send.
     * Waits for XMPP to be fully connected before sending (up to 15s).
     */
    suspend fun sendMediaMessage(roomJID: String, mediaData: Map<String, Any>, messageId: String): Boolean {
        return try {
            onCriticalSend()
            if (!isFullyConnected()) {
                Log.w(TAG, "Send media: not fully connected yet, waiting for connection (ensureConnected)...")
                if (!ensureConnected(15000)) {
                    LogStore.error(TAG, "Media send blocked: XMPP not connected room=$roomJID", category = "xmpp-send")
                    Log.e(TAG, "Cannot send media message: still not fully connected after wait")
                    return false
                }
            }

            val joined = ensureRoomPresence(roomJID, timeoutMs = 1200, waitForJoin = true, source = "send_media")
            if (!joined) {
                ensureRoomPresence(roomJID, timeoutMs = 900, waitForJoin = false, source = "send_media_background")
            }
            
            if (useWebSocket && webSocketConnection != null) {
                val wsConnection = webSocketConnection
                if (wsConnection != null) {
                    return wsConnection.sendMediaMessage(roomJID, mediaData, messageId)
                }
                Log.e(TAG, "Send media: webSocketConnection was non-null but wsConnection is null")
            } else {
                Log.e(TAG, "Media messages not supported for TCP connection (useWebSocket=$useWebSocket, wsNull=${webSocketConnection == null})")
                return false
            }
            false
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send media message", e)
            false
        }
    }

    /**
     * Subscribe to room messages via MUC-SUB for push notifications.
     * Delegates to WebSocket connection.
     */
    suspend fun subscribeToRoomMessages(roomJid: String): Boolean {
        if (!isFullyConnected()) {
            Log.w(TAG, "Cannot subscribe to room: not fully connected")
            return false
        }
        return if (useWebSocket) {
            webSocketConnection?.subscribeToRoomMessages(roomJid) ?: false
        } else {
            Log.w(TAG, "MUC-SUB not supported for TCP connection")
            false
        }
    }

    /**
     * Get message history using MAM (Message Archive Management)
     * Matches Swift: SendGetHistory.swift
     * - When beforeMessageId is null: requests newest messages (RSM <before/>)
     * - When beforeMessageId is provided: requests older messages before that ID
     * Note: Swift uses message ID (Int64) converted from message.id string using Number()
     */
    suspend fun getHistory(roomJID: String, max: Int = 30, beforeMessageId: String? = null): List<Message> =
        getHistoryPage(roomJID, max, beforeMessageId).messages

    /**
     * One older (or the latest) page of live history, with the server's cursor
     * and <fin complete>. Messages are stored as they arrive; the cursor is the
     * server's RSM first, never a timestamp.
     */
    suspend fun getHistoryPage(roomJID: String, max: Int = 30, beforeMessageId: String? = null): HistoryPage {
        if (!isFullyConnected()) {
            Log.e(TAG, "Cannot get history: not fully connected")
            return HistoryPage.FAILED
        }
        if (!useWebSocket || webSocketConnection == null) {
            Log.e(TAG, "WebSocket connection not available for MAM query")
            return HistoryPage.FAILED
        }

        val requestKey = historyRequestKey(roomJID, max, beforeMessageId)
        historyRequestInFlight[requestKey]?.let { existing ->
            return try {
                existing.await()
            } catch (_: Exception) {
                HistoryPage.FAILED
            }
        }

        val deferred = CompletableDeferred<HistoryPage>()
        historyRequestInFlight[requestKey] = deferred
        val request = HistoryRequest(
            roomJid = roomJID,
            max = max,
            beforeMessageId = beforeMessageId,
            priority = resolveHistoryPriority(roomJID, beforeMessageId),
            createdAt = System.currentTimeMillis(),
            deferred = deferred
        )

        historyQueueMutex.withLock {
            historyQueue.offer(request)
            ensureHistoryProcessorLocked()
        }

        return try {
            deferred.await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get history", e)
            HistoryPage.FAILED
        } finally {
            historyRequestInFlight.remove(requestKey)
        }
    }

    fun promoteRoomHistory(roomJID: String, ttlMs: Long = historyQoS.activeRoomBoostTtlMs) {
        activeRoomBoostUntil[roomJID] = System.currentTimeMillis() + ttlMs
    }

    fun onCriticalSend() {
        lastCriticalSendAtMs = System.currentTimeMillis()
    }

    private fun historyRequestKey(roomJID: String, max: Int, beforeMessageId: String?): String {
        return "$roomJID|$max|${beforeMessageId ?: "__latest__"}"
    }

    private fun resolveHistoryPriority(roomJID: String, beforeMessageId: String?): HistoryPriority {
        val now = System.currentTimeMillis()
        val boostUntil = activeRoomBoostUntil[roomJID] ?: 0L
        val isCurrentRoom = RoomStore.currentRoom.value?.jid == roomJID
        if (historyQoS.alwaysPrioritizeActiveRoom && beforeMessageId == null && (boostUntil > now || isCurrentRoom)) {
            return HistoryPriority.ACTIVE
        }
        if ((now - lastCriticalSendAtMs) <= historyQoS.softPauseAfterSendMs) return HistoryPriority.SEND_ACK
        return HistoryPriority.BACKGROUND
    }

    private fun ensureHistoryProcessorLocked() {
        if (historyProcessorJob?.isActive == true) return
        historyProcessorJob = scope.launch {
            while (isActive) {
                val request = historyQueueMutex.withLock {
                    if (historyInFlightCount >= historyQoS.maxInFlightHistory || historyQueue.isEmpty()) {
                        null
                    } else {
                        historyInFlightCount += 1
                        historyQueue.poll()
                    }
                }

                if (request == null) {
                    val shouldStop = historyQueueMutex.withLock {
                        historyQueue.isEmpty() && historyInFlightCount == 0
                    }
                    if (shouldStop) break
                    delay(20)
                    continue
                }
                val queueWaitMs = (System.currentTimeMillis() - request.createdAt).coerceAtLeast(0L)
                LogStore.info(
                    "Perf",
                    "history_queue_wait_ms=$queueWaitMs priority=${request.priority} room=${request.roomJid} in_flight=$historyInFlightCount"
                )

                scope.launch {
                    try {
                        val startedAt = System.currentTimeMillis()
                        val result = performHistoryRequest(
                            roomJID = request.roomJid,
                            max = request.max,
                            beforeMessageId = request.beforeMessageId
                        )
                        val duration = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
                        LogStore.success(
                            "Perf",
                            "history_request_ms=$duration room=${request.roomJid} result_count=${result.messages.size}"
                        )
                        request.deferred.complete(result)
                    } catch (e: Exception) {
                        request.deferred.complete(HistoryPage.FAILED)
                        Log.e(TAG, "History request failed for ${request.roomJid}", e)
                        LogStore.error("Perf", "history_request_failed room=${request.roomJid} error=${e.message}")
                    } finally {
                        historyQueueMutex.withLock {
                            historyInFlightCount = (historyInFlightCount - 1).coerceAtLeast(0)
                        }
                        LogStore.info("Perf", "history_inflight_count=$historyInFlightCount")
                    }
                }

                val now = System.currentTimeMillis()
                if (request.priority == HistoryPriority.BACKGROUND &&
                    (now - lastCriticalSendAtMs) <= historyQoS.softPauseAfterSendMs
                ) {
                    delay(80)
                }
            }
        }
    }

    private fun maybeLogSendEchoLatency(message: Message) {
        val candidateIds = listOfNotNull(
            message.id.takeIf { it.isNotBlank() },
            message.xmppId?.takeIf { it.isNotBlank() }
        )
        if (candidateIds.isEmpty()) return
        val now = System.currentTimeMillis()
        for (id in candidateIds) {
            val startedAt = sentMessageAtMs.remove(id) ?: continue
            val latency = (now - startedAt).coerceAtLeast(0L)
            LogStore.success("Perf", "send_click_to_echo_ms=$latency id=$id room=${message.roomJid}")
            break
        }
    }

    private suspend fun performHistoryRequest(
        roomJID: String,
        max: Int,
        beforeMessageId: String?
    ): HistoryPage {
        val ws = webSocketConnection ?: return HistoryPage.FAILED
        val queryId = "get-history:${System.currentTimeMillis()}:${roomJID.hashCode()}"
        val collected = mutableListOf<Message>()
        val collectedLock = Any()
        // The <fin> IQ of this query, when it arrives: complete flag and RSM first.
        val finRef = java.util.concurrent.atomic.AtomicReference<HistoryWindowFin?>(null)

        // Process synchronously on the WS parser thread. The previous
        // scope.launch+withLock version raced the completion IQ and dropped
        // the last few messages of each MAM page.
        val collector: (XMPPStanza) -> Unit = { stanza ->
            if (stanza.type == "result") {
                stanza.xml?.let { xml -> parseMamFin(xml)?.let { finRef.set(it) } }
            }
            val parsed = parseMAMResult(stanza, roomJID)
                .filter { it.roomJid == roomJID }
            if (parsed.isNotEmpty()) {
                synchronized(collectedLock) { collected.addAll(parsed) }
                // Incremental write-through so the UI updates as results arrive.
                com.ethora.chat.core.store.MessageStore.addMessages(roomJID, parsed)
                // XEP-0184 for catch-up messages from other users (web onMessageHistory).
                val me = com.ethora.chat.core.store.UserStore.currentUser.value?.xmppUsername
                parsed.forEach { msg ->
                    val fromOther = ReceiptStanzas.normalizeLocal(msg.user.xmppUsername ?: msg.user.id) !=
                        ReceiptStanzas.normalizeLocal(me)
                    if (fromOther && msg.isSystemMessage != "true") {
                        sendHistoryReceivedReceiptStanza(roomJID, msg.id)
                    }
                }
            }
        }
        var queryComplete = false

        ws.registerMAMCollector(queryId, collector)
        try {
            val sent = ws.sendMAMQuery(roomJID, max, beforeMessageId, queryId)
            if (!sent) {
                Log.e(TAG, "Failed to send MAM query")
                return HistoryPage.FAILED
            }

            val timeout = 15000L
            val startTime = System.currentTimeMillis()
            while (!queryComplete && (System.currentTimeMillis() - startTime) < timeout) {
                delay(100)
                if (ws.isMAMQueryComplete(queryId)) queryComplete = true
            }
            if (!queryComplete) {
                Log.w(TAG, "MAM query $queryId timeout. Collected ${collected.size}/$max")
            }

            // Web's parseMamMessages returns in server order; compareMessageOrder
            // (MessageStore's sort) then orders ascending by timestamp. Ascending
            // = oldest first, so the caller can use .first() as the pagination
            // anchor for an older page.
            val fin = finRef.get()
            val messages = synchronized(collectedLock) {
                collected.toList().sortedBy { it.timestamp ?: it.date.time }
            }
            return HistoryPage(
                ok = queryComplete || fin != null,
                messages = messages,
                complete = fin?.complete == true,
                first = fin?.first
            )
        } finally {
            ws.unregisterMAMCollector(queryId)
            ws.clearMAMQueryStatus(queryId)
        }
    }

    /**
     * One page of archive around a message, RETURNED and never stored: no
     * message store writes, no room cursor or historyComplete update, so the
     * live history is untouched. Pass [WindowCursor.before] for the page ending
     * before an archive id, [WindowCursor.after] for the page after one, or
     * start/end for a time range. Messages come back oldest first.
     */
    override suspend fun getHistoryWindow(
        roomJid: String,
        max: Int,
        cursor: WindowCursor
    ): HistoryWindowPage {
        if (!isFullyConnected()) return HistoryWindowPage.FAILED
        val ws = webSocketConnection ?: return HistoryWindowPage.FAILED
        val queryId = "$MAM_WINDOW_QUERY_PREFIX${System.nanoTime()}:${roomJid.hashCode()}"
        val collected = mutableListOf<Message>()
        val collectedLock = Any()
        val fin = CompletableDeferred<HistoryWindowFin>()

        val collector: (XMPPStanza) -> Unit = { stanza ->
            val xml = stanza.xml
            if (stanza.type == "result" && xml != null && xml.contains("<fin")) {
                parseMamFin(xml)?.let { fin.complete(it) }
            } else {
                val parsed = parseMAMResult(stanza, roomJid).filter { it.roomJid == roomJid }
                if (parsed.isNotEmpty()) synchronized(collectedLock) { collected.addAll(parsed) }
            }
        }

        ws.registerMAMCollector(queryId, collector)
        try {
            if (!ws.sendMamWindowQuery(roomJid, max, queryId, cursor)) return HistoryWindowPage.FAILED
            val result = withTimeoutOrNull(8_000L) { fin.await() } ?: return HistoryWindowPage.FAILED
            val messages = synchronized(collectedLock) {
                collected.toList().sortedBy { it.timestamp ?: it.date.time }
            }
            return HistoryWindowPage(
                ok = true,
                messages = messages,
                complete = result.complete,
                first = result.first,
                last = result.last
            )
        } finally {
            ws.unregisterMAMCollector(queryId)
        }
    }
    
    /**
     * Helper function to convert message ID string to Long (for pagination)
     * Returns null if message ID is not numeric
     */
    private fun messageIdToLong(messageId: String): Long? {
        return try {
            messageId.toLongOrNull()
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Parse MAM result message and extract Message objects
     */
    private fun parseMAMResult(stanza: XMPPStanza, roomJID: String): List<Message> {
        val messages = mutableListOf<Message>()
        try {
            val xml = stanza.xml ?: return emptyList()
            
            // Keep MAM parser lightweight: this path can run frequently on large rooms.
            
            // Check if this is a MAM result message
            // Format: <message><result xmlns='urn:xmpp:mam:2'><forwarded><message>...</message></forwarded></result></message>
            if (!xml.contains("urn:xmpp:mam:2") || !xml.contains("<result")) {
                Log.d(TAG, "  Not a MAM result message")
                return emptyList()
            }
            
            // Extract result ID (this is the MAM result ID, not the message ID)
            val resultIdMatch = "<result\\b[^>]*\\bid=['\"]([^'\"]+)['\"]".toRegex().find(xml)
            val resultId = resultIdMatch?.groupValues?.get(1) ?: ""
            
            // Extract inner message from MAM structure
            // Pattern: <result ...><forwarded><message ...>...</message></forwarded></result>
            val forwardedStart = xml.indexOf("<forwarded")
            if (forwardedStart == -1) {
                Log.d(TAG, "  No <forwarded> element found")
                return emptyList()
            }
            
            // Find the end of forwarded element (handle nested XML)
            var forwardedEnd = forwardedStart
            var depth = 0
            var inForwarded = false
            for (i in forwardedStart until xml.length) {
                when {
                    xml.substring(i).startsWith("<forwarded") -> {
                        inForwarded = true
                        depth++
                    }
                    xml.substring(i).startsWith("</forwarded>") -> {
                        depth--
                        if (depth == 0 && inForwarded) {
                            forwardedEnd = i + "</forwarded>".length
                            break
                        }
                    }
                }
            }
            
            if (forwardedEnd == forwardedStart) {
                // Fallback: find first </forwarded>
                forwardedEnd = xml.indexOf("</forwarded>", forwardedStart)
                if (forwardedEnd == -1) {
                    Log.d(TAG, "  Could not find </forwarded> end tag")
                    return emptyList()
                }
                forwardedEnd += "</forwarded>".length
            }
            
            val forwardedXml = xml.substring(forwardedStart, forwardedEnd)

            // Find <stanza-id id="..."/> — Ethora's archive id, usually numeric.
            val stanzaIdMatch = Regex("<stanza-id\\b[^>]*\\bid=['\"]([^'\"]+)['\"]")
                .find(forwardedXml)
            val stanzaIdValue = stanzaIdMatch?.groupValues?.get(1).orEmpty()

            // <delay>/<x jabber:x:delay> — extract the `stamp` attribute when present.
            val delayStamp: String? = run {
                val delayRegex = Regex("<delay(\\s[^>]*?/?)>")
                val delayFragment = delayRegex.find(forwardedXml)?.value
                    ?: Regex("<x\\s[^>]*jabber:x:delay[^>]*/>").find(forwardedXml)?.value
                    ?: return@run null
                extractAttribute(delayFragment, "stamp")
            }
            
            // Extract inner message element
            val messageStart = forwardedXml.indexOf("<message")
            if (messageStart == -1) {
                Log.d(TAG, "  No <message> element in forwarded")
                return emptyList()
            }
            
            // Find the end of message element (handle nested XML)
            var messageEnd = messageStart
            var msgDepth = 0
            var inMessage = false
            for (i in messageStart until forwardedXml.length) {
                when {
                    forwardedXml.substring(i).startsWith("<message") && !forwardedXml.substring(i + 1).startsWith("/") -> {
                        inMessage = true
                        msgDepth++
                    }
                    forwardedXml.substring(i).startsWith("</message>") -> {
                        msgDepth--
                        if (msgDepth == 0 && inMessage) {
                            messageEnd = i + "</message>".length
                            break
                        }
                    }
                }
            }
            
            if (messageEnd == messageStart) {
                // Fallback: find first </message>
                messageEnd = forwardedXml.indexOf("</message>", messageStart)
                if (messageEnd == -1) {
                    Log.d(TAG, "  Could not find </message> end tag")
                    return emptyList()
                }
                messageEnd += "</message>".length
            }
            
            val messageXml = forwardedXml.substring(messageStart, messageEnd)

            // Parse message attributes
            val from = extractAttribute(messageXml, "from") ?: ""
            val messageId = extractAttribute(messageXml, "id") ?: ""
            val type = extractAttribute(messageXml, "type") ?: "groupchat"

            // Skip the delete-message stanza we send for tombstoning.
            if (messageId == "deleteMessageStanza" ||
                Regex("<delete(\\s|/?>)").containsMatchIn(messageXml)
            ) {
                val deleteIdMatch = Regex(
                    "<delete\\b[^>]*\\bid=['\"]([^'\"]+)['\"]"
                ).find(messageXml)
                val deletedId = deleteIdMatch?.groupValues?.get(1)
                if (!deletedId.isNullOrBlank()) {
                    val actualRoomJid = from.split("/").firstOrNull() ?: roomJID
                    com.ethora.chat.core.store.MessageStore.markMessageAsDeleted(
                        actualRoomJid, deletedId
                    )
                    Log.d(TAG, "🗑️ MAM replay marked $deletedId deleted in $actualRoomJid")
                }
                return emptyList()
            }

            // Port of web getDataFromXml messageTimestampMs resolution:
            //   delayStamp || stanzaIdValue || xmppId || id
            // `TimestampUtils.getTimestampFromUnknown` extracts the numeric
            // chunk from Ethora ids like "send-text-message-1704067200000",
            // so we get a usable ms timestamp even when <delay> is absent.
            val resolvedTimestamp: Long = TimestampUtils.getTimestampFromUnknown(delayStamp)
                .takeIf { it > 0 }
                ?: TimestampUtils.getTimestampFromUnknown(stanzaIdValue).takeIf { it > 0 }
                ?: TimestampUtils.getTimestampFromUnknown(messageId).takeIf { it > 0 }
                ?: TimestampUtils.getTimestampFromUnknown(resultId).takeIf { it > 0 }
                ?: System.currentTimeMillis()
            val timestamp = resolvedTimestamp
            
            // Extract room JID from 'from' attribute (format: room@conference.domain/user@domain/resource)
            // This prevents messages from going to wrong chats when multiple rooms load history simultaneously
            val actualRoomJid = from.split("/").firstOrNull() ?: roomJID
            
            Log.d(TAG, "  Extracted - ID: $messageId, From: $from, Type: $type, Room: $actualRoomJid")
            
            // Extract body via the shared helper. Tolerates `<body>`,
            // `<body xml:lang="en">`, `<body xmlns="jabber:client">` and
            // any whitespace inside the opening tag — the prior
            // `indexOf("<body>")` only matched the first shape and was
            // dropping archived messages with body attributes, which is
            // what made "some messages omitted" in single-chat history.
            val body = extractBody(messageXml).orEmpty()
            // A moderated message keeps its place without a body; a bodiless notice is not a row.
            val moderation = TrustSafetyXml.marker(messageXml)
                ?.takeIf { TrustSafetyXml.notice(messageXml) == null }

            // Skip if no body (might be presence or other non-chat message)
            if (body.isBlank() && moderation == null) {
                Log.d(TAG, "  Skipping message with no body")
                return emptyList()
            }
            
            // Extract user info from 'from' attribute
            // Format: room@conference.domain/user@domain/resource
            val userJid = from.split("/").getOrNull(1) ?: from
            val username = userJid.split("@").firstOrNull() ?: "unknown"
            
            // Extract <data> element. Some servers re-serialize the archived
            // stanza as <data ...></data> rather than <data .../>, so we go
            // through the shared helper which handles both forms — getting
            // this wrong drops every media field and makes the bubble
            // render as plain text.
            val dataXml = extractDataElement(messageXml)
                .ifEmpty { extractDataElement(forwardedXml) }
            
            Log.d(TAG, "  Data XML found: ${dataXml.isNotEmpty()}, length: ${dataXml.length}")
            
            // Extract attributes - try both quoted and unquoted formats
            val senderFirstName = extractAttribute(dataXml, "senderFirstName")
            val senderLastName = extractAttribute(dataXml, "senderLastName")
            val photoURL = extractAttribute(dataXml, "photoURL")
            val fullName = extractAttribute(dataXml, "fullName")
            val senderJID = extractAttribute(dataXml, "senderJID")
            val location = extractAttribute(dataXml, "location")
            val locationPreview = extractAttribute(dataXml, "locationPreview")
            val mimetype = extractAttribute(dataXml, "mimetype")
            val isMediafile = extractAttribute(dataXml, "isMediafile")
            // E2EE flags, see XMPPWebSocketConnection.parseAndHandleRealtimeMessage
            val unencryptedFlag = (com.ethora.chat.core.e2ee.E2eeRuntime.isE2eeRoom(actualRoomJid) &&
                extractAttribute(dataXml, "omemoEncrypted") != "true").takeIf { it }
            val e2eeKeysAttr = extractAttribute(dataXml, "e2eeKeys")?.split(",")?.filter { it.isNotBlank() }
            val clientEncryptedAttr = extractAttribute(dataXml, "clientEncrypted")
            val fileName = extractAttribute(dataXml, "fileName")
            val originalName = extractAttribute(dataXml, "originalName")
            val size = extractAttribute(dataXml, "size")
            val waveForm = extractAttribute(dataXml, "waveForm")
            val duration = extractAttribute(dataXml, "duration")?.takeIf { it.isNotBlank() }
            // Admin-broadcast / system flag (see realtime parser). Carried so
            // history-loaded banners render the same as live ones.
            val isSystemMessage = extractAttribute(dataXml, "isSystemMessage")
            // Reply and thread fields (see replyFieldsFrom in XmppXmlUtils.kt).
            val replyFields = replyFieldsFrom(dataXml)
            val caption = extractAttribute(dataXml, "caption")?.takeIf { it.isNotBlank() }
            val attachments = MessageAttachments.parse(extractAttribute(dataXml, "attachments")).takeIf { it.isNotEmpty() }

            val cleanPhotoURL = photoURL?.takeIf { it.isNotBlank() && it != "none" && it.isNotEmpty() }
            
            Log.d(TAG, "  Extracted user data: firstName=$senderFirstName, lastName=$senderLastName, photoURL=${cleanPhotoURL?.take(50)}, fullName=$fullName, senderJID=$senderJID")
            
            // For MAM pagination, prefer archive/result id (server id) like web component.
            // Keep inner stanza message id in xmppId for pending reconciliation and dedupe.
            val archiveMessageId = when {
                resultId.isNotBlank() -> resultId
                messageId.isNotBlank() -> messageId
                else -> timestamp.toString()
            }
            // XEP-0359 origin-id from the forwarded inner stanza: this is
            // the sender-attached correlation handle we set when transmitting
            // the message. Prefer it over the stanza `id` attribute because
            // some servers / routers rewrite `id` while forwarding origin-id
            // verbatim. Falls back to stanza id → result id → archive id.
            val originId = extractOriginId(messageXml)
            val stanzaMessageId = when {
                !originId.isNullOrBlank() -> originId
                messageId.isNotBlank() -> messageId
                resultId.isNotBlank() -> resultId
                else -> archiveMessageId
            }
            
            // Determine user ID - prefer senderJID, then userJid, then username
            val userId = senderJID?.split("@")?.firstOrNull() 
                ?: userJid.split("@").firstOrNull() 
                ?: username
            
            // Create User object with extracted info
            val user = User(
                id = userId,
                firstName = senderFirstName ?: fullName?.split(" ")?.firstOrNull(),
                lastName = senderLastName ?: fullName?.split(" ")?.drop(1)?.joinToString(" "),
                name = fullName,
                profileImage = cleanPhotoURL,
                username = username,
                xmppUsername = senderJID ?: userJid,
                userJID = senderJID ?: userJid
            )
            
            Log.d(TAG, "  User: ${user.fullName}, profileImage: ${user.profileImage?.take(50)}")
            
            // Check if message is deleted (has <deleted> element)
            val isDeleted = messageXml.contains("<deleted") || messageXml.contains("<deleted>") ||
                           forwardedXml.contains("<deleted") || forwardedXml.contains("<deleted>")

            // Call signalling in the archive: a call-state log becomes a call-log
            // row; any other call-* payload is never a chat message.
            if (messageXml.contains("call-")) {
                com.ethora.chat.core.call.CallSignaling.archivedCallLog(messageXml, actualRoomJid, timestamp)?.let { log ->
                    messages.add(log)
                    return messages
                }
                if (com.ethora.chat.core.call.CallStanzas.isCallSignal(messageXml)) return messages
            }

            // Create Message object - use actual room JID from stanza
            val message = Message(
                id = archiveMessageId,
                user = user,
                date = java.util.Date(timestamp),
                body = body,
                roomJid = actualRoomJid, // Use room JID extracted from stanza, not parameter
                timestamp = timestamp,
                xmppId = stanzaMessageId,
                xmppFrom = from,
                isDeleted = isDeleted,
                isSystemMessage = isSystemMessage,
                location = location,
                locationPreview = locationPreview,
                mimetype = mimetype,
                isMediafile = isMediafile,
                fileName = fileName,
                originalName = originalName,
                size = size,
                waveForm = waveForm,
                duration = duration,
                caption = caption,
                attachments = attachments,
                archiveId = stanzaIdValue.takeIf { it.isNotBlank() } ?: archiveMessageId,
                isReply = replyFields.isReply,
                showInChannel = replyFields.showInChannel,
                mainMessage = replyFields.mainMessage,
                translations = MessageTranslationXml.parseTranslations(messageXml)?.takeIf { it.isNotEmpty() },
                langSource = MessageTranslationXml.parseSource(messageXml),
                isSensitive = TrustSafetyXml.sensitiveOf(dataXml).first,
                sensitiveCategory = TrustSafetyXml.sensitiveOf(dataXml).second,
                moderation = moderation,
                senderMasked = TrustSafetyXml.isMaskedSender(senderFirstName, senderLastName, fullName),
                scheduledCall = com.ethora.chat.core.call.booking.ScheduledCallRules.parseMeta(
                    ReactionStanza.parseAttributes(dataXml.substringBefore('>'))
                ),
                unencrypted = unencryptedFlag,
                e2eeKeys = e2eeKeysAttr,
                clientEncrypted = clientEncryptedAttr
            )
            
            messages.add(message)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing MAM result", e)
            e.printStackTrace()
        }
        
        return messages
    }

    /**
     * Join a room
     */
    suspend fun joinRoom(roomJID: String, nickname: String? = null): Boolean {
        return try {
            val muc = getOrCreateMUC(roomJID)
            val nick = nickname ?: username.split("@").firstOrNull() ?: "user"
            muc.join(Resourcepart.from(nick))
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to join room", e)
            false
        }
    }

    /**
     * Leave a room
     */
    suspend fun leaveRoom(roomJID: String): Boolean {
        // A configured default room is left only when the host marked it removable (web F10).
        if (!com.ethora.chat.core.store.RoomManagementLogic.canLeaveRoom(
                roomJID, com.ethora.chat.core.store.ChatStore.getConfig()?.defaultRooms
            )
        ) return false
        return try {
            if (useWebSocket) {
                webSocketConnection?.sendLeavePresence(roomJID)
            }
            val muc = activeMUCs[roomJID]
            muc?.leave()
            activeMUCs.remove(roomJID)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to leave room", e)
            false
        }
    }

    /**
     * Invite a user into a room (web inviteRoomRequest). Over the WebSocket
     * transport only; `xmppUsername` is the `appId_userId` of the invitee.
     */
    fun inviteUser(xmppUsername: String, roomJID: String): Boolean {
        if (!useWebSocket) return false
        return webSocketConnection?.sendInvite(roomJID, xmppUsername) ?: false
    }

    /**
     * Send general presence (available)
     */
    suspend fun sendGeneralPresence(): Boolean {
        com.ethora.chat.core.store.LogStore.info(TAG, "Executing sendGeneralPresence()")
        return try {
            if (status != ConnectionStatus.ONLINE) {
                com.ethora.chat.core.store.LogStore.error(TAG, "Cannot send general presence: not online")
                Log.e(TAG, "Cannot send general presence: not online")
                return false
            }
            
            if (useWebSocket && webSocketConnection != null) {
                com.ethora.chat.core.store.LogStore.send(TAG, "Sending general presence via WebSocket")
                webSocketConnection?.sendGeneralPresence()
                return true
            } else {
                try {
                    com.ethora.chat.core.store.LogStore.send(TAG, "Sending general presence via TCP")
                    val presence = Presence(Presence.Type.available)
                    connection?.sendStanza(presence)
                    return true
                } catch (e: Exception) {
                    com.ethora.chat.core.store.LogStore.error(TAG, "Failed to send general presence via TCP: ${e.message}")
                    Log.e(TAG, "Failed to send general presence via TCP", e)
                    return false
                }
            }
        } catch (e: Exception) {
            com.ethora.chat.core.store.LogStore.error(TAG, "Failed to send general presence: ${e.message}")
            Log.e(TAG, "Failed to send general presence", e)
            false
        }
    }
    
    /**
     * Send presence to all rooms
     */
    suspend fun sendAllPresencesToRooms(): Boolean {
        if (!isFullyConnected()) {
            Log.w(TAG, "Cannot send presence to rooms: not fully connected")
            return false
        }
        val epoch = connectionEpoch.get()
        val queue = RoomJoinPlan.order(
            RoomStore.rooms.value.map { it.jid to (it.lastMessageTimestamp ?: 0L) },
            ::hasPresenceResponseForRoom
        ).toMutableList()
        val lock = Any()
        coroutineScope {
            repeat(historyQoS.joinConcurrency.coerceAtLeast(1)) {
                launch {
                    while (epoch == connectionEpoch.get()) {
                        val jid = synchronized(lock) {
                            RoomJoinPlan.pickNext(queue, RoomStore.currentRoom.value?.jid)
                        } ?: break
                        ensureRoomPresence(jid, RoomJoinPlan.JOIN_TIMEOUT_MS, waitForJoin = true, source = "background")
                        delay(RoomJoinPlan.PACING_MS)
                    }
                }
            }
        }
        return epoch == connectionEpoch.get()
    }

    /** Joins rooms that appeared after the connect (the room list landed). Returns at once. */
    fun joinRoomsInBackground() {
        if (isFullyConnected()) startJoinSweep()
    }

    /** Joins every room in the background, then retries the ones that did not answer (2, 5 and 10 s). */
    private fun startJoinSweep() {
        joinSweepJob?.cancel()
        joinSweepJob = scope.launch {
            sendAllPresencesAndMarkReady()
            for (wait in RoomJoinPlan.RETRY_DELAYS_MS) {
                if (RoomStore.rooms.value.all { hasPresenceResponseForRoom(it.jid) }) break
                delay(wait)
                sendAllPresencesToRooms()
            }
        }
    }

    /**
     * Send general presence and then presence to all rooms
     */
    suspend fun sendAllPresencesAndMarkReady() {
        presencesReady = false
        try {
            sendGeneralPresence()
            kotlinx.coroutines.delay(200)
            sendAllPresencesToRooms()
            presencesReady = true
        } catch (e: Exception) {
            Log.e(TAG, "Error in sendAllPresencesAndMarkReady", e)
            presencesReady = true
        }
    }
    
    /**
     * Send presence in room
     */
    suspend fun sendPresenceInRoom(roomJID: String): Boolean {
        com.ethora.chat.core.store.LogStore.info(TAG, "Executing sendPresenceInRoom($roomJID)")
        return try {
            if (!isFullyConnected()) {
                com.ethora.chat.core.store.LogStore.error(TAG, "Cannot send presence in room: not fully connected", category = "presence")
                Log.e(TAG, "Cannot send presence: not fully connected")
                return false
            }
            
            if (useWebSocket && webSocketConnection != null) {
                com.ethora.chat.core.store.LogStore.send(TAG, "Sending presence in room: $roomJID", category = "presence")
                webSocketConnection?.sendPresenceInRoom(roomJID)
                return true
            } else {
                com.ethora.chat.core.store.LogStore.error(TAG, "Presence in room not supported for TCP connection", category = "presence")
                Log.e(TAG, "Presence in room not supported for TCP connection")
                return false
            }
        } catch (e: Exception) {
            com.ethora.chat.core.store.LogStore.error(TAG, "Failed to send presence in room: ${e.message}", category = "presence")
            Log.e(TAG, "Failed to send presence", e)
            false
        }
    }
    
    /**
     * Get rooms
     * Matches web: getRoomsStanza
     */
    suspend fun getRooms(): Boolean {
        com.ethora.chat.core.store.LogStore.info(TAG, "Executing getRooms()")
        return try {
            if (!isFullyConnected()) {
                com.ethora.chat.core.store.LogStore.error(TAG, "Cannot get rooms: not fully connected")
                Log.e(TAG, "Cannot get rooms: not fully connected")
                return false
            }
            
            if (useWebSocket && webSocketConnection != null) {
                com.ethora.chat.core.store.LogStore.send(TAG, "Sending getRooms request via WebSocket")
                webSocketConnection?.getRooms()
                return true
            } else {
                com.ethora.chat.core.store.LogStore.error(TAG, "Get rooms not supported for TCP connection")
                Log.e(TAG, "Get rooms not supported for TCP connection")
                return false
            }
        } catch (e: Exception) {
            com.ethora.chat.core.store.LogStore.error(TAG, "Failed to get rooms: ${e.message}")
            Log.e(TAG, "Failed to get rooms", e)
            false
        }
    }
    
    // ---- Private-store (XEP-0049) — ports of web's
    // getChatsPrivateStoreRequest / setChatsPrivateStoreRequest /
    // actionSetTimestampToPrivateStore. Used to sync per-room
    // lastViewedTimestamp across devices.

    /** Returns the parsed chatjson blob (roomJid → timestamp string) or null. */
    suspend fun getChatsPrivateStore(): Map<String, String>? {
        if (!isFullyConnected()) return null
        val ws = webSocketConnection ?: return null
        val json = ws.getChatsPrivateStore() ?: return null
        if (json.isBlank()) return emptyMap()
        return try {
            // Tiny JSON parser for { "jid": "ts", ... } — no deps.
            org.json.JSONObject(json).let { obj ->
                obj.keys().asSequence().associateWith { key -> obj.optString(key, "0") }
            }
        } catch (_: Exception) {
            null
        }
    }

    /** Persists a full chatjson blob (roomJid → timestamp). */
    suspend fun setChatsPrivateStore(store: Map<String, String>): Boolean {
        if (!isFullyConnected()) return false
        val ws = webSocketConnection ?: return false
        val json = org.json.JSONObject().also { obj ->
            store.forEach { (jid, ts) -> obj.put(jid, ts) }
        }.toString()
        return ws.setChatsPrivateStore(json)
    }

    /**
     * Port of web's `actionSetTimestampToPrivateStore`: read current blob,
     * merge in the new `chatId → timestamp`, write it back. If the store is
     * missing, bootstrap it with all provided `chats` set to "0".
     */
    private val privateStoreMutex = Mutex()

    /** `disableLastRead`: read positions stay on this device. */
    internal fun lastReadDisabled(): Boolean =
        resolvedSettings.disableLastRead || ChatStore.getConfig()?.disableLastRead == true

    suspend fun setTimestampInPrivateStore(
        chatId: String,
        timestamp: Long,
        chats: List<String>? = null
    ): Boolean = privateStoreMutex.withLock {
        if (chatId.isBlank() || lastReadDisabled()) return@withLock false
        // Unknown contents must not be overwritten: they hold every other room's marker.
        val current = getChatsPrivateStore() ?: return@withLock false
        val ts = timestamp.toString()
        val newestAcked = com.ethora.chat.core.store.ReadMarkers.newestAcked(MessageStore.getMessagesForRoom(chatId))
        val stored = TimestampUtils.getTimestampFromUnknown(current[chatId])
        if (!com.ethora.chat.core.store.ReadMarkers.shouldReplace(stored, timestamp, newestAcked)) {
            return@withLock false
        }
        if (current.isNotEmpty()) {
            setChatsPrivateStore(current + (chatId to ts))
        } else {
            val bootstrap = mutableMapOf(chatId to ts)
            chats?.forEach { jid ->
                if (jid.isNotBlank() && jid != chatId && jid !in bootstrap) bootstrap[jid] = "0"
            }
            setChatsPrivateStore(bootstrap)
        }
    }

    /**
     * Get last message archive
     * Matches web: getLastMessageArchiveStanza
     */
    suspend fun getLastMessageArchive(roomJID: String): Boolean {
        return try {
            if (!isFullyConnected()) {
                Log.e(TAG, "Cannot get last message archive: not fully connected")
                return false
            }
            
            if (useWebSocket && webSocketConnection != null) {
                webSocketConnection?.getLastMessageArchive(roomJID)
                return true
            } else {
                Log.e(TAG, "Get last message archive not supported for TCP connection")
                return false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get last message archive", e)
            false
        }
    }
    
    /**
     * Send ping
     * Matches web: sendPingStanza
     */
    suspend fun sendPing(customId: String? = null): String? {
        return try {
            if (!isFullyConnected()) {
                Log.e(TAG, "Cannot send ping: not fully connected")
                return null
            }
            
            if (useWebSocket && webSocketConnection != null) {
                return webSocketConnection?.sendPing(customId)
            } else {
                Log.e(TAG, "Ping not supported for TCP connection")
                return null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send ping", e)
            null
        }
    }
    
    /**
     * XMPP host, used to address a peer as `localpart@host` for call signals.
     */
    fun xmppHost(): String = host

    /** Room access check by disco#info (web `getRoomAccess`). Never throws. */
    suspend fun getRoomAccess(roomJid: String, timeoutMs: Long = 5_000L): RoomAccess =
        webSocketConnection?.takeIf { useWebSocket }?.getRoomAccess(roomJid, timeoutMs) ?: RoomAccess.UNKNOWN

    /** On-demand translation of an archived message (web `requestTranslationStanza`). Never throws. */
    suspend fun requestTranslation(roomJid: String, archiveId: String, lang: String): com.ethora.chat.core.i18n.TranslationRequestResult =
        webSocketConnection?.takeIf { useWebSocket }?.requestTranslation(roomJid, archiveId, lang)
            ?: com.ethora.chat.core.i18n.TranslationRequestResult.Failed("not-connected")

    /**
     * Sends one call-signalling stanza (see [com.ethora.chat.core.call.CallService]).
     * Returns false when the WebSocket transport is not up. Call signalling is
     * WebSocket only, like the rest of the live traffic on this path.
     */
    fun sendCallSignal(stanzaXml: String): Boolean {
        if (!useWebSocket) return false
        return webSocketConnection?.sendRaw(stanzaXml) == true
    }

    /**
     * XEP-0184 delivery receipt for a live message. Matches web sendReceivedReceiptStanza.
     */
    fun sendReceivedReceiptStanza(messageId: String, roomJid: String) {
        if (ChatStore.getConfig()?.disableReadReceipts == true) return
        if (!useWebSocket) return
        webSocketConnection?.sendReceivedReceiptStanza(messageId, roomJid)
    }

    /**
     * Receipt for a catch-up (MAM) message, sent at most once per room and message.
     * Matches web sendHistoryReceivedReceiptStanza, including its 2000-entry cap.
     */
    fun sendHistoryReceivedReceiptStanza(roomJid: String, messageId: String) {
        val key = "$roomJid:$messageId"
        val isNew = synchronized(historyReceiptAckedKeys) {
            if (!historyReceiptAckedKeys.add(key)) return@synchronized false
            if (historyReceiptAckedKeys.size > MAX_HISTORY_RECEIPT_KEYS) {
                historyReceiptAckedKeys.remove(historyReceiptAckedKeys.first())
            }
            true
        }
        if (isNew) sendReceivedReceiptStanza(messageId, roomJid)
    }

    /**
     * XEP-0333 read marker. Matches web sendDisplayedMarkerStanza.
     */
    fun sendDisplayedMarkerStanza(messageId: String, roomJid: String) {
        if (ChatStore.getConfig()?.disableReadReceipts == true || lastReadDisabled()) return
        if (!useWebSocket) return
        webSocketConnection?.sendDisplayedMarkerStanza(messageId, roomJid)
    }

    /**
     * Send typing indicator (composing/paused)
     * Matches web: useComposing hook
     */
    suspend fun sendTypingIndicator(roomJID: String, fullName: String, isTyping: Boolean) {
        try {
            if (useWebSocket && webSocketConnection != null) {
                val wsConnection = webSocketConnection
                if (wsConnection != null) {
                    wsConnection.sendTypingIndicator(roomJID, fullName, isTyping)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send typing indicator", e)
        }
    }

    /**
     * Edit message
     * Matches web: editMessageStanza
     */
    suspend fun editMessage(roomJID: String, messageId: String, newText: String, wasUnencrypted: Boolean = false) {
        try {
            if (!isFullyConnected()) {
                Log.e(TAG, "Cannot edit message: not fully connected")
                return
            }
            
            if (useWebSocket && webSocketConnection != null) {
                webSocketConnection?.editMessage(roomJID, messageId, newText, wasUnencrypted)
            } else {
                Log.e(TAG, "Edit message not supported for TCP connection")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to edit message", e)
        }
    }

    /**
     * Delete message
     * Matches web: deleteMessageStanza
     */
    suspend fun deleteMessage(roomJID: String, messageId: String) {
        try {
            if (!isFullyConnected()) {
                Log.e(TAG, "Cannot delete message: not fully connected")
                return
            }
            
            if (useWebSocket && webSocketConnection != null) {
                webSocketConnection?.deleteMessage(roomJID, messageId)
            } else {
                Log.e(TAG, "Delete message not supported for TCP connection")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete message", e)
        }
    }

    /**
     * Send typing request (Chat State Notification)
     * Matches web: sendTypingRequestStanza
     */
    fun sendTypingRequest(roomJid: String, fullName: String, isTyping: Boolean) {
        try {
            if (useWebSocket && webSocketConnection != null) {
                // Determine whether to send 'composing' (start) or 'paused' (stop)
                // Note: 'active' state is often used to stop typing, but web uses 'paused' or implies stop by absence
                // Web implementation sends <composing/> or <paused/> inside <message>
                
                val type = if (isTyping) "composing" else "paused"
                val id = if (isTyping) "typing-${System.currentTimeMillis()}" else "stop-typing-${System.currentTimeMillis()}"
                
                // Construct XML stanza manually since we need custom chatstates namespace
                // Matches web: sendTypingRequest.xmpp.ts
                val xml = """
                    <message to='$roomJid' id='$id' type='groupchat'>
                        <$type xmlns='http://jabber.org/protocol/chatstates'/>
                        <data fullName='$fullName'/>
                    </message>
                """.trimIndent()
                
                webSocketConnection?.send(xml)
            } else {
                Log.d(TAG, "Typing notifications not supported for TCP connection")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send typing request", e)
        }
    }

    /**
     * Send message reaction
     * Matches web: sendMessageReactionStanza
     */
    suspend fun sendMessageReaction(roomJID: String, messageId: String, reactions: List<String>) {
        try {
            if (!isFullyConnected()) {
                Log.e(TAG, "Cannot send reaction: not fully connected")
                return
            }
            
            if (useWebSocket && webSocketConnection != null) {
                webSocketConnection?.sendMessageReaction(roomJID, messageId, reactions)
            } else {
                Log.e(TAG, "Reactions not supported for TCP connection")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send reaction", e)
        }
    }

    /**
     * Send presence
     */
    fun sendPresence(presence: Presence) {
        try {
            connection?.sendStanza(presence)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send presence", e)
        }
    }

    /**
     * Get or create MUC
     */
    private suspend fun getOrCreateMUC(roomJID: String): MultiUserChat {
        return activeMUCs.getOrPut(roomJID) {
            val roomJid = try {
                JidCreate.entityBareFrom(roomJID)
            } catch (e: Exception) {
                throw Exception("Invalid room JID: $roomJID", e)
            }
            MultiUserChatManager.getInstanceFor(connection).getMultiUserChat(roomJid)
        }
    }

    /**
     * Create connection listener
     */
    private fun createConnectionListener(): ConnectionListener {
        return object : ConnectionListener {
            override fun connected(connection: XMPPConnection?) {
                Log.d(TAG, "XMPP connected")
            }

            override fun authenticated(connection: XMPPConnection?, resumed: Boolean) {
                Log.d(TAG, "XMPP authenticated")
            }

            override fun connectionClosed() {
                Log.d(TAG, "XMPP connection closed")
                setStatus(ConnectionStatus.OFFLINE)
                presencesReady = false
            }

            override fun connectionClosedOnError(e: Exception?) {
                Log.e(TAG, "XMPP connection closed on error", e)
                setStatus(ConnectionStatus.ERROR)
                scheduleReconnect()
            }

            // Note: reconnectingIn, reconnectionSuccessful, reconnectionFailed 
            // are deprecated in newer Smack versions, using connectionClosedOnError instead
        }
    }

    /**
     * Setup presence listener
     */
    private fun setupPresenceListener() {
        val roster = Roster.getInstanceFor(connection)
        roster.addRosterListener(object : RosterListener {
            override fun entriesAdded(addresses: Collection<org.jxmpp.jid.Jid>?) {}
            override fun entriesUpdated(addresses: Collection<org.jxmpp.jid.Jid>?) {}
            override fun entriesDeleted(addresses: Collection<org.jxmpp.jid.Jid>?) {}
            override fun presenceChanged(presence: Presence?) {
                presence?.let {
                    val stanza = XMPPStanza(
                        type = "presence",
                        from = it.from?.toString(),
                        to = it.to?.toString(),
                        id = it.stanzaId,
                        body = null,
                        stanza = it
                    )
                    delegate?.onStanzaReceived(this@XMPPClient, stanza)
                }
            }
        })
    }

    /**
     * Handle incoming message
     */
    private fun handleIncomingMessage(message: org.jivesoftware.smack.packet.Message, from: org.jxmpp.jid.Jid) {
        scope.launch {
            try {
                // Parse message and create Message model
                // This is a simplified version - you'll need to parse the full message structure
                val chatMessage = Message(
                    id = message.stanzaId ?: System.currentTimeMillis().toString(),
                    user = com.ethora.chat.core.models.User(
                        id = from.toString(),
                        xmppUsername = from.toString()
                    ),
                    date = java.util.Date(),
                    body = message.body ?: "",
                    roomJid = from.asBareJid().toString()
                )

                delegate?.onMessageReceived(this@XMPPClient, chatMessage)
            } catch (e: Exception) {
                Log.e(TAG, "Error handling incoming message", e)
            }
        }
    }

    /**
     * Start ping
     */
    private fun startPing() {
        stopPing()
        pingJob = scope.launch {
            while (status == ConnectionStatus.ONLINE && connection?.isConnected == true) {
                delay(pingIntervalMs)
                try {
                    // D3: sends still awaiting their echo mean a busy server, not a dead stream.
                    if (!pingInFlight && connection != null && !SendWatchdog.hasAwaiting()) {
                        pingInFlight = true
                        val pingManager = PingManager.getInstanceFor(connection)
                        if (pingManager != null) {
                            // Ping the server
                            pingManager.pingMyServer()
                        }
                        pingInFlight = false
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Ping failed", e)
                    pingInFlight = false
                }
            }
        }
    }

    /**
     * Stop ping
     */
    private fun stopPing() {
        pingJob?.cancel()
        pingJob = null
    }

    /** Next automatic reconnect: exponential backoff clamped to 30 s, no attempt limit. */
    private fun scheduleReconnect() {
        synchronized(reconnectLock) {
            if (suppressReconnect || reconnectJob?.isActive == true) return
            reconnectAttempts++
            val wait = ReconnectPolicy.delayMs(reconnectAttempts)
            Log.d(TAG, "Reconnect attempt $reconnectAttempts in ${wait}ms")
            reconnectJob = scope.launch {
                delay(wait)
                synchronized(reconnectLock) { reconnectJob = null }
                openStream()
            }
        }
    }

    private fun cancelScheduledReconnect() {
        synchronized(reconnectLock) {
            reconnectJob?.cancel()
            reconnectJob = null
        }
    }

    /**
     * Reconnect now and restart the backoff: the network came back, the app returned to the
     * foreground, or the stream is a zombie. Debounced, since those signals arrive together.
     */
    fun forceReconnect(reason: String) {
        val now = System.currentTimeMillis()
        synchronized(reconnectLock) {
            if (suppressReconnect) return
            if (!ReconnectPolicy.canForce(now, lastForcedReconnectAt)) return
            lastForcedReconnectAt = now
        }
        Log.d(TAG, "Forced reconnect: $reason")
        cancelScheduledReconnect()
        resetReconnectAttempts(reason)
        // Replaces a zombie ONLINE or a stuck CONNECTING stream, but not a connect in progress.
        scope.launch { openStream(replaceSince = now) }
    }

    /** Pings the server. Any stanza that arrives in time proves the stream is alive. */
    suspend fun verifyStreamAlive(timeoutMs: Long = ReconnectPolicy.ALIVE_PROBE_TIMEOUT_MS): Boolean {
        val ws = webSocketConnection ?: return checkOnline()
        if (!isFullyConnected()) return false
        val before = ws.lastInboundNanos
        if (ws.sendPing() == null) return false
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (ws.lastInboundNanos != before) return true
            delay(100)
        }
        return ws.lastInboundNanos != before
    }

    /** Safety net for what the socket events miss: a zombie stream, a stuck connect, a silent error. */
    private fun startWatchdog() {
        if (watchdogJob?.isActive == true) return
        watchdogJob = scope.launch {
            while (true) {
                delay(ReconnectPolicy.WATCHDOG_INTERVAL_MS)
                val action = ReconnectPolicy.watchdog(
                    status = status,
                    connectingForMs = System.currentTimeMillis() - connectingSince,
                    suppressed = suppressReconnect,
                    sendsAwaitingEcho = SendWatchdog.hasAwaiting()
                )
                when (action) {
                    ReconnectPolicy.WatchdogAction.NONE -> Unit
                    ReconnectPolicy.WatchdogAction.RECONNECT -> forceReconnect("watchdog: $status")
                    ReconnectPolicy.WatchdogAction.PROBE ->
                        if (!verifyStreamAlive() && status == ConnectionStatus.ONLINE) forceReconnect("ping unanswered")
                }
            }
        }
    }

    /** True while the stream is closed because the app is in the background. */
    val isSuspended: Boolean get() = suspendedForBackground

    /** Closes the stream for the background, so the server switches to push. Undone by [resume]. */
    fun suspendForBackground() {
        synchronized(reconnectLock) {
            if (suspendedForBackground || suppressReconnect) return
            suspendedForBackground = true
            suppressReconnect = true
        }
        cancelScheduledReconnect()
        joinSweepJob?.cancel()
        scope.launch {
            streamMutex.withLock {
                // A resume() that won the race keeps its stream.
                if (!suspendedForBackground) return@withLock
                webSocketConnection?.disconnect()
                connection?.disconnect()
                resetStreamState()
                setStatus(ConnectionStatus.OFFLINE)
            }
        }
        Log.d(TAG, "Suspended for background")
    }

    /** Back in the foreground: allow reconnects again and reconnect at once. */
    fun resume() {
        synchronized(reconnectLock) {
            if (!suspendedForBackground) return
            suspendedForBackground = false
            suppressReconnect = false
            lastForcedReconnectAt = 0L
        }
        forceReconnect("app foreground")
    }

    /** Nothing that belonged to the previous stream carries over to the next one. */
    private fun resetStreamState() {
        connectionEpoch.incrementAndGet()
        presencesReady = false
        joinSweepJob?.cancel()
        clearPresenceResponseTracking()
    }

    /** The password was rejected while the API is down: keep the session and try again with backoff. */
    private fun onAuthRecoveryUnavailable() {
        webSocketConnection?.disconnect()
        setStatus(ConnectionStatus.OFFLINE)
        scheduleReconnect()
    }

    /** The password was rejected and the server refused to renew it: retry once, then end the session. */
    private fun onAuthRecoveryExhausted() {
        authRecoveryFailures += 1
        setStatus(ConnectionStatus.ERROR)
        if (!SessionLoss.isLost(authRecoveryFailures)) {
            scheduleReconnect()
            return
        }
        suppressReconnect = true
        cancelScheduledReconnect()
        LogStore.error(TAG, "XMPP password lost, signing out", category = "xmpp-transport")
        com.ethora.chat.core.service.LogoutService.performSessionLostLogout()
    }

    private fun enqueueOutboundSend(id: String, roomJid: String, send: suspend (XMPPClient) -> String?) {
        val item = OutboundSendQueue.Item(id, roomJid, System.currentTimeMillis(), send = send)
        OutboundSendQueue.enqueue(item)
        LogStore.info(TAG, "Send buffered until the stream is back room=$roomJid id=$id", category = "xmpp-send")
        scope.launch {
            delay(item.ttlMs)
            OutboundSendQueue.takeExpired(id, System.currentTimeMillis())?.let {
                failBufferedSend(it, SendWatchdog.FAIL_NO_CONNECTION)
            }
        }
        if (isFullyConnected()) flushOutboundSends()
    }

    /** Replays the buffered sends in order on the live stream. */
    private fun flushOutboundSends() {
        scope.launch {
            flushMutex.withLock {
                while (isFullyConnected()) {
                    val item = OutboundSendQueue.poll(System.currentTimeMillis()) ?: break
                    val sent = runCatching { item.send(this@XMPPClient) }.getOrNull()
                    if (sent != null) continue
                    // The stream dropped under the replay: keep its place in the window.
                    if (!isFullyConnected()) {
                        OutboundSendQueue.requeueFirst(item)
                        // Its expiry timer may have fired while the replay was running.
                        OutboundSendQueue.takeExpired(item.id, System.currentTimeMillis())
                            ?.let { failBufferedSend(it, SendWatchdog.FAIL_NO_CONNECTION) }
                    } else {
                        failBufferedSend(item, "Failed to send message")
                    }
                }
            }
        }
    }

    private fun failBufferedSend(item: OutboundSendQueue.Item, reason: String) {
        if (!com.ethora.chat.core.store.MessageStore.markSendFailedIfStillPending(item.roomJid, item.id)) return
        com.ethora.chat.core.store.ChatEventDispatcher.emit(
            com.ethora.chat.core.config.ChatEvent.MessageFailed(
                roomJid = item.roomJid,
                messageType = com.ethora.chat.core.config.MessageType.TEXT,
                error = IllegalStateException(reason),
                metadata = mapOf("messageId" to item.id)
            )
        )
    }

    /**
     * Set status
     */
    private fun setStatus(newStatus: ConnectionStatus) {
        if (status != newStatus) {
            status = newStatus
            delegate?.onStatusChanged(this, newStatus)
        }
    }

    /**
     * Cleanup
     */
    fun cleanup() {
        disconnect()
        scope.cancel()
        setStatus(ConnectionStatus.OFFLINE)
    }
}

private const val MAX_HISTORY_RECEIPT_KEYS = 2000
