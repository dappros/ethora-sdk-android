package com.ethora.chat

import com.ethora.chat.core.call.booking.ScheduledCallOpener
import com.ethora.chat.core.call.booking.ScheduledCallRules
import com.ethora.chat.core.call.CallPush
import com.ethora.chat.core.call.CallPushActions
import com.ethora.chat.core.call.CallPushIntent
import com.ethora.chat.core.push.PushDiagnostics
import com.ethora.chat.core.push.PushKeyStore
import com.ethora.chat.core.push.SealedPush
import com.ethora.chat.ui.call.IncomingCallNotifier
import com.ethora.chat.ui.notifications.EncryptedPushNotifier
import android.content.Context
import android.content.Intent
import com.ethora.chat.core.persistence.ChatDatabase
import com.ethora.chat.core.persistence.ChatPersistenceManager
import com.ethora.chat.core.persistence.LocalStorage
import com.ethora.chat.core.persistence.MessageCache
import com.ethora.chat.core.push.PushNotificationManager
import com.ethora.chat.core.push.PushRegistration
import com.ethora.chat.core.store.MessageLoader
import com.ethora.chat.core.store.MessageStore
import com.ethora.chat.core.store.PendingMediaSendQueue
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.ScrollPositionStore
import com.ethora.chat.core.store.UserStore

/**
 * Process-level SDK initializer.
 *
 * Host apps should call this once from Application.onCreate(). The method is
 * idempotent so Activity recreation or defensive repeated calls are safe.
 */
object EthoraChatSdk {
    @Volatile
    private var initialized = false

    /** Application context, for calls that come without one. */
    @Volatile
    private var appContextRef: Context? = null

    @JvmStatic
    @Synchronized
    fun initialize(context: Context) {
        if (initialized) {
            android.util.Log.d("EthoraChatSdk", "↻ EthoraChatSdk already initialized")
            return
        }

        val appContext = context.applicationContext
        val persistenceManager = ChatPersistenceManager(appContext)
        val chatDatabase = ChatDatabase.getDatabase(appContext)
        val messageCache = MessageCache(chatDatabase)

        RoomStore.initialize(persistenceManager)
        UserStore.initialize(persistenceManager)
        MessageStore.initialize(messageCache)
        ScrollPositionStore.initialize(appContext)
        MessageLoader.initialize(LocalStorage(appContext))
        PendingMediaSendQueue.initialize(appContext)
        com.ethora.chat.core.push.PushPreferenceStore.init(appContext)
        PushNotificationManager.initialize(appContext)
        appContextRef = appContext
        com.ethora.chat.core.service.AppVisibility.install(appContext)

        initialized = true
        android.util.Log.d("EthoraChatSdk", "✅ EthoraChatSdk initialized")
    }

    @JvmStatic
    fun isInitialized(): Boolean = initialized

    /**
     * Hand the device push token from the host app to the SDK. The host owns
     * FCM (see `FirebaseMessagingService.onNewToken`). The SDK registers the
     * token with the backend once `ChatConfig.pushNotifications.enabled` is true.
     *
     * @param tokenType "fcm", "apns" or "apns-voip". Detected from the token when null.
     * @param encrypted registers a key of this device with the token: message pushes then arrive
     *   encrypted, as data only. Pass them to [showEncryptedPush] (or [openEncryptedPush]). Needs
     *   [initialize] first; without a working key store the token is registered in the clear.
     *   A backend that does not know encrypted pushes refuses the registration and the device gets
     *   no pushes (see `lastError` in [getPushDiagnostics]): it is never registered in the clear instead.
     */
    @JvmStatic
    @JvmOverloads
    fun registerPushToken(token: String, tokenType: String? = null, encrypted: Boolean = false) {
        PushNotificationManager.setFcmToken(
            token,
            tokenType ?: PushRegistration.detectTokenType(token),
            if (encrypted) appContextRef?.let { PushKeyStore.ensurePublicKey(it) } else null
        )
    }

    /** Removes the device token from the server and from the SDK; true when the server released it. */
    suspend fun unregisterPushToken(): Boolean = PushNotificationManager.unregisterToken()

    /** The token handed to [registerPushToken], or null. */
    @JvmStatic
    fun getRegisteredPushToken(): String? = PushNotificationManager.fcmToken.value

    /** What the SDK registered for push, for a debug screen (never a whole token). */
    @JvmStatic
    fun getPushDiagnostics(): PushDiagnostics = PushRegistration.diagnostics()

    /** True for an encrypted message push. */
    @JvmStatic
    fun isEncryptedPush(data: Map<String, String?>): Boolean = SealedPush.envelopeOf(data) != null

    /** Decrypts an encrypted push with this device's key; null when [data] is not one. */
    @JvmStatic
    fun openEncryptedPush(context: Context, data: Map<String, String?>): SealedPush.Result? =
        SealedPush.envelopeOf(data)?.let { SealedPush.open(it, PushKeyStore.load(context)) }

    /**
     * Decrypts an encrypted push and shows its notification (one per chat, reactions silently);
     * a push that does not open shows a neutral "New message". Nothing is shown while the app is
     * on screen. Call it from the messaging service, on its background thread.
     *
     * @return false when [data] is not an encrypted push.
     */
    @JvmStatic
    fun showEncryptedPush(context: Context, data: Map<String, String?>): Boolean =
        EncryptedPushNotifier.show(context, data)

    /** True for an incoming-call push. */
    @JvmStatic
    fun isCallPush(data: Map<String, String?>): Boolean = CallPush.isCallPush(data)

    /** Shows the incoming-call notification for a call push; false when it is not one or is too late. */
    @JvmStatic
    fun showIncomingCall(context: Context, data: Map<String, String>): Boolean = IncomingCallNotifier.show(context, data)

    /** Rings, answers or declines the call of a push from the host's own call notification. */
    @JvmStatic
    @JvmOverloads
    fun handleCallPush(data: Map<String, String?>, intent: CallPushIntent = CallPushIntent.RING): Boolean =
        CallPushActions.handle(data, intent)

    /**
     * Call from the activity's `onCreate` and `onNewIntent`: applies a tap on one of the SDK's own
     * notifications (incoming call, ongoing call, encrypted message). False for any other intent.
     */
    @JvmStatic
    fun handleLaunchIntent(context: Context, intent: Intent?): Boolean =
        IncomingCallNotifier.handleLaunchIntent(context, intent) || EncryptedPushNotifier.handleLaunchIntent(intent)

    /**
     * Pass a tapped push payload to the SDK. A call push rings in the app, a scheduled-call
     * reminder opens its sheet; else the room named by `jid`, `chatJid`, `roomJid` or `roomJID`
     * is opened once the room list is loaded.
     *
     * @return true when the payload was one of these.
     */
    @JvmStatic
    fun handlePushPayload(data: Map<String, String?>): Boolean {
        if (CallPushActions.handle(data)) return true
        // A scheduled-call reminder opens the pre-join sheet, before the generic room open.
        if (ScheduledCallOpener.handleScheduledCallPush(data)) return true
        val jid = PushNotificationManager.roomJidFromPayload(data) ?: return false
        PushNotificationManager.setPendingNotificationJid(jid)
        return true
    }

    /** Opens `https://<host>/call/<slug>` or `<scheme>://call/<slug>`; false for any other URL. */
    @JvmStatic
    fun handleScheduledCallUrl(url: String): Boolean = ScheduledCallOpener.handleScheduledCallUrl(url)

    /** Slug of a scheduled-call link, or null. */
    @JvmStatic
    fun parseScheduledCallLink(url: String): String? = ScheduledCallOpener.parseScheduledCallLink(url)

    /** Extra https hosts and custom schemes for call links; callable before the chat is shown. */
    @JvmStatic
    fun configureScheduledCallLinks(hosts: List<String>? = null, schemes: List<String>? = null) =
        ScheduledCallOpener.configureScheduledCallLinks(hosts, schemes)

    /** Opens a scheduled call by slug (held until signed in and connected). */
    @JvmStatic
    fun openScheduledCall(slug: String): ScheduledCallOpener.Outcome = ScheduledCallOpener.openScheduledCall(slug)

    /** True for a reminder push (`type = scheduledCallReminder`). */
    @JvmStatic
    fun isScheduledCallReminderPush(data: Map<String, String?>): Boolean = ScheduledCallRules.isReminderPush(data)

    /**
     * Tear down runtime SDK state without touching persisted data.
     *
     * What this does:
     *  • disconnects the shared bootstrap XMPP client and clears it from
     *    [EthoraChatBootstrap], so the next [EthoraChatBootstrap.initializeAsync]
     *    starts a fresh socket;
     *  • resets internal sync flags (`InitBeforeLoadFlow`, `MessageLoader`)
     *    so the next session re-runs the first-pass history preload instead
     *    of degrading to a delta catchup;
     *  • clears the cached fallback XMPP client in [XMPPClientRegistry];
     *  • flips this object's `initialized` flag so a subsequent
     *    [initialize] re-runs the real setup instead of being a no-op.
     *
     * What this does NOT do:
     *  • does **not** clear DataStore, Room database, encrypted token storage,
     *    pending-media files, scroll positions, or any other on-disk state —
     *    persisted messages and pending-send queues survive shutdown so the
     *    user does not lose unsent work;
     *  • does **not** unregister callbacks the host installed via
     *    [EthoraChatBootstrap.addUnreadListener] — those are owned by the
     *    host and must be released by the host (the listener registration
     *    is an [AutoCloseable]).
     *
     * Calling [shutdown] when the SDK was never initialized is a safe no-op.
     * After [shutdown], [initialize] can be called again to reuse the same
     * persisted data with a fresh runtime — useful for logout → login flows
     * and for tests that need to reset between cases.
     *
     * This method blocks only briefly (the underlying disconnect is launched
     * on a background scope). For a fully-awaited teardown use
     * [EthoraChatBootstrap.shutdownBlocking] from a coroutine.
     */
    @JvmStatic
    @Synchronized
    fun shutdown() {
        if (!initialized) {
            android.util.Log.d("EthoraChatSdk", "↻ EthoraChatSdk shutdown called but not initialized")
            return
        }
        EthoraChatBootstrap.shutdown()
        initialized = false
        android.util.Log.d("EthoraChatSdk", "🧹 EthoraChatSdk shutdown — runtime state cleared, persisted data preserved")
    }
}
