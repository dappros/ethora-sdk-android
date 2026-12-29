package com.ethora.chat.core.notifications

import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.Moderation
import com.ethora.chat.core.models.Room

/** A live message that may raise an in-app banner. */
data class InAppNotification(
    val message: Message,
    val roomJid: String,
    val senderName: String,
    val at: Long
)

/** When a live message raises an in-app banner (RN `helpers/notificationPolicy.ts`). */
object InAppNotificationPolicy {
    /** `Room@Conference.Host/nick` to `room@conference.host`. */
    fun bareJid(jid: String?): String = jid.orEmpty().substringBefore("/").trim().lowercase()

    /** A banner is for a message in ANOTHER chat that is not muted, while the app is on screen. */
    fun shouldShow(roomJid: String, openRoomJid: String?, appActive: Boolean, muted: Boolean?): Boolean {
        if (!appActive || muted == true) return false
        return openRoomJid.isNullOrBlank() || bareJid(openRoomJid) != bareJid(roomJid)
    }

    fun isMuted(rooms: List<Room>, roomJid: String): Boolean? =
        rooms.firstOrNull { bareJid(it.jid) == bareJid(roomJid) }?.muted
}

/**
 * Carries live messages from the XMPP layer to the banner on screen (RN
 * `messageNotificationManager`): drops empty and repeated messages, and keeps the latest ones
 * for a moment while no screen is listening.
 */
class InAppNotificationQueue(private val clock: () -> Long = System::currentTimeMillis) {
    private val listeners = LinkedHashSet<(InAppNotification) -> Unit>()
    private var pending = listOf<InAppNotification>()
    private val delivered = HashMap<String, Long>()

    /** Registers [listener] and hands it what is still waiting. Returns the unregister function. */
    fun addListener(listener: (InAppNotification) -> Unit): () -> Unit {
        val waiting = synchronized(this) {
            listeners.add(listener)
            val now = clock()
            pending.filter { now - it.at <= PENDING_TTL_MS }.also { pending = emptyList() }
        }
        waiting.forEach(listener)
        return { synchronized(this) { listeners.remove(listener) } }
    }

    /** Returns false when the message was dropped. */
    fun post(message: Message, roomJid: String, senderName: String): Boolean {
        if (message.body.isBlank()) return false
        val now = clock()
        val item = InAppNotification(message, roomJid, senderName, now)
        val targets = synchronized(this) {
            val id = (message.xmppId ?: message.id).trim()
            if (id.isNotEmpty()) {
                val key = "$roomJid:$id"
                val previous = delivered[key]
                if (previous != null && now - previous < DEDUPE_MS) return false
                delivered[key] = now
                if (delivered.size > 500) delivered.entries.removeIf { now - it.value >= DEDUPE_MS }
            }
            if (listeners.isEmpty()) pending = (pending + item).takeLast(MAX_PENDING)
            listeners.toList()
        }
        targets.forEach { it(item) }
        return true
    }

    companion object {
        const val MAX_PENDING = 50
        const val PENDING_TTL_MS = 30_000L
        const val DEDUPE_MS = 5_000L
    }
}

/** The process-wide queue, fed by the XMPP client and shown by `MessageNotificationHost`. */
object InAppNotifications {
    val queue = InAppNotificationQueue()

    /** Called once per live message. The reader's own messages, deleted and withheld ones never show. */
    fun onLiveMessage(message: Message, roomJid: String, isOwn: Boolean) {
        if (isOwn || message.isDeleted == true) return
        if (com.ethora.chat.core.store.BlockedUsers.isBlocked(message.user.xmppUsername ?: message.user.id)) return
        val action = message.moderation?.action
        if (action == Moderation.HIDDEN || action == Moderation.DELETED || action == Moderation.BLUR) return
        if (com.ethora.chat.core.store.ChatStore.getConfig()?.messageNotifications?.enabled != true) return
        val sender = listOfNotNull(message.user.firstName, message.user.lastName)
            .joinToString(" ").trim()
            .ifEmpty { message.user.name.orEmpty().trim() }
            .ifEmpty { com.ethora.chat.core.store.ChatToasts.tr("notification.senderFallback") }
        queue.post(message, roomJid, sender)
    }
}
