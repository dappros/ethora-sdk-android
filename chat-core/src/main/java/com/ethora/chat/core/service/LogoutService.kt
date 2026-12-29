package com.ethora.chat.core.service

import android.util.Log
import com.ethora.chat.core.networking.TokenManager
import com.ethora.chat.core.push.PushNotificationManager
import com.ethora.chat.core.store.*
import com.ethora.chat.core.xmpp.XMPPClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Logout service for the chat component
 * Allows external apps to logout from the chat component
 * Matches web: logoutService from useLogout.tsx
 * 
 * Usage:
 * ```kotlin
 * // Set callback (optional)
 * LogoutService.setOnLogoutCallback {
 *     // Handle logout completion
 * }
 * 
 * // Perform logout
 * LogoutService.performLogout()
 * ```
 */
object LogoutService {
    private const val TAG = "LogoutService"
    private const val PUSH_RELEASE_TIMEOUT_MS = 2500L
    
    // XMPP client reference (set by chat component)
    private var xmppClient: XMPPClient? = null

    // Logout callback (optional, set by external app)
    private var onLogoutCallback: (() -> Unit)? = null

    // SDK-internal cleanup hook (set by EthoraChatBootstrap). Not for host apps.
    @Volatile
    private var internalShutdownHook: (suspend () -> Unit)? = null
    private val xmppLock = Any()

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    /** Web `withTimeout(disconnect, 1500)`. */
    private const val DISCONNECT_TIMEOUT_MS = 1500L
    
    /**
     * Set XMPP client reference
     * Called by chat component during initialization
     * Internal use only - but needs to be public for Chat component
     */
    /** SDK-internal accessor for the live XMPP client reference. Used by
     *  [ChatLifecycleService] to issue private-store writes without
     *  duplicating the client-reference plumbing. */
    internal fun peekXMPPClient(): XMPPClient? = synchronized(xmppLock) { xmppClient }

    fun setXMPPClient(client: XMPPClient?) {
        val previous = synchronized(xmppLock) {
            val prev = xmppClient
            xmppClient = client
            prev
        }
        if (previous != null && previous !== client) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    Log.d(TAG, "🔌 Closing previous XMPP client before switching reference")
                    previous.disconnect()
                }.onFailure { e ->
                    Log.w(TAG, "⚠️ Failed to close previous XMPP client", e)
                }
            }
        }
        Log.d(TAG, "✅ XMPP client reference set")
    }
    
    /**
     * Set logout callback
     * External apps can set this to be notified when logout completes
     *
     * @param callback Function to call when logout is complete
     */
    fun setOnLogoutCallback(callback: (() -> Unit)?) {
        onLogoutCallback = callback
        Log.d(TAG, "✅ Logout callback set")
    }

    /** SDK-internal. Host apps should use [setOnLogoutCallback] instead. */
    fun setInternalShutdownHook(hook: (suspend () -> Unit)?) {
        internalShutdownHook = hook
    }
    
    /**
     * Perform logout
     * This is the main function that external apps should call
     * Matches web: logoutService.performLogout()
     * 
     * Same order as web `logoutService.performLogout` (useLogout.tsx):
     * 1. Flush the read marker of the open room (the socket is still up)
     * 2. Clear the in-memory stores, the reader's language picks and the push registration
     * 3. Disconnect XMPP (bounded to 1.5 s) in parallel with the push teardown
     * 4. Clear all persistence data
     * 5. Run the internal shutdown hook and the logout callback
     *
     * @param onComplete Called once the logout finished, after the logout callback.
     */
    fun performLogout(onComplete: (() -> Unit)? = null) {
        Log.d(TAG, "🚪 Starting logout process...")

        // Capture before the composable teardown clears it.
        val capturedRoom = RoomStore.currentRoom.value
        val capturedMarker = capturedRoom?.let { RoomStore.resolveReadMarkerOnLeave(it.jid) } ?: 0L
        val capturedClient = synchronized(xmppLock) { xmppClient }
        // Captured now: the push token and session token are cleared below.
        val capturedAuthToken = UserStore.token.value
        val capturedPushToken = PushNotificationManager.fcmToken.value

        scope.launch {
            try {
                // 0a. Flush the read marker for the currently-open room while the
                //     client is still connected. Run in parallel with store clearing
                //     so the badge drops immediately without waiting for the network.
                val flushJob = launch(Dispatchers.IO) {
                    if (capturedClient != null && capturedRoom != null) {
                        val ts = capturedMarker
                        if (ts > 0L) runCatching {
                            InitBeforeLoadFlow.writeCurrentTimestamp(capturedClient, capturedRoom.jid, ts)
                            Log.d(TAG, "✅ Flushed read marker on logout room=${capturedRoom.jid} ts=$ts")
                        }.onFailure { e ->
                            Log.w(TAG, "⚠️ Failed to flush read marker on logout", e)
                        }
                    }
                }

                // 0b. Clear all in-memory stores immediately so the UI (badge,
                //     room list) reflects the logged-out state without delay.
                withContext(Dispatchers.Main) {
                    Log.d(TAG, "🧹 Clearing stores...")
                    UserStore.clear()
                    UserStore.clearSelectedUser()
                    ReaderLanguageStore.clear()
                    RoomStore.clear()
                    MessageStore.clear()
                    PendingMediaSendQueue.clear(deleteLocalFiles = true)
                    com.ethora.chat.core.xmpp.OutboundSendQueue.clear()
                    EthoraEvents.reset()
                    ScrollPositionStore.clearAll()
                    ChatLifecycleService.reset()
                    Log.d(TAG, "✅ All stores cleared")
                }

                // 0c. Release the push registration on the server (RN: awaited, runs with the flush).
                val pushReleaseJob = launch(Dispatchers.IO) {
                    runCatching {
                        PushNotificationManager.releaseRegistration(capturedAuthToken, capturedPushToken)
                    }.onFailure { e -> Log.w(TAG, "⚠️ Push release on logout failed", e) }
                }

                // Wait for the flush to finish before we disconnect the socket.
                flushJob.join()
                withTimeoutOrNull(PUSH_RELEASE_TIMEOUT_MS) { pushReleaseJob.join() }
                PushNotificationManager.reset()

                // 1. Disconnect XMPP client, bounded like web (1.5 s) and alongside the push teardown.
                withContext(Dispatchers.IO) {
                    val clientToDisconnect = synchronized(xmppLock) {
                        val client = xmppClient
                        xmppClient = null
                        client
                    }
                    val pushTeardown = launch {
                        // Web disablePushNotifications: local push registration only (no server call exists).
                        runCatching { PushNotificationManager.reset() }
                            .onFailure { Log.w(TAG, "⚠️ Push teardown failed", it) }
                    }
                    clientToDisconnect?.let { client ->
                        Log.d(TAG, "🔌 Disconnecting XMPP client...")
                        val finished = withTimeoutOrNull(DISCONNECT_TIMEOUT_MS) {
                            runCatching { client.disconnect() }
                                .onFailure { Log.w(TAG, "⚠️ XMPP disconnect failed", it) }
                        }
                        if (finished == null) Log.w(TAG, "⚠️ XMPP disconnect timed out, continuing logout")
                        Log.d(TAG, "✅ XMPP client disconnected")
                    } ?: Log.w(TAG, "⚠️ XMPP client is null, skipping disconnect")
                    pushTeardown.join()
                }
                
                // 3. Clear persistence (background)
                withContext(Dispatchers.IO) {
                    Log.d(TAG, "💾 Clearing persistence...")
                    try {
                        // Clear user persistence
                        val userPersistence = UserStore.getPersistenceManager()
                        userPersistence?.saveUser(null)
                        userPersistence?.saveTokens(null, null)
                        // Clear JWT token
                        userPersistence?.clearJWTToken()
                        
                        // Clear room persistence
                        val roomPersistence = RoomStore.getPersistenceManager()
                        roomPersistence?.saveRooms(emptyList())
                        roomPersistence?.saveCurrentRoomJid(null)
                        
                        // Clear message persistence
                        val messageCache = MessageStore.getMessageCache()
                        messageCache?.let { cache ->
                            kotlinx.coroutines.runBlocking {
                                cache.clearAllMessages()
                            }
                        }
                        
                        Log.d(TAG, "✅ Persistence cleared")
                    } catch (e: Exception) {
                        Log.e(TAG, "❌ Error clearing persistence", e)
                    }
                }
                
                // 4. Clear ApiClient user token (Fixes relogin 400 error)
                com.ethora.chat.core.networking.ApiClient.setUserToken(null)

                // 5. Stop token refresh
                TokenManager.stopAutoRefresh()

                // Run internal cleanup before the external callback so a
                // remount of EthoraChatProvider starts from a clean slate.
                try {
                    internalShutdownHook?.invoke()
                } catch (e: Exception) {
                    Log.w(TAG, "⚠️ Internal shutdown hook threw", e)
                }

                Log.d(TAG, "✅ Logout completed successfully")

                onLogoutCallback?.invoke()
                onComplete?.invoke()
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error during logout", e)
                // Still call callback even on error
                onLogoutCallback?.invoke()
                onComplete?.invoke()
            }
        }
    }
    
    /**
     * The XMPP password is gone for good: sign out as the "Log out" item does, tell the host
     * through `logout.onAfterLogout`, and let the chat show "Session expired".
     */
    internal fun performSessionLostLogout() {
        performLogout {
            com.ethora.chat.core.xmpp.SessionLoss.setExpired(true)
            scope.launch {
                runCatching { ChatStore.getConfig()?.logout?.onAfterLogout?.invoke() }
                    .onFailure { Log.w(TAG, "onAfterLogout threw", it) }
            }
        }
    }

    /**
     * Check if user is logged in
     */
    fun isLoggedIn(): Boolean {
        return UserStore.currentUser.value != null
    }
    
    /**
     * Get current user (if logged in)
     */
    fun getCurrentUser() = UserStore.currentUser.value
}
