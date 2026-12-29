package com.ethora.chat.core.config

import androidx.compose.runtime.Composable

/**
 * Chat header additional element configuration
 * Mirrors web: { enabled: boolean, element: any }
 */
data class ChatHeaderAdditionalConfig(
    val enabled: Boolean,
    /** Drawn under the chat header. */
    val element: (@Composable () -> Unit)? = null
)
