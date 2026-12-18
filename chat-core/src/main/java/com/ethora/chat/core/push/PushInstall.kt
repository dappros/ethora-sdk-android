package com.ethora.chat.core.push

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.security.SecureRandom

/**
 * One push token per install (RN `pushInstallStore.ts`). The install id is 16 random bytes
 * (32 hex chars), kept in the app's no-backup directory so it never travels to another
 * device through a backup; it is sent only after it reads back correctly.
 *
 * Also remembers the last registrations (max 8) so a rotated token can be released.
 */
object PushInstall {
    private const val DEVICE_ID_FILE = "ethora_push_device_id"
    private const val REGISTRATIONS_FILE = "ethora_push_registrations"
    private const val MAX_REMEMBERED = 8
    private val DEVICE_ID = Regex("^[0-9a-f]{32}$")

    data class Registration(
        val token: String,
        val tokenType: String?,
        val appId: String,
        val xmppUsername: String,
        val server: String
    )

    @Volatile private var dir: File? = null
    @Volatile private var cachedId: String? = null

    fun init(context: Context) {
        dir = context.applicationContext.noBackupFilesDir
    }

    /** The install id, created once; null when storage is not available or does not keep it. */
    @Synchronized
    fun deviceId(): String? {
        cachedId?.let { return it }
        val base = dir ?: return null
        val file = File(base, DEVICE_ID_FILE)
        val existing = runCatching { file.readText().trim() }.getOrNull()
        if (existing != null && DEVICE_ID.matches(existing)) return existing.also { cachedId = it }
        val bytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val fresh = bytes.joinToString("") { "%02x".format(it) }
        runCatching { file.writeText(fresh) }
        val readBack = runCatching { file.readText().trim() }.getOrNull()
        return readBack?.takeIf { it == fresh }?.also { cachedId = it }
    }

    fun remembered(): List<Registration> {
        val file = dir?.let { File(it, REGISTRATIONS_FILE) } ?: return emptyList()
        return runCatching {
            Gson().fromJson<List<Registration>>(file.readText(), object : TypeToken<List<Registration>>() {}.type)
        }.getOrNull().orEmpty()
    }

    fun saveRemembered(list: List<Registration>) {
        val file = dir?.let { File(it, REGISTRATIONS_FILE) } ?: return
        runCatching { file.writeText(Gson().toJson(list.takeLast(MAX_REMEMBERED))) }
    }

    /**
     * Older tokens of the same slot (chat vs VoIP) and the same account and server: these are
     * released after a new token registers. Never another account's or another server's.
     */
    fun staleFor(current: Registration, all: List<Registration>): List<Registration> =
        all.filter {
            it.token != current.token && it.appId == current.appId && it.xmppUsername == current.xmppUsername &&
                it.server == current.server && isVoip(it.tokenType) == isVoip(current.tokenType)
        }

    private fun isVoip(type: String?) = type == PushRegistration.TOKEN_TYPE_APNS_VOIP
}
