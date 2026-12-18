package com.ethora.chat.core.call

import com.ethora.chat.core.config.VideoCallsConfig
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomType
import com.ethora.chat.core.networking.CallsAPIHelper
import com.ethora.chat.core.store.MessageStore
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.core.xmpp.XMPPClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Outgoing and call-control actions. Port of the dial and hang-up logic in web
 * `ChatHeader.placeCall` and `VideoCallOverlay.terminateCall`.
 *
 * The UI calls these and observes [CallStore]. The LiveKit media session is
 * not here: the UI connects with [CallState.token] once the phase is
 * CONNECTING or IN_CALL.
 */
object CallService {
    /** Web `CALL_NO_ANSWER_MESSAGE`: the overlay shows it as the status, not as a failure. */
    const val NO_ANSWER_MESSAGE = "No answer"

    /** Poll step of the ring timers; deadlines can move when the server sends `expiresAt`. */
    private const val TIMER_STEP_MS = 1_000L

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    /**
     * Whether a call can start in [room] (web `canCall` and `isRoomAllowed`): calls enabled,
     * a LiveKit URL configured and a room type that is allowed. The URL stays required for now
     * (same rule as the web and React Native SDKs) because group calls run on LiveKit, even
     * though a peer to peer 1:1 call itself does not use it. Public rooms never call.
     */
    fun canCall(room: Room?, config: VideoCallsConfig?): Boolean {
        if (room == null || config == null || !config.enabled) return false
        if (config.livekitUrl.isBlank()) return false
        val allowed = config.allowedRoomTypes.map { it.lowercase() }
        return when (room.type) {
            RoomType.PRIVATE -> "private" in allowed
            RoomType.GROUP -> "group" in allowed
            else -> false
        }
    }

    /** Audio calls are a separate opt-in on top of [canCall]. */
    fun canPlaceAudioCall(room: Room?, config: VideoCallsConfig?): Boolean =
        canCall(room, config) && config?.enableAudioCalls == true

    /**
     * Starts an outgoing call. Returns false when no call can start (not
     * allowed, a call is already active, or the room has no bare name).
     */
    fun placeCall(
        room: Room,
        kind: CallKind,
        client: XMPPClient?,
        config: VideoCallsConfig?
    ): Boolean {
        if (!canCall(room, config)) return false
        if (CallStore.snapshot().phase != CallPhase.IDLE) return false
        val chatName = room.jid.substringBefore("@")
        if (chatName.isBlank()) return false

        val selfLocal = selfXmppUsername().substringBefore("@")
        val isGroupRoom = room.type != RoomType.PRIVATE
        val peer = if (isGroupRoom) null else room.members.orEmpty().firstOrNull { member ->
            val local = member.xmppUsername.orEmpty().substringBefore("@")
            local.isNotEmpty() && local != selfLocal
        }
        val peerXmpp = peer?.xmppUsername?.takeIf { it.isNotBlank() }

        // Never show the server placeholder titles on the dial screen.
        val rawTitle = room.name.trim()
        val isBadTitle = rawTitle.isEmpty() ||
            rawTitle.lowercase() in setOf("deleted", "deleted user", "unknown", "null")
        val peerDisplay = peer?.let {
            listOf(it.firstName.orEmpty(), it.lastName.orEmpty())
                .joinToString(" ")
                .trim()
                .ifEmpty { it.name.orEmpty() }
        }.orEmpty()
        val dialName = (if (isBadTitle) peerDisplay else rawTitle)
            .ifEmpty { peerDisplay }
            .ifEmpty { chatName }

        CallStore.startOutgoingCall(
            roomJid = room.jid,
            roomName = CallStanzas.sanitizeCallName(dialName).takeIf { it.isNotEmpty() },
            roomBareName = chatName,
            kind = kind,
            peerXmppUsername = peerXmpp
        )
        scheduleNoAnswerTimeout(CallStore.snapshot().startedAt)

        // The server's call-token drops `kind`, so tell the peer directly first.
        // Direct chat is fast and normally lands before the relayed call-token.
        if (peerXmpp != null && client != null) {
            sendDirect(
                client = client,
                peer = peerXmpp,
                idPrefix = "call-invite",
                dataXml = CallStanzas.inviteData(kind, chatName, callId = null)
            )
        }

        // Own scope: the request must finish even if the caller's UI goes away.
        val startedAt = CallStore.snapshot().startedAt
        scope.launch {
            try {
                val result = CallsAPIHelper.createChatCall(chatName, kind)
                applyCreateResult(startedAt, result, chatName, peerXmpp, client)
            } catch (e: Exception) {
                CallStore.setCallError(e.message ?: "Failed to create call")
            }
        }
        return true
    }

    /**
     * Records how the server decided to carry the call. A p2p answer that lands after the user
     * already cancelled is cleaned up here: the server has already rung the callee and nothing
     * else knows its callId.
     */
    private fun applyCreateResult(
        startedAt: Long?,
        result: CallCreateResult,
        chatName: String,
        peerXmpp: String?,
        client: XMPPClient?
    ) {
        val stillCurrent = CallStore.setOutgoingRoute(
            startedAt = startedAt,
            callId = result.callId,
            mode = result.mode,
            group = result.group ?: false,
            livekitUrl = result.livekitUrl,
            iceServers = result.iceServers,
            ringExpiresAt = result.expiresAt
        )
        if (!stillCurrent && result.isP2p) {
            reportEnded(result.callId)
            if (peerXmpp != null && client != null) {
                sendDirect(
                    client = client,
                    peer = peerXmpp,
                    idPrefix = "call-state",
                    dataXml = CallStanzas.stateData("cancelled", result.callId, chatName)
                )
            }
        }
    }

    /** Callee accepts the ringing call. The UI then connects with the token (LiveKit) or runs the p2p session. */
    fun acceptIncoming() {
        CallStore.acceptIncomingCall()
        val snap = CallStore.snapshot()
        if (snap.phase == CallPhase.CONNECTING) HandledCalls.mark(snap.callId, snap.roomBareName)
    }

    /** Callee declines: the caller is told, and the local ring is dismissed. */
    fun declineIncoming(client: XMPPClient?) {
        val snap = CallStore.snapshot()
        sendStateSignal(client, "declined", snap)
        // p2p has no LiveKit webhook, and a 1:1 LiveKit decline from a push may have no live
        // socket: the REST decline tears the call down and tells the caller. Groups never decline.
        if (!snap.isGroup) CallsAPIHelper.reportCallState(CallsAPIHelper.CallStateReport.DECLINE, snap.callId)
        HandledCalls.mark(snap.callId, snap.roomBareName)
        CallStore.reset()
    }

    /**
     * Ends the active call from this side. A dial that has not been answered
     * is "cancelled", a connected call is "ended". Writes the local call-log row
     * and tells the peer so their UI dismisses.
     */
    fun hangUp(client: XMPPClient?, selfUsername: String = selfXmppUsername()) {
        val snap = CallStore.snapshot()
        if (snap.phase == CallPhase.IDLE) return
        val state = if (snap.phase == CallPhase.REQUESTING) "cancelled" else "ended"
        writeLocalLog(snap, selfUsername)
        HandledCalls.mark(snap.callId, snap.roomBareName)
        sendStateSignal(client, state, snap)
        if (snap.isP2p) reportEnded(snap.callId)
        CallStore.reset()
    }

    /** The call connected (LiveKit joined, or the p2p media is flowing). */
    fun markConnected() {
        val snap = CallStore.snapshot()
        CallStore.markInCall()
        // A p2p call has no LiveKit webhook: the clients start the server-side call timer.
        if (snap.isP2p) CallsAPIHelper.reportCallState(CallsAPIHelper.CallStateReport.CONNECTED, snap.callId)
    }

    /** Joining the call failed (or a fatal session error). */
    fun reportError(message: String) {
        val snap = CallStore.snapshot()
        if (snap.isP2p) reportEnded(snap.callId)
        CallStore.setCallError(message)
    }

    /** Dismiss an error card and return to idle. */
    fun dismissError() {
        CallStore.reset()
    }

    // ---- Helpers -------------------------------------------------------------

    /** The server-side end of a p2p call (idempotent there, so both sides may send it). */
    private fun reportEnded(callId: String?) {
        CallsAPIHelper.reportCallState(CallsAPIHelper.CallStateReport.END, callId)
    }

    /**
     * Caller: at the result deadline (ring end + 5 s) a dial still unanswered shows "No answer".
     * No `cancelled` is sent: the server publishes the missed outcome itself (DPP-890).
     */
    private fun scheduleNoAnswerTimeout(startedAt: Long?) {
        if (startedAt == null) return
        scope.launch {
            while (true) {
                val snap = CallStore.snapshot()
                if (snap.phase != CallPhase.REQUESTING || snap.direction != CallDirection.OUTGOING ||
                    snap.startedAt != startedAt
                ) return@launch
                val now = System.currentTimeMillis()
                val deadline = CallTiming.outgoingResultDeadline(snap.ringExpiresAt, startedAt)
                if (now >= deadline) {
                    CallStore.setCallError(NO_ANSWER_MESSAGE)
                    return@launch
                }
                delay(minOf(deadline - now, TIMER_STEP_MS))
            }
        }
    }

    /**
     * Callee: the ring ends at `answerUntil`. Ends locally without signalling the caller (the
     * server owns the missed outcome) and remembers the call so a replay never rings again.
     */
    fun armIncomingRingTimer() {
        val ring = CallStore.snapshot()
        if (ring.phase != CallPhase.RINGING_INCOMING) return
        // The window is measured from the ring's own start, so a store clock and the wall clock never mix.
        val armedAt = System.currentTimeMillis()
        val ringStart = ring.startedAt ?: armedAt
        scope.launch {
            while (true) {
                val snap = CallStore.snapshot()
                if (snap.phase != CallPhase.RINGING_INCOMING || snap.callId != ring.callId ||
                    snap.startedAt != ring.startedAt
                ) return@launch
                val until = snap.answerUntil ?: return@launch
                val left = (armedAt + (until - ringStart)) - System.currentTimeMillis()
                if (left <= 0) {
                    HandledCalls.mark(snap.callId, snap.roomBareName)
                    CallStore.reset()
                    return@launch
                }
                delay(minOf(left, TIMER_STEP_MS))
            }
        }
    }

    private fun sendStateSignal(client: XMPPClient?, state: String, snap: CallState) {
        val peer = snap.peerXmppUsername?.takeIf { it.isNotBlank() } ?: return
        if (client == null) return
        val room = snap.roomBareName?.takeIf { it.isNotBlank() }
            ?: snap.roomJid.orEmpty().substringBefore("@")
        sendDirect(
            client = client,
            peer = peer,
            idPrefix = "call-state",
            dataXml = CallStanzas.stateData(state, snap.callId, room)
        )
    }

    private fun sendDirect(client: XMPPClient, peer: String, idPrefix: String, dataXml: String) {
        // Best-effort: a dropped signal only delays the peer's UI update.
        val to = CallStanzas.peerJid(peer, client.xmppHost())
        val id = "$idPrefix-${System.currentTimeMillis()}"
        client.sendCallSignal(CallStanzas.directMessage(to, id, dataXml))
    }

    /**
     * Local call-log row, written before the state is reset. It is deduplicated
     * by callId against the server's copy, so both collapse into one row.
     */
    private fun writeLocalLog(snap: CallState, selfXmppUsername: String) {
        val roomJid = snap.roomJid ?: return
        if (snap.callId.isNullOrBlank() && snap.connectedAt == null) return
        val durationMs = snap.connectedAt?.let { (System.currentTimeMillis() - it).coerceAtLeast(0L) } ?: 0L
        val log = CallLogs.buildLocal(
            callId = snap.callId.orEmpty(),
            direction = snap.direction ?: CallDirection.OUTGOING,
            durationMs = durationMs,
            roomJid = roomJid,
            selfXmppUsername = selfXmppUsername
        )
        MessageStore.addMessage(roomJid, log)
    }

    private fun selfXmppUsername(): String = UserStore.currentUser.value?.xmppUsername.orEmpty()
}
