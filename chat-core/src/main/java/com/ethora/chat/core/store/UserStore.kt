package com.ethora.chat.core.store

import com.ethora.chat.core.models.User
import com.ethora.chat.core.persistence.ChatPersistenceManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * User store for managing current user state
 * Persists user to DataStore (matches web: redux-persist with localStorage)
 */
object UserStore {
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    // Selected user for profile view
    private val _selectedUser = MutableStateFlow<User?>(null)
    val selectedUser: StateFlow<User?> = _selectedUser.asStateFlow()
    
    // Persistence manager
    private var persistenceManager: ChatPersistenceManager? = null
    private val persistenceScope = CoroutineScope(Dispatchers.IO.limitedParallelism(1) + SupervisorJob())
    
    /**
     * Initialize with persistence manager
     */
    @Synchronized
    fun initialize(persistence: ChatPersistenceManager) {
        if (persistenceManager === persistence) {
            android.util.Log.d("UserStore", "↻ UserStore already initialized with this ChatPersistenceManager")
            return
        }
        persistenceManager = persistence
        android.util.Log.d("UserStore", "✅ UserStore initialized with ChatPersistenceManager")
    }
    
    /**
     * Load user from persistence
     */
    suspend fun loadUserFromPersistence(): User? {
        return try {
            val persistence = persistenceManager
            if (persistence != null) {
                val persistedUser = persistence.loadUser()
                val (token, refreshToken) = persistence.loadTokens()
                if (persistedUser != null) {
                    val userWithTokens = persistedUser.copy(
                        token = token,
                        refreshToken = refreshToken
                    )
                    android.util.Log.d("UserStore", "📂 Loaded user from persistence")
                    userWithTokens
                } else {
                    null
                }
            } else {
                android.util.Log.w("UserStore", "⚠️ ChatPersistenceManager not initialized, cannot load from persistence")
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("UserStore", "❌ Error loading user from persistence", e)
            null
        }
    }
    
    /**
     * Persist user (background, non-blocking)
     */
    private fun persistUser() {
        val persistence = persistenceManager ?: return
        persistenceScope.launch {
            try {
                persistence.saveUser(_currentUser.value)
            } catch (e: Exception) {
                android.util.Log.e("UserStore", "❌ Error persisting user", e)
            }
        }
    }
    
    /**
     * Persist tokens (background, non-blocking)
     */
    private fun persistTokens() {
        val persistence = persistenceManager ?: return
        persistenceScope.launch {
            try {
                persistence.saveTokens(_token.value, _refreshToken.value)
            } catch (e: Exception) {
                android.util.Log.e("UserStore", "❌ Error persisting tokens", e)
            }
        }
    }
    
    /**
     * Set selected user (for profile view)
     */
    fun setSelectedUser(user: User?) {
        _selectedUser.value = user
    }
    
    /**
     * Clear selected user
     */
    fun clearSelectedUser() {
        _selectedUser.value = null
    }

    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    private val _refreshToken = MutableStateFlow<String?>(null)
    val refreshToken: StateFlow<String?> = _refreshToken.asStateFlow()

    private val _fileToken = MutableStateFlow<String?>(null)
    /** Viewer's fileToken for secure media URLs. Observed by media composables. */
    val fileToken: StateFlow<String?> = _fileToken.asStateFlow()

    /** Session start: the profile's languages win when the Language card is enabled (web: profile is the truth). */
    private fun applyProfileLanguages(user: User?) {
        val languagesEnabled = ChatStore.getConfig()?.settings?.languages?.enabled == true
        ReaderLanguageStore.applyProfile(user?.appLanguage, user?.chatLanguage, languagesEnabled)
    }

    /** Signing in as somebody else must not show the previous account's chats. */
    private fun dropOtherAccountData(next: User?) {
        val previous = _currentUser.value ?: return
        if (next == null || com.ethora.chat.core.service.SessionRules.sameAccount(previous, next)) return
        com.ethora.chat.core.xmpp.OutboundSendQueue.clear()
        RoomStore.clear()
        MessageStore.clear()
        PendingMediaSendQueue.clear(deleteLocalFiles = true)
        ScrollPositionStore.clearAll()
        MessageLoader.reset()
        InitBeforeLoadFlow.reset()
    }

    /**
     * Set current user
     */
    fun setUser(user: User?) {
        dropOtherAccountData(user)
        _currentUser.value = user
        _token.value = user?.token
        _refreshToken.value = user?.refreshToken
        _fileToken.value = user?.fileToken
        applyProfileLanguages(user)
        // Persist user (background)
        persistUser()
        persistTokens()
        RoomStore.recomputeUnreadForAllRooms()
    }

    /**
     * Set user from login response
     */
    fun setUserFromLoginResponse(
        user: User,
        token: String,
        refreshToken: String
    ) {
        dropOtherAccountData(user)
        _currentUser.value = user.copy(token = token, refreshToken = refreshToken)
        _token.value = token
        _refreshToken.value = refreshToken
        _fileToken.value = user.fileToken
        applyProfileLanguages(user)
        // Persist user and tokens (background)
        persistUser()
        persistTokens()
        RoomStore.recomputeUnreadForAllRooms()
    }
    
    /**
     * Set user from login response (convenience method)
     */
    fun setUser(loginResponse: com.ethora.chat.core.networking.LoginResponse) {
        val user = loginResponse.user.toUser().copy(
            token = loginResponse.token,
            refreshToken = loginResponse.refreshToken,
            fileToken = loginResponse.fileToken
        )
        setUserFromLoginResponse(user, loginResponse.token, loginResponse.refreshToken)
    }

    /**
     * Update tokens
     */
    fun updateTokens(token: String, refreshToken: String?, fileToken: String? = null) {
        _token.value = token
        refreshToken?.let { _refreshToken.value = it }
        fileToken?.let { _fileToken.value = it }
        // Keep current user in sync so persisted user object remains valid across restarts.
        _currentUser.value = _currentUser.value?.copy(
            token = token,
            refreshToken = refreshToken ?: _currentUser.value?.refreshToken,
            fileToken = fileToken ?: _currentUser.value?.fileToken
        )
        // Persist tokens (background)
        persistTokens()
        // Persist user (background) so token fields stay consistent on restore.
        persistUser()
        RoomStore.recomputeUnreadForAllRooms()
    }

    /**
     * Apply a rotated session and WAIT for persistence. Refresh-token rotation
     * must reach storage before the caller uses the new tokens, because the
     * backend treats a re-presented old refresh token as theft.
     */
    suspend fun applyRotatedSession(
        token: String,
        refreshToken: String,
        fileToken: String? = null,
        xmppPassword: String? = null
    ) {
        _token.value = token
        _refreshToken.value = refreshToken
        val updated = _currentUser.value?.copy(
            token = token,
            refreshToken = refreshToken,
            fileToken = fileToken ?: _currentUser.value?.fileToken,
            xmppPassword = xmppPassword ?: _currentUser.value?.xmppPassword
        )
        _currentUser.value = updated
        persistenceManager?.saveTokens(token, refreshToken)
        updated?.let { persistenceManager?.saveUser(it) }
    }

    /** Store a fresh XMPP password (from `POST users/xmpp-token`) and persist it. */
    suspend fun applyXmppPassword(xmppPassword: String) {
        val updated = _currentUser.value?.copy(xmppPassword = xmppPassword) ?: return
        _currentUser.value = updated
        persistenceManager?.saveUser(updated)
    }

    /**
     * Clear user data
     */
    fun clear() {
        // Trust & Safety and blocking state belong to the session (web resets them on logout).
        TrustSafetyStore.reset()
        SuspendedPeers.reset()
        BlockedUsers.reset()
        AccountStatus.reset()
        _currentUser.value = null
        _token.value = null
        _refreshToken.value = null
        _fileToken.value = null
        _selectedUser.value = null
        UserDirectory.reset()
        persistUser()
        persistTokens()
    }
    
    /**
     * Get persistence manager (for LogoutService)
     */
    internal fun getPersistenceManager(): ChatPersistenceManager? {
        return persistenceManager
    }
}
