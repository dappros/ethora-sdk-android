package com.ethora.chat.core.push

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import org.bouncycastle.util.encoders.Base64
import java.security.SecureRandom

/**
 * The device key for encrypted pushes: one X25519 pair per install, kept in
 * EncryptedSharedPreferences (RN `push/pushKeyStore.ts`). The public half goes to the push
 * service with the token; the secret half never leaves the device.
 */
object PushKeyStore {
    private const val TAG = "PushKeyStore"
    private const val PREFS = "ethora_push_keys"
    private const val KEY_SECRET = "ethora_push_secret_key"

    @Volatile private var prefs: SharedPreferences? = null

    @Synchronized
    private fun open(context: Context): SharedPreferences? {
        prefs?.let { return it }
        return try {
            val app = context.applicationContext
            val master = MasterKey.Builder(app).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
            EncryptedSharedPreferences.create(
                app, PREFS, master,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            ).also { prefs = it }
        } catch (e: Exception) {
            Log.w(TAG, "The device key store is not available", e)
            null
        }
    }

    /** The stored pair, or null when there is none (or it is not readable). */
    fun load(context: Context): SealedPush.Key? = try {
        open(context)?.getString(KEY_SECRET, null)
            ?.let { Base64.decode(it) }
            ?.takeIf { it.size == SealedBox.KEY_BYTES }
            ?.let { SealedPush.Key(SealedBox.publicKeyOf(it), it) }
    } catch (e: Exception) {
        Log.w(TAG, "Reading the device key failed", e)
        null
    }

    /** Base64 of the public key, creating the pair on first use; null when it cannot be kept. */
    @Synchronized
    fun ensurePublicKey(context: Context): String? {
        load(context)?.let { return Base64.toBase64String(it.publicKey) }
        val store = open(context) ?: return null
        val secret = ByteArray(SealedBox.KEY_BYTES).also { SecureRandom().nextBytes(it) }
        store.edit().putString(KEY_SECRET, Base64.toBase64String(secret)).commit()
        // Registered only once it reads back: a push sealed for a lost key could never open.
        return load(context)?.takeIf { it.secretKey.contentEquals(secret) }?.let { Base64.toBase64String(it.publicKey) }
    }

    /** Removes the pair; register the token again afterwards. */
    fun clear(context: Context) {
        open(context)?.edit()?.remove(KEY_SECRET)?.commit()
    }
}
