package com.ethora.chat.core.service

import android.util.Log
import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.models.User
import com.ethora.chat.core.networking.ApiClient
import com.ethora.chat.core.networking.AuthAPIHelper
import com.ethora.chat.core.networking.AuthRefresh
import com.ethora.chat.core.networking.ApiStatusException
import com.ethora.chat.core.networking.JwtClaims
import com.ethora.chat.core.networking.MyUserHelper
import com.ethora.chat.core.networking.RefreshFatalError
import com.ethora.chat.core.networking.TokenManager
import com.ethora.chat.core.persistence.LocalStorage
import com.ethora.chat.core.store.UserStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** The rules of [SessionResolver], without storage or network. */
internal object SessionRules {
    fun hasXmppCredentials(user: User?): Boolean =
        !user?.xmppUsername.isNullOrBlank() && !user?.xmppPassword.isNullOrBlank()

    /** Accounts without an XMPP username use their wallet address, `0xAb` written as `0x_ab`. */
    fun withXmppUsername(user: User): User {
        if (!user.xmppUsername.isNullOrBlank()) return user
        val wallet = user.walletAddress?.takeIf { it.isNotBlank() } ?: return user
        return user.copy(xmppUsername = wallet.replace(Regex("[A-Z]")) { "_" + it.value.lowercase() })
    }

    fun sameAccount(a: User?, b: User?): Boolean {
        if (a == null || b == null) return false
        if (a.id.isNotBlank() && a.id == b.id) return true
        val left = a.xmppUsername?.substringBefore('@')?.takeIf { it.isNotBlank() } ?: return false
        return left.equals(b.xmppUsername?.substringBefore('@'), ignoreCase = true)
    }

    /**
     * The host passes the user it captured at its own login, while the SDK keeps rotating the
     * session. For the same account the pair issued later wins, and a missing file token is
     * filled from the stored copy.
     */
    fun adoptFresher(candidate: User, stored: User?): User {
        if (stored == null || !sameAccount(candidate, stored)) return candidate
        var result = candidate
        val storedIssued = JwtClaims.issuedAtEpochMillis(stored.refreshToken) ?: 0L
        val candidateIssued = JwtClaims.issuedAtEpochMillis(candidate.refreshToken) ?: 0L
        if (!stored.refreshToken.isNullOrBlank() && storedIssued > candidateIssued) {
            result = result.copy(
                refreshToken = stored.refreshToken,
                token = stored.token?.takeIf { it.isNotBlank() } ?: result.token,
                fileToken = stored.fileToken?.takeIf { it.isNotBlank() } ?: result.fileToken
            )
        }
        if (result.fileToken.isNullOrBlank()) result = result.copy(fileToken = stored.fileToken)
        return result
    }

    /** Fresh profile from the server over the stored session: [session] keeps its tokens. */
    fun mergeProfile(session: User, profile: User): User = withXmppUsername(
        profile.copy(
            token = session.token,
            refreshToken = session.refreshToken,
            fileToken = session.fileToken,
            xmppPassword = profile.xmppPassword?.takeIf { it.isNotBlank() } ?: session.xmppPassword,
            xmppUsername = profile.xmppUsername?.takeIf { it.isNotBlank() } ?: session.xmppUsername,
            walletAddress = profile.walletAddress?.takeIf { it.isNotBlank() } ?: session.walletAddress,
            appId = profile.appId ?: session.appId,
            appLanguage = profile.appLanguage ?: session.appLanguage,
            chatLanguage = profile.chatLanguage ?: session.chatLanguage
        )
    )
}

/**
 * Finds out who is signed in, in the order of RN `resolveInitBeforeLoadUser`: the user the host
 * passes, `userLogin`, `customLogin`, `jwtLogin`, the user in memory, the stored user, the stored JWT.
 */
object SessionResolver {
    private const val TAG = "SessionResolver"
    private val mutex = Mutex()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    /**
     * Resolves the user and puts them in [UserStore]. The data of another account is wiped first.
     * Returns null when nobody can be signed in.
     */
    suspend fun start(config: ChatConfig, hostUser: User?, storage: LocalStorage): User? = mutex.withLock {
        withContext(Dispatchers.IO) {
            val stored = UserStore.loadUserFromPersistence()
            val current = UserStore.currentUser.value
            val resolved = resolve(config, hostUser, current, stored, storage) ?: return@withContext null
            val previous = current ?: stored
            if (previous != null && !SessionRules.sameAccount(previous, resolved)) {
                Log.i(TAG, "Another account signed in, clearing the previous one's data")
                ChatDataScope.wipe()
            }
            com.ethora.chat.core.xmpp.SessionLoss.setExpired(false)
            if (resolved != current) UserStore.setUser(resolved)
            ApiClient.setUserToken(resolved.token)
            if (!resolved.refreshToken.isNullOrBlank()) runCatching { TokenManager.startAutoRefresh() }
            resolved
        }
    }

    private suspend fun resolve(
        config: ChatConfig,
        hostUser: User?,
        current: User?,
        stored: User?,
        storage: LocalStorage
    ): User? {
        val endpoint = config.initBeforeLoadAuth?.myEndpoint

        val explicit = hostUser ?: config.userLogin?.takeIf { it.enabled }?.user
        if (explicit != null) {
            val candidate = SessionRules.adoptFresher(SessionRules.withXmppUsername(explicit), current ?: stored)
            return if (SessionRules.hasXmppCredentials(candidate)) candidate else hydrate(candidate, endpoint)
        }

        config.customLogin?.takeIf { it.enabled }?.let { custom ->
            val user = try {
                custom.loginFunction()
            } catch (e: CancellationException) {
                throw e
            } catch (e: ApiStatusException) {
                // The host refused the sign-in: a stored session must not get past that.
                if (e.isAuth) return null
                null
            } catch (e: Exception) {
                Log.w(TAG, "customLogin failed", e)
                null
            }
            if (user != null) {
                val candidate = SessionRules.withXmppUsername(user)
                if (SessionRules.hasXmppCredentials(candidate)) return candidate
                hydrate(candidate, endpoint)?.let { return it }
            }
        }

        config.jwtLogin?.takeIf { it.enabled && it.token.isNotBlank() }?.let { jwt ->
            // The same JWT as last time is the same account: start from the stored session.
            val known = current ?: stored
            if (SessionRules.hasXmppCredentials(known) && storage.getJWTToken() == jwt.token) {
                return restored(known!!, endpoint, inMemory = current != null)
            }
            return loginWithJwt(jwt.token, storage)
        }

        val known = current ?: stored
        if (known != null) {
            val candidate = SessionRules.withXmppUsername(known)
            if (SessionRules.hasXmppCredentials(candidate)) {
                return restored(candidate, endpoint, inMemory = current != null)
            }
            hydrate(candidate, endpoint)?.let { return it }
        }

        return storage.getJWTToken()?.takeIf { it.isNotBlank() }?.let { loginWithJwt(it, storage) }
    }

    /** A stored session opens the chat at once (also offline); the profile is re-read behind it. */
    private fun restored(user: User, endpoint: String?, inMemory: Boolean): User {
        if (!inMemory && !user.token.isNullOrBlank()) {
            scope.launch {
                val fresh = try {
                    MyUserHelper.fetch(user.token.orEmpty(), endpoint)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.d(TAG, "Profile refresh on start failed: ${e.message}")
                    null
                } ?: return@launch
                val now = UserStore.currentUser.value ?: return@launch
                // Tokens may have rotated meanwhile: the store's are the current ones.
                if (SessionRules.sameAccount(now, fresh)) {
                    val merged = SessionRules.mergeProfile(now, fresh.copy(xmppPassword = null))
                    if (merged != now) UserStore.setUser(merged)
                }
            }
        }
        return user
    }

    private suspend fun loginWithJwt(token: String, storage: LocalStorage): User? {
        val login = AuthAPIHelper.loginViaJWT(token) ?: return null
        storage.saveJWTToken(token)
        return SessionRules.withXmppUsername(
            login.user.toUser().copy(
                token = login.token,
                refreshToken = login.refreshToken,
                fileToken = login.fileToken
            )
        ).takeIf { SessionRules.hasXmppCredentials(it) }
    }

    /** `/users/my` with the candidate's token, rotating it once when it is refused. */
    private suspend fun hydrate(candidate: User, endpoint: String?): User? {
        var session = candidate
        fun usable(user: User): User? = user.takeIf { SessionRules.hasXmppCredentials(it) }
        val token = session.token
        if (!token.isNullOrBlank()) {
            try {
                return MyUserHelper.fetch(token, endpoint)?.let { usable(SessionRules.mergeProfile(session, it)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ApiStatusException) {
                if (!e.isAuth) return usable(session)
            } catch (e: Exception) {
                return usable(session)
            }
        }
        val refresh = session.refreshToken?.takeIf { it.isNotBlank() } ?: return usable(session)
        return try {
            val rotated = AuthRefresh.refreshDetached(refresh)
            session = session.copy(
                token = rotated.token,
                refreshToken = rotated.refreshToken,
                fileToken = rotated.fileToken ?: session.fileToken,
                xmppPassword = rotated.xmppPassword?.takeIf { it.isNotBlank() } ?: session.xmppPassword
            )
            val profile = runCatching { MyUserHelper.fetch(rotated.token, endpoint) }.getOrNull()
            usable(if (profile != null) SessionRules.mergeProfile(session, profile) else session)
        } catch (e: CancellationException) {
            throw e
        } catch (e: RefreshFatalError) {
            null
        } catch (e: Exception) {
            Log.w(TAG, "Session restore failed: ${e.message}")
            null
        }
    }
}
