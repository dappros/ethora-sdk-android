package com.ethora.chat.core.store

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Shared chat links (web `helpers/chatLinkTarget.ts`, F18): an http(s) link with `chatId` or
 * `qrChatId` opens that room in place (jumping to `messageId` / `msgId`) instead of a browser.
 */
object ChatLinks {
    data class Target(val roomJid: String, val messageId: String?)

    private val _open = MutableSharedFlow<Target>(extraBufferCapacity = 4)
    val open: SharedFlow<Target> = _open.asSharedFlow()

    /** Null when [url] is not a chat link (or no conference is known for a bare id). */
    fun parse(url: String, conference: String?): Target? {
        val uri = try { java.net.URI(url.trim()) } catch (e: Exception) { return null }
        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") return null
        val query = uri.rawQuery ?: return null
        val params = query.split('&').mapNotNull { part ->
            val k = part.substringBefore('=')
            val v = java.net.URLDecoder.decode(part.substringAfter('=', ""), "UTF-8")
            if (k.isEmpty()) null else k to v
        }
        fun first(vararg keys: String) = keys.firstNotNullOfOrNull { key -> params.firstOrNull { it.first == key && it.second.isNotBlank() }?.second }
        val id = first("chatId", "qrChatId")?.trim() ?: return null
        val jid = if (id.contains('@')) {
            id.takeIf { it.substringBefore('@').isNotEmpty() && it.substringAfter('@').isNotEmpty() } ?: return null
        } else {
            val conf = conference?.takeIf { it.isNotBlank() } ?: return null
            "$id@$conf"
        }
        return Target(jid, first("messageId", "msgId"))
    }

    /** Opens a tapped link in place when it is a chat link. Returns false for any other URL. */
    fun handle(url: String): Boolean {
        val conference = runCatching { ChatStore.getEffectiveConference() }.getOrNull()
        val target = parse(url, conference) ?: return false
        _open.tryEmit(target)
        return true
    }
}
