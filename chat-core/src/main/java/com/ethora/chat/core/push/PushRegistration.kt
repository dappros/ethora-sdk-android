package com.ethora.chat.core.push

import android.util.Log
import com.ethora.chat.core.config.PushNotificationsConfig
import com.ethora.chat.core.networking.ApiClient
import com.ethora.chat.core.networking.GatewaySubscriptionPayload
import com.ethora.chat.core.networking.PushAPI
import com.ethora.chat.core.networking.PushEndpointPayload
import com.ethora.chat.core.networking.PushSubscriptionPayload
import com.ethora.chat.core.networking.PushUnsubscribePayload
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.UserStore

/** Result of one push REST call: HTTP status plus the raw error or success body. */
internal data class PushHttpResult(val code: Int, val body: String?) {
    val ok: Boolean get() = code in 200..299
}

/**
 * Transport seam for push REST calls. The default implementation goes through
 * Retrofit; tests substitute a fake to exercise the retry and fallback rules.
 */
internal interface PushTransport {
    suspend fun subscribe(baseUrl: String, appId: String, payload: PushSubscriptionPayload, authorization: String): PushHttpResult
    suspend fun unsubscribe(baseUrl: String, appId: String, registrationToken: String, authorization: String): PushHttpResult
    suspend fun deleteEndpoint(baseUrl: String, endpoint: String, authorization: String): PushHttpResult
    suspend fun gatewaySubscribe(gatewayUrl: String, authorization: String, payload: GatewaySubscriptionPayload): PushHttpResult
}

internal object RetrofitPushTransport : PushTransport {
    private fun toPushResult(response: retrofit2.Response<Any>): PushHttpResult =
        PushHttpResult(response.code(), if (response.isSuccessful) null else response.errorBody()?.string())

    override suspend fun subscribe(baseUrl: String, appId: String, payload: PushSubscriptionPayload, authorization: String): PushHttpResult {
        val api = ApiClient.createService(PushAPI::class.java, baseUrl)
        return toPushResult(api.subscribeToPush(appId, payload, authorization))
    }

    override suspend fun unsubscribe(baseUrl: String, appId: String, registrationToken: String, authorization: String): PushHttpResult {
        val api = ApiClient.createService(PushAPI::class.java, baseUrl)
        return toPushResult(api.unsubscribeFromPush(appId, PushUnsubscribePayload(registrationToken), authorization))
    }

    override suspend fun deleteEndpoint(baseUrl: String, endpoint: String, authorization: String): PushHttpResult {
        val api = ApiClient.createService(PushAPI::class.java, baseUrl)
        return toPushResult(api.deleteEndpoint(PushEndpointPayload(endpoint), authorization))
    }

    override suspend fun gatewaySubscribe(gatewayUrl: String, authorization: String, payload: GatewaySubscriptionPayload): PushHttpResult {
        val api = ApiClient.createService(PushAPI::class.java, gatewayUrl)
        return toPushResult(api.subscribeViaGateway(gatewayUrl, authorization, payload))
    }
}

/** The last failed registration of this launch; cleared by the next success. */
data class PushError(val message: String, val status: Int?, val at: Long)

/** See [PushRegistration.diagnostics]. */
data class PushDiagnostics(
    val signedIn: Boolean,
    val disabled: Boolean,
    /** Last 6 characters of the install id. */
    val deviceTail: String?,
    val tokenType: String?,
    /** Last 12 characters of the token. */
    val tokenTail: String?,
    /** On the server under the signed-in account, as far as this launch knows. */
    val registered: Boolean,
    val registeredAt: Long?,
    val encrypted: Boolean,
    val lastError: PushError?
)

/**
 * Device push registration with the Ethora backend (or a push gateway).
 * Mirrors RN `pushRegistration` and web `push.api.ts`.
 */
object PushRegistration {
    const val TOKEN_TYPE_APNS = "apns"
    const val TOKEN_TYPE_APNS_VOIP = "apns-voip"
    const val TOKEN_TYPE_FCM = "fcm"
    const val TOKEN_TYPE_EXPO = "expo"
    const val DEVICE_TYPE_ANDROID = "android"

    private const val TAG = "PushRegistration"
    private val HEX_TOKEN = Regex("^[0-9a-fA-F]{64,}$")

    internal var transport: PushTransport = RetrofitPushTransport

    /**
     * RN rule: `ExponentPushToken[...]` is expo, 64+ hex characters is apns,
     * anything else is fcm.
     */
    fun detectTokenType(registrationToken: String): String {
        val token = registrationToken.trim()
        return when {
            token.startsWith("ExponentPushToken[") -> TOKEN_TYPE_EXPO
            HEX_TOKEN.matches(token) -> TOKEN_TYPE_APNS
            else -> TOKEN_TYPE_FCM
        }
    }

    /**
     * Register [registrationToken] for push. Direct mode POSTs to
     * `push/subscription/{appId}`; gateway mode is used when `apiUrl` is set.
     * Returns true when the server accepted the subscription.
     */
    suspend fun register(
        registrationToken: String,
        tokenType: String? = detectTokenType(registrationToken),
        config: PushNotificationsConfig? = ChatStore.getConfig()?.pushNotifications,
        appId: String = ChatStore.getEffectiveAppId(),
        baseUrl: String = ChatStore.getEffectiveBaseUrl(),
        language: String? = resolvePushLanguage(
            ChatStore.getConfig(),
            com.ethora.chat.core.store.ReaderLanguageStore.chatLanguage.value,
            com.ethora.chat.core.store.ReaderLanguageStore.uiLanguage.value
        ),
        pushKey: String? = PushNotificationManager.pushKey.value
    ): Boolean {
        if (registrationToken.isBlank()) return false
        if (tokenType == TOKEN_TYPE_EXPO) {
            Log.e(TAG, "Expo push tokens are not accepted by the Ethora backend")
            return false
        }
        val user = UserStore.currentUser.value
        val userToken = user?.token
        if (userToken.isNullOrBlank()) {
            Log.e(TAG, "Cannot register push token: no user token")
            return false
        }

        val gatewayUrl = config?.apiUrl?.trim()?.trimEnd('/')?.takeIf { it.isNotEmpty() }
        if (gatewayUrl != null) {
            return registerViaGateway(registrationToken, gatewayUrl, userToken, config)
        }

        // RN parity: the path appId comes from the authenticated user first, then config.
        val pathAppId = user.appId?.takeIf { it.isNotBlank() } ?: appId
        var payload = PushSubscriptionPayload(
            registrationToken = registrationToken,
            deviceType = DEVICE_TYPE_ANDROID,
            tokenType = tokenType,
            language = language,
            deviceId = if (baseUrl in deviceIdRefused) null else PushInstall.deviceId(),
            pushKey = pushKey,
            pushKeyAlg = pushKey?.let { SealedPush.ALG }
        )
        // Web and RN send the raw session token (no Bearer prefix). A server that predates a
        // field answers 422 naming it: drop that field and try again (at most once per field).
        repeat(4) {
            val result = transport.subscribe(baseUrl, pathAppId, payload, userToken)
            if (result.ok) {
                noteRegistered(registrationToken, encrypted = payload.pushKey != null)
                releaseStaleTokens(
                    PushInstall.Registration(registrationToken, tokenType, pathAppId, user.xmppUsername.orEmpty(), baseUrl),
                    userToken
                )
                return true
            }
            val next = retryPayload(payload, result) ?: run {
                Log.e(TAG, "Push subscribe failed: ${result.code} ${result.body}")
                val what = if (refusesPushKey(payload, result)) {
                    "Push subscribe failed: the backend does not support encrypted pushes"
                } else {
                    "Push subscribe failed"
                }
                lastError = PushError(what, result.code, System.currentTimeMillis())
                return false
            }
            if (payload.deviceId != null && next.deviceId == null) deviceIdRefused.add(baseUrl)
            payload = next
        }
        return false
    }

    // ---- What this launch registered (diagnostics) ----

    private data class Registered(val token: String, val account: String, val at: Long, val encrypted: Boolean)

    @Volatile private var registered: Registered? = null
    @Volatile private var lastError: PushError? = null

    private fun account(): String = UserStore.currentUser.value?.let { it.xmppUsername ?: it.id }.orEmpty()

    private fun noteRegistered(token: String, encrypted: Boolean) {
        registered = Registered(token, account(), System.currentTimeMillis(), encrypted)
        lastError = null
    }

    internal fun forgetSession() {
        registered = null
        lastError = null
    }

    /** What the SDK holds and registered, for a debug screen or a bug report. Tails only, never a whole token. */
    fun diagnostics(): PushDiagnostics {
        val token = PushNotificationManager.fcmToken.value
        val current = registered?.takeIf { it.token == token && it.account == account() }
        return PushDiagnostics(
            signedIn = !UserStore.currentUser.value?.token.isNullOrBlank(),
            disabled = !isPushOn(),
            deviceTail = PushInstall.deviceId()?.takeLast(6),
            tokenType = token?.let { PushNotificationManager.fcmTokenType },
            tokenTail = token?.takeLast(12),
            registered = current != null,
            registeredAt = current?.at,
            encrypted = current?.encrypted == true,
            lastError = lastError
        )
    }

    /** Pushes are on in the host config and in the user's settings. */
    internal fun isPushOn(): Boolean =
        ChatStore.getConfig()?.pushNotifications?.enabled == true && PushPreferenceStore.enabled.value

    /** Servers (API base URLs) that refused `deviceId` this launch. */
    private val deviceIdRefused = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    /**
     * The next payload after a 422, or null when nothing more can be dropped: `deviceId` when
     * the error names it, then `language` on "not allowed", then an explicit `tokenType`.
     *
     * Never the push key (RN `push.api.ts`): the host asked for encryption, and a backend that
     * predates it would send every message in the clear. That is an error, not a fallback.
     */
    internal fun retryPayload(payload: PushSubscriptionPayload, result: PushHttpResult): PushSubscriptionPayload? {
        if (result.code != 422 || refusesPushKey(payload, result)) return null
        val body = result.body.orEmpty()
        val notAllowed = body.contains("not allowed", ignoreCase = true)
        return when {
            payload.deviceId != null && body.contains("deviceId", ignoreCase = true) -> payload.copy(deviceId = null)
            payload.language != null && notAllowed && body.contains("language", ignoreCase = true) -> payload.copy(language = null)
            notAllowed && (payload.tokenType == TOKEN_TYPE_APNS || payload.tokenType == TOKEN_TYPE_FCM) -> payload.copy(tokenType = null)
            payload.language != null && notAllowed -> payload.copy(language = null)
            else -> null
        }
    }

    private fun refusesPushKey(payload: PushSubscriptionPayload, result: PushHttpResult): Boolean =
        payload.pushKey != null && result.code == 422 && result.body.orEmpty().contains("pushKey", ignoreCase = true)

    /** Releases earlier tokens of this install's account and server, then remembers the new one. */
    private suspend fun releaseStaleTokens(current: PushInstall.Registration, userToken: String) {
        val all = PushInstall.remembered()
        val keep = all.filter { it.token != current.token }.toMutableList()
        for (old in PushInstall.staleFor(current, all)) {
            val gone = runCatching {
                val r = transport.unsubscribe(old.server, old.appId, old.token, userToken)
                when {
                    r.ok || r.code == 410 || r.code == 422 -> true
                    r.code == 404 -> transport.deleteEndpoint(old.server, old.token, userToken).let { it.ok || it.code == 404 || it.code == 410 || it.code == 422 }
                    else -> false
                }
            }.getOrDefault(false)
            if (gone) keep.remove(old)
        }
        PushInstall.saveRemembered(keep + current)
    }

    /**
     * Web `resolvePushLanguage`: `translates.readerLocale`, else `i18n.locale`, else the chat
     * language the reader picked, else the app language of the account; null when none.
     */
    fun resolvePushLanguage(
        config: com.ethora.chat.core.config.ChatConfig?,
        chatLanguage: String?,
        uiLanguage: String? = null
    ): String? =
        listOf(config?.translates?.readerLocale, config?.i18n?.locale, chatLanguage, uiLanguage)
            .firstNotNullOfOrNull { it?.trim()?.takeIf { v -> v.isNotEmpty() } }

    private suspend fun registerViaGateway(
        registrationToken: String,
        gatewayUrl: String,
        userToken: String,
        config: PushNotificationsConfig?
    ): Boolean {
        val projectName = config?.projectName?.trim()?.takeIf { it.isNotEmpty() }
        if (projectName == null) {
            Log.e(TAG, "Push gateway mode needs pushNotifications.projectName")
            return false
        }
        val user = UserStore.currentUser.value
        val xmppUser = user?.xmppUsername?.takeIf { it.isNotBlank() } ?: user?.walletAddress
        val xmppHost = ChatStore.getEffectiveXmppSettings().host
        if (xmppUser.isNullOrBlank() || xmppHost.isBlank()) {
            Log.e(TAG, "Push gateway mode needs an XMPP username and xmppSettings.host")
            return false
        }
        val result = transport.gatewaySubscribe(
            "$gatewayUrl/subscriptions",
            "Bearer $userToken",
            GatewaySubscriptionPayload(
                projectName = projectName,
                registrationToken = registrationToken,
                deviceType = DEVICE_TYPE_ANDROID,
                jid = "$xmppUser@$xmppHost"
            )
        )
        if (result.ok) {
            noteRegistered(registrationToken, encrypted = false)
        } else {
            Log.e(TAG, "Push gateway subscribe failed: ${result.code} ${result.body}")
            lastError = PushError("Push gateway subscribe failed", result.code, System.currentTimeMillis())
        }
        return result.ok
    }

    /**
     * Release the registration on logout. DELETE `push/subscription/{appId}`,
     * falling back to DELETE `users/endpoints` when that route answers 404.
     */
    suspend fun unregister(
        registrationToken: String,
        authToken: String,
        appId: String = ChatStore.getEffectiveAppId(),
        baseUrl: String = ChatStore.getEffectiveBaseUrl()
    ): Boolean {
        if (registrationToken.isBlank() || authToken.isBlank()) return false
        val primary = transport.unsubscribe(baseUrl, appId, registrationToken, authToken)
        if (primary.ok) return true
        if (primary.code == 404) {
            val fallback = transport.deleteEndpoint(baseUrl, registrationToken, authToken)
            if (fallback.ok) return true
            Log.w(TAG, "Push endpoint fallback unregister failed: ${fallback.code}")
            return false
        }
        Log.w(TAG, "Push unregister failed: ${primary.code} ${primary.body}")
        return false
    }
}
