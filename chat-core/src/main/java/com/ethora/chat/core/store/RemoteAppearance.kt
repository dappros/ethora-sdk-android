package com.ethora.chat.core.store

import android.util.Log
import com.ethora.chat.core.config.BackgroundChatConfig
import com.ethora.chat.core.config.ChatColorScheme
import com.ethora.chat.core.config.ChatColors
import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.config.ChatHeaderSettingsConfig
import com.ethora.chat.core.config.ChatTypographyConfig
import com.ethora.chat.core.config.CustomTypingIndicatorConfig
import com.ethora.chat.core.config.TranslationsConfig
import com.ethora.chat.core.config.TypingIndicatorPosition
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Server-published look of the chat (web `useRemoteAppearance`, `liveConfig.ts`, C1/C2).
 * Only allowlisted visual keys with valid values are kept; the record is laid over the host
 * config by [ChatStore.setConfig], so a later host config keeps the server's values.
 */
object RemoteAppearance {
    private const val TAG = "RemoteAppearance"
    private const val DEBOUNCE_MS = 300L
    private val APP_ID = Regex("^[A-Za-z0-9_-]{1,64}$")
    private val VERSION = Regex("^[A-Za-z0-9._-]{1,40}$")
    private val COLOR = Regex("^(#?[0-9a-f]{3,8}|(rgb|rgba|hsl|hsla)\\([0-9.,%\\s/]+\\)|[a-z]{3,20})$", RegexOption.IGNORE_CASE)
    private val FONT_FAMILY = Regex("^[\\p{L}\\p{N} ,'\"_-]{1,120}$")
    private val FONT_SIZE = Regex("^(\\d+(?:\\.\\d+)?)(px|rem|em)?$")
    private val GOOGLE_FONT = Regex("^[A-Za-z0-9 +]{1,80}$")
    private val CONTROL = Regex("[\\u0000-\\u001F\\u007F]")

    private val COLOR_KEYS = setOf(
        "colors.primary", "colors.secondary", "colors.icons", "colors.iconsBg", "colors.ownMessageBackground",
        "colors.otherMessageBackground", "colors.inputBackground", "backgroundChat.color"
    )
    private val BOOL_KEYS = setOf(
        "disableHeader", "disableMedia", "disableRooms", "disableRoomMenu", "disableNewChatButton", "disableUserCount",
        "disableTypingIndicator", "disableProfilesInteractions", "chatHeaderBurgerMenu", "chatHeaderSettings.hideSearch",
        "blockMessageSendingWhenProcessing", "customTypingIndicator.enabled", "translates.enabled", "secondarySendButton.enabled"
    )

    /** Allowlisted, validated record (dotted key -> normalized value). */
    @Volatile
    var record: Map<String, Any> = emptyMap()
        private set
    @Volatile private var shownVersion: String? = null

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val seq = AtomicInteger(0)
    private val seenVersions = ConcurrentHashMap<String, String>()
    private val debounce = ConcurrentHashMap<String, Job>()

    // ---- Validation (pure) ----

    fun normalize(key: String, raw: Any?): Any? {
        val text = when (raw) {
            is String -> raw.trim()
            is Boolean, is Number -> raw.toString()
            else -> return null
        }
        return when {
            key == "colorScheme" -> text.lowercase().takeIf { it in setOf("light", "dark", "system") }
            key in COLOR_KEYS -> text.takeIf { COLOR.matches(it) }
            key in BOOL_KEYS -> when (text.lowercase()) {
                "true", "1", "yes" -> true
                "false", "0", "no" -> false
                else -> null
            }
            key == "typography.fontFamily" -> text.takeIf { FONT_FAMILY.matches(it) }
            key == "typography.googleFontsFamily" -> text.takeIf { GOOGLE_FONT.matches(it) }
            key == "typography.fontSize" -> FONT_SIZE.find(text)?.let { m ->
                val n = m.groupValues[1].toDouble() * if (m.groupValues[2] == "rem" || m.groupValues[2] == "em") 16 else 1
                (Math.round(n * 100) / 100.0).takeIf { it > 0 && it <= 96 }
            }
            key == "customTypingIndicator.text" -> text.takeIf { it.length <= 80 && !CONTROL.containsMatchIn(it) }
            key == "customTypingIndicator.position" -> text.lowercase().takeIf { it in setOf("bottom", "top", "overlay", "floating") }
            else -> null
        }
    }

    /** Web `parseRemoteConfigRecord`: keeps only allowlisted keys with valid values. */
    fun parseRecord(config: JsonElement?): Map<String, Any> {
        val obj = config?.takeIf { it.isJsonObject }?.asJsonObject ?: return emptyMap()
        val out = LinkedHashMap<String, Any>()
        for ((key, value) in obj.entrySet()) {
            if (!value.isJsonPrimitive) continue
            val p = value.asJsonPrimitive
            val raw: Any = when {
                p.isBoolean -> p.asBoolean
                p.isNumber -> p.asNumber
                else -> p.asString
            }
            normalize(key, raw)?.let { out[key] = it }
        }
        return out
    }

    /** Lays [record] over [config]; the server wins for the keys it holds. */
    fun apply(config: ChatConfig, record: Map<String, Any>): ChatConfig {
        if (record.isEmpty()) return config
        fun str(k: String) = record[k] as? String
        fun bool(k: String) = record[k] as? Boolean
        var c = config
        str("colorScheme")?.let { c = c.copy(colorScheme = ChatColorScheme.valueOf(it.uppercase())) }
        if (record.keys.any { it.startsWith("colors.") }) {
            val base = c.colors ?: ChatColors(primary = str("colors.primary") ?: "#0052CD", secondary = str("colors.secondary") ?: "#2775EA")
            c = c.copy(
                colors = base.copy(
                    primary = str("colors.primary") ?: base.primary,
                    secondary = str("colors.secondary") ?: base.secondary,
                    icons = str("colors.icons") ?: base.icons,
                    ownMessageBackground = str("colors.ownMessageBackground") ?: base.ownMessageBackground,
                    otherMessageBackground = str("colors.otherMessageBackground") ?: base.otherMessageBackground,
                    inputBackground = str("colors.inputBackground") ?: base.inputBackground
                )
            )
        }
        str("backgroundChat.color")?.let { c = c.copy(backgroundChat = (c.backgroundChat ?: BackgroundChatConfig()).copy(color = it)) }
        if (record.keys.any { it.startsWith("typography.") }) {
            val t = c.typography ?: ChatTypographyConfig()
            c = c.copy(
                typography = t.copy(
                    googleFontsFamily = str("typography.googleFontsFamily") ?: str("typography.fontFamily") ?: t.googleFontsFamily,
                    fontSize = (record["typography.fontSize"] as? Double)?.toFloat() ?: t.fontSize
                )
            )
        }
        bool("disableHeader")?.let { c = c.copy(disableHeader = it) }
        bool("disableMedia")?.let { c = c.copy(disableMedia = it) }
        bool("disableRooms")?.let { c = c.copy(disableRooms = it) }
        bool("disableRoomMenu")?.let { c = c.copy(disableRoomMenu = it) }
        bool("disableNewChatButton")?.let { c = c.copy(disableNewChatButton = it) }
        bool("disableUserCount")?.let { c = c.copy(disableUserCount = it) }
        bool("disableTypingIndicator")?.let { c = c.copy(disableTypingIndicator = it) }
        bool("disableProfilesInteractions")?.let { c = c.copy(disableProfilesInteractions = it) }
        bool("chatHeaderBurgerMenu")?.let { c = c.copy(chatHeaderBurgerMenu = it) }
        bool("chatHeaderSettings.hideSearch")?.let {
            c = c.copy(chatHeaderSettings = (c.chatHeaderSettings ?: ChatHeaderSettingsConfig()).copy(hideSearch = it))
        }
        bool("blockMessageSendingWhenProcessing")?.let { on ->
            c = c.copy(blockMessageSendingWhenProcessing = c.blockMessageSendingWhenProcessing?.copy(enabled = on)
                ?: com.ethora.chat.core.config.BlockMessageSendingConfig(enabled = on))
        }
        if (record.keys.any { it.startsWith("customTypingIndicator.") }) {
            val ti = c.customTypingIndicator ?: CustomTypingIndicatorConfig(enabled = false)
            c = c.copy(
                customTypingIndicator = ti.copy(
                    enabled = bool("customTypingIndicator.enabled") ?: ti.enabled,
                    text = str("customTypingIndicator.text") ?: ti.text,
                    position = str("customTypingIndicator.position")?.let { TypingIndicatorPosition.valueOf(it.uppercase()) } ?: ti.position
                )
            )
        }
        bool("translates.enabled")?.let { on ->
            c = c.copy(translates = c.translates?.copy(enabled = on) ?: TranslationsConfig(enabled = on))
        }
        bool("secondarySendButton.enabled")?.let { on -> c.secondarySendButton?.let { c = c.copy(secondarySendButton = it.copy(enabled = on)) } }
        return c
    }

    // ---- Lifecycle ----

    /** `{origin}` = remoteAppearance.baseUrl ?: config.baseUrl, without `/v1` or `/v2`. */
    internal fun origin(config: ChatConfig): String =
        (config.remoteAppearance?.baseUrl ?: config.baseUrl ?: "https://api.chat.ethora.com/v1")
            .trim().trimEnd('/').replace(Regex("/v[12]$", RegexOption.IGNORE_CASE), "").trimEnd('/')

    /** Reads the record for the configured app (newest read wins). Failure keeps the current look. */
    fun refresh(version: String? = null) {
        val config = ChatStore.getConfig() ?: return
        val remote = config.remoteAppearance ?: return
        if (!APP_ID.matches(remote.appId)) return
        val mine = seq.incrementAndGet()
        scope.launch {
            try {
                val v = version?.takeIf { VERSION.matches(it) }?.let { "&v=${URLEncoder.encode(it, "UTF-8")}" }.orEmpty()
                val url = URL("${origin(config)}/v2/chat-component/config?appId=${URLEncoder.encode(remote.appId, "UTF-8")}$v")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    setRequestProperty("Accept", "application/json")
                    useCaches = false
                    connectTimeout = 15_000
                    readTimeout = 15_000
                }
                val body = try {
                    if (conn.responseCode !in 200..299) throw IllegalStateException("HTTP ${conn.responseCode}")
                    conn.inputStream.bufferedReader().use { it.readText() }
                } finally {
                    conn.disconnect()
                }
                if (mine != seq.get()) return@launch
                val root = JsonParser.parseString(body).asJsonObject
                record = parseRecord(root.get("config"))
                shownVersion = root.get("version")?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { VERSION.matches(it) } ?: "0"
                ChatStore.reapplyRemoteAppearance()
            } catch (e: Exception) {
                Log.w(TAG, "remote appearance read failed", e)
            }
        }
    }

    /** `chat-component-config-updated` (already trust-checked by the caller). */
    fun onConfigUpdatedEvent(appId: String?, version: String?) {
        if (appId == null || !APP_ID.matches(appId) || version == null || !VERSION.matches(version)) return
        val config = ChatStore.getConfig() ?: return
        if (appId != config.appId && appId != config.remoteAppearance?.appId) return
        if (seenVersions[appId] == version) return
        debounce.remove(appId)?.cancel()
        debounce[appId] = scope.launch {
            delay(DEBOUNCE_MS)
            if (seenVersions[appId] == version) return@launch
            seenVersions[appId] = version
            try {
                ChatStore.getConfig()?.eventHandlers?.onChatComponentConfigUpdated?.invoke(appId, version)
            } catch (e: Exception) {
                Log.w(TAG, "onChatComponentConfigUpdated threw", e)
            }
            if (appId == ChatStore.getConfig()?.remoteAppearance?.appId && version != shownVersion) refresh(version)
        }
    }

    fun reset() {
        record = emptyMap()
        shownVersion = null
        seenVersions.clear()
        seq.incrementAndGet()
    }
}
