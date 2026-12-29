package com.ethora.chat.core.store

import android.content.Context
import android.content.SharedPreferences
import com.ethora.chat.core.config.ChatColorScheme
import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.config.resolveDarkTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The appearance picked in settings. Kept on the device, across sign-outs; null = never picked. */
object ThemePreference {
    private const val PREFS = "ethora_chat_ui"
    private const val KEY = "color_scheme"

    private val _picked = MutableStateFlow<ChatColorScheme?>(null)
    val picked: StateFlow<ChatColorScheme?> = _picked.asStateFlow()

    private var prefs: SharedPreferences? = null

    @Synchronized
    fun init(context: Context) {
        if (prefs != null) return
        val store = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = store
        _picked.value = store.getString(KEY, null)?.let { saved -> ChatColorScheme.entries.firstOrNull { it.name == saved } }
    }

    fun set(scheme: ChatColorScheme) {
        _picked.value = scheme
        prefs?.edit()?.putString(KEY, scheme.name)?.apply()
    }

    /** The user's pick wins over the host's scheme, unless the host hides the choice. */
    fun effective(config: ChatConfig?, picked: ChatColorScheme?): ChatColorScheme {
        if (picked != null && config?.hideAppearance != true) return picked
        return when (resolveDarkTheme(config?.colorScheme, config?.forceDarkTheme)) {
            true -> ChatColorScheme.DARK
            false -> ChatColorScheme.LIGHT
            null -> ChatColorScheme.SYSTEM
        }
    }
}
