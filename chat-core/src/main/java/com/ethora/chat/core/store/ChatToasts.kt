package com.ethora.chat.core.store

import com.ethora.chat.core.i18n.ChatI18n
import com.ethora.chat.core.i18n.resolveUiLocale
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Short user notices raised from logic that has no screen of its own (send pipeline, call
 * booking, blocking). The chat root shows them; texts are already localized.
 */
object ChatToasts {
    data class Toast(
        val text: String,
        val title: String? = null,
        val isError: Boolean = false,
        val long: Boolean = false,
        val isSuccess: Boolean = false
    )

    private val _events = MutableSharedFlow<Toast>(extraBufferCapacity = 16)
    val events: SharedFlow<Toast> = _events.asSharedFlow()

    fun show(toast: Toast) {
        _events.tryEmit(toast)
    }

    /** Localized toast by string key, in the current UI language. */
    fun showKey(key: String, isError: Boolean = false, titleKey: String? = null, vars: Map<String, Any>? = null, long: Boolean = false, isSuccess: Boolean = false) {
        show(Toast(text = tr(key, vars), title = titleKey?.let { tr(it) }, isError = isError, long = long, isSuccess = isSuccess))
    }

    /** Translates [key] with the current config and reader languages. */
    fun tr(key: String, vars: Map<String, Any>? = null): String {
        val config = ChatStore.getConfig()
        val locale = resolveUiLocale(config, ReaderLanguageStore.uiLanguage.value, ReaderLanguageStore.chatLanguage.value)
        return ChatI18n.translateKey(key, locale, config?.i18n?.strings, vars)
    }
}
