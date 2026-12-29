package com.ethora.chat.core.e2ee

import android.util.Log
import com.ethora.chat.core.store.RoomStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async

/**
 * Process-wide E2EE state: the config switch, the live OMEMO manager for the
 * signed-in account, and the room lookup. Everything here is inert unless the
 * host turns encryption on (`ChatConfig.e2ee.enabled`) AND the backend marks
 * the room `e2ee`, so with the flag off the stanza builders and the receive path
 * behave exactly as before.
 */
object E2eeRuntime {
    private const val TAG = "E2eeRuntime"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile private var enabled = false
    @Volatile private var manager: OmemoManager? = null
    @Volatile private var starting: Deferred<OmemoManager?>? = null
    @Volatile private var storeFactory: ((String) -> OmemoStore)? = null

    /** Result of trying to encrypt one outgoing stanza. */
    sealed class Outcome {
        /** The room is not end-to-end encrypted, so nothing was done. */
        object NotEncrypted : Outcome()
        class Encrypted(val stanza: XmlElement) : Outcome()
        class Failed(val reason: String) : Outcome() {
            /** The room's members are unknown, so nothing may be sent, not even in clear. */
            val mustNotSend: Boolean get() = reason.startsWith(RoomRoster.MEMBERS_UNKNOWN)
        }
    }

    private val roster = RoomRoster { roomJid ->
        val api = com.ethora.chat.core.networking.RoomManagementAPIHelper
        val name = roomJid.substringBefore('@')
        fun accounts(members: List<com.ethora.chat.core.models.RoomMember>) =
            members.mapNotNull { it.xmppUsername?.substringBefore('@')?.lowercase()?.takeIf(String::isNotBlank) }
        // The room gives the count as of now, but only the first members of a big room.
        val room = api.getRoomByName(name)
        val first = accounts(room.members.orEmpty()).distinct()
        val total = maxOf(room.usersCnt ?: 0, room.members?.size ?: 0)
        val all = if (RoomRoster.isComplete(first, room.usersCnt ?: Int.MAX_VALUE)) first
        else first + accounts(api.getAllMembers(name))
        RoomRoster.Answer(all, total.takeIf { it > 0 })
    }

    fun setEnabled(value: Boolean) {
        enabled = value
        if (!value) stop()
    }

    fun isEnabled(): Boolean = enabled

    /** Where each account's keys live. Without a store nothing starts and rooms stay plaintext. */
    fun setStoreFactory(factory: ((accountJid: String) -> OmemoStore)?) {
        storeFactory = factory
    }

    /** Called once the XMPP session is bound. Safe on every reconnect: keys are reused, the bundle republished. */
    fun onOnline(transport: OmemoTransport) {
        if (!enabled) return
        val factory = storeFactory ?: run {
            Log.w(TAG, "E2EE is on but no key store is configured; encrypted rooms send in clear")
            return
        }
        starting = scope.async {
            try {
                OmemoManager.create(transport, factory(transport.ownJid), scope).also { manager = it }
            } catch (e: Exception) {
                Log.e(TAG, "OMEMO could not start", e)
                null
            }
        }
    }

    /** The manager once it is usable, waiting out a start that is in flight. */
    suspend fun ready(): OmemoManager? {
        if (!enabled) return null
        manager?.let { return it }
        return starting?.await()
    }

    /** Drops the in-memory manager. Stored keys survive, so a re-login resumes. */
    fun stop() {
        roster.clear()
        manager = null
        starting = null
    }

    /** True when the backend marked this room end-to-end encrypted. */
    fun isE2eeRoom(roomJid: String): Boolean {
        if (!enabled) return false
        return RoomStore.getRoomByJid(roomJid.substringBefore('/'))?.e2ee == true
    }

    /**
     * False while a text for [roomJid] could leak: encryption is on, and the room is absent or only a
     * placeholder, so nobody knows yet whether it is encrypted. A stored room is trusted: the
     * backend sets the flag when the chat is created.
     */
    fun mayDecideForText(roomJid: String): Boolean =
        textRouteKnown(enabled, RoomStore.getRoomByJid(roomJid.substringBefore('/')))

    internal fun textRouteKnown(enabled: Boolean, room: com.ethora.chat.core.models.Room?): Boolean =
        !enabled || (room != null && !room.isPlaceholder)

    /**
     * Whether [message] may be edited. An edit travels in clear, so it is refused next to an
     * encrypted original; a message that went out in clear anyway can still be corrected.
     */
    fun canEditMessage(message: com.ethora.chat.core.models.Message): Boolean =
        message.unencrypted == true || !isE2eeRoom(message.roomJid)

    fun attachmentRoute(roomJid: String, queuedE2ee: Boolean?): AttachmentRoute =
        AttachmentRoute.of(enabled, queuedE2ee, RoomStore.getRoomByJid(roomJid.substringBefore('/')))

    /** The mark an attachment is queued with: null when it is not known whether the room is encrypted. */
    fun knownE2ee(roomJid: String): Boolean? =
        if (!enabled) null
        else RoomStore.getRoomByJid(roomJid.substringBefore('/'))?.takeIf { it.e2eeKnown && !it.isPlaceholder }?.e2ee

    /** The complete recipient list, asked from the server when the room list has only part of it. */
    private suspend fun recipients(roomJid: String, domain: String): List<String> {
        val room = roomJid.substringBefore('/')
        return roster.resolve(
            room,
            memberJids(room, domain).map { it.substringBefore('@') }.distinct(),
            RoomStore.getRoomByJid(room)?.usersCnt ?: 0
        ).map { "$it@$domain".lowercase() }
    }

    /** Bare JIDs of every room member on [domain]: the recipients of an encrypted message. */
    fun memberJids(roomJid: String, domain: String): List<String> {
        val members = RoomStore.getRoomByJid(roomJid.substringBefore('/'))?.members ?: return emptyList()
        return members.mapNotNull { member ->
            val local = member.xmppUsername?.substringBefore('@')?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            "$local@$domain".lowercase()
        }
    }

    /**
     * Encrypts a groupchat stanza for an e2ee room. [content] is what OMEMO
     * protects, [cleartext] rides beside <encrypted> (the <data> element).
     */
    suspend fun encryptGroupStanza(
        roomJid: String,
        domain: String,
        id: String,
        content: List<XmlElement>,
        cleartext: List<XmlElement>
    ): Outcome {
        if (!isE2eeRoom(roomJid)) return Outcome.NotEncrypted
        val manager = ready() ?: return Outcome.Failed("omemo_not_ready")
        val room = roomJid.substringBefore('/')
        return try {
            val stanza = manager.encryptGroupMessage(
                room,
                recipients(room, domain),
                content,
                id,
                cleartext
            )
            Outcome.Encrypted(stanza)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Outcome.Failed(e.message ?: e.javaClass.simpleName)
        }
    }
}
