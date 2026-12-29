package com.ethora.chat.core.networking

import android.util.Log
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.core.models.User
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/** Empty JSON object body for `POST users/xmpp-token`. */
class XmppTokenRequest

data class XmppTokenResponse(
    val success: Boolean? = null,
    val xmppPassword: String? = null
)

interface XmppTokenAPI {
    @POST("users/xmpp-token")
    suspend fun fetchXmppPassword(
        @Header("Authorization") authorization: String,
        @Body body: XmppTokenRequest = XmppTokenRequest()
    ): Response<XmppTokenResponse>
}

/** New XMPP credentials could not be asked for: the API is unreachable or in trouble. */
class CredentialsUnavailableException : Exception("The server could not be asked for new XMPP credentials")

/**
 * XMPP credential recovery after a SASL `not-authorized`. Mirrors web
 * `xmppClient.authRecovery` and `xmppToken.api.ts`: the XMPP password is short
 * lived, so a reconnect needs a fresh one.
 */
object XmppCredentialRecovery {
    private const val TAG = "XmppCredentialRecovery"

    private val lock = Any()
    private var inFlight: CompletableDeferred<Renewal>? = null

    /** What asking for a new password gave. */
    internal sealed interface Renewal {
        data class Fresh(val password: String) : Renewal
        /** The server answered, and it does not renew this session. */
        object Refused : Renewal
        /** No usable answer (offline, timeout, 5xx, 429): says nothing about the session. */
        object Unknown : Renewal
    }

    /** A client error is an answer about this session; everything else is the server's trouble. */
    internal fun isRefusal(status: Int): Boolean = status in 400..499 && status != 408 && status != 429

    internal fun classifyRefreshFailure(error: Exception): Renewal = when {
        error is RefreshFatalError || error is RefreshRefusedException -> Renewal.Refused
        error is RefreshHttpException && error.code == RefreshErrorCode.IN_PROGRESS -> Renewal.Unknown
        error is RefreshHttpException && error.status != null && isRefusal(error.status) -> Renewal.Refused
        else -> Renewal.Unknown
    }

    /**
     * `POST users/xmpp-token` with the session token. Single flight: concurrent
     * callers share one request. Writes the new password to the store and to
     * the persisted session. Null when there is no new password, for any reason.
     */
    suspend fun fetchFreshXmppPassword(): String? = (mintPassword() as? Renewal.Fresh)?.password

    private suspend fun mintPassword(): Renewal {
        val mine = CompletableDeferred<Renewal>()
        val shared = synchronized(lock) { inFlight.also { if (it == null) inFlight = mine } }
        if (shared != null) return shared.await()

        var result: Renewal = Renewal.Unknown
        try {
            result = doFetch()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "xmpp-token request failed: ${e.message}")
        } finally {
            // Also when cancelled: the others must not wait for ever.
            synchronized(lock) { inFlight = null }
            mine.complete(result)
        }
        return result
    }

    private suspend fun doFetch(): Renewal {
        val token = UserStore.currentUser.value?.token?.takeIf { it.isNotBlank() } ?: return Renewal.Refused
        val api = ApiClient.createService<XmppTokenAPI>(ChatStore.getEffectiveBaseUrl())
        val response = api.fetchXmppPassword(token)
        if (!response.isSuccessful) return if (isRefusal(response.code())) Renewal.Refused else Renewal.Unknown
        val fresh = response.body()?.xmppPassword?.takeIf { it.isNotBlank() } ?: return Renewal.Refused
        UserStore.applyXmppPassword(fresh)
        return Renewal.Fresh(fresh)
    }

    private suspend fun refreshSession(): Renewal? {
        if (ChatStore.getConfig()?.refreshTokens?.enabled != true) return null
        return try {
            AuthRefresh.refreshAuthTokens().xmppPassword?.takeIf { it.isNotBlank() }?.let { Renewal.Fresh(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            classifyRefreshFailure(e)
        }
    }

    /**
     * Credentials for the next XMPP connect: refresh the session first when
     * `refreshTokens` is enabled, then mint an XMPP password, then fall back to
     * the stored credentials. Returns (username, password), or null.
     *
     * @throws CredentialsUnavailableException when the server could not be asked. That is not a
     *   refusal: the caller tries again later and keeps the session.
     */
    suspend fun recover(): Pair<String, String>? =
        recover(::refreshSession, ::mintPassword) { UserStore.currentUser.value }

    /** [refresh] gives null when it had nothing to say: it is off, or renewed without a password. */
    internal suspend fun recover(
        refresh: suspend () -> Renewal?,
        mint: suspend () -> Renewal,
        user: () -> User?
    ): Pair<String, String>? {
        val refreshed = refresh()
        if (refreshed is Renewal.Fresh) usernameOf(user())?.let { return it to refreshed.password }
        val minted = mint()
        if (minted is Renewal.Fresh) usernameOf(user())?.let { return it to minted.password }
        // The mint may be refused only because the refresh before it did not get through.
        if (refreshed == Renewal.Unknown || minted == Renewal.Unknown) throw CredentialsUnavailableException()

        val stored = user()?.xmppPassword
        val storedUsername = usernameOf(user())
        return if (!storedUsername.isNullOrBlank() && !stored.isNullOrBlank()) storedUsername to stored else null
    }

    /** XMPP username is `xmppUsername`, else the wallet address. */
    internal fun usernameOf(user: User?): String? =
        user?.xmppUsername?.takeIf { it.isNotBlank() } ?: user?.walletAddress?.takeIf { it.isNotBlank() }
}
