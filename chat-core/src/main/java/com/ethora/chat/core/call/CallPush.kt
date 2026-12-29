package com.ethora.chat.core.call

import com.ethora.chat.core.store.ChatToasts

/**
 * Recognise and parse an incoming-call push notification (web `helpers/callPush.ts`).
 *
 * Calls normally ring through a live XMPP `call-token` stanza, which only arrives while the
 * socket is up. When the app is backgrounded the backend also delivers the call over push, in
 * the same `data` format as message pushes. The host app's messaging service passes that data
 * to [CallSignaling.ringFromPush]. A p2p call carries an EMPTY `callToken` and `mode=p2p`.
 */
data class ParsedCallPush(
    val callId: String?,
    /** LiveKit token, if the push carried one. Empty for a p2p call. */
    val token: String?,
    val kind: CallKind,
    /** Bare room name (JID localpart) the call belongs to. */
    val roomBareName: String?,
    /** Raw room reference from the payload (full JID or bare name). */
    val roomRef: String?,
    /** Display name for the ring screen (caller), already sanitised. */
    val callerName: String,
    /** Caller's xmpp localpart, when provided. */
    val callerXmppUsername: String?,
    /** The call is for a group room (always LiveKit). */
    val isGroup: Boolean,
    /** `p2p` or `livekit` (default, also for pushes that predate the field). */
    val mode: String,
    /** Server ring deadline (epoch ms), when the push carried one. */
    val expiresAt: Long? = null,
    /** Server answer deadline (epoch ms), when the push carried one. */
    val answerUntil: Long? = null
) {
    val isP2p: Boolean get() = mode == CallStanzas.MODE_P2P
}

object CallPush {
    private val CALL_MARKERS = setOf("call", "incoming-call", "call-token", "call-invite")

    private fun pick(data: Map<String, String?>, keys: List<String>): String {
        for (key in keys) {
            val value = data[key]?.trim()
            if (!value.isNullOrEmpty()) return value
        }
        return ""
    }

    /**
     * True when a push `data` payload represents an incoming call. Matches on an explicit call
     * marker or on a callId paired with a call-specific field, so a normal message push is
     * never misread as a call.
     */
    fun isCallPush(data: Map<String, String?>?): Boolean {
        if (data == null) return false
        val marker = pick(data, listOf("type", "pushType", "category", "messageType", "event")).lowercase()
        if (marker in CALL_MARKERS) return true
        val callId = pick(data, listOf("callId", "callid", "callID"))
        val kind = pick(data, listOf("kind")).lowercase()
        val hasCallField = pick(data, listOf("callToken", "livekitToken")).isNotEmpty() ||
            pick(data, listOf("callKind")).isNotEmpty() ||
            kind == "audio" || kind == "video" ||
            pick(data, listOf("mode")).lowercase() == CallStanzas.MODE_P2P
        return callId.isNotEmpty() && hasCallField
    }

    fun parse(data: Map<String, String?>?): ParsedCallPush {
        val d = data.orEmpty()
        val roomRef = pick(d, listOf("callRoom", "room", "roomJid", "jid", "chatId")).takeIf { it.isNotEmpty() }
        val kindRaw = pick(d, listOf("callKind", "kind")).lowercase()
        val mode = if (pick(d, listOf("mode")).equals(CallStanzas.MODE_P2P, ignoreCase = true)) {
            CallStanzas.MODE_P2P
        } else {
            CallStanzas.MODE_LIVEKIT
        }
        return ParsedCallPush(
            callId = pick(d, listOf("callId", "callid", "callID")).takeIf { it.isNotEmpty() },
            token = pick(d, listOf("callToken", "livekitToken", "token")).takeIf { it.isNotEmpty() },
            // The server default is audio: only an explicit `video` is a video call.
            kind = if (kindRaw == "video") CallKind.VIDEO else CallKind.AUDIO,
            roomBareName = roomRef?.substringBefore("@")?.ifEmpty { roomRef },
            roomRef = roomRef,
            // Push text is untrusted: sanitised, and never a raw chat name.
            callerName = CallStanzas.sanitizeCallName(
                pick(d, listOf("callerName", "callerDisplayName", "senderName", "title"))
            ),
            callerXmppUsername = CallStanzas.sanitizeXmppUsername(
                pick(d, listOf("callerXmppUsername", "callerUsername", "userJid", "senderJid")).substringBefore("@")
            ),
            isGroup = mode == CallStanzas.MODE_LIVEKIT &&
                pick(d, listOf("group", "isGroup")).lowercase().let { it == "true" || it == "1" },
            mode = mode,
            expiresAt = epochMs(pick(d, listOf("expiresAt"))),
            answerUntil = epochMs(pick(d, listOf("answerUntil")))
        )
    }

    private fun epochMs(raw: String): Long? =
        raw.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }?.toLong()

    /**
     * Last moment Answer is offered for a push (web callPush freshness):
     * `expiresAt' = min(expiresAt, jwt.exp)`, `answerUntil' = min(answerUntil, expiresAt' - 5 s)`.
     * Null when the push says nothing about its window (the ring then uses the default 55 s).
     */
    fun answerUntil(parsed: ParsedCallPush, now: Long = System.currentTimeMillis()): Long? {
        val jwtExp = CallStanzas.jwtExpiresAtMs(parsed.token)
        val expires = listOfNotNull(parsed.expiresAt, jwtExp).minOrNull()
        val fromExpires = expires?.let { it - CallTiming.CALL_ANSWER_BUFFER_MS }
        return listOfNotNull(parsed.answerUntil, fromExpires).minOrNull()
    }

    /** Notification key: `callId`, else `room:<bare room>`, else `incoming-call`. */
    fun notificationKey(parsed: ParsedCallPush): String = HandledCalls.key(parsed.callId, parsed.roomBareName)
}

/** Texts of the incoming-call notification, built from a push payload. */
object CallPushText {
    fun title(parsed: ParsedCallPush): String = ChatToasts.tr(incomingTitleKey(parsed.kind, parsed.isGroup))

    /** The caller's name, or a neutral label (never a raw chat name). */
    fun body(parsed: ParsedCallPush): String = parsed.callerName.ifBlank { ChatToasts.tr("call.incomingNeutral") }

    /** Caption key of a ringing call. */
    fun incomingTitleKey(kind: CallKind, isGroup: Boolean): String = when {
        isGroup -> if (kind == CallKind.AUDIO) "call.incomingGroupAudio" else "call.incomingGroupVideo"
        kind == CallKind.AUDIO -> "call.incomingAudio"
        else -> "call.incomingVideo"
    }
}
