package com.ethora.chat.core.persistence

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

/**
 * Local storage utility using DataStore and EncryptedSharedPreferences for sensitive data
 */
private val Context.chatStorageDataStore: DataStore<Preferences> by preferencesDataStore(name = "chat_storage")

class LocalStorage(private val context: Context) {
    private val appContext = context.applicationContext
    
    // Encrypted storage for JWT tokens
    private val masterKey = MasterKey.Builder(appContext)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()
    
    private val encryptedPrefs: SharedPreferences = EncryptedSharedPreferences.create(
        appContext,
        "encrypted_chat_storage",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    companion object {
        private val USER_TOKEN_KEY = stringPreferencesKey("user_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val JWT_TOKEN_KEY = "jwt_token"
        private val LAST_SYNC_TIMESTAMP_KEY = stringPreferencesKey("last_sync_timestamp")
    }

    /**
     * Save user token
     */
    suspend fun saveUserToken(token: String) {
        appContext.chatStorageDataStore.edit { preferences ->
            // The key store may refuse: the session then ends with the app, never stored in clear text.
            val sealed = runCatching { SecretBox.device.seal(token) }.getOrNull()
            if (sealed != null) preferences[USER_TOKEN_KEY] = sealed else preferences.remove(USER_TOKEN_KEY)
        }
    }

    /**
     * Get user token
     */
    fun getUserToken(): Flow<String?> {
        return appContext.chatStorageDataStore.data.map { preferences ->
            SecretBox.device.open(preferences[USER_TOKEN_KEY])
        }
    }

    /**
     * Save refresh token
     */
    suspend fun saveRefreshToken(token: String) {
        appContext.chatStorageDataStore.edit { preferences ->
            // The key store may refuse: the session then ends with the app, never stored in clear text.
            val sealed = runCatching { SecretBox.device.seal(token) }.getOrNull()
            if (sealed != null) preferences[REFRESH_TOKEN_KEY] = sealed else preferences.remove(REFRESH_TOKEN_KEY)
        }
    }

    /**
     * Get refresh token
     */
    fun getRefreshToken(): Flow<String?> {
        return appContext.chatStorageDataStore.data.map { preferences ->
            SecretBox.device.open(preferences[REFRESH_TOKEN_KEY])
        }
    }

    /**
     * Save user ID
     */
    suspend fun saveUserId(userId: String) {
        appContext.chatStorageDataStore.edit { preferences ->
            preferences[USER_ID_KEY] = userId
        }
    }

    /**
     * Get user ID
     */
    fun getUserId(): Flow<String?> {
        return appContext.chatStorageDataStore.data.map { preferences ->
            preferences[USER_ID_KEY]
        }
    }

    /**
     * Save JWT token (encrypted)
     */
    fun saveJWTToken(token: String) {
        try {
            encryptedPrefs.edit().putString(JWT_TOKEN_KEY, token).apply()
            android.util.Log.d("LocalStorage", "💾 Saved JWT token (encrypted)")
        } catch (e: Exception) {
            android.util.Log.e("LocalStorage", "❌ Error saving JWT token", e)
        }
    }
    
    /**
     * Get JWT token (encrypted)
     */
    fun getJWTToken(): String? {
        return try {
            encryptedPrefs.getString(JWT_TOKEN_KEY, null)
        } catch (e: Exception) {
            android.util.Log.e("LocalStorage", "❌ Error getting JWT token", e)
            null
        }
    }
    
    /**
     * Clear JWT token
     */
    fun clearJWTToken() {
        try {
            encryptedPrefs.edit().remove(JWT_TOKEN_KEY).apply()
            android.util.Log.d("LocalStorage", "🗑️ Cleared JWT token")
        } catch (e: Exception) {
            android.util.Log.e("LocalStorage", "❌ Error clearing JWT token", e)
        }
    }
    
    /**
     * Save last sync timestamp
     */
    suspend fun saveLastSyncTimestamp(timestamp: Long) {
        appContext.chatStorageDataStore.edit { preferences ->
            preferences[LAST_SYNC_TIMESTAMP_KEY] = timestamp.toString()
        }
    }
    
    /**
     * Get last sync timestamp
     */
    suspend fun getLastSyncTimestamp(): Long? {
        return try {
            val timestampStr = appContext.chatStorageDataStore.data.first()[LAST_SYNC_TIMESTAMP_KEY]
            timestampStr?.toLongOrNull()
        } catch (e: Exception) {
            android.util.Log.e("LocalStorage", "❌ Error getting last sync timestamp", e)
            null
        }
    }
    
    /**
     * Clear all data
     */
    suspend fun clear() {
        appContext.chatStorageDataStore.edit { preferences ->
            preferences.clear()
        }
        clearJWTToken()
    }
}
