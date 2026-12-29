package com.ethora.chat.core.util

import com.ethora.chat.core.config.ChatConfig

/** `ChatConfig.messageTextFilter`: the host's last word on how a message text is shown. */
object MessageTextFilter {
    /** The text to show. A filter that is off or throws leaves [text] as it is. */
    fun apply(text: String, config: ChatConfig?): String {
        val filter = config?.messageTextFilter?.takeIf { it.enabled } ?: return text
        return runCatching { filter.filterFunction(text) }.getOrDefault(text)
    }
}
