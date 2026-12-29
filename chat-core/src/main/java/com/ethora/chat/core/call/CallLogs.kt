package com.ethora.chat.core.call

import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.User
import java.util.Date

/** The facts of one finished call (RN `CallLogMeta`). */
data class CallLogMeta(
    val callId: String,
    val direction: CallDirection,
    val durationMs: Long,
    val missed: Boolean,
    val declined: Boolean = false,
    val kind: CallKind? = null
)

/**
 * Call-log system rows in the chat, Telegram/WhatsApp style:
 *  - "Outgoing call · 12 sec", "Incoming call · 1 min", "No answer", "Missed call".
 *
 * Mirrors web `helpers/callLogMessage.ts`. Log rows are identified by the
 * deterministic id `calllog-<callId>`, so the local entry written when we hang
 * up and the server call-state broadcast collapse into one row.
 *
 * The stored body is canonical English (room previews, cached rows); the chat renders [label],
 * which words the facts in the reader's language.
 */
object CallLogs {
    const val ID_PREFIX = "calllog-"

    /** Server outcome of a call (web `callLog.outcome`). */
    enum class Outcome { MISSED, DECLINED }

    /** declined wins over missed; none when the stanza says neither. */
    internal fun outcomeOf(signal: CallStanzas.Signal.State): Outcome? = when {
        signal.declined -> Outcome.DECLINED
        signal.missed && signal.hasMissedAttr -> Outcome.MISSED
        else -> null
    }

    /** True for a row built by this class (live, archived or local). */
    fun isCallLog(message: Message): Boolean = message.id.startsWith(ID_PREFIX)

    fun body(
        direction: CallDirection,
        durationMs: Long,
        outcome: Outcome? = null,
        missedAttrPresent: Boolean = false
    ): String {
        val safe = durationMs.coerceAtLeast(0L)
        val isOutgoing = direction == CallDirection.OUTGOING
        if (outcome == Outcome.DECLINED) return "Declined"
        val missed = outcome == Outcome.MISSED || (outcome == null && !missedAttrPresent && safe == 0L)
        if (missed) return if (isOutgoing) "No answer" else "Missed call"
        return if (safe > 0) {
            "${if (isOutgoing) "Outgoing" else "Incoming"} call · ${formatDuration(safe)}"
        } else {
            if (isOutgoing) "No answer" else "Missed call"
        }
    }

    private val DURATION = Regex("^(Outgoing|Incoming) call · (?:(\\d+) min)? ?(?:(\\d+) sec)?$")

    /** The facts of a row: its own metadata, else read back from the canonical body (a cached row). */
    fun metaOf(message: Message): CallLogMeta? {
        message.callLog?.let { return it }
        if (!isCallLog(message)) return null
        val callId = message.id.removePrefix(ID_PREFIX)
        return when (message.body) {
            "Declined" -> CallLogMeta(callId, CallDirection.INCOMING, 0L, missed = false, declined = true)
            "No answer" -> CallLogMeta(callId, CallDirection.OUTGOING, 0L, missed = true)
            "Missed call" -> CallLogMeta(callId, CallDirection.INCOMING, 0L, missed = true)
            else -> DURATION.find(message.body)?.let { m ->
                val seconds = (m.groupValues[2].toLongOrNull() ?: 0L) * 60 + (m.groupValues[3].toLongOrNull() ?: 0L)
                val direction = if (m.groupValues[1] == "Outgoing") CallDirection.OUTGOING else CallDirection.INCOMING
                CallLogMeta(callId, direction, seconds * 1000, missed = false)
            }
        }
    }

    /** The row's text in the reader's language (RN `formatCallLogLabel`); the body when it is not a call log. */
    fun label(message: Message, t: (key: String, vars: Map<String, Any>?) -> String): String {
        val log = metaOf(message) ?: return message.body
        if (log.declined) return t("call.declined", null)
        val outgoing = log.direction == CallDirection.OUTGOING
        if (log.missed) return t(if (outgoing) "call.noAnswer" else "call.missed", null)
        val total = kotlin.math.round(log.durationMs.coerceAtLeast(0L) / 1000.0).toLong()
        val minutes = total / 60
        val seconds = total % 60
        val duration = when {
            total < 60 -> t("call.durationSec", mapOf("n" to total))
            seconds == 0L -> t("call.durationMin", mapOf("n" to minutes))
            else -> t("call.durationMinSec", mapOf("m" to minutes, "s" to seconds))
        }
        return "${t(if (outgoing) "call.outgoing" else "call.incoming", null)} · $duration"
    }

    private fun isMissed(durationMs: Long, outcome: Outcome?): Boolean =
        outcome != Outcome.DECLINED && (outcome == Outcome.MISSED || durationMs <= 0L)

    /** "12 sec", "1 min", "1 min 5 sec" (rounded to whole seconds). */
    fun formatDuration(durationMs: Long): String {
        val totalSeconds = kotlin.math.round(durationMs.coerceAtLeast(0L) / 1000.0).toLong()
        if (totalSeconds < 60) return "$totalSeconds sec"
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return if (seconds == 0L) "$minutes min" else "$minutes min $seconds sec"
    }

    /** Log row written on this device when a call ends locally. */
    fun buildLocal(
        callId: String,
        direction: CallDirection,
        durationMs: Long,
        roomJid: String,
        selfXmppUsername: String,
        now: Long = System.currentTimeMillis(),
        kind: CallKind? = null
    ): Message = build(
        callId = callId,
        direction = direction,
        durationMs = durationMs,
        roomJid = roomJid,
        senderXmppUsername = selfXmppUsername,
        now = now,
        kind = kind
    )

    /**
     * Log row for a server call-state broadcast or archive entry. The direction
     * comes from the caller: when the caller is us it was an outgoing call.
     */
    fun buildFromServer(
        callId: String?,
        callerXmppUsername: String?,
        durationMs: Long?,
        roomJid: String,
        selfXmppUsername: String,
        now: Long = System.currentTimeMillis(),
        outcome: Outcome? = null,
        missedAttrPresent: Boolean = false,
        kind: CallKind? = null
    ): Message {
        val callerLocal = callerXmppUsername.orEmpty().substringBefore("@").trim()
        val selfLocal = selfXmppUsername.substringBefore("@").trim()
        val direction = if (callerLocal.isNotEmpty() && callerLocal == selfLocal) {
            CallDirection.OUTGOING
        } else {
            CallDirection.INCOMING
        }
        return build(
            callId = callId.orEmpty(),
            direction = direction,
            durationMs = durationMs ?: 0L,
            roomJid = roomJid,
            senderXmppUsername = selfXmppUsername,
            now = now,
            outcome = outcome,
            missedAttrPresent = missedAttrPresent,
            kind = kind
        )
    }

    private fun build(
        callId: String,
        direction: CallDirection,
        durationMs: Long,
        roomJid: String,
        senderXmppUsername: String,
        now: Long,
        outcome: Outcome? = null,
        missedAttrPresent: Boolean = false,
        kind: CallKind? = null
    ): Message {
        val id = if (callId.isNotBlank()) "$ID_PREFIX$callId" else "$ID_PREFIX$now"
        return Message(
            id = id,
            user = User(id = senderXmppUsername.substringBefore("@")),
            date = Date(now),
            body = body(direction, durationMs, outcome, missedAttrPresent),
            roomJid = roomJid,
            timestamp = now,
            isSystemMessage = "true",
            xmppId = id,
            callLog = CallLogMeta(
                callId = callId,
                direction = direction,
                durationMs = durationMs.coerceAtLeast(0L),
                missed = isMissed(durationMs, outcome),
                declined = outcome == Outcome.DECLINED,
                kind = kind
            )
        )
    }
}
