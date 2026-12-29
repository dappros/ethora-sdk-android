package com.ethora.chat.core.service

import android.util.Log
import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.store.InitBeforeLoadFlow
import com.ethora.chat.core.store.MessageLoader
import com.ethora.chat.core.store.MessageStore
import com.ethora.chat.core.store.PendingMediaSendQueue
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.ScrollPositionStore
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.core.xmpp.OutboundSendQueue
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Keeps the data of one app apart from another's (RN `ensureScopedChatCache`): when `appId` or
 * `baseUrl` differs from the last run, everything stored is dropped before anybody is resolved.
 */
object ChatDataScope {
    private const val TAG = "ChatDataScope"
    private val mutex = Mutex()
    private var clearedBeforeInit = false

    /** The scope as stored, null when the config names neither. */
    internal fun keyOf(appId: String?, baseUrl: String?): String? =
        if (appId.isNullOrBlank() && baseUrl.isNullOrBlank()) null
        else "${appId.orEmpty().trim()}|${baseUrl.orEmpty().trim().trimEnd('/')}"

    /** Nothing was stored yet (first run, or an update from an older SDK): not a change. */
    internal fun isChanged(previous: String?, next: String?): Boolean =
        previous != null && next != null && previous != next

    /** Returns true when the stored data was wiped. */
    suspend fun ensure(config: ChatConfig): Boolean = mutex.withLock {
        val persistence = UserStore.getPersistenceManager() ?: return@withLock false
        val next = keyOf(config.appId, config.baseUrl)
        val changed = isChanged(persistence.loadScope(), next)
        // `clearStoreBeforeInit`: once per process, or a remount would drop the live session.
        val clearFirst = config.clearStoreBeforeInit == true && !clearedBeforeInit
        clearedBeforeInit = true
        if (changed || clearFirst) {
            Log.i(TAG, if (changed) "App scope changed, clearing stored chat data" else "clearStoreBeforeInit")
            wipe()
            if (changed) persistence.clearJWTToken()
        }
        if (next != null) persistence.saveScope(next)
        changed || clearFirst
    }

    /** Drops the session and every room, message and queued send, in memory and on disk. */
    internal suspend fun wipe() {
        LogoutService.setXMPPClient(null)
        OutboundSendQueue.clear()
        UserStore.clear()
        RoomStore.clear()
        MessageStore.clear()
        PendingMediaSendQueue.clear(deleteLocalFiles = true)
        ScrollPositionStore.clearAll()
        ChatLifecycleService.reset()
        InitBeforeLoadFlow.reset()
        MessageLoader.reset()
        runCatching {
            UserStore.getPersistenceManager()?.let {
                it.saveUser(null)
                it.saveTokens(null, null)
                it.saveRooms(emptyList())
                it.saveCurrentRoomJid(null)
            }
            MessageStore.getMessageCache()?.clearAllMessages()
        }.onFailure { Log.w(TAG, "Clearing stored data failed", it) }
    }
}
