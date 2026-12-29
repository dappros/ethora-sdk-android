package com.ethora.chat.core.push

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.ethora.chat.core.config.AppConfig
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.xmpp.XMPPClient
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Manages push notifications: FCM token, API subscription, and MUC-SUB room subscriptions.
 * Mirrors pushSubscriptionService.ts from React Native.
 */
object PushNotificationManager {
    private const val TAG = "PushNotifManager"
    private const val PREFS_NAME = "ethora_push_prefs"
    private const val KEY_FCM_TOKEN = "fcm_token"
    private const val KEY_SUBSCRIBED_ROOMS = "subscribed_rooms"
    private const val KEY_FCM_TOKEN_TYPE = "fcm_token_type"
    private const val KEY_PUSH_KEY = "push_key"
    private const val KEY_PENDING_NOTIFICATION_JID = "pending_notification_jid"
    private const val KEY_PENDING_AT = "pending_notification_at"

    /** How long a tapped push waits for its room (RN: 5 minutes). */
    const val PENDING_ROOM_TTL_MS = 300_000L
    private const val SUBSCRIBE_CONCURRENCY = 8

    private var prefs: SharedPreferences? = null
    private val subscribedRooms: MutableSet<String> = java.util.concurrent.ConcurrentHashMap.newKeySet()
    private var pendingExpiry: Job? = null

    /** Public key for encrypted pushes, sent with the registration; null keeps them in the clear. */
    val pushKey: StateFlow<String?> get() = _pushKey
    private val _pushKey = MutableStateFlow<String?>(null)

    private val _fcmToken = MutableStateFlow<String?>(null)
    val fcmToken: StateFlow<String?> = _fcmToken

    private val _pendingNotificationJid = MutableStateFlow<String?>(null)
    val pendingNotificationJid: StateFlow<String?> = _pendingNotificationJid

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun initialize(context: Context) {
        Log.d(TAG, "🔔 Initializing PushNotificationManager")
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        PushInstall.init(context)
        loadSubscribedRooms()
        Log.d(TAG, "🔔 Loaded ${subscribedRooms.size} previously subscribed rooms")

        val storedToken = prefs?.getString(KEY_FCM_TOKEN, null)
        if (storedToken != null) {
            _fcmToken.value = storedToken
            fcmTokenType = prefs?.getString(KEY_FCM_TOKEN_TYPE, null) ?: PushRegistration.detectTokenType(storedToken)
            _pushKey.value = prefs?.getString(KEY_PUSH_KEY, null)
            Log.d(TAG, "🔔 Restored FCM token from prefs (${storedToken.take(10)}...)")
        }

        val storedJid = prefs?.getString(KEY_PENDING_NOTIFICATION_JID, null)
        if (storedJid != null) {
            val left = PENDING_ROOM_TTL_MS - (System.currentTimeMillis() - (prefs?.getLong(KEY_PENDING_AT, 0L) ?: 0L))
            prefs?.edit()?.remove(KEY_PENDING_NOTIFICATION_JID)?.remove(KEY_PENDING_AT)?.apply()
            if (left > 0 && _pendingNotificationJid.value == null) {
                _pendingNotificationJid.value = storedJid
                expirePendingAfter(storedJid, left)
                Log.d(TAG, "🔔 Restored pending notification JID: $storedJid")
            }
        }
    }

    /** Token type sent to the backend with the current registration token (fcm, apns, ...). */
    @Volatile
    var fcmTokenType: String = PushRegistration.TOKEN_TYPE_FCM
        private set

    /**
     * Store the device push token handed over by the host app. Host apps call
     * this through `EthoraChatSdk.registerPushToken`.
     */
    fun setFcmToken(
        token: String,
        tokenType: String = PushRegistration.detectTokenType(token),
        pushKey: String? = this.pushKey.value
    ) {
        fcmTokenType = tokenType
        _pushKey.value = pushKey
        _fcmToken.value = token
        prefs?.edit()
            ?.putString(KEY_FCM_TOKEN, token)
            ?.putString(KEY_FCM_TOKEN_TYPE, tokenType)
            ?.putString(KEY_PUSH_KEY, pushKey)
            ?.apply()
        Log.d(TAG, "🔔 FCM token stored (${token.take(10)}...) type=$tokenType")
    }

    /**
     * Pick the room JID from a push payload, using the same keys as the web
     * and RN SDKs. Returns null when the payload names no room.
     */
    fun roomJidFromPayload(data: Map<String, String?>): String? =
        listOf("jid", "chatJid", "roomJid", "roomJID")
            .asSequence()
            .mapNotNull { data[it]?.trim()?.takeIf { value -> value.isNotEmpty() } }
            .firstOrNull()

    /**
     * Release the device registration on the server during logout. Runs with
     * the auth token captured before the stores are cleared.
     */
    suspend fun releaseRegistration(authToken: String?, registrationToken: String?): Boolean {
        if (authToken.isNullOrBlank() || registrationToken.isNullOrBlank()) return false
        return PushRegistration.unregister(registrationToken, authToken)
    }

    /**
     * Subscribe device to push notifications via backend API.
     * Matches RN: pushSubscriptionService.subscribeToPush()
     */
    suspend fun subscribeToBackend(
        fcmToken: String,
        appId: String = ChatStore.getEffectiveAppId(),
        baseUrl: String = ChatStore.getEffectiveBaseUrl(),
        tokenType: String = fcmTokenType
    ): Boolean {
        if (!PushPreferenceStore.enabled.value) return false
        return PushRegistration.register(
            registrationToken = fcmToken,
            tokenType = tokenType,
            appId = appId,
            baseUrl = baseUrl
        )
    }

    /**
     * Subscribe to a single room via XMPP MUC-SUB.
     * Matches RN: subscribeToRoomMessages.xmpp.ts
     */
    suspend fun subscribeToRoom(
        xmppClient: XMPPClient,
        roomJid: String
    ): Boolean {
        if (subscribedRooms.contains(roomJid)) {
            return true
        }
        return try {
            val success = xmppClient.subscribeToRoomMessages(roomJid)
            if (success) {
                subscribedRooms.add(roomJid)
                saveSubscribedRooms()
                Log.d(TAG, "Subscribed to room: $roomJid")
            }
            success
        } catch (e: CancellationException) {
            // Compose scope was disposed (screen switched/closed) - not a real push failure.
            Log.d(TAG, "Room subscribe cancelled due to scope disposal: $roomJid")
            false
        } catch (e: Exception) {
            Log.e(TAG, "Failed to subscribe to room $roomJid", e)
            false
        }
    }

    /**
     * Subscribe to all rooms via MUC-SUB.
     * Matches RN: pushSubscriptionService.subscribeToRooms()
     */
    suspend fun subscribeToRooms(
        xmppClient: XMPPClient,
        roomJids: List<String>
    ) {
        // Bounded: eight at a time (RN), and a second pass for connection races and timeouts.
        val failedRooms = subscribeBatch(xmppClient, roomJids.distinct())
        val stillFailed = if (failedRooms.isEmpty()) emptyList() else {
            delay(1200)
            subscribeBatch(xmppClient, failedRooms)
        }
        if (stillFailed.isNotEmpty()) {
            Log.w(TAG, "Rooms still not subscribed after retry (${stillFailed.size}): ${stillFailed.take(5)}")
        }
        Log.d(TAG, "Room subscription complete: ${roomJids.size - stillFailed.size} succeeded, ${stillFailed.size} failed")
    }

    /** Returns the rooms that failed. */
    private suspend fun subscribeBatch(xmppClient: XMPPClient, jids: List<String>): List<String> =
        jids.chunked(SUBSCRIBE_CONCURRENCY).flatMap { chunk ->
            coroutineScope {
                chunk.map { jid -> async { jid.takeUnless { subscribeToRoom(xmppClient, jid) } } }.awaitAll()
            }.filterNotNull()
        }

    /**
     * Remembers the room a tapped push names until the room list has it. A bare room name gets
     * the conference domain. Held for [PENDING_ROOM_TTL_MS]: a much later login must not jump there.
     */
    fun setPendingNotificationJid(jid: String, now: Long = System.currentTimeMillis()) {
        val room = normalizeRoomJid(jid)
        if (room.isEmpty()) return
        _pendingNotificationJid.value = room
        prefs?.edit()?.putString(KEY_PENDING_NOTIFICATION_JID, room)?.putLong(KEY_PENDING_AT, now)?.apply()
        expirePendingAfter(room, PENDING_ROOM_TTL_MS)
        Log.d(TAG, "Pending notification JID set: $room")
    }

    private fun expirePendingAfter(room: String, ms: Long) {
        pendingExpiry?.cancel()
        pendingExpiry = scope.launch {
            delay(ms)
            if (_pendingNotificationJid.value == room) clearPendingNotificationJid()
        }
    }

    /** Whether [roomJid] is the room a tapped push asked for (compared by bare, lowercased JID). */
    fun isPendingRoom(roomJid: String): Boolean {
        val pending = _pendingNotificationJid.value ?: return false
        val wanted = normalizeRoomJid(pending).lowercase()
        val candidate = roomJid.substringBefore("/").trim().lowercase()
        return if (wanted.contains("@")) candidate == wanted else candidate.substringBefore("@") == wanted
    }

    /** `room@conference/nick` and a bare `room` both become `room@conference`. */
    internal fun normalizeRoomJid(
        jid: String,
        conference: String? = runCatching { ChatStore.getEffectiveConference() }.getOrNull()
    ): String {
        val bare = jid.trim().substringBefore("/")
        return if (bare.isEmpty() || bare.contains("@") || conference.isNullOrBlank()) bare else "$bare@$conference"
    }

    fun clearPendingNotificationJid() {
        pendingExpiry?.cancel()
        _pendingNotificationJid.value = null
        prefs?.edit()?.remove(KEY_PENDING_NOTIFICATION_JID)?.remove(KEY_PENDING_AT)?.apply()
    }

    /**
     * Logout: forgets the account's room subscriptions and pending room. The device token stays,
     * so the next sign-in registers it again without a new `onNewToken`.
     */
    fun reset() {
        subscribedRooms.clear()
        prefs?.edit()?.remove(KEY_SUBSCRIBED_ROOMS)?.apply()
        clearPendingNotificationJid()
        PushRegistration.forgetSession()
    }

    /** The user turned pushes off on this device: the server forgets it, the token stays for later. */
    suspend fun releaseFromServer(): Boolean {
        val released = releaseRegistration(com.ethora.chat.core.store.UserStore.currentUser.value?.token, _fcmToken.value)
        PushRegistration.forgetSession()
        return released
    }

    /** Removes the token from the server and from this device (RN `unregisterPushToken`). */
    suspend fun unregisterToken(): Boolean {
        val token = _fcmToken.value ?: return false
        val released = releaseRegistration(com.ethora.chat.core.store.UserStore.currentUser.value?.token, token)
        _fcmToken.value = null
        _pushKey.value = null
        prefs?.edit()?.remove(KEY_FCM_TOKEN)?.remove(KEY_FCM_TOKEN_TYPE)?.remove(KEY_PUSH_KEY)?.apply()
        PushRegistration.forgetSession()
        return released
    }

    private fun loadSubscribedRooms() {
        val stored = prefs?.getStringSet(KEY_SUBSCRIBED_ROOMS, emptySet()) ?: emptySet()
        subscribedRooms.clear()
        subscribedRooms.addAll(stored)
    }

    private fun saveSubscribedRooms() {
        prefs?.edit()?.putStringSet(KEY_SUBSCRIBED_ROOMS, subscribedRooms.toSet())?.apply()
    }
}
