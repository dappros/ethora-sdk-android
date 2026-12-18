package com.ethora.chat.core.xmpp

import java.util.concurrent.ConcurrentHashMap

/**
 * Text sends that await their server echo (RN `useSendMessage` + `outboundQueue`, D2/D3).
 * While the server is still processing a send it is resent with the same id every 10 s
 * (server dedup answers `<conflict/>`, which counts as delivered) instead of being failed;
 * it fails only without a live connection (after one extension) or after 60 s.
 */
object SendWatchdog {
    const val PENDING_WATCHDOG_MS = 10_000L
    const val AWAITING_ECHO_MAX_AGE_MS = 60_000L

    const val FAIL_NO_CONNECTION = "Send failed: no live connection"
    const val FAIL_TIMEOUT = "Send timed out: no answer to resends"

    data class Entry(
        val id: String,
        val roomJid: String,
        val stanza: String,
        val sentAt: Long,
        val extendedOffline: Boolean = false
    )

    sealed interface Action {
        /** Echo arrived (or the row is gone): forget it. */
        object Drop : Action
        object Resend : Action
        /** Offline for the first time: wait one more window. */
        object Extend : Action
        data class Fail(val reason: String, val reconnect: Boolean) : Action
    }

    private val awaiting = ConcurrentHashMap<String, Entry>()

    fun track(entry: Entry) {
        awaiting[entry.id] = entry
    }

    fun entry(id: String): Entry? = awaiting[id]

    fun update(entry: Entry) {
        awaiting.computeIfPresent(entry.id) { _, _ -> entry }
    }

    fun forget(id: String) {
        awaiting.remove(id)
    }

    fun isAwaiting(id: String): Boolean = awaiting.containsKey(id)

    /** D3: a busy server answering our sends slowly must not be mistaken for a dead stream. */
    fun hasAwaiting(now: Long = System.currentTimeMillis()): Boolean {
        awaiting.entries.removeIf { now - it.value.sentAt > AWAITING_ECHO_MAX_AGE_MS }
        return awaiting.isNotEmpty()
    }

    fun clear() = awaiting.clear()

    /** One watchdog tick for [entry]. */
    fun decide(entry: Entry, now: Long, online: Boolean, stillPending: Boolean): Action = when {
        !stillPending -> Action.Drop
        !online && !entry.extendedOffline -> Action.Extend
        !online -> Action.Fail(FAIL_NO_CONNECTION, reconnect = false)
        now - entry.sentAt >= AWAITING_ECHO_MAX_AGE_MS -> Action.Fail(FAIL_TIMEOUT, reconnect = true)
        else -> Action.Resend
    }

    /** `Server rejected the message: <condition>( (<text>))` for a non-conflict message error. */
    fun rejectionReason(condition: String?, text: String?): String {
        val base = "Server rejected the message: ${condition?.takeIf { it.isNotBlank() } ?: "unknown"}"
        return if (text.isNullOrBlank()) base else "$base ($text)"
    }
}

/** The `<error>` of a `<message type="error">`: first stanza-error condition and its text. */
internal object MessageErrorXml {
    data class StanzaError(val condition: String?, val text: String?)

    private val ERROR = Regex("<error\\b[^>]*>(.*?)</error>", RegexOption.DOT_MATCHES_ALL)
    private val CHILD = Regex("<([A-Za-z][\\w-]*)\\b[^>]*xmlns=['\"]urn:ietf:params:xml:ns:xmpp-stanzas['\"][^>]*?(?:/>|>(.*?)</\\1>)", RegexOption.DOT_MATCHES_ALL)

    fun parse(xml: String): StanzaError? {
        val inner = ERROR.find(xml)?.groupValues?.get(1) ?: return null
        var condition: String? = null
        var text: String? = null
        for (m in CHILD.findAll(inner)) {
            val name = m.groupValues[1]
            if (name == "text") text = m.groupValues[2].trim().ifEmpty { null }
            else if (condition == null) condition = name
        }
        return StanzaError(condition, text)
    }
}
