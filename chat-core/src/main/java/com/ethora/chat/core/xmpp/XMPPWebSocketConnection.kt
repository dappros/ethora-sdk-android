package com.ethora.chat.core.xmpp

import android.util.Log
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.i18n.TranslationRequestResult
import com.ethora.chat.core.models.MessageAttachments
import com.ethora.chat.core.networking.DnsFallback
import com.ethora.chat.core.models.User
import com.ethora.chat.core.e2ee.E2eeRuntime
import com.ethora.chat.core.e2ee.OmemoIqException
import com.ethora.chat.core.e2ee.OmemoManager
import com.ethora.chat.core.e2ee.OmemoStanzas
import com.ethora.chat.core.e2ee.OmemoTransport
import com.ethora.chat.core.e2ee.XmlElement
import com.ethora.chat.core.e2ee.XmlParser
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeout
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.*
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.*
import okio.ByteString
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.util.concurrent.TimeUnit
import kotlin.jvm.Volatile

/**
 * WebSocket-based XMPP connection implementation
 * Similar to Swift XMPPStream_WebSocket
 */
class XMPPWebSocketConnection(
    private val wsUrl: String,
    private var username: String,
    private var password: String,
    private val host: String,
    private val conference: String,
    private val resource: String = "default",
    /** DNS fallback overrides (host -> IP). Pass from config so DNS is fixed at connection build time. */
    private val dnsFallbackOverrides: Map<String, String>? = null
) {
    private val TAG = "XMPPWebSocket"
    private var webSocket: WebSocket? = null
    @Volatile private var isConnected: Boolean = false
    @Volatile private var isAuthenticated: Boolean = false
    private val client = OkHttpClient.Builder()
        .dns(DnsFallback.createDns(dnsFallbackOverrides))
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    init {
        Log.d(TAG, "XMPP WebSocket DNS overrides: ${dnsFallbackOverrides?.size ?: 0} hosts")
    }

    private var delegate: XMPPClientDelegate? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    @Volatile private var disconnectRequested: Boolean = false
    
    @Volatile private var authState: AuthState = AuthState.NOT_STARTED
    private var useLegacyStreamOpen: Boolean = false
    
    enum class AuthState {
        NOT_STARTED,
        STREAM_OPENED,
        FEATURES_RECEIVED,
        AUTHENTICATING,
        SASL_SUCCESS,  // After SASL success, before bind
        BINDING,
        AUTHENTICATED
    }
    
    fun setDelegate(delegate: XMPPClientDelegate?) {
        this.delegate = delegate
    }
    
    // Temporary wrapper to match XMPPClientDelegate interface
    private var clientWrapper: XMPPClient? = null
    fun setClientWrapper(client: XMPPClient) {
        this.clientWrapper = client
    }

    /**
     * Supplies fresh (username, password) after a SASL failure, mirroring web
     * `xmppClient.authRecovery`. Returns null when no credentials can be found.
     */
    var credentialsProvider: (suspend () -> Pair<String, String>?)? = null

    /** Called when a rejected password could not be replaced by a working one. */
    var onAuthRecoveryExhausted: (() -> Unit)? = null

    /** The password was rejected, and nobody could be asked for a new one: try again later. */
    var onAuthRecoveryUnavailable: (() -> Unit)? = null

    /** Time of the last frame from the server; proves the stream is alive. */
    @Volatile var lastInboundNanos: Long = 0L
        private set

    /** MUC history the server may replay on a join (`<history maxstanzas>`). */
    var joinHistoryStanzas: Int = 0

    /** Frames are handled one at a time and in arrival order, as RN does. */
    private val inbound = kotlinx.coroutines.channels.Channel<Pair<WebSocket, String>>(
        kotlinx.coroutines.channels.Channel.UNLIMITED
    )

    init {
        scope.launch {
            for ((socket, text) in inbound) {
                if (!isStaleSocket(socket)) handleIncomingStanza(text)
            }
        }
    }

    private fun onFrame(socket: WebSocket, text: String) {
        lastInboundNanos = System.nanoTime()
        // An IQ reply that a handler is waiting for must not queue behind that handler.
        if (isAuthenticated && completeOmemoIq(text)) return
        inbound.trySend(socket to text)
    }

    private var saslRecoveryAttempts = 0
    private val maxSaslRecoveryAttempts = 3

    /**
     * A socket that has been replaced (after a credential recovery) can still
     * deliver close or failure callbacks. Those must not touch the live socket.
     */
    private fun isStaleSocket(ws: WebSocket): Boolean {
        val current = webSocket
        return current != null && current !== ws
    }
    
    // MAM query collectors
    private val mamCollectors = ConcurrentHashMap<String, (XMPPStanza) -> Unit>()
    private val mamQueryComplete: MutableSet<String> = ConcurrentHashMap.newKeySet()
    
    fun registerMAMCollector(queryId: String, collector: (XMPPStanza) -> Unit) {
        mamCollectors[queryId] = collector
        mamQueryComplete.remove(queryId)
        Log.d(TAG, "📋 Registered MAM collector for query: $queryId")
    }
    
    fun unregisterMAMCollector(queryId: String) {
        mamCollectors.remove(queryId)
        mamQueryComplete.remove(queryId)
        Log.d(TAG, "📋 Unregistered MAM collector for query: $queryId")
    }
    
    fun isMAMQueryComplete(queryId: String): Boolean {
        return mamQueryComplete.contains(queryId)
    }
    
    fun clearMAMQueryStatus(queryId: String) {
        mamQueryComplete.remove(queryId)
    }

    // ----- Private XML storage (XEP-0049) — ports of web's
    // getChatsPrivateStoreRequest.xmpp.ts / setChatsPrivateStoreRequest.xmpp.ts.
    // Ethora uses this store to synchronise per-room `lastViewedTimestamp`
    // across devices in a single JSON blob under <chatjson xmlns="chatjson:store" />.

    private fun randomPrivateStoreId(prefix: String): String =
        "$prefix:${System.currentTimeMillis()}"

    internal companion object {
        /** How long a text waits for the room to load before it is marked as failed. */
        private const val ROOM_KNOWN_WAIT_MS = 8_000L

        /** How long an OMEMO PEP request may wait for its IQ reply. */
        const val OMEMO_IQ_TIMEOUT_MS = 15_000L

        // <chatjson xmlns="chatjson:store" value="{...}"/> — the prosody mod
        // echoes the stored payload back with single-quoted attributes, so
        // accept both quote styles. Returns null when no chatjson element is
        // present (truly empty private store).
        private val CHATJSON_VALUE_REGEX = Regex("<chatjson\\b[^>]*\\bvalue=([\"'])(.*?)\\1")

        internal fun parseChatjsonValue(xml: String): String? {
            return CHATJSON_VALUE_REGEX.find(xml)?.groupValues?.get(2)
                ?.replace("&amp;", "&")
                ?.replace("&lt;", "<")
                ?.replace("&gt;", ">")
                ?.replace("&quot;", "\"")
                ?.replace("&apos;", "'")
        }
    }

    /**
     * Fetches the private-store chatjson blob. Returns the `value` attribute
     * (JSON string), "" when the store is empty, or null when the request
     * errored or timed out (10 s, matches web).
     */
    suspend fun getChatsPrivateStore(): String? {
        if (!isAuthenticated) return null
        val id = randomPrivateStoreId("get-chats-private-req")
        val deferred = kotlinx.coroutines.CompletableDeferred<String?>()
        mamCollectors[id] = collector@{ stanza ->
            if (stanza.type == "error") {
                if (!deferred.isCompleted) deferred.complete(null)
                return@collector
            }
            val xml = stanza.xml ?: ""
            val value = parseChatjsonValue(xml)
            // An empty store is an answer ("" below), unlike a failure or a timeout (null).
            if (!deferred.isCompleted) deferred.complete(value.orEmpty())
        }
        val stanza = "<iq type=\"get\" id=\"$id\">" +
            "<query xmlns=\"jabber:iq:private\">" +
            "<chatjson xmlns=\"chatjson:store\"/>" +
            "</query></iq>"
        sendRaw(stanza)
        return try {
            kotlinx.coroutines.withTimeoutOrNull(10_000L) { deferred.await() }
        } finally {
            mamCollectors.remove(id)
        }
    }

    /**
     * Persists the given JSON string into the private store under chatjson.
     * Best-effort — 2 s timeout, matches web. Returns true when the server
     * acks with an `iq` stanza (type=result).
     */
    suspend fun setChatsPrivateStore(jsonValue: String): Boolean {
        if (!isAuthenticated) return false
        val id = randomPrivateStoreId("set-chats-private-req")
        val deferred = kotlinx.coroutines.CompletableDeferred<Boolean>()
        mamCollectors[id] = collector@{ _ ->
            if (!deferred.isCompleted) deferred.complete(true)
        }
        val escaped = jsonValue
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
        val stanza = "<iq type=\"set\" id=\"$id\">" +
            "<query xmlns=\"jabber:iq:private\">" +
            "<chatjson xmlns=\"chatjson:store\" value=\"$escaped\"/>" +
            "</query></iq>"
        sendRaw(stanza)
        return try {
            kotlinx.coroutines.withTimeoutOrNull(2_000L) { deferred.await() } ?: false
        } finally {
            mamCollectors.remove(id)
        }
    }
    
    /**
     * Connect to XMPP server via WebSocket
     */
    suspend fun connect() {
        if (isConnected) {
            Log.w(TAG, "Already connected")
            return
        }
        
        try {
            Log.d(TAG, "🚀 Starting WebSocket connection to: $wsUrl")
            
            val request = Request.Builder()
                .url(wsUrl)
                .addHeader("Sec-WebSocket-Protocol", "xmpp")
                .build()
            
            webSocket = client.newWebSocket(request, object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    if (disconnectRequested) {
                        // Closed while the handshake was running: never authenticate this socket.
                        webSocket.cancel()
                        return
                    }
                    Log.d(TAG, "✅ WebSocket opened")
                    com.ethora.chat.core.store.LogStore.success(
                        TAG,
                        "✅ WebSocket opened to $wsUrl",
                        category = "xmpp-transport"
                    )
                    isConnected = true
                    scope.launch {
                        sendStreamOpen()
                    }
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    if (isStaleSocket(webSocket)) return
                    Log.d(TAG, "📨 Received WebSocket message: ${text.take(200)}")
                    com.ethora.chat.core.store.LogStore.receive(
                        TAG,
                        "⬅️ frame (${text.length} chars): ${text.take(400)}",
                        category = "xmpp-frame",
                        rawMessage = text
                    )
                    onFrame(webSocket, text)
                }

                override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                    if (isStaleSocket(webSocket)) return
                    Log.d(TAG, "📨 Received WebSocket binary message")
                    val text = bytes.utf8()
                    com.ethora.chat.core.store.LogStore.receive(
                        TAG,
                        "⬅️ binary frame (${bytes.size} bytes): ${text.take(400)}",
                        category = "xmpp-frame",
                        rawMessage = text
                    )
                    onFrame(webSocket, text)
                }

                override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                    if (isStaleSocket(webSocket)) return
                    Log.d(TAG, "🔌 WebSocket closing: $code - $reason")
                    com.ethora.chat.core.store.LogStore.warning(
                        TAG,
                        "🔌 WebSocket closing: code=$code reason=$reason",
                        category = "xmpp-transport"
                    )
                    isConnected = false
                    isAuthenticated = false
                    authState = AuthState.NOT_STARTED
                    // OkHttp contract: ack the server's close frame to complete the
                    // handshake and progress to onClosed. Without this the socket
                    // sits half-closed for minutes and reconnect never starts.
                    try {
                        webSocket.close(code, reason)
                    } catch (_: Throwable) {}
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    if (isStaleSocket(webSocket)) return
                    Log.d(TAG, "🔌 WebSocket closed: $code - $reason")
                    com.ethora.chat.core.store.LogStore.warning(
                        TAG,
                        "🔌 WebSocket closed: code=$code reason=$reason disconnectRequested=$disconnectRequested",
                        category = "xmpp-transport"
                    )
                    this@XMPPWebSocketConnection.webSocket = null
                    isConnected = false
                    isAuthenticated = false
                    authState = AuthState.NOT_STARTED
                    if (!disconnectRequested) {
                        scope.launch {
                            clientWrapper?.let { delegate?.onXMPPClientDisconnected(it) }
                        }
                    }
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    if (isStaleSocket(webSocket)) return
                    Log.e(TAG, "❌ WebSocket failure", t)
                    com.ethora.chat.core.store.LogStore.error(
                        TAG,
                        "❌ WebSocket failure: ${t.javaClass.simpleName}: ${t.message} " +
                            "(httpCode=${response?.code}, httpMessage=${response?.message})",
                        category = "xmpp-transport"
                    )
                    this@XMPPWebSocketConnection.webSocket = null
                    isConnected = false
                    isAuthenticated = false
                    authState = AuthState.NOT_STARTED
                    if (!disconnectRequested) {
                        scope.launch {
                            clientWrapper?.let { delegate?.onXMPPClientDisconnected(it) }
                        }
                    }
                }
            })
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to create WebSocket connection", e)
            throw e
        }
    }
    
    /**
     * Send raw XML stanza (public wrapper for sendRaw)
     */
    fun send(xml: String) {
        scope.launch {
            sendRaw(xml)
        }
    }
    
    /**
     * Send stream open (RFC 7395 format: <open> element for WebSocket)
     */
    private suspend fun sendStreamOpen() {
        val streamOpen = if (!useLegacyStreamOpen) {
            // RFC 7395: Use <open> element for WebSocket, not <stream:stream>.
            // Use double quotes only: some servers reject single-quoted attrs (seen as invalid-xml).
            """<open xmlns="urn:ietf:params:xml:ns:xmpp-framing" to="$host" version="1.0"/>"""
        } else {
            // Legacy XMPP stream open (some deployments behind WS gateways still expect this).
            """<stream:stream xmlns="jabber:client" xmlns:stream="http://etherx.jabber.org/streams" to="$host" version="1.0">"""
        }
        sendRaw(streamOpen)
        authState = AuthState.STREAM_OPENED
        Log.d(TAG, "📤 Sent stream open (${if (useLegacyStreamOpen) "legacy" else "RFC7395"}): ${streamOpen.take(200)}")
    }
    
    // ----- OMEMO (E2EE) transport: IQ request/reply correlation for PEP ------
    private val omemoPending = ConcurrentHashMap<String, CompletableDeferred<String>>()

    /** Our bare JID, the `from` side of every OMEMO stanza we build. */
    private fun ownBareJid(): String = resolveBareJid(username) ?: username.lowercase()

    private inner class OmemoTransportAdapter(override val ownJid: String) : OmemoTransport {
        override suspend fun request(iq: XmlElement): XmlElement {
            val id = "omemo-${System.nanoTime()}"
            iq.attrs["id"] = id
            val reply = CompletableDeferred<String>()
            omemoPending[id] = reply
            try {
                if (!sendRaw(iq.toXml())) throw IllegalStateException("WebSocket rejected OMEMO IQ")
                val result = withTimeout(OMEMO_IQ_TIMEOUT_MS) { reply.await() }
                val element = XmlParser.parse(result)
                if (element.attr("type") == "error") {
                    val condition = element.child("error")?.elements?.firstOrNull { it.name != "text" }?.name
                    throw OmemoIqException(condition ?: "error")
                }
                return element
            } finally {
                omemoPending.remove(id)
            }
        }

        override fun send(stanza: XmlElement) {
            sendRaw(stanza.toXml())
        }
    }

    /** Completes a pending OMEMO IQ when [xml] is its reply. Returns true when it consumed the stanza. */
    private fun completeOmemoIq(xml: String): Boolean {
        if (omemoPending.isEmpty() || !xml.startsWith("<iq")) return false
        val id = extractAttribute(xml, "id") ?: return false
        val pending = omemoPending[id] ?: return false
        pending.complete(xml)
        return true
    }

    /**
     * Handle incoming XMPP stanza
     */
    private suspend fun handleIncomingStanza(xml: String) {
        com.ethora.chat.core.store.LogStore.receive(TAG, "📥 Receive: ${xml.take(300)}${if (xml.length > 300) "..." else ""}")
        try {
            Log.d(TAG, "🔍 Handling stanza in state: $authState")
            Log.d(TAG, "   XML: ${xml.take(500)}")
            
            when (authState) {
                AuthState.STREAM_OPENED -> {
                    // If server immediately rejects our framing as invalid XML, retry once with legacy open.
                    if (!useLegacyStreamOpen &&
                        xml.contains("<stream:error") &&
                        (xml.contains("invalid-xml") || xml.contains("invalid_xml"))
                    ) {
                        Log.w(TAG, "⚠️ Server returned <invalid-xml/> after <open/>. Retrying with legacy <stream:stream>.")
                        useLegacyStreamOpen = true
                        // Restart stream on the same socket.
                        sendStreamOpen()
                        return
                    }
                    // Check for server <open> response or stream features
                    if (xml.contains("<open") && xml.contains("urn:ietf:params:xml:ns:xmpp-framing")) {
                        Log.d(TAG, "📥 Received server <open> response")
                        // Extract stream ID if present
                        extractStreamId(xml)
                    }
                    // Expect stream features
                    if (xml.contains("<stream:features") || xml.contains("<features") || 
                        xml.contains("xmlns=\"http://etherx.jabber.org/streams\"") ||
                        xml.contains("xmlns='http://etherx.jabber.org/streams'")) {
                        Log.d(TAG, "📋 Received stream features")
                        // Check if features contain SASL mechanisms (initial auth) or bind (post-SASL)
                        if (xml.contains("mechanisms") && xml.contains("urn:ietf:params:xml:ns:xmpp-sasl")) {
                            // Initial features with SASL mechanisms
                            Log.d(TAG, "   Features contain SASL mechanisms - sending auth")
                            authState = AuthState.FEATURES_RECEIVED
                            sendAuth()
                        } else if (xml.contains("bind") && xml.contains("urn:ietf:params:xml:ns:xmpp-bind")) {
                            // Post-SASL features with bind - need to bind
                            Log.d(TAG, "   Features contain bind - sending resource bind")
                            authState = AuthState.BINDING
                            sendResourceBind()
                        }
                    }
                }
                AuthState.FEATURES_RECEIVED, AuthState.AUTHENTICATING -> {
                    if (xml.contains("<success") || (xml.contains("success") && xml.contains("urn:ietf:params:xml:ns:xmpp-sasl"))) {
                        Log.d(TAG, "✅ SASL Authentication successful!")
                        // After SASL success, send new <open> to restart stream (RFC 7395)
                        authState = AuthState.SASL_SUCCESS
                        sendStreamOpen()
                        // Will receive features again, then need to bind
                    } else if (xml.contains("<failure") || (xml.contains("failure") && xml.contains("urn:ietf:params:xml:ns:xmpp-sasl"))) {
                        Log.e(TAG, "❌ SASL Authentication failed: $xml")
                        authState = AuthState.NOT_STARTED
                        if (!disconnectRequested && credentialsProvider != null && saslRecoveryAttempts < maxSaslRecoveryAttempts) {
                            // The XMPP password is short lived. Re-mint it and reconnect.
                            saslRecoveryAttempts += 1
                            com.ethora.chat.core.store.LogStore.warning(
                                TAG,
                                "🔐 SASL failed, refreshing XMPP credentials (attempt $saslRecoveryAttempts)",
                                category = "xmpp-transport"
                            )
                            scope.launch { recoverFromSaslFailure() }
                        } else {
                            reportAuthRecoveryExhausted()
                        }
                    }
                }
                AuthState.SASL_SUCCESS -> {
                    // After SASL success, we get new stream open and features
                    if (xml.contains("<open") && xml.contains("urn:ietf:params:xml:ns:xmpp-framing")) {
                        Log.d(TAG, "📥 Received server <open> after SASL")
                        extractStreamId(xml)
                    }
                    if (xml.contains("<stream:features") || xml.contains("<features")) {
                        // Post-SASL features should contain bind
                        if (xml.contains("bind") && xml.contains("urn:ietf:params:xml:ns:xmpp-bind")) {
                            Log.d(TAG, "📋 Received features after SASL - sending bind")
                            authState = AuthState.BINDING
                            sendResourceBind()
                        }
                    }
                }
                AuthState.BINDING -> {
                    // Detect bind-result with broader matching than the
                    // previous (type="result" AND (bind OR ns)) gate,
                    // which silently missed some real-server response
                    // shapes and left ConnectionStore stuck at CONNECTING
                    // even though the socket was authenticated enough
                    // to transmit MUC stanzas. A bind-result always
                    // carries a <jid> element inside a <bind>, so that's
                    // a stronger anchor than the type attribute.
                    val hasJidElement = xml.contains("<jid>") || xml.contains("<jid ")
                    val isResultIq = xml.contains("type=\"result\"") || xml.contains("type='result'")
                    val mentionsBind = xml.contains("bind") || xml.contains("urn:ietf:params:xml:ns:xmpp-bind")
                    val isBindResult = (isResultIq && mentionsBind) || (hasJidElement && mentionsBind)
                    val isBindError = xml.contains("<error") && mentionsBind

                    com.ethora.chat.core.store.LogStore.info(
                        TAG,
                        "🔎 BIND state — resultIq=$isResultIq hasJid=$hasJidElement " +
                            "mentionsBind=$mentionsBind isBindResult=$isBindResult " +
                            "isBindError=$isBindError xml=${xml.take(400)}"
                    )

                    when {
                        isBindResult -> {
                            Log.d(TAG, "✅ Resource bind successful!")
                            com.ethora.chat.core.store.LogStore.success(
                                TAG,
                                "✅ Resource bind successful — transitioning to AUTHENTICATED"
                            )
                            authState = AuthState.AUTHENTICATED
                            isAuthenticated = true
                            saslRecoveryAttempts = 0
                            E2eeRuntime.onOnline(OmemoTransportAdapter(ownBareJid()))
                            clientWrapper?.let { client ->
                                delegate?.onXMPPClientConnected(client)
                            }
                        }
                        isBindError -> {
                            Log.e(TAG, "❌ Resource bind error: $xml")
                            com.ethora.chat.core.store.LogStore.error(
                                TAG,
                                "❌ Resource bind error: ${xml.take(500)}"
                            )
                            authState = AuthState.NOT_STARTED
                            clientWrapper?.let { client ->
                                delegate?.onStatusChanged(client, ConnectionStatus.ERROR)
                            }
                        }
                        else -> {
                            // Probably an unrelated push (presence, etc.) arriving
                            // before bind-result. Keep state, wait for the real reply.
                            com.ethora.chat.core.store.LogStore.info(
                                TAG,
                                "… BIND state: non-bind stanza received, still waiting. " +
                                    "xml=${xml.take(200)}"
                            )
                        }
                    }
                }
                AuthState.AUTHENTICATED -> {
                    // Server-initiated termination: <stream:error/> (e.g. conflict
                    // "Replaced by new connection" when the same JID logs in
                    // elsewhere) or <close/> framing. Without this branch the
                    // stanza fell through to parseAndHandleStanza, which silently
                    // ignored it, so the SDK stayed in AUTHENTICATED state with a
                    // dead socket until OkHttp eventually broke ~13 min later.
                    if (xml.contains("<stream:error") || xml.contains("<close")) {
                        val cause = when {
                            xml.contains("conflict") -> "conflict (replaced by new connection)"
                            xml.contains("system-shutdown") -> "system-shutdown"
                            xml.contains("policy-violation") -> "policy-violation"
                            xml.contains("<close") -> "server <close/>"
                            else -> "stream-error"
                        }
                        Log.w(TAG, "⚠️ Server terminating stream: $cause — xml=${xml.take(400)}")
                        com.ethora.chat.core.store.LogStore.warning(
                            TAG,
                            "⚠️ Server terminating stream: $cause — initiating client close to trigger reconnect",
                            category = "xmpp-transport"
                        )
                        isAuthenticated = false
                        authState = AuthState.NOT_STARTED
                        try {
                            webSocket?.close(1000, cause)
                        } catch (_: Throwable) {}
                        return
                    }
                    if (completeOmemoIq(xml)) return
                    // E2EE seam: decrypts in place when OMEMO is on; drops session-only messages.
                    val routed = OmemoStanzas.rewriteInbound(xml, host) ?: return
                    // Handle normal XMPP stanzas
                    parseAndHandleStanza(routed)
                }
                else -> {
                    Log.d(TAG, "📨 Received stanza in state: $authState")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error handling stanza", e)
        }
    }
    
    private var streamId: String? = null
    
    private fun extractStreamId(xml: String) {
        val regex = "id=['\"]([^'\"]+)['\"]".toRegex()
        regex.find(xml)?.groupValues?.get(1)?.let {
            streamId = it
            Log.d(TAG, "   Extracted stream ID: $it")
        }
    }
    
    /**
     * Send resource bind (after SASL success)
     */
    private suspend fun sendResourceBind() {
        val bindId = "bind_${System.currentTimeMillis()}"
        val bindStanza = """<iq type='set' id='$bindId'><bind xmlns='urn:ietf:params:xml:ns:xmpp-bind'><resource>$resource</resource></bind></iq>"""
        sendRaw(bindStanza)
        Log.d(TAG, "📤 Sent resource bind")
    }
    
    /**
     * Send authentication
     */
    private suspend fun sendAuth() {
        val authId = "auth_${System.currentTimeMillis()}"
        val authStanza = """<auth xmlns='urn:ietf:params:xml:ns:xmpp-sasl' mechanism='PLAIN'>${encodePlainAuth()}</auth>"""
        sendRaw(authStanza)
        authState = AuthState.AUTHENTICATING
        Log.d(TAG, "🔐 Sent authentication")
    }
    
    /**
     * Encode PLAIN auth (base64 of "\0username\0password")
     */
    private fun encodePlainAuth(): String {
        val authString = "\u0000$username\u0000$password"
        return android.util.Base64.encodeToString(authString.toByteArray(), android.util.Base64.NO_WRAP)
    }
    
    /**
     * Parse and handle XMPP stanza
     */
    private fun parseAndHandleStanza(xml: String) {
        try {
            val stanzaType = extractAttribute(xml, "type")
            val stanzaId = extractAttribute(xml, "id") ?: ""

            // Host hook for every inbound <message/>, before any routing (web onXmppEvent, C4).
            if (xml.trimStart().startsWith("<message")) {
                com.ethora.chat.core.store.ChatStore.getConfig()?.eventHandlers?.onXmppEvent?.let { hook ->
                    try {
                        val tag = Regex("<message\\b[^>]*>").find(xml)?.value.orEmpty()
                        hook(
                            com.ethora.chat.core.config.XmppMessageEvent(
                                stanza = xml,
                                from = extractAttribute(tag, "from"),
                                to = extractAttribute(tag, "to"),
                                id = extractAttribute(tag, "id"),
                                type = extractAttribute(tag, "type")
                            )
                        )
                    } catch (e: Exception) {
                        Log.w(TAG, "onXmppEvent threw", e)
                    }
                }
            }

            // Async translation result (web translationUpdate.ts): consumed before the headline handlers.
            if (stanzaType == "headline" && xml.contains("<translation-update")) {
                handleTranslationUpdate(xml)
                return
            }

            // Server push pointer (urn:ethora:events:1). Web handleStanza claims
            // it before any other routing, so it goes no further when claimed.
            if (xml.contains("<ethora-event") &&
                com.ethora.chat.core.store.EthoraEvents.handle(
                    xml,
                    host,
                    com.ethora.chat.core.store.ChatStore.getEffectiveAppId()
                )
            ) {
                return
            }
            
            // Check if this is a MAM result message
            if (xml.contains("urn:xmpp:mam:2") && xml.contains("<result")) {
                Log.d(TAG, "📨 Received MAM result message")
                // Per XEP-0313, <result/> has:
                // - id: the MAM result id (NOT the query id)
                // - queryid: correlation id matching the <query queryid='...'>
                val queryId = extractAttribute(xml, "queryid")

                if (!queryId.isNullOrBlank() && mamCollectors.containsKey(queryId)) {
                    val stanza = XMPPStanza(
                        id = stanzaId,
                        type = "message",
                        from = extractAttribute(xml, "from"),
                        to = extractAttribute(xml, "to"),
                        body = null,
                        xml = xml
                    )
                    mamCollectors[queryId]?.invoke(stanza)
                } else {
                    // Fallback: broadcast to all collectors (some servers may omit queryid)
                    val from = extractAttribute(xml, "from") ?: ""
                    mamCollectors.values.forEach { collector ->
                        val stanza = XMPPStanza(
                            id = stanzaId,
                            type = "message",
                            from = from,
                            to = extractAttribute(xml, "to"),
                            body = null,
                            xml = xml
                        )
                        collector(stanza)
                    }
                }
            }
            
            // Check if this is the final IQ result for MAM query
            if (xml.contains("<iq") && stanzaType == "result") {
                if (stanzaId.startsWith("get-history:")) {
                    Log.d(TAG, "✅ Received MAM query completion IQ: $stanzaId")
                    mamQueryComplete.add(stanzaId)
                }
            }
            
            // Handle room-config stanzas (room creation)
            // Matched on the stanza itself: a chat message that merely mentions it is a message.
            if (xml.trimStart().startsWith("<room-config")) {
                parseAndHandleRoomCreation(xml)
                return // Handled
            }

            // Handle presence stanzas
            if (xml.contains("<presence")) {
                parseAndHandlePresence(xml)
                return // Handled
            }

            // Handle IQ stanzas
            if (xml.contains("<iq")) {
                parseAndHandleIQ(xml)
                // Continue processing as IQ might also contain messages
            }

            // ---- Structural routing for <message> stanzas ----
            // Matches web's handleStanza ordering (stanzaHandlers.ts). Checks are
            // element-based rather than id-substring-based so user-controlled ids
            // (e.g. a body that contains the word "edit-message") can't mis-route
            // a normal groupchat message into a special handler and drop it.

            if (!xml.contains("<message")) {
                // Not a message stanza — nothing else to do for real-time.
                val stanza = XMPPStanza(
                    id = stanzaId,
                    type = stanzaType ?: "message",
                    from = extractAttribute(xml, "from"),
                    to = extractAttribute(xml, "to"),
                    body = extractElementText(xml, "body"),
                    xml = xml
                )
                clientWrapper?.let { client -> delegate?.onStanzaReceived(client, stanza) }
                return
            }

            // 0. Call signalling (web: onCallTokenMessage runs before the chat handlers).
            //    call-token / call-invite / call-state never reach the chat pipeline.
            //    Archived rows are handled in XMPPClient.parseMAMResult instead.
            if (!xml.contains("urn:xmpp:mam:2") && com.ethora.chat.core.call.CallSignaling.handleInbound(xml, transport = com.ethora.chat.core.call.CallTransport(host) { sendRaw(it) })) {
                return
            }

            // 0b. Trust & Safety, before every other handler: a suspended-peer bounce carries our
            //     own payload back, and a moderation notice is never a chat row.
            if (!xml.contains("urn:xmpp:mam:2") && xml.contains(TrustSafetyXml.MODERATION_NS)) {
                val inner = unwrapMucSubInnerMessage(xml)
                if (stanzaType == "error" && TrustSafetyXml.isSuspendedBounce(inner)) {
                    handleSuspendedBounce(inner)
                    return
                }
                TrustSafetyXml.notice(inner)?.let { notice ->
                    val room = extractAttribute(inner, "from")?.substringBefore('/')
                    if (!room.isNullOrBlank()) com.ethora.chat.core.store.MessageStore.applyModerationNotice(room, notice)
                    return
                }
            }

            // 1. Message error
            if (stanzaType == "error") {
                parseAndHandleMessageError(xml)
                return
            }

            // 1b. Delivery receipts (XEP-0184) and read markers (XEP-0333), element-based.
            // Unwrap MUC-SUB first: the MUC may deliver the reflected stanza inside a pubsub event.
            if (xml.contains("<received") || xml.contains("<displayed")) {
                val inner = unwrapMucSubInnerMessage(xml)
                ReceiptStanzas.parseReceived(inner)?.let { receipt ->
                    handleReceivedReceipt(receipt)
                    return
                }
                ReceiptStanzas.parseDisplayed(inner)?.let { marker ->
                    handleDisplayedMarker(marker)
                    return
                }
            }

            // 2. Chat invite
            if (xml.contains("<invite")) {
                parseAndHandleChatInvite(xml)
                return
            }

            // 2b. Members-refresh wake-up (web onMembersRefreshSignal)
            if (xml.contains("<members-refresh")) {
                val roomJidOfSignal = extractAttribute(xml, "from")?.substringBefore('/').orEmpty()
                if (roomJidOfSignal.isNotEmpty()) {
                    com.ethora.chat.core.store.EthoraEvents.refreshRoomMembers(roomJidOfSignal.substringBefore('@'))
                }
            }

            // 2c. Server-driven membership change: <x muc#user><item jid affiliation/></x>
            if (xml.contains(MUC_USER_NS)) {
                parseAndHandleMembershipChange(xml)
            }

            // 3. Reactions (element-based — matches web's stanza.getChild('reactions'))
            val hasReactions = xml.contains("<reactions")
            val isMam = xml.contains("urn:xmpp:mam:2")
            if (hasReactions && isMam) {
                parseAndHandleReactionHistory(xml)
                // fall through — MAM wrapper may still contain a body message to process
            } else if (hasReactions) {
                parseAndHandleReaction(xml)
                return
            }

            // 4. Edit message — element-based. Require the delimiter (space or '>' or '/>')
            // so `<replaces>` / `<replacement>` etc. can't accidentally match.
            if (Regex("<replace(\\s|/?>)").containsMatchIn(xml)) {
                parseAndHandleEditMessage(xml)
                return
            }

            // 5. Delete message — element-based. IMPORTANT: do NOT match `<deleted>` —
            // some MAM archives include a `<deleted/>` marker on soft-deleted history
            // messages; we must still parse those as normal (optionally hidden)
            // messages, not route them through the delete handler.
            if (Regex("<delete(\\s|/?>)").containsMatchIn(xml)) {
                parseAndHandleDeleteMessage(xml)
                return
            }

            // 6. Composing / paused (typing). These never carry a body so return
            //    after dispatching — prevents the real-time path from trying to
            //    parse them as a chat message.
            if (xml.contains("<composing") || xml.contains("<paused")) {
                parseAndHandleComposing(xml)
                return
            }

            // 7. Real-time message — matches web's `onRealtimeMessage` dispatch:
            //    process ANY remaining <message> stanza. parseAndHandleRealtimeMessage
            //    itself decides whether the payload is usable (has body / media / data)
            //    and extracts the room JID from `from`. We no longer gate on
            //    `type == "groupchat"` or `from contains '/'` — those filters were
            //    dropping valid echoes from some server variants.
            val fromAttr = extractAttribute(xml, "from") ?: ""
            if (!isMam) {
                Log.d(TAG, "📥 Real-time candidate: from=$fromAttr, type=$stanzaType")
                parseAndHandleRealtimeMessage(xml)
            }
            
            // Handle normal stanzas
            val stanza = XMPPStanza(
                id = stanzaId,
                type = stanzaType ?: "message",
                from = extractAttribute(xml, "from"),
                to = extractAttribute(xml, "to"),
                body = extractElementText(xml, "body"),
                xml = xml
            )
            clientWrapper?.let { client ->
                delegate?.onStanzaReceived(client, stanza)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing stanza", e)
        }
    }
    
    /**
     * Parse and handle composing/paused stanza (typing indicator)
     * Matches web: handleComposing in stanzaHandlers.ts
     */
    private fun parseAndHandleComposing(xml: String) {
        try {
            val from = extractAttribute(xml, "from") ?: ""
            val roomJid = from.split("/").firstOrNull() ?: return
            // composingUser part after room JID (room@conference/...); may be empty on some servers
            val composingUser = from.split("/").getOrNull(1) ?: ""

            // Extract <data> element to read fullName and (when present) senderJID
            val dataStart = xml.indexOf("<data")
            val dataEnd = xml.indexOf("/>", dataStart)
            val dataXml = if (dataStart != -1 && dataEnd != -1) {
                xml.substring(dataStart, dataEnd + 2)
            } else ""

            val fullName = extractAttribute(dataXml, "fullName")
            val senderJID = extractAttribute(dataXml, "senderJID")

            // Get current user's identity to filter out own typing indicators.
            // Compare normalized local parts (without domain & underscores) across all signals.
            val currentUser = com.ethora.chat.core.store.UserStore.currentUser.value
            val currentUserXmppUsername = currentUser?.xmppUsername
            val currentUserFullName = currentUser?.fullName

            fun normalizeBare(value: String?): String {
                if (value.isNullOrBlank()) return ""
                return value.split("@").firstOrNull()
                    .orEmpty()
                    .replace("_", "")
                    .lowercase()
            }

            val currentBare = normalizeBare(currentUserXmppUsername)
            val composingBareFromFrom = normalizeBare(composingUser)
            val composingBareFromData = normalizeBare(senderJID)

            if (currentBare.isNotBlank()) {
                if (composingBareFromFrom.isNotBlank() && composingBareFromFrom == currentBare) return
                if (composingBareFromData.isNotBlank() && composingBareFromData == currentBare) return
            }
            // Secondary guard: compare fullName when available (covers servers that strip JID).
            if (!currentUserFullName.isNullOrBlank() && !fullName.isNullOrBlank() &&
                fullName.trim().equals(currentUserFullName.trim(), ignoreCase = true)
            ) {
                return
            }

            // Check if composing or paused
            val isComposing = xml.contains("<composing")

            // Determine display name: prefer fullName, fall back to composing user local part.
            // If we cannot identify the actor at all, don't attribute a name — show "Someone".
            val fallbackFromJid = composingUser.split("@").firstOrNull()?.takeIf { it.isNotBlank() }
            val displayName = when {
                !fullName.isNullOrBlank() && fullName != "User" -> fullName
                !fallbackFromJid.isNullOrBlank() -> fallbackFromJid
                else -> null
            }

            // Build composing list. Empty name → empty list triggers "Someone is typing" in the UI.
            val composingList = if (isComposing) {
                if (displayName != null) listOf(displayName) else emptyList()
            } else {
                if (displayName != null) listOf(displayName) else emptyList()
            }

            // Notify delegate (will update RoomStore)
            clientWrapper?.let { client ->
                delegate?.onComposingReceived(client, roomJid, isComposing, composingList)
            }

            Log.d(TAG, "📝 Parsed composing indicator: room=$roomJid, composing=$isComposing, user=${displayName ?: "Someone"}")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing composing stanza", e)
        }
    }
    
    /**
     * Parse and handle real-time message (not from MAM)
     *
     * MUC-SUB note: ejabberd delivers room messages wrapped as
     *   <message id='OUTER'>
     *     <event xmlns='http://jabber.org/protocol/pubsub#event'>
     *       <items node='urn:xmpp:mucsub:nodes:messages'>
     *         <item id='ITEM_ID'>
     *           <message id='send-text-message:UUID' type='groupchat' ...>
     *             ...the real chat message...
     *           </message>
     *         </item>
     *       </items>
     *     </event>
     *   </message>
     * If we read attributes off the OUTER wrapper, we get the pubsub-event id
     * (a server-side number), not the `send-text-message:UUID` we used when
     * sending. Optimistic-row dedup then fails (incoming.id != existing.id),
     * and every echo creates a second visible bubble — that's the
     * "spam-sends double-render" bug. Unwrap to the inner stanza first.
     */
    private fun parseAndHandleRealtimeMessage(rawXml: String) {
        val xml = unwrapMucSubInnerMessage(rawXml)
        try {
            val messageId = extractAttribute(xml, "id") ?: ""
            // XEP-0359 origin-id: sender-assigned correlation id we attached
            // when transmitting. Servers MUST forward it verbatim, so this
            // is the most resilient handle for matching the echo to the
            // local pending row — survives MUC-SUB wrappers and any router
            // that rewrites the stanza `id` attribute.
            val originId = extractOriginId(xml)
            // For consistency with MAM history IDs, prefer server archive stanza-id when available.
            val stanzaIdStart = xml.indexOf("<stanza-id")
            val stanzaIdEnd = xml.indexOf(">", stanzaIdStart)
            val stanzaIdXml = if (stanzaIdStart != -1 && stanzaIdEnd != -1) {
                xml.substring(stanzaIdStart, stanzaIdEnd + 1)
            } else ""
            val archiveId = extractAttribute(stanzaIdXml, "id")
            val from = extractAttribute(xml, "from") ?: ""
            val body = extractElementText(xml, "body") ?: ""
            
            // Extract media fields first to check if this is a media message.
            val dataXml = extractDataElement(xml)
            
            val isMediafile = extractAttribute(dataXml, "isMediafile")
            val location = extractAttribute(dataXml, "location")
            
            val hasBody = body.isNotBlank()
            val hasMedia = isMediafile == "true" || location != null
            val hasData = dataXml.isNotBlank()
            
            // The backend stamps EVERY broadcast / system message with the
            // constant stanza id "id" (send_system_message[_ws] /
            // send_groupchat_message_ws in _xmpp.service.js). It is NOT a
            // unique handle, so it must never be used as the message id or
            // correlation key — otherwise every broadcast collapses onto the
            // previous one via MessageStore dedup ("latest broadcast shows,
            // previous disappears"). Prefer the unique server-assigned
            // <stanza-id> (archiveId) instead.
            val usableMessageId = messageId.takeIf { it.isNotBlank() && it != BROADCAST_PLACEHOLDER_ID }
            val effectiveMessageId = when {
                !archiveId.isNullOrBlank() -> archiveId
                usableMessageId != null -> usableMessageId
                else -> "msg-${System.currentTimeMillis()}"
            }

            // Web parity (getDataFromXml messageTimestampMs resolution):
            //   delayStamp || stanza-id || xmppId || id
            // Fall through each source; TimestampUtils extracts the numeric
            // chunk from Ethora-style ids like "send-text-message-1704067200000".
            val delayStampAttr: String? = run {
                val delayRegex = Regex("<delay(\\s[^>]*?/?)>")
                val fragment = delayRegex.find(xml)?.value
                    ?: Regex("<x\\s[^>]*jabber:x:delay[^>]*/>").find(xml)?.value
                    ?: return@run null
                extractAttribute(fragment, "stamp")
            }
            val effectiveTimestamp: Long =
                TimestampUtils.getTimestampFromUnknown(delayStampAttr).takeIf { it > 0 }
                    ?: TimestampUtils.getTimestampFromUnknown(archiveId).takeIf { it > 0 }
                    ?: TimestampUtils.getTimestampFromUnknown(messageId).takeIf { it > 0 }
                    ?: System.currentTimeMillis()

            val moderation = TrustSafetyXml.marker(xml)
            if (!hasBody && !hasMedia && !hasData && moderation == null) {
                Log.d(TAG, "⚠️ Skipping message: no body, media, or data, messageId=$messageId. XML: ${xml.take(500)}")
                return
            }
            
            // Extract room JID from 'from' attribute (format: room@conference.domain/user@domain/resource)
            val roomJid = from.split("/").firstOrNull() ?: return
            
            // Do not drop messages for unknown rooms: room list can be out of sync briefly.
            // We still need to process them for pending reconciliation.
            val roomExists = com.ethora.chat.core.store.RoomStore.getRoomByJid(roomJid) != null
            if (!roomExists) {
                Log.w(TAG, "⚠️ Received message for unknown room: $roomJid, processing anyway")
            }
            
            // Extract user info from 'from' attribute
            val userJid = from.split("/").getOrNull(1) ?: from
            val username = userJid.split("@").firstOrNull() ?: "unknown"
            
            // Extract user info from <data> element if present (already extracted above)
            val senderFirstName = extractAttribute(dataXml, "senderFirstName")
            val senderLastName = extractAttribute(dataXml, "senderLastName")
            val photoURL = extractAttribute(dataXml, "photoURL") ?: extractAttribute(dataXml, "photo")
            val fullName = extractAttribute(dataXml, "fullName")
            val senderJID = extractAttribute(dataXml, "senderJID")
            // System / admin-broadcast flag — the server stamps admin-panel
            // broadcasts with <data isSystemMessage="true">. Web renders these
            // as a centered banner (SystemMessage.tsx) rather than a chat
            // bubble; carry the flag through so the Android UI can do the same.
            val isSystemMessage = extractAttribute(dataXml, "isSystemMessage")
            // Reply and thread fields, as web getDataFromXml reads them. `mainMessage`
            // is the parent reference JSON (see ThreadSupport).
            val replyFields = replyFieldsFrom(dataXml)
            
            // Extract media fields for media message matching (already extracted above)
            val locationPreview = extractAttribute(dataXml, "locationPreview")
            val fileName = extractAttribute(dataXml, "fileName")
            val mimetype = extractAttribute(dataXml, "mimetype")
            val originalName = extractAttribute(dataXml, "originalName")
            val size = extractAttribute(dataXml, "size")
            val waveForm = extractAttribute(dataXml, "waveForm")
            val duration = extractAttribute(dataXml, "duration")?.takeIf { it.isNotBlank() }
            val caption = extractAttribute(dataXml, "caption")?.takeIf { it.isNotBlank() }
            val attachments = MessageAttachments.parse(extractAttribute(dataXml, "attachments")).takeIf { it.isNotEmpty() }
            // E2EE: a message in an encrypted room that did not arrive inside an OMEMO payload
            // is sent in clear, whatever it claims about itself.
            val unencrypted = (E2eeRuntime.isE2eeRoom(from.substringBefore("/")) &&
                extractAttribute(dataXml, "omemoEncrypted") != "true").takeIf { it }
            val e2eeKeys = extractAttribute(dataXml, "e2eeKeys")?.split(",")?.filter { it.isNotBlank() }
            val clientEncrypted = extractAttribute(dataXml, "clientEncrypted")
            
            val cleanPhotoURL = photoURL?.takeIf { it.isNotBlank() && it != "none" && it.isNotEmpty() }
            
            // Determine user ID
            val userId = senderJID?.split("@")?.firstOrNull() 
                ?: userJid.split("@")?.firstOrNull() 
                ?: username
            
            // Create User object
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
            
            // Check if message is deleted (has <deleted> element)
            val isDeleted = xml.contains("<deleted") || xml.contains("<deleted>")
            
            // Create Message object with media fields.
            // xmppId precedence: origin-id > (real) stanza id > archive id.
            // origin-id is the only handle a sender controls end-to-end;
            // bidirectional reconciliation in MessageStore.addMessage(s)
            // hits it first when both sides have it. The constant broadcast
            // "id" is skipped (see usableMessageId above) so the unique
            // archiveId is used for server broadcasts instead.
            val correlationId = when {
                !originId.isNullOrBlank() -> originId
                usableMessageId != null -> usableMessageId
                !archiveId.isNullOrBlank() -> archiveId
                else -> effectiveMessageId
            }
            val message = Message(
                id = effectiveMessageId,
                user = user,
                date = java.util.Date(effectiveTimestamp),
                body = body,
                roomJid = roomJid,
                timestamp = effectiveTimestamp,
                xmppId = correlationId,
                xmppFrom = from,
                pending = false, // Real-time messages are not pending
                isDeleted = isDeleted,
                isSystemMessage = isSystemMessage,
                location = location,
                locationPreview = locationPreview,
                fileName = fileName,
                mimetype = mimetype,
                isMediafile = isMediafile,
                originalName = originalName,
                size = size,
                waveForm = waveForm,
                duration = duration,
                caption = caption,
                attachments = attachments,
                archiveId = archiveId?.takeIf { it.isNotBlank() },
                isReply = replyFields.isReply,
                showInChannel = replyFields.showInChannel,
                mainMessage = replyFields.mainMessage,
                translations = MessageTranslationXml.parseTranslations(xml)?.takeIf { it.isNotEmpty() },
                langSource = MessageTranslationXml.parseSource(xml),
                translationPending = MessageTranslationXml.parseTranslations(xml) == null &&
                    MessageTranslationXml.hasPendingMark(xml),
                isSensitive = TrustSafetyXml.sensitiveOf(dataXml).first,
                sensitiveCategory = TrustSafetyXml.sensitiveOf(dataXml).second,
                moderation = moderation,
                senderMasked = TrustSafetyXml.isMaskedSender(senderFirstName, senderLastName, fullName),
                scheduledCall = com.ethora.chat.core.call.booking.ScheduledCallRules.parseMeta(
                    ReactionStanza.parseAttributes(dataXml.substringBefore('>'))
                ),
                unencrypted = unencrypted,
                e2eeKeys = e2eeKeys,
                clientEncrypted = clientEncrypted
            )
            
            // Add to MessageStore with pending reconciliation
            // Matches Swift: first try exact ID match, then fallback to content matching
            // For media messages, also try matching by location/fileName since server might use different ID
            val wasPending = com.ethora.chat.core.store.MessageStore.addMessage(roomJid, message)
            if (!wasPending) {
                // Try content-based matching for all messages (not just media)
                // This handles cases where server echo has different ID than optimistic message
                val matchedPending = com.ethora.chat.core.store.MessageStore.updatePendingMessage(roomJid, message)
                if (matchedPending) {
                    Log.d(TAG, "✅ Matched pending message via content matching")
                } else if (hasMedia || body == "media") {
                    // For media messages, log if no match found
                    Log.d(TAG, "⚠️ No pending message matched for media message $messageId, message added as new")
                }
            } else {
                Log.d(TAG, "✅ Matched pending message via ID matching")
            }
            
            // XEP-0184: acknowledge live messages from other users so their tick flips to
            // delivered (web onRealtimeMessage). Own echoes and system broadcasts are not acked.
            if (isSystemMessage != "true" && !isOwnSender(username, senderJID)) {
                if (com.ethora.chat.core.store.ChatStore.getConfig()?.disableReadReceipts != true) {
                    sendReceivedReceiptStanza(effectiveMessageId, roomJid)
                }
            }
            com.ethora.chat.core.notifications.InAppNotifications.onLiveMessage(message, roomJid, isOwnSender(username, senderJID))

            Log.d(TAG, "📨 Parsed real-time message: ID=$effectiveMessageId, stanzaId=$messageId, archiveId=$archiveId, From=$from, Body=${body.take(50)}, isMedia=$hasMedia, wasPending=$wasPending")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing real-time message", e)
        }
    }
    
    private fun extractElementText(xml: String, element: String): String? {
        val startTag = "<$element"
        val startIdx = xml.indexOf(startTag)
        if (startIdx == -1) return null
        
        // Find the end of the start tag (might have attributes)
        val startTagEnd = xml.indexOf(">", startIdx)
        if (startTagEnd == -1) return null
        
        // Check for self-closing tag
        if (xml.getOrNull(startTagEnd - 1) == '/') return ""
        
        val endTag = "</$element>"
        val endIdx = xml.indexOf(endTag, startTagEnd)
        if (endIdx == -1) return null
        
        return xml.substring(startTagEnd + 1, endIdx)
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
    }

    private fun resolveBareJid(raw: String?): String? {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return null
        return if (value.contains("@")) value.substringBefore("/") else "$value@$host"
    }

    private fun resolveOccupantNick(): String {
        val currentUser = com.ethora.chat.core.store.UserStore.currentUser.value
        val base = currentUser?.xmppUsername?.substringBefore("@")
            ?: username.substringBefore("@")
        val normalizedBase = base.ifBlank { "user" }.replace("[^A-Za-z0-9._-]".toRegex(), "")
        // MUC nickname is the bare xmppUsername — matches the web
        // `presenceInRoom.xmpp.ts` shape (`to: ${roomJID}/${client.jid?.getLocal()}`).
        // Earlier this appended `-$resource` to disambiguate multi-device
        // joins, but stricter ejabberd `mod_muc` configs (observed on
        // self-hosted deployments) enforce `nickname == bare-jid local
        // part` and reject the suffixed form with
        // <error type="auth"><forbidden/><text>wrong nickname</text></error>
        // on every join — the symptom is no room presence + auto-resend
        // loops keep messages stuck `pending`. Multi-device-from-same-
        // account is supported at the XMPP layer via the full JID's
        // resource (the device suffix in /<resource>); the MUC nickname
        // doesn't need to carry it too.
        return normalizedBase
    }
    
    /**
     * Parse and handle edit message stanza
     * Matches web: onEditMessage in stanzaHandlers.ts
     */
    /**
     * The chat server bounced our message: the recipient is suspended (web F6). The peer is the
     * sender of the bounce, or the other member of a private room.
     */
    private fun handleSuspendedBounce(xml: String) {
        val from = extractAttribute(xml, "from").orEmpty().substringBefore('/')
        val id = extractAttribute(xml, "id").orEmpty()
        val room = com.ethora.chat.core.store.RoomStore.getRoomByJid(from)
        val self = com.ethora.chat.core.store.UserStore.currentUser.value?.xmppUsername.orEmpty().substringBefore('@')
        val peer = if (room != null) {
            room.members.orEmpty().map { it.xmppUsername.orEmpty().substringBefore('@') }
                .firstOrNull { it.isNotEmpty() && it != self }
        } else {
            from.substringBefore('@')
        }
        peer?.let { com.ethora.chat.core.store.SuspendedPeers.markSuspended(it) }
        if (id.isNotEmpty()) {
            SendWatchdog.forget(id)
            com.ethora.chat.core.store.MessageStore.markPeerSuspended(id, room?.jid)
        }
        // An outgoing call to that peer ends with the notice.
        val call = com.ethora.chat.core.call.CallStore.snapshot()
        if (peer != null && call.phase != com.ethora.chat.core.call.CallPhase.IDLE &&
            call.peerXmppUsername?.substringBefore('@') == peer
        ) {
            com.ethora.chat.core.call.CallStore.setCallError(com.ethora.chat.core.store.ChatToasts.tr("peer.suspended.notice"))
        }
    }

    /** Web `getRoomAccess` (F17): disco#info of a room, classified. Never throws. */
    suspend fun getRoomAccess(roomJid: String, timeoutMs: Long = 5_000L): RoomAccess {
        if (!isAuthenticated) return RoomAccess.UNKNOWN
        val id = "room-access-${System.currentTimeMillis()}"
        val deferred = CompletableDeferred<RoomAccess>()
        mamCollectors[id] = { stanza ->
            if (!deferred.isCompleted) deferred.complete(RoomAccess.classify(stanza.type, stanza.xml.orEmpty()))
        }
        return try {
            sendRaw("<iq type=\"get\" to=\"${escapeXml(roomJid)}\" id=\"$id\"><query xmlns=\"http://jabber.org/protocol/disco#info\"/></iq>")
            kotlinx.coroutines.withTimeoutOrNull(timeoutMs) { deferred.await() } ?: RoomAccess.UNKNOWN
        } finally {
            mamCollectors.remove(id)
        }
    }

    /** `<translation-update>` from the bare room JID for a room we know (web T1). */
    private fun handleTranslationUpdate(xml: String) {
        val from = extractAttribute(xml, "from").orEmpty()
        if (from.isEmpty() || from.contains('/')) return
        if (com.ethora.chat.core.store.RoomStore.getRoomByJid(from) == null) return
        val update = MessageTranslationXml.parseTranslationUpdate(xml) ?: return
        com.ethora.chat.core.store.MessageStore.applyTranslationUpdate(from, update.ids, update.translations)
    }

    /**
     * On-demand translation IQ (web `requestTranslation.xmpp.ts`, T3). Never throws.
     */
    suspend fun requestTranslation(roomJid: String, archiveId: String, lang: String, timeoutMs: Long = 30_000L): TranslationRequestResult {
        if (!isAuthenticated) return TranslationRequestResult.Failed("not-connected")
        val id = "translation-${System.currentTimeMillis()}-${(Math.random() * 1_000_000).toInt()}"
        val deferred = CompletableDeferred<TranslationRequestResult>()
        mamCollectors[id] = collector@{ stanza ->
            val reply = stanza.xml.orEmpty()
            val result = if (stanza.type == "error") {
                when (val condition = MessageErrorXml.parse(reply)?.condition) {
                    "service-unavailable", "feature-not-implemented" -> TranslationRequestResult.Unsupported
                    else -> TranslationRequestResult.Failed(condition ?: "error")
                }
            } else {
                MessageTranslationXml.parseTranslationIqResult(reply)?.let { TranslationRequestResult.Done(it) }
                    ?: TranslationRequestResult.Failed("bad-response")
            }
            if (!deferred.isCompleted) deferred.complete(result)
        }
        return try {
            if (!sendRaw(MessageTranslationXml.translationRequestIq(id, roomJid, archiveId, lang))) {
                TranslationRequestResult.Failed("not-connected")
            } else {
                kotlinx.coroutines.withTimeoutOrNull(timeoutMs) { deferred.await() } ?: TranslationRequestResult.Failed("timeout")
            }
        } finally {
            mamCollectors.remove(id)
        }
    }

    private fun parseAndHandleEditMessage(xml: String) {
        try {
            // Extract <replace> element with id and text attributes
            val replaceStart = xml.indexOf("<replace")
            val replaceEnd = xml.indexOf(">", replaceStart)
            if (replaceStart == -1 || replaceEnd == -1) {
                Log.w(TAG, "⚠️ Edit message stanza missing <replace> element")
                return
            }
            
            val replaceXml = xml.substring(replaceStart, replaceEnd + 1)
            val messageId = extractAttribute(replaceXml, "id")
            val newText = extractAttribute(replaceXml, "text")
            
            if (messageId.isNullOrBlank() || newText == null) {
                Log.w(TAG, "⚠️ Edit message stanza missing id or text attribute")
                return
            }
            
            // Extract room JID from stanza-id or from attribute
            val stanzaIdStart = xml.indexOf("<stanza-id")
            val stanzaIdEnd = xml.indexOf(">", stanzaIdStart)
            val stanzaIdXml = if (stanzaIdStart != -1 && stanzaIdEnd != -1) {
                xml.substring(stanzaIdStart, stanzaIdEnd + 1)
            } else ""
            
            val roomJid = extractAttribute(stanzaIdXml, "by") 
                ?: extractAttribute(xml, "from")?.split("/")?.firstOrNull()
                ?: return
            
            Log.d(TAG, "✏️ Edit message received: room=$roomJid, messageId=$messageId, newText=${newText.take(50)}")
            
            // Notify delegate
            clientWrapper?.let { client ->
                delegate?.onMessageEdited(client, roomJid, messageId, newText)
            }
            // The delegate's edit dropped the old translations; the relay may bring new ones (T2).
            val translations = MessageTranslationXml.parseTranslations(xml)
            val pending = MessageTranslationXml.hasPendingMark(xml)
            if (translations != null || pending) {
                com.ethora.chat.core.store.MessageStore.applyEditTranslations(roomJid, messageId, translations, pending)
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing edit message stanza", e)
        }
    }
    
    /**
     * Parse and handle reaction stanza (live MUC reflection).
     * Matches web: onReactionMessage in stanzaHandlers.ts. The room comes from
     * `<stanza-id by>`, not from `to` (which is the recipient occupant here).
     */
    private fun parseAndHandleReaction(xml: String) {
        try {
            val parsed = ReactionStanza.parse(xml)
            if (parsed == null) {
                Log.w(TAG, "⚠️ Reaction stanza missing <reactions> id/from")
                return
            }
            Log.d(TAG, "😀 Reaction received: target=${parsed.targetId}, from=${parsed.from}, reactions=${parsed.emoji}")
            applyReactionStanza(parsed)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing reaction stanza", e)
        }
    }

    /**
     * Stores one parsed reaction and tells the delegate. Shared by the live and
     * the MAM path, so both get the same newest-wins rule.
     */
    private fun applyReactionStanza(parsed: ParsedReactionStanza) {
        val roomJid = parsed.roomJid ?: run {
            Log.w(TAG, "⚠️ Reaction without a room (no stanza-id by), target=${parsed.targetId}")
            return
        }
        com.ethora.chat.core.store.MessageStore.setReaction(
            roomJid = roomJid,
            targetId = parsed.targetId,
            reactorId = parsed.reactorId,
            emoji = parsed.emoji,
            data = parsed.data,
            timestamp = parsed.timestamp
        )
        clientWrapper?.let { client ->
            delegate?.onReactionReceived(client, roomJid, parsed.targetId, parsed.from, parsed.emoji, parsed.data)
        }
    }

    /**
     * Parse and handle delete message stanza
     * Matches web: onDeleteMessage in stanzaHandlers.ts
     */
    private fun parseAndHandleDeleteMessage(xml: String) {
        try {
            // Extract <delete> element with id attribute
            val deleteStart = xml.indexOf("<delete")
            val deleteEnd = xml.indexOf(">", deleteStart)
            if (deleteStart == -1 || deleteEnd == -1) {
                Log.w(TAG, "⚠️ Delete message stanza missing <delete> element")
                return
            }
            
            val deleteXml = xml.substring(deleteStart, deleteEnd + 1)
            val deletedMessageId = extractAttribute(deleteXml, "id")
            
            if (deletedMessageId.isNullOrBlank()) {
                Log.w(TAG, "⚠️ Delete message stanza missing id attribute")
                return
            }
            
            // Extract room JID from stanza-id or from attribute
            val stanzaIdStart = xml.indexOf("<stanza-id")
            val stanzaIdEnd = xml.indexOf(">", stanzaIdStart)
            val stanzaIdXml = if (stanzaIdStart != -1 && stanzaIdEnd != -1) {
                xml.substring(stanzaIdStart, stanzaIdEnd + 1)
            } else ""
            
            val roomJid = extractAttribute(stanzaIdXml, "by") 
                ?: extractAttribute(xml, "from")?.split("/")?.firstOrNull()
                ?: return
            
            Log.d(TAG, "🗑️ Delete message received: room=$roomJid, messageId=$deletedMessageId")
            
            // Update message in MessageStore to set isDeleted=true
            val currentMessages = com.ethora.chat.core.store.MessageStore.getMessagesForRoom(roomJid)
            val messageToUpdate = currentMessages.firstOrNull { it.id == deletedMessageId }
            
            if (messageToUpdate != null) {
                val updatedMessage = messageToUpdate.copy(isDeleted = true)
                com.ethora.chat.core.store.MessageStore.updateMessage(roomJid, updatedMessage)
                Log.d(TAG, "✅ Updated message $deletedMessageId to deleted")
            } else {
                Log.w(TAG, "⚠️ Message $deletedMessageId not found in store")
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing delete message stanza", e)
        }
    }
    
    /**
     * Send typing indicator (composing/paused)
     * Matches web: sendTypingRequest.xmpp.ts
     */
    suspend fun sendTypingIndicator(roomJid: String, fullName: String, isTyping: Boolean) {
        if (!isAuthenticated) {
            Log.e(TAG, "Cannot send typing indicator: not authenticated")
            return
        }
        
        // Ensure room JID has @conference domain
        val fixedRoomJid = if (roomJid.contains("@")) {
            roomJid
        } else {
            "$roomJid@$conference"
        }
        
        val id = if (isTyping) "typing-${System.currentTimeMillis()}" else "stop-typing-${System.currentTimeMillis()}"
        val composingElement = if (isTyping) "composing" else "paused"
        sendRaw(ReceiptStanzas.typingStanza(id, fixedRoomJid, fullName, isTyping))
        Log.d(TAG, "📝 Sent typing indicator to $fixedRoomJid: $composingElement (user: $fullName)")
    }

    /**
     * XEP-0184 delivery receipt for a live message from another user.
     * Matches web sendReceivedReceipt.xmpp.ts (broadcast to the room).
     */
    fun sendReceivedReceiptStanza(messageId: String, roomJid: String): Boolean {
        val from = selfBareJid() ?: return false
        if (!isAuthenticated || messageId.isBlank() || roomJid.isBlank()) return false
        val id = "${ReceiptStanzas.RECEIVED_ID_PREFIX}${System.currentTimeMillis()}"
        return sendRaw(ReceiptStanzas.receivedStanza(id, from, fixRoomJid(roomJid), messageId))
    }

    /**
     * XEP-0333 read marker: [messageId] is the newest message this user has displayed.
     * Matches web sendDisplayedMarker.xmpp.ts (broadcast to the room).
     */
    fun sendDisplayedMarkerStanza(messageId: String, roomJid: String): Boolean {
        val from = selfBareJid() ?: return false
        if (!isAuthenticated || messageId.isBlank() || roomJid.isBlank()) return false
        val id = "${ReceiptStanzas.DISPLAYED_ID_PREFIX}${System.currentTimeMillis()}"
        return sendRaw(ReceiptStanzas.displayedStanza(id, from, fixRoomJid(roomJid), messageId))
    }

    private fun fixRoomJid(roomJid: String): String =
        if (roomJid.contains("@")) roomJid else "$roomJid@$conference"

    private fun selfBareJid(): String? =
        resolveBareJid(com.ethora.chat.core.store.UserStore.currentUser.value?.xmppUsername)
            ?: resolveBareJid(username)

    private fun isOwnSender(nickname: String, senderJid: String?): Boolean {
        val me = ReceiptStanzas.normalizeLocal(
            com.ethora.chat.core.store.UserStore.currentUser.value?.xmppUsername ?: username
        )
        if (me.isBlank()) return false
        return ReceiptStanzas.normalizeLocal(nickname) == me ||
            ReceiptStanzas.normalizeLocal(senderJid) == me
    }

    private fun handleReceivedReceipt(receipt: ReceiptStanzas.Receipt) {
        com.ethora.chat.core.store.MessageStore.applyReceivedReceipt(
            receipt.roomJid,
            receipt.messageId,
            receipt.fromXmppUsername,
            System.currentTimeMillis()
        )
    }

    private fun handleDisplayedMarker(marker: ReceiptStanzas.Receipt) {
        com.ethora.chat.core.store.RoomStore.applyDisplayedMarker(
            marker.roomJid,
            marker.fromXmppUsername,
            marker.messageId
        )
    }
    
    /**
     * Send raw XML
     */
    /**
     * Transmit a raw XML stanza. Returns true if OkHttp accepted the frame
     * into its outgoing queue.
     *
     * Previously this swallowed the Boolean from `WebSocket.send`, which made
     * stanza loss invisible: under burst load OkHttp's outgoing queue rejects
     * frames (returns false) and the caller never knew. That manifested as
     * the "spam 15 messages, 2 don't go" bug — the optimistic bubble was
     * created, `sendMessage` returned a non-null id, but no XMPP message
     * ever reached the server, so no echo ever arrived and the bubble
     * eventually flipped to `sendFailed` via the 6 s pending timeout
     * (sometimes the user noticed it as "stuck sending" rather than failed).
     */
    fun sendRaw(xml: String): Boolean {
        com.ethora.chat.core.store.LogStore.send(TAG, "📤 Transmit: ${xml.take(300)}${if (xml.length > 300) "..." else ""}")
        val ws = webSocket
        if (ws == null) {
            Log.e(TAG, "Cannot send: WebSocket is null")
            return false
        }
        val ok = ws.send(xml)
        if (!ok) {
            Log.e(TAG, "WebSocket.send() returned false (outgoing queue rejected); caller must retry or fail the send")
        }
        return ok
    }
    
    /**
     * Send message to room
     * Matches web: sendTextMessage.xmpp.ts
     * Returns the message ID that was sent
     */
    suspend fun sendMessage(
        roomJid: String, 
        body: String,
        firstName: String? = null,
        lastName: String? = null,
        photo: String? = null,
        walletAddress: String? = null,
        isReply: Boolean = false,
        showInChannel: Boolean = false,
        mainMessage: String? = null,
        customId: String? = null,
        translateSource: String? = null
    ): String? {
        if (!isAuthenticated) {
            Log.e(TAG, "Cannot send message: not authenticated")
            return null
        }
        
        // Ensure room JID has @conference domain
        val fixedRoomJid = if (roomJid.contains("@")) {
            roomJid
        } else {
            "$roomJid@$conference"
        }
        
        // Get current user info
        val currentUser = com.ethora.chat.core.store.UserStore.currentUser.value
        val senderFirstName = firstName ?: currentUser?.firstName ?: ""
        val senderLastName = lastName ?: currentUser?.lastName ?: ""
        val fullName = if (senderFirstName.isNotBlank() && senderLastName.isNotBlank()) {
            "$senderFirstName $senderLastName"
        } else {
            currentUser?.fullName ?: senderFirstName.ifBlank { senderLastName }
        }
        val photoURL = photo ?: currentUser?.profileImage ?: ""
        val senderJID = resolveBareJid(currentUser?.userJID)
            ?: resolveBareJid(currentUser?.xmppUsername)
            ?: resolveBareJid(username)
            ?: ""
        val senderWalletAddress = walletAddress ?: ""
        
        val messageId = customId ?: if (isReply) {
            "send-reply-message-${System.currentTimeMillis()}"
        } else {
            "send-text-message-${System.currentTimeMillis()}"
        }
        
        // Escape XML special characters
        val escapedBody = escapeXml(body)
        val escapedFirstName = escapeXml(senderFirstName)
        val escapedLastName = escapeXml(senderLastName)
        val escapedFullName = escapeXml(fullName)
        val escapedPhotoURL = escapeXml(photoURL)
        val escapedSenderJID = escapeXml(senderJID)
        val escapedWalletAddress = escapeXml(senderWalletAddress)
        val escapedRoomJid = escapeXml(fixedRoomJid)
        val escapedMainMessage = mainMessage?.let { escapeXml(it) } ?: ""
        
        // Build data element. The React SDK emits <data> with NO xmlns
        // attribute; a prior iteration of this file accidentally wrote
        // `xmlns="$wsUrl"`, which put the element into the WebSocket
        // URL namespace — valid XML but semantically wrong, and some
        // XMPP extensions ignore elements under unexpected namespaces.
        // Matches sdk-reactjs/.../xmppClient.ts: sendTextMessageStanza.
        val dataElement = """<data senderFirstName="$escapedFirstName" senderLastName="$escapedLastName" fullName="$escapedFullName" photoURL="$escapedPhotoURL" senderJID="$escapedSenderJID" senderWalletAddress="$escapedWalletAddress" roomJid="$escapedRoomJid" isSystemMessage="false" tokenAmount="0" quickReplies="" notDisplayedValue="" showInChannel="${showInChannel}" isReply="${isReply}" mainMessage="$escapedMainMessage" push="true"/>"""

        // XEP-0359 origin-id: a sender-assigned correlation id the server
        // MUST forward verbatim on every echo (live MUC stanza, MAM result,
        // MUC-SUB pubsub event). This is the primary correlation handle in
        // the reconciler — even if a server downstream rewrites the
        // `<message id>` attribute (some routers do), the `<origin-id>`
        // survives unchanged. We mirror it from `messageId` so existing
        // bidirectional id/xmppId matching keeps working without extra
        // bookkeeping.
        val originIdElement = """<origin-id xmlns="urn:xmpp:sid:0" id="$messageId"/>"""

        // Web sendTextMessageWithTranslateTag: `<translate source>` declares the text's language so
        // each reader's server can translate it. Only when the reader has translation sending on.
        val translateElement = translateSource?.takeIf { it.isNotBlank() }
            ?.let { MessageTranslationXml.translateElement(it) }
            ?: ""
        var message = """<message to="$fixedRoomJid" type="groupchat" id="$messageId">$originIdElement$dataElement<body>$escapedBody</body>$translateElement</message>"""
        // E2EE seam (flag-gated): in an e2ee room the body goes inside OMEMO and <data>
        // stays in the clear for the push pipeline. If encryption fails the message
        // goes out in clear rather than not at all, as on web.
        // The exception is an unknown member list: then nothing is sent and the bubble shows failed.
        try {
            encryptOutgoingText(fixedRoomJid, messageId, body, dataElement)?.let { message = it }
        } catch (e: UnknownRecipientsException) {
            Log.e(TAG, "OMEMO: not sending to $fixedRoomJid - ${e.message}")
            return null
        }
        com.ethora.chat.core.store.LogStore.info(TAG, "Executing sendMessage() to $fixedRoomJid")
        // Surface OkHttp queue rejection (the silent-drop root cause behind
        // "spam 15 messages, 2 don't go"). Three attempts with tiny exp.
        // backoff (0/60/160 ms): the buffer self-drains on every WS read,
        // so a 200 ms total window is well above the typical contention
        // tail and well below the user-visible "stuck on sending" feel.
        var sent = sendRaw(message)
        if (!sent) {
            kotlinx.coroutines.delay(60)
            sent = sendRaw(message)
        }
        if (!sent) {
            kotlinx.coroutines.delay(160)
            sent = sendRaw(message)
        }
        if (!sent) {
            com.ethora.chat.core.store.LogStore.error(
                TAG,
                "Send failed: WebSocket rejected stanza id=$messageId room=$fixedRoomJid",
                category = "xmpp-send"
            )
            Log.e(TAG, "❌ sendMessage: WebSocket rejected message id=$messageId — caller will mark sendFailed")
            return null
        }
        Log.d(TAG, "📤 Sent message to $fixedRoomJid: $body (ID: $messageId)")
        Log.d(TAG, "📤 Message XML: ${message.take(500)}")
        SendWatchdog.track(SendWatchdog.Entry(messageId, fixedRoomJid, message, System.currentTimeMillis()))
        armSendWatchdog(messageId)
        return messageId
    }

    /** D2: every 10 s resend the same stanza until its echo, fail offline or after 60 s. */
    private fun armSendWatchdog(messageId: String) {
        scope.launch {
            while (true) {
                kotlinx.coroutines.delay(SendWatchdog.PENDING_WATCHDOG_MS)
                val entry = SendWatchdog.entry(messageId) ?: return@launch
                val pending = com.ethora.chat.core.store.MessageStore.isPending(entry.roomJid, messageId)
                when (val action = SendWatchdog.decide(entry, System.currentTimeMillis(), isAuthenticated, pending)) {
                    SendWatchdog.Action.Drop -> {
                        SendWatchdog.forget(messageId)
                        return@launch
                    }
                    SendWatchdog.Action.Extend -> SendWatchdog.update(entry.copy(extendedOffline = true))
                    SendWatchdog.Action.Resend -> {
                        Log.d(TAG, "Resending $messageId (no echo yet)")
                        if (!sendRaw(entry.stanza)) {
                            failSend(entry, "Send failed: resend rejected")
                            return@launch
                        }
                    }
                    is SendWatchdog.Action.Fail -> {
                        failSend(entry, action.reason)
                        return@launch
                    }
                }
            }
        }
    }

    /** Fails a send: no silent resend later, the bubble offers Retry, the host hears about it. */
    private fun failSend(entry: SendWatchdog.Entry, reason: String) {
        SendWatchdog.forget(entry.id)
        if (!com.ethora.chat.core.store.MessageStore.markSendFailedIfStillPending(entry.roomJid, entry.id)) return
        com.ethora.chat.core.store.LogStore.error(TAG, "$reason id=${entry.id} room=${entry.roomJid}", category = "xmpp-send")
        com.ethora.chat.core.store.ChatEventDispatcher.emit(
            com.ethora.chat.core.config.ChatEvent.MessageFailed(
                roomJid = entry.roomJid,
                messageType = com.ethora.chat.core.config.MessageType.TEXT,
                error = IllegalStateException(reason),
                metadata = mapOf("messageId" to entry.id)
            )
        )
    }
    
    private class UnknownRecipientsException(message: String) : Exception(message)

    /** Encrypted stanza for an outgoing text in an e2ee room, or null to send the plain one. */
    private suspend fun encryptOutgoingText(roomJid: String, id: String, body: String, dataXml: String): String? {
        // The room list may still be on its way (single-room mode opens on a placeholder).
        kotlinx.coroutines.withTimeoutOrNull(ROOM_KNOWN_WAIT_MS) {
            while (!E2eeRuntime.mayDecideForText(roomJid)) kotlinx.coroutines.delay(200)
        }
        if (!E2eeRuntime.mayDecideForText(roomJid)) {
            throw UnknownRecipientsException("the room is not loaded, it may be encrypted")
        }
        if (!E2eeRuntime.isE2eeRoom(roomJid)) return null
        val cleartext = try {
            XmlParser.parseFragments(dataXml)
        } catch (e: IllegalArgumentException) {
            return null
        }
        return when (val outcome = E2eeRuntime.encryptGroupStanza(
            roomJid, host, id, listOf(XmlElement("body").add(body)), cleartext.filterIsInstance<XmlElement>()
        )) {
            is E2eeRuntime.Outcome.Encrypted -> outcome.stanza.toXml()
            is E2eeRuntime.Outcome.Failed -> {
                if (outcome.mustNotSend) throw UnknownRecipientsException(outcome.reason)
                Log.w(TAG, "OMEMO: sending to $roomJid in clear - ${outcome.reason}")
                null
            }
            E2eeRuntime.Outcome.NotEncrypted -> null
        }
    }

    /**
     * Send media message
     * Matches web: sendMediaMessage.xmpp.ts
     */
    suspend fun sendMediaMessage(
        roomJid: String,
        mediaData: Map<String, Any>,
        messageId: String
    ): Boolean {
        if (!isAuthenticated) {
            Log.e(TAG, "Cannot send media message: not authenticated")
            return false
        }
        
        // Ensure room JID has @conference domain
        val fixedRoomJid = if (roomJid.contains("@")) {
            roomJid
        } else {
            "$roomJid@$conference"
        }
        
        // Get current user's JID for from attribute
        val currentUser = com.ethora.chat.core.store.UserStore.currentUser.value
        val senderJid = when {
            !currentUser?.userJID.isNullOrBlank() && currentUser?.userJID?.contains("@") == true -> currentUser?.userJID
            !currentUser?.xmppUsername.isNullOrBlank() && currentUser?.xmppUsername?.contains("@") == true -> currentUser?.xmppUsername
            !currentUser?.xmppUsername.isNullOrBlank() -> "${currentUser?.xmppUsername}@$host"
            else -> null
        }
        val fromAttribute = senderJid?.let { """ from="$it"""" } ?: ""
        
        // Sealed attachments (e2ee rooms) carry their per-file keys in `e2eeKeys`.
        // Those keys never go into <data>: they are put in the OMEMO body below.
        val sealedKeys = (mediaData["e2eeKeys"] as? List<*>)?.map { it.toString() }?.takeIf { it.isNotEmpty() }
        val e2eeRoom = E2eeRuntime.isE2eeRoom(fixedRoomJid)
        if (sealedKeys != null && !e2eeRoom) {
            Log.e(TAG, "Refusing to send sealed attachment to a room that is not end-to-end encrypted")
            return false
        }
        if (e2eeRoom && sealedKeys == null) {
            // Clear media in an e2ee room would leak the file, so refuse, as on web
            Log.e(TAG, "Refusing to send unsealed media to end-to-end encrypted room $fixedRoomJid")
            return false
        }
        // The caption of a sealed message travels inside the encrypted body, not in `<data>`.
        val sealedCaption = if (sealedKeys != null) (mediaData["caption"] as? String)?.takeIf { it.isNotBlank() } else null
        val dataMap = if (sealedKeys != null) {
            mediaData.filterKeys { it != "e2eeKeys" && it != "caption" } + ("clientEncrypted" to "true")
        } else {
            mediaData
        }

        // Escape messageId for XML id attribute
        val safeId = messageId
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
        // Matches web version: includes from attribute, store hint and XEP-0359 origin-id
        var message = buildMediaMessageXml(fixedRoomJid, fromAttribute, dataMap, safeId)
        if (sealedKeys != null) {
            // The keys go inside the OMEMO payload; <data> and the store hint stay in clear.
            val cleartext = XmlParser.parseFragments("""<data ${mediaDataAttributes(dataMap)}/><store xmlns="urn:xmpp:hints"/>""")
            val outcome = E2eeRuntime.encryptGroupStanza(
                fixedRoomJid,
                host,
                messageId,
                listOf(XmlElement("body").add(com.ethora.chat.core.e2ee.OmemoFileEnvelope.sealedMediaBody(sealedKeys, sealedCaption))),
                cleartext.filterIsInstance<XmlElement>()
            )
            message = when (outcome) {
                is E2eeRuntime.Outcome.Encrypted -> outcome.stanza.toXml()
                else -> {
                    Log.e(TAG, "OMEMO: refusing to send sealed attachment to $fixedRoomJid - $outcome")
                    return false
                }
            }
        }
        com.ethora.chat.core.store.LogStore.info(TAG, "Executing sendMediaMessage() to $fixedRoomJid")
        val ws = webSocket
        if (ws == null) {
            Log.e(TAG, "❌ Failed to send media message: WebSocket is null (isConnected=$isConnected, isAuthenticated=$isAuthenticated)")
            return false
        }
        // Mirror sendMessage() retry profile — 3 attempts with 0/60/160 ms
        // backoff so a transient socket-buffer rejection doesn't translate
        // into a user-visible failure on the very first try.
        var sent = ws.send(message)
        if (!sent) {
            kotlinx.coroutines.delay(60)
            val ws2 = webSocket
            if (ws2 != null) sent = ws2.send(message)
        }
        if (!sent) {
            kotlinx.coroutines.delay(160)
            val ws3 = webSocket
            if (ws3 != null) sent = ws3.send(message)
        }
        if (!sent) {
            Log.e(TAG, "❌ Failed to send media message: WebSocket.send() returned false (socket may be closed; isConnected=$isConnected)")
            return false
        }
        Log.d(TAG, "📤 Sent media message to $fixedRoomJid")
        return true
    }
    
    /**
     * Send MAM query for message history
     * Matches Swift: SendGetHistory.swift
     * - When beforeMessageId is null: sends RSM <before/> (empty) to get newest messages
     * - When beforeMessageId is provided: sends RSM <before>messageId</before> to paginate older messages
     * Note: Swift uses message ID (Int64) converted from message.id string using Number()
     */
    suspend fun sendMAMQuery(roomJid: String, max: Int, beforeMessageId: String? = null, queryId: String): Boolean {
        if (!isAuthenticated) {
            Log.e(TAG, "Cannot send MAM query: not authenticated")
            return false
        }

        // Ensure room JID has @conference domain
        val fixedRoomJid = if (roomJid.contains("@")) {
            roomJid
        } else {
            "$roomJid@$conference"
        }

        // Byte-for-byte equivalent to what web's `@xmpp/xml` serialiser emits
        // for `requestMamHistory` (xmppClient.ts L1235-L1252):
        //   <iq type="set" to="..." id="..."><query xmlns="urn:xmpp:mam:2" queryid="..."><set xmlns="http://jabber.org/protocol/rsm"><max>N</max><before/></set></query></iq>
        // Compact single line, double-quoted attributes, NO whitespace text nodes
        // between elements — some XMPP servers (notably Ejabberd with strict XML
        // parsing) interpret the indentation in a multi-line `trimIndent` stanza
        // as text-children of <set> and return the first (oldest) archive page
        // instead of the last one. This is the concrete difference that was
        // causing "history loaded from the start, not from the end".
        val beforeStanza = if (!beforeMessageId.isNullOrBlank()) {
            "<before>${escapeXml(beforeMessageId)}</before>"
        } else {
            "<before/>"
        }

        val mamQuery = "<iq type=\"set\" to=\"$fixedRoomJid\" id=\"$queryId\">" +
            "<query xmlns=\"urn:xmpp:mam:2\" queryid=\"$queryId\">" +
            "<set xmlns=\"http://jabber.org/protocol/rsm\">" +
            "<max>$max</max>" +
            beforeStanza +
            "</set></query></iq>"

        sendRaw(mamQuery)
        Log.d(TAG, "📤 Sent MAM query for $fixedRoomJid (max=$max, before=$beforeMessageId, queryId=$queryId)")
        return true
    }
    
    /**
     * MAM query for a window or a time range (see [buildMamQueryStanza]).
     * Results and the <fin> are routed to the collector registered under [queryId].
     */
    suspend fun sendMamWindowQuery(roomJid: String, max: Int, queryId: String, cursor: WindowCursor): Boolean {
        if (!isAuthenticated) {
            Log.e(TAG, "Cannot send MAM window query: not authenticated")
            return false
        }
        val fixedRoomJid = if (roomJid.contains("@")) roomJid else "$roomJid@$conference"
        sendRaw(buildMamQueryStanza(fixedRoomJid, queryId, max, cursor))
        return true
    }

    /**
     * Edit message
     * Matches web: editMessage.xmpp.ts
     */
    suspend fun editMessage(roomJid: String, messageId: String, newText: String, wasUnencrypted: Boolean = false) {
        if (!isAuthenticated) {
            Log.e(TAG, "Cannot edit message: not authenticated")
            return
        }
        // An edit is a plain <replace>, so it would put the new text in clear next to an
        // encrypted original. Only a message that went out in clear can be edited there.
        if (!wasUnencrypted && E2eeRuntime.isE2eeRoom(roomJid)) {
            Log.w(TAG, "Edit blocked: messages in end-to-end encrypted rooms cannot be edited yet")
            return
        }

        val fixedRoomJid = if (roomJid.contains("@")) {
            roomJid
        } else {
            "$roomJid@$conference"
        }

        val id = "edit-message-${System.currentTimeMillis()}"
        val escapedText = escapeXml(newText)

        // Compact single line, NO whitespace text nodes between elements —
        // same gotcha as the MAM `requestMamHistory` stanza: Ejabberd with
        // strict XML parsing treats indentation between `<message>` and
        // `<replace/>` as text-children and silently drops the edit instead
        // of applying it. Byte-equivalent to what the web SDK's `@xmpp/xml`
        // serialiser emits for `editMessage.xmpp.ts`.
        val stanza = """<message to="$fixedRoomJid" type="groupchat" id="$id"><replace id="$messageId" text="$escapedText"/></message>"""
        sendRaw(stanza)
        Log.d(TAG, "✏️ Sent edit message to $fixedRoomJid: messageId=$messageId, newText=${newText.take(50)}")
    }
    
    /**
     * Delete message
     * Matches web: deleteMessage.xmpp.ts
     */
    suspend fun deleteMessage(roomJid: String, messageId: String) {
        if (!isAuthenticated) {
            Log.e(TAG, "Cannot delete message: not authenticated")
            return
        }

        val fixedRoomJid = if (roomJid.contains("@")) {
            roomJid
        } else {
            "$roomJid@$conference"
        }

        val id = "deleteMessageStanza"

        // Compact single line, NO whitespace text nodes between elements —
        // same fix as editMessage. Ejabberd with strict XML parsing treats
        // newlines between `<message>`, `<body>` and `<delete/>` as text-
        // children and drops the delete silently.
        val stanza = """<message to="$fixedRoomJid" type="groupchat" id="$id"><body>wow</body><delete id="$messageId"/></message>"""
        sendRaw(stanza)
        Log.d(TAG, "🗑️ Sent delete message to $fixedRoomJid: messageId=$messageId")
    }
    
    /**
     * Send message reaction. Sends my FULL reaction set for [messageId]: an empty
     * list removes all of mine. Matches web: sendMessageReaction.xmpp.ts.
     */
    suspend fun sendMessageReaction(roomJid: String, messageId: String, reactions: List<String>) {
        if (!isAuthenticated) {
            Log.e(TAG, "Cannot send reaction: not authenticated")
            return
        }

        val fixedRoomJid = if (roomJid.contains("@")) {
            roomJid
        } else {
            "$roomJid@$conference"
        }

        val currentUser = com.ethora.chat.core.store.UserStore.currentUser.value
        val fromJid = resolveBareJid(currentUser?.userJID)
            ?: resolveBareJid(currentUser?.xmppUsername)
            ?: resolveBareJid(username)
            ?: ""

        val stanza = ReactionStanza.buildSend(
            stanzaId = ReactionStanza.newStanzaId(),
            fromJid = fromJid,
            roomJid = fixedRoomJid,
            targetId = messageId,
            emoji = reactions,
            firstName = currentUser?.firstName ?: "",
            lastName = currentUser?.lastName ?: "",
            extraData = run {
                val selfLocal = currentUser?.xmppUsername?.substringBefore('@') ?: currentUser?.id.orEmpty()
                val target = com.ethora.chat.core.store.MessageStore.getMessagesForRoom(fixedRoomJid)
                    .firstOrNull { it.id == messageId || it.xmppId == messageId || it.archiveId == messageId }
                ReactionStanza.reactionData(
                    fromJid = fromJid,
                    roomJid = fixedRoomJid,
                    photoUrl = currentUser?.profileImage,
                    target = target,
                    previous = target?.reaction?.get(selfLocal)?.emoji.orEmpty(),
                    next = reactions,
                    selfLocal = selfLocal,
                    e2ee = E2eeRuntime.isE2eeRoom(fixedRoomJid)
                )
            }
        )
        sendRaw(stanza)
        Log.d(TAG, "😀 Sent reaction to $fixedRoomJid: messageId=$messageId, reactions=$reactions")
    }

    /**
     * Parse and handle room creation stanza
     * Matches web: onNewRoomCreated in stanzaHandlers.ts
     */
    private fun parseAndHandleRoomCreation(xml: String) {
        try {
            val from = extractAttribute(xml, "from") ?: return
            val roomJid = from.split("/").firstOrNull() ?: from
            
            Log.d(TAG, "🏠 New room created: $roomJid")
            // TODO: Set as current room and fetch rooms from API
            // For now, just log it
            // In web version: store.dispatch(setCurrentRoom({ roomJID: stanza.attrs.from }))
            // Then: xmpp.getRoomsStanza()
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing room creation stanza", e)
        }
    }
    
    /**
     * Parse and handle presence stanza
     * Matches web: onPresenceInRoom and onRoomKicked in stanzaHandlers.ts
     */
    private fun parseAndHandlePresence(xml: String) {
        try {
            val from = extractAttribute(xml, "from") ?: ""
            val type = extractAttribute(xml, "type")
            val presenceId = extractAttribute(xml, "id")
            
            // Forced exit (kick, ban, destroy) and a join refused while we were offline (web F11/F12).
            RoomExitRules.forcedExitRoom(xml, from, type, resolveOccupantNick())?.let { roomJid ->
                Log.d(TAG, "🚫 Removed from room: $roomJid")
                com.ethora.chat.core.store.RoomRemoval.onForcedExit(roomJid)
                return
            }
            RoomExitRules.joinRefusedRoom(xml, from, type)?.let { roomJid ->
                com.ethora.chat.core.store.RoomRemoval.onJoinRefused(roomJid)
                return
            }
            
            // Another occupant joined, left or was kicked (web onPresenceInRoom).
            // Our own echo is skipped: the membership of our own join is the REST load.
            val occupantNick = from.substringAfter('/', "")
            if (occupantNick.isNotEmpty() && !occupantNick.equals(resolveOccupantNick(), ignoreCase = true)) {
                val itemTag = Regex("<item\\b[^>]*>").find(xml)?.value
                val roomJidOfPresence = from.substringBefore('/')
                val roomForPresence = com.ethora.chat.core.store.RoomStore.getRoomByJid(roomJidOfPresence)
                if (itemTag != null && roomForPresence != null) {
                    val affiliation = extractAttribute(itemTag, "affiliation").orEmpty()
                    com.ethora.chat.core.store.RoomMembership.afterPresence(
                        roomForPresence,
                        occupantNick,
                        affiliation,
                        unavailable = type == "unavailable"
                    )?.let { com.ethora.chat.core.store.RoomStore.updateRoom(it) }
                }
            }

            // Handle presence in room (id="presenceInRoom") OR any MUC presence response
            // with our own occupant JID. Either way, mark this room as presence-acked so
            // subsequent sends don't waste a roundtrip re-joining the MUC, and any pending
            // history polls know the room is live for message delivery.
            val isPresenceAck = (presenceId == "presenceInRoom" && !xml.contains("<error")) ||
                xml.contains("code=\"110\"") || xml.contains("code='110'")
            if (isPresenceAck) {
                val roomJid = from.split("/").firstOrNull() ?: return
                clientWrapper?.markPresenceResponseReceived(roomJid)

                val roleMatch = "role=\"([^\"]+)\"".toRegex().find(xml)
                val role = roleMatch?.groupValues?.get(1)
                Log.d(TAG, "👤 Presence in room ACK: $roomJid, role=$role")
                // web setRoomRole: only our own requested join carries our role
                if (presenceId == "presenceInRoom" && role != null) {
                    com.ethora.chat.core.store.RoomStore.getRoomByJid(roomJid)?.let { room ->
                        if (room.role != role) {
                            com.ethora.chat.core.store.RoomStore.updateRoom(room.copy(role = role))
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing presence stanza", e)
        }
    }
    
    /**
     * Parse and handle IQ stanza
     * Matches web: onGetChatRooms, onGetRoomInfo, onGetLastMessageArchive in stanzaHandlers.ts
     */
    private fun parseAndHandleIQ(xml: String) {
        try {
            val iqId = extractAttribute(xml, "id") ?: ""
            val type = extractAttribute(xml, "type") ?: ""
            
            // Route IQ responses to pending collectors (MUC-SUB, etc.).
            // Pass through the raw XML so collectors that parse extension
            // elements (e.g. <chatjson> in the private-store reply) can see
            // the full stanza body, not just the iq attributes.
            if (iqId.isNotEmpty() && mamCollectors.containsKey(iqId)) {
                val stanza = XMPPStanza(
                    type = type,
                    id = iqId,
                    from = extractAttribute(xml, "from"),
                    to = extractAttribute(xml, "to"),
                    xml = xml
                )
                mamCollectors[iqId]?.invoke(stanza)
            }

            // Handle MAM query completion (contains <fin> element)
            // Matches web: onGetLastMessageArchive in stanzaHandlers.ts
            // Windowed queries (jump) answer their own collector; their <fin> must not move the room's history cursor.
            if (type == "result" && xml.contains("<fin") && !iqId.startsWith(MAM_WINDOW_QUERY_PREFIX)) {
                parseAndHandleMAMQueryCompletion(xml, iqId)
            }
            
            // Handle get chat rooms (id="getUserRooms")
            if (iqId == "getUserRooms" && type == "result") {
                parseAndHandleGetChatRooms(xml)
            }
            
            // Handle room info (id="roomInfo")
            if (iqId == "roomInfo" && type == "result" && !xml.contains("<error")) {
                Log.d(TAG, "📋 Received room info IQ")
                // TODO: Parse and update room info
            }
            
            // Handle last message archive (id contains "get-history")
            if (iqId.contains("get-history") && type == "result") {
                parseAndHandleLastMessageArchive(xml)
            }
            
            // Mark MAM query as complete (for getHistory tracking)
            if (iqId.contains("get-history") && type == "result") {
                // Mark query as complete in mamQueryComplete set
                mamQueryComplete.add(iqId)
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing IQ stanza", e)
        }
    }
    
    /**
     * Parse and handle MAM query completion
     * Matches web: onGetLastMessageArchive in stanzaHandlers.ts
     * Sets historyComplete and messageStats in RoomStore
     */
    private fun parseAndHandleMAMQueryCompletion(xml: String, iqId: String) {
        try {
            val from = extractAttribute(xml, "from") ?: return
            val roomJid = from.split("/").firstOrNull() ?: return
            
            val finStart = xml.indexOf("<fin")
            if (finStart == -1) return
            
            val finEnd = xml.indexOf(">", finStart)
            val finXml = xml.substring(finStart, finEnd + 1)
            
            val complete = extractAttribute(finXml, "complete") ?: "false"
            val isComplete = complete == "true"
            
            // Extract set element for messageStats
            val setStart = xml.indexOf("<set")
            var firstTimestamp: Long? = null
            var lastTimestamp: Long? = null
            
            if (setStart != -1) {
                val setEnd = xml.indexOf("</set>", setStart)
                if (setEnd != -1) {
                    val setXml = xml.substring(setStart, setEnd + "</set>".length)
                    val first = extractElementText(setXml, "first") ?: ""
                    val last = extractElementText(setXml, "last") ?: ""
                    
                    firstTimestamp = first.toLongOrNull()
                    lastTimestamp = last.toLongOrNull()
                }
            }
            
            Log.d(TAG, "📚 MAM query completion for $roomJid (IQ ID: $iqId): complete=$isComplete, first=$firstTimestamp, last=$lastTimestamp")
            
            // Update room with historyComplete and messageStats
            val room = com.ethora.chat.core.store.RoomStore.getRoomByJid(roomJid)
            if (room != null) {
                val updatedRoom = room.copy(
                    historyComplete = isComplete,
                    messageStats = com.ethora.chat.core.models.MessageStats(
                        firstMessageTimestamp = firstTimestamp,
                        lastMessageTimestamp = lastTimestamp
                    )
                )
                com.ethora.chat.core.store.RoomStore.updateRoom(updatedRoom)
                Log.d(TAG, "✅ Updated room $roomJid: historyComplete=$isComplete")
            } else {
                Log.w(TAG, "⚠️ Room not found for MAM completion: $roomJid")
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing MAM query completion", e)
        }
    }
    
    /**
     * Parse and handle get chat rooms IQ
     * Matches web: onGetChatRooms in stanzaHandlers.ts
     */
    private fun parseAndHandleGetChatRooms(xml: String) {
        try {
            // Extract query element
            val queryStart = xml.indexOf("<query")
            if (queryStart == -1) return
            
            // Find all <item> elements in query
            val items = mutableListOf<Map<String, String>>()
            var searchStart = queryStart
            
            while (true) {
                val itemStart = xml.indexOf("<item", searchStart)
                if (itemStart == -1) break
                
                val itemEnd = xml.indexOf("/>", itemStart)
                if (itemEnd == -1) break
                
                val itemXml = xml.substring(itemStart, itemEnd + 2)
                val jid = extractAttribute(itemXml, "jid") ?: ""
                val name = extractAttribute(itemXml, "name") ?: ""
                val usersCnt = extractAttribute(itemXml, "users_cnt") ?: "0"
                val roomBg = extractAttribute(itemXml, "room_background")
                val roomThumbnail = extractAttribute(itemXml, "room_thumbnail")
                
                if (jid.isNotEmpty()) {
                    items.add(mapOf(
                        "jid" to jid,
                        "name" to name,
                        "users_cnt" to usersCnt,
                        "room_background" to (roomBg ?: ""),
                        "room_thumbnail" to (roomThumbnail ?: "")
                    ))
                }
                
                searchStart = itemEnd + 2
            }
            
            Log.d(TAG, "📋 Received ${items.size} chat rooms from IQ")
            // TODO: Add rooms to RoomStore
            // For now, rooms are loaded from API, so this might be redundant
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing get chat rooms IQ", e)
        }
    }
    
    /**
     * Parse and handle last message archive IQ
     * Matches web: onGetLastMessageArchive in stanzaHandlers.ts
     */
    private fun parseAndHandleLastMessageArchive(xml: String) {
        try {
            val from = extractAttribute(xml, "from") ?: return
            val finStart = xml.indexOf("<fin")
            if (finStart == -1) return
            
            val finEnd = xml.indexOf(">", finStart)
            val finXml = xml.substring(finStart, finEnd + 1)
            
            val complete = extractAttribute(finXml, "complete") ?: "false"
            val isComplete = complete == "true"
            
            // Extract set element
            val setStart = xml.indexOf("<set")
            if (setStart != -1) {
                val setEnd = xml.indexOf("</set>", setStart)
                if (setEnd != -1) {
                    val setXml = xml.substring(setStart, setEnd + "</set>".length)
                    val first = extractElementText(setXml, "first") ?: ""
                    val last = extractElementText(setXml, "last") ?: ""
                    
                    val firstTimestamp = first.toLongOrNull() ?: 0L
                    val lastTimestamp = last.toLongOrNull() ?: 0L
                    
                    Log.d(TAG, "📚 Last message archive for $from: complete=$isComplete, first=$firstTimestamp, last=$lastTimestamp")
                    // TODO: Update room messageStats in RoomStore
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing last message archive IQ", e)
        }
    }
    
    /**
     * Parse and handle message error stanza
     * Matches web: onMessageError in stanzaHandlers.ts
     */
    private fun parseAndHandleMessageError(xml: String) {
        try {
            val from = extractAttribute(xml, "from") ?: return
            val roomJid = from.split("/").firstOrNull() ?: return
            val id = extractAttribute(xml, "id").orEmpty()
            val error = MessageErrorXml.parse(xml)
            if (id.isNotEmpty() && error != null) {
                // D1: mod_message_dedup dropped a resent copy, the server already has it.
                if (error.condition == "conflict" &&
                    com.ethora.chat.core.store.MessageStore.confirmDelivered(roomJid, id)
                ) {
                    SendWatchdog.forget(id)
                    com.ethora.chat.core.store.LogStore.info(TAG, "message_error duplicate_confirmed id=$id room=$roomJid")
                    return
                }
                // Any other rejection of a send we are waiting on fails it at once.
                SendWatchdog.entry(id)?.let { entry ->
                    if (error.condition != "conflict") {
                        failSend(entry, SendWatchdog.rejectionReason(error.condition, error.text))
                        return
                    }
                }
            }
            
            // Check for "not-authorized" or "forbidden" errors
            val hasNotAuthorized = xml.contains("not-authorized") || xml.contains("not_authorized")
            val hasForbidden = xml.contains("forbidden")
            
            if (hasNotAuthorized || hasForbidden) {
                Log.w(TAG, "⚠️ Message error for room $roomJid: not authorized or forbidden")
                // TODO: Send presence to room and retry queued messages
                // For now, just log it
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing message error stanza", e)
        }
    }
    
    /**
     * Server-driven membership change (web onRoomMembershipChange): a
     * `<message>` whose muc#user item carries a jid. Invites are not changes.
     */
    private fun parseAndHandleMembershipChange(rawXml: String) {
        try {
            val inner = unwrapMucSubInnerMessage(rawXml)
            if (inner.contains("<invite")) return
            val roomJid = extractAttribute(inner, "from")?.substringBefore('/').orEmpty()
            if (roomJid.isEmpty()) return
            val itemTag = Regex("<item\\b[^>]*>").find(inner)?.value ?: return
            val memberJid = extractAttribute(itemTag, "jid").orEmpty()
            if (memberJid.isEmpty()) return
            val affiliation = extractAttribute(itemTag, "affiliation").orEmpty()
            val room = com.ethora.chat.core.store.RoomStore.getRoomByJid(roomJid) ?: return
            com.ethora.chat.core.store.RoomMembership.afterMembershipMessage(
                room,
                memberJid.substringBefore('@'),
                memberJid,
                affiliation
            )?.let { com.ethora.chat.core.store.RoomStore.updateRoom(it) }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing membership change", e)
        }
    }

    /** Invite to a MUC (web inviteRoomRequest). `xmppUsername` is `appId_userId`. */
    fun sendInvite(roomJid: String, xmppUsername: String): Boolean =
        sendRaw(
            RoomStanzas.invite(
                roomJid,
                xmppUsername,
                host,
                "invite-rooms:${System.currentTimeMillis()}"
            )
        )

    /** Leave a MUC for this session (web leaveTheRoom). */
    fun sendLeavePresence(roomJid: String): Boolean =
        sendRaw(RoomStanzas.leavePresence(roomJid, resolveOccupantNick()))

    /**
     * Chat invite (web onChatInvite): a placeholder room so the invite shows
     * at once, our join to the MUC, and the real room list from REST.
     */
    private fun handleInviteRoom(chatId: String) {
        val local = chatId.substringBefore('@')
        if (local.isEmpty()) return
        if (com.ethora.chat.core.store.RoomStore.getRoomByJid(chatId) == null) {
            com.ethora.chat.core.store.RoomStore.addRoom(
                com.ethora.chat.core.models.Room(id = local, jid = chatId, name = local, title = local)
            )
        }
        scope.launch {
            try {
                sendPresenceInRoom(chatId)
                com.ethora.chat.core.store.RoomStore.setRooms(
                    com.ethora.chat.core.networking.RoomsAPIHelper.getRooms()
                )
            } catch (e: Exception) {
                Log.w(TAG, "Invited room refresh failed: $chatId", e)
            }
        }
    }

    /**
     * Parse and handle chat invite stanza
     * Matches web: onChatInvite in stanzaHandlers.ts
     */
    private fun parseAndHandleChatInvite(xml: String) {
        try {
            val from = extractAttribute(xml, "from") ?: return
            val chatId = from.split("/").firstOrNull() ?: return
            
            // Check if room already exists
            val existingRoom = com.ethora.chat.core.store.RoomStore.getRoomByJid(chatId)
            if (existingRoom != null) {
                Log.d(TAG, "📥 Chat invite received but room already exists: $chatId")
                return
            }
            
            // Extract invite element
            val inviteStart = xml.indexOf("<invite")
            if (inviteStart == -1) return
            
            Log.d(TAG, "📥 Chat invite received for: $chatId")
            handleInviteRoom(chatId)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing chat invite stanza", e)
        }
    }
    
    /**
     * Parse and handle reaction history from MAM.
     * Matches web: onReactionHistory in stanzaHandlers.ts. A reaction whose
     * target is not loaded yet is kept by MessageStore until the target arrives.
     */
    private fun parseAndHandleReactionHistory(xml: String) {
        try {
            val parsed = ReactionStanza.parse(xml) ?: return
            Log.d(TAG, "😀 Reaction history received: target=${parsed.targetId}, from=${parsed.from}, reactions=${parsed.emoji}")
            applyReactionStanza(parsed)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error parsing reaction history", e)
        }
    }
    
    /**
     * Escape XML special characters
     */
    private fun escapeXml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }
    
    /**
     * Send general presence (available)
     */
    suspend fun sendGeneralPresence(): Boolean {
        if (!isAuthenticated) {
            Log.e(TAG, "Cannot send general presence: not authenticated")
            return false
        }
        
        val presence = """<presence/>"""
        sendRaw(presence)
        return true
    }
    
    /**
     * Send presence in room
     */
    suspend fun sendPresenceInRoom(roomJid: String): Boolean {
        if (!isAuthenticated) {
            Log.e(TAG, "Cannot send presence: not authenticated")
            return false
        }
        
        // Ensure room JID has @conference domain
        val fixedRoomJid = if (roomJid.contains("@")) {
            roomJid
        } else {
            "$roomJid@$conference"
        }
        
        // Get current user's local part (username without domain)
        val currentUser = com.ethora.chat.core.store.UserStore.currentUser.value
        val localPart = resolveOccupantNick()
        
        // Get full JID for from attribute
        val fromJid = resolveBareJid(currentUser?.userJID)
            ?: resolveBareJid(currentUser?.xmppUsername)
            ?: resolveBareJid(username)
            ?: ""
        
        val presence = """<presence from="$fromJid" to="$fixedRoomJid/$localPart" id="presenceInRoom"><x xmlns="http://jabber.org/protocol/muc"><history maxstanzas="${joinHistoryStanzas.coerceAtLeast(0)}"/></x></presence>"""
        return sendRaw(presence)
    }
    
    /**
     * Get rooms
     * Matches web: getRooms.xmpp.ts
     */
    suspend fun getRooms(): Boolean {
        if (!isAuthenticated) {
            Log.e(TAG, "Cannot get rooms: not authenticated")
            return false
        }
        
        val currentUser = com.ethora.chat.core.store.UserStore.currentUser.value
        val fromJid = resolveBareJid(currentUser?.userJID)
            ?: resolveBareJid(currentUser?.xmppUsername)
            ?: resolveBareJid(username)
            ?: ""
        
        val iq = """<iq type="get" from="$fromJid" id="getUserRooms"><query xmlns="ns:getrooms"/></iq>"""
        sendRaw(iq)
        Log.d(TAG, "📤 Sent getRooms IQ")
        return true
    }
    
    /**
     * Get last message archive
     * Matches web: getLastMessageArchive.xmpp.ts
     */
    suspend fun getLastMessageArchive(roomJid: String): Boolean {
        if (!isAuthenticated) {
            Log.e(TAG, "Cannot get last message archive: not authenticated")
            return false
        }
        
        // Ensure room JID has @conference domain
        val fixedRoomJid = if (roomJid.contains("@")) {
            roomJid
        } else {
            "$roomJid@$conference"
        }
        
        val iq = """<iq type="set" to="$fixedRoomJid" id="GetArchive"><query xmlns="urn:xmpp:mam:2"><set xmlns="http://jabber.org/protocol/rsm"><max>1</max><before></before></set></query></iq>"""
        sendRaw(iq)
        Log.d(TAG, "📤 Sent getLastMessageArchive IQ for $fixedRoomJid")
        return true
    }
    
    /**
     * Send ping
     * Matches web: sendPing.xmpp.ts
     */
    suspend fun sendPing(customId: String? = null): String? {
        if (!isAuthenticated) {
            Log.e(TAG, "Cannot send ping: not authenticated")
            return null
        }
        
        val pingId = customId ?: "ping-${System.currentTimeMillis()}-${(0..9999).random()}"
        val pingStanza = """<iq type="get" to="$host" id="$pingId"><ping xmlns="urn:xmpp:ping"/></iq>"""
        sendRaw(pingStanza)
        Log.d(TAG, "🏓 Sent ping (ID: $pingId)")
        return pingId
    }
    
    /**
     * Disconnect
     */
    /**
     * Subscribe to room messages via MUC-SUB (urn:xmpp:mucsub:0).
     * Matches RN: subscribeToRoomMessages.xmpp.ts
     */
    suspend fun subscribeToRoomMessages(roomJid: String): Boolean {
        if (!isAuthenticated) {
            Log.e(TAG, "Cannot subscribe to room: not authenticated")
            return false
        }

        val fixedRoomJid = if (roomJid.contains("@")) roomJid
            else "$roomJid@$conference"

        val nick = username.split("@").firstOrNull() ?: username
        val id = "newSubscription:${System.currentTimeMillis()}"

        val stanza = """<iq to="$fixedRoomJid" type="set" id="$id"><subscribe xmlns="urn:xmpp:mucsub:0" nick="$nick"><event node="urn:xmpp:mucsub:nodes:messages"/></subscribe></iq>"""

        return suspendCancellableCoroutine { cont ->
            val collector: (XMPPStanza) -> Unit = { stanzaResp ->
                if (stanzaResp.id == id) {
                    if (stanzaResp.type == "result") {
                        cont.resume(true) {}
                    } else {
                        cont.resume(false) {}
                    }
                }
            }

            registerMAMCollector(id, collector)

            scope.launch {
                delay(5000)
                if (cont.isActive) {
                    unregisterMAMCollector(id)
                    cont.resume(false) {}
                }
            }

            sendRaw(stanza)
            Log.d(TAG, "📋 Sent MUC-SUB subscribe for $fixedRoomJid (id=$id)")
        }.also {
            unregisterMAMCollector(id)
        }
    }

    /** Re-mint credentials after a SASL failure, then open a fresh socket with them. */
    private suspend fun recoverFromSaslFailure() {
        val provider = credentialsProvider ?: return
        val fresh = try {
            provider()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            // Not a refusal: the session may be fine once the API answers again.
            Log.w(TAG, "Credential refresh could not be done: ${e.message}")
            if (!disconnectRequested) onAuthRecoveryUnavailable?.invoke() ?: reportAuthRecoveryExhausted()
            return
        }
        if (disconnectRequested) return
        if (fresh == null || SessionLoss.recoveryFailed(password, fresh.second) || fresh.first.isBlank()) {
            reportAuthRecoveryExhausted()
            return
        }
        username = fresh.first
        password = fresh.second

        val stale = webSocket
        webSocket = null
        isConnected = false
        isAuthenticated = false
        authState = AuthState.NOT_STARTED
        try {
            stale?.close(1000, "Re-authenticating")
        } catch (_: Throwable) {
        }
        connect()
    }

    private fun reportAuthRecoveryExhausted() {
        val handler = onAuthRecoveryExhausted
        if (handler != null) handler()
        else clientWrapper?.let { client -> delegate?.onStatusChanged(client, ConnectionStatus.ERROR) }
    }

    fun disconnect() {
        Log.d(TAG, "🔌 Disconnecting WebSocket...")
        disconnectRequested = true
        E2eeRuntime.stop()
        webSocket?.close(1000, "Normal closure")
        isConnected = false
        isAuthenticated = false
        authState = AuthState.NOT_STARTED
    }
    
    fun isFullyConnected(): Boolean {
        return isConnected && isAuthenticated
    }
}
