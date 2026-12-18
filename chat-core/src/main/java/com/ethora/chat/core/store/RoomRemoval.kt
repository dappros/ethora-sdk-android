package com.ethora.chat.core.store

import android.util.Log
import com.ethora.chat.core.networking.RoomsAPIHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * Drops rooms the user no longer belongs to (web `onRoomKicked`, `roomJoinRefused`).
 * `/v1/chats/my` stays the authority: a failed refresh never restores a removed room.
 */
object RoomRemoval {
    private const val TAG = "RoomRemoval"
    private const val JOIN_REFUSED_CHECK_INTERVAL_MS = 60_000L

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val lastJoinCheck = ConcurrentHashMap<String, Long>()
    private val joinCheckInFlight = ConcurrentHashMap.newKeySet<String>()

    private val _removed = MutableSharedFlow<String>(extraBufferCapacity = 8)

    /** Bare JIDs of rooms removed locally; an open chat screen for one of them closes. */
    val removed: SharedFlow<String> = _removed.asSharedFlow()

    /** Kick, ban or destroy: drop the room, then refresh the list without joining anything. */
    fun onForcedExit(roomJid: String) {
        if (RoomStore.getRoomByJid(roomJid) == null) return
        removeLocally(roomJid)
        scope.launch {
            try {
                val fresh = RoomsAPIHelper.getRooms().filterNot { it.jid.equals(roomJid, ignoreCase = true) }
                fresh.forEach { RoomStore.addRoom(it) }
            } catch (e: Exception) {
                Log.w(TAG, "Room list refresh after forced exit failed", e)
            }
        }
    }

    /**
     * A join answered `forbidden`: maybe we were removed while offline. One check per room per
     * minute; the room goes only when `/chats/my` answers and no longer lists it.
     */
    fun onJoinRefused(roomJid: String, now: Long = System.currentTimeMillis()) {
        if (RoomStore.getRoomByJid(roomJid) == null) return
        if (UserStore.token.value.isNullOrBlank()) return
        val last = lastJoinCheck[roomJid]
        if (last != null && now - last < JOIN_REFUSED_CHECK_INTERVAL_MS) return
        if (!joinCheckInFlight.add(roomJid)) return
        lastJoinCheck[roomJid] = now
        scope.launch {
            try {
                val local = roomJid.substringBefore('@').lowercase()
                val listed = RoomsAPIHelper.getRooms().any { it.jid.substringBefore('@').lowercase() == local }
                if (!listed) removeLocally(roomJid)
            } catch (e: Exception) {
                Log.w(TAG, "Membership check after refused join failed", e)
            } finally {
                joinCheckInFlight.remove(roomJid)
            }
        }
    }

    /** A room left the list for another reason (blocking): an open chat screen for it closes. */
    fun notifyRemoved(roomJid: String) {
        _removed.tryEmit(roomJid)
    }

    private fun removeLocally(roomJid: String) {
        val room = RoomStore.getRoomByJid(roomJid) ?: return
        RoomStore.removeRoom(room.jid)
        _removed.tryEmit(room.jid)
    }
}
