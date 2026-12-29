package com.ethora.chat.core.store

import android.util.Log
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.HistoryPreloadState
import com.ethora.chat.core.persistence.LocalStorage
import com.ethora.chat.core.store.RoomsPresenceInitializer
import com.ethora.chat.core.xmpp.XMPPClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Global message loader - loads initial messages for all rooms once
 * Similar to updateMessagesTillLast in web version
 * Supports incremental sync after offline
 */
object MessageLoader {
    @Volatile private var hasSyncedHistory = false
    private val _syncing = kotlinx.coroutines.flow.MutableStateFlow(false)

    /** True while the history of the rooms is being loaded; the room list header shows it. */
    val syncing: kotlinx.coroutines.flow.StateFlow<Boolean> = _syncing
    private var syncInProgress: Boolean
        get() = _syncing.value
        set(value) { _syncing.value = value }
    private const val TAG = "MessageLoader"
    
    private var localStorage: LocalStorage? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun isSynced(): Boolean = hasSyncedHistory
    fun isSyncInProgress(): Boolean = syncInProgress

    /** Allow external bootstrap (EthoraChatBootstrap) to claim that the first
     *  pass is done so subsequent opens skip the full initial load. */
    fun markSynced() { hasSyncedHistory = true }
    
    /**
     * Initialize with LocalStorage for sync timestamp tracking
     */
    @Synchronized
    fun initialize(localStorage: LocalStorage) {
        if (this.localStorage === localStorage) {
            Log.d(TAG, "↻ MessageLoader already initialized with this LocalStorage")
            return
        }
        this.localStorage = localStorage
    }
    
    /**
     * First history load of a session, as `ChatConfig.historyPreload` says. Later calls do nothing
     * until [reset]. [batchSize] and [messagesPerRoom] are kept for source compatibility and unused.
     */
    suspend fun loadInitialMessagesForAllRooms(
        xmppClient: XMPPClient?,
        activeRoomJid: String? = null,
        batchSize: Int = 5, // Match web: batchSize = 5
        messagesPerRoom: Int = 30 // Match web: 30 messages per room
    ) {
        if (hasSyncedHistory) {
            return
        }
        
        if (xmppClient == null) {
            Log.w(TAG, "XMPP client is null, cannot load messages")
            return
        }
        
        val rooms = RoomStore.rooms.value
        if (rooms.isEmpty()) {
            // Nothing to load yet; the rooms may still be on their way.
            return
        }
        if (syncInProgress) return

        syncInProgress = true

        try {
            // Rooms are joined by the client's own sweep after every connect.
            activeRoomJid?.let { xmppClient.promoteRoomHistory(it) }
            HistoryPreloader.run(xmppClient)
            Log.d(TAG, "🏁 Finished batched history load")
            hasSyncedHistory = true
            
            localStorage?.let { storage ->
                storage.saveLastSyncTimestamp(System.currentTimeMillis())
            }
        } finally {
            syncInProgress = false
        }
    }
    
    /**
     * Sync messages since last sync timestamp (for offline recovery)
     * Called when app comes back online
     */
    suspend fun syncMessagesSince(
        xmppClient: XMPPClient?,
        sinceTimestamp: Long? = null,
        batchSize: Int = 5,
        messagesPerRoom: Int = 30
    ) {
        if (xmppClient == null) {
            Log.w(TAG, "XMPP client is null, cannot sync messages")
            return
        }
        
        val rooms = RoomStore.rooms.value
        if (rooms.isEmpty()) {
            return
        }
        
        val lastSync = sinceTimestamp ?: localStorage?.getLastSyncTimestamp() ?: 0L
        
        syncInProgress = true
        
        try {
            var processedIndex = 0
            while (processedIndex < rooms.size) {
                val currentBatch = rooms.slice(processedIndex until minOf(processedIndex + batchSize, rooms.size))

                currentBatch.forEachIndexed { index, room ->
                    try {
                        if (index > 0) {
                            delay(125)
                        }

                        val history = xmppClient.getHistory(room.jid, max = messagesPerRoom, beforeMessageId = null)

                        if (history.isNotEmpty()) {
                            val newMessages = history.filter { message ->
                                (message.timestamp ?: message.date.time) > lastSync
                            }
                            
                            if (newMessages.isNotEmpty()) {
                                MessageStore.addMessages(room.jid, newMessages)
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e(TAG, "Error syncing messages for room ${room.jid}", e)
                    }
                }

                processedIndex += batchSize
            }

            localStorage?.let { storage ->
                storage.saveLastSyncTimestamp(System.currentTimeMillis())
            }
        } finally {
            syncInProgress = false
        }
    }
    
    /**
     * Reset the sync flag (useful for testing or re-initialization)
     */
    fun reset() {
        hasSyncedHistory = false
        syncInProgress = false
    }
}
