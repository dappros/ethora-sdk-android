package com.ethora.chat.core.store

import android.util.Log
import com.ethora.chat.core.networking.RoomManagementAPIHelper
import com.ethora.chat.core.service.LogoutService
import com.ethora.chat.core.xmpp.XMPPClient
import kotlinx.coroutines.CancellationException
import java.util.concurrent.ConcurrentHashMap

/** Leaving a chat and muting it (RN `useLeaveRoom`, `useMuteRoom`), shared by the list and the chat profile. */
object RoomActions {
    private const val TAG = "RoomActions"
    private val leaving = ConcurrentHashMap.newKeySet<String>()

    /**
     * Leaves [roomJid]: the server drops the membership first, then this device leaves the room
     * over XMPP and forgets it. Returns false, with nothing changed, when the host does not allow
     * leaving this room or the server refused. A second call while one runs reports success.
     */
    suspend fun leave(
        roomJid: String,
        client: XMPPClient? = LogoutService.peekXMPPClient(),
        request: suspend (chatName: String) -> Unit = { RoomManagementAPIHelper.leaveRoom(it) }
    ): Boolean {
        if (!leaving.add(roomJid)) return true
        try {
            if (!RoomManagementLogic.canLeaveRoom(roomJid, ChatStore.getConfig()?.defaultRooms)) return false
            try {
                request(roomJid.substringBefore('@'))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Leaving the chat failed", e)
                return false
            }
            client?.leaveRoom(roomJid)
            RoomStore.removeRoom(roomJid)
            RoomRemoval.notifyRemoved(roomJid)
            return true
        } finally {
            leaving.remove(roomJid)
        }
    }

    /** Flips the mute of [roomJid], shown at once and put back when the server refuses. */
    suspend fun toggleMute(roomJid: String): Boolean {
        val room = RoomStore.getRoomByJid(roomJid) ?: return false
        val before = room.muted
        val next = before != true
        RoomStore.updateRoom(room.copy(muted = next))
        return try {
            val chatName = roomJid.substringBefore('@')
            val confirmed = if (next) RoomManagementAPIHelper.muteRoom(chatName) else RoomManagementAPIHelper.unmuteRoom(chatName)
            if (confirmed != null && confirmed != next) setMuted(roomJid, confirmed)
            true
        } catch (e: Exception) {
            setMuted(roomJid, before)
            if (e is CancellationException) throw e
            ChatToasts.showKey("toast.muteFailed", isError = true)
            false
        }
    }

    private fun setMuted(roomJid: String, muted: Boolean?) {
        RoomStore.getRoomByJid(roomJid)?.let { RoomStore.updateRoom(it.copy(muted = muted)) }
    }
}
