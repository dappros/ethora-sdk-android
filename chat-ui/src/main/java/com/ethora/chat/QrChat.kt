package com.ethora.chat

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.ethora.chat.core.store.ChatStore

/**
 * Links and QR codes that open a chat: `https://your.site/anything?qrChatId=<chat name>`. The chat
 * is remembered until somebody is signed in and the host shows the chat screen.
 */
object QrChat {
    private const val PREFS = "ethora_qr_chat"
    private const val KEY = "qrChatId"
    private val CHAT_ID = Regex("[A-Za-z0-9._-]{1,200}")

    /** Call with the URL the app was opened with. False when it names no chat. */
    @JvmStatic
    fun handleUrl(context: Context, url: String?): Boolean {
        val uri = url?.let { runCatching { Uri.parse(it) }.getOrNull() }?.takeIf { it.isHierarchical } ?: return false
        val id = validId(uri.getQueryParameter(KEY)) ?: return false
        prefs(context).edit().putString(KEY, id).apply()
        return true
    }

    /** The room to open, once; null when no link is waiting. */
    @JvmStatic
    fun takePendingRoomJid(context: Context, conference: String? = null): String? {
        val id = prefs(context).getString(KEY, null) ?: return null
        val domain = conference?.takeIf { it.isNotBlank() } ?: ChatStore.getEffectiveXmppSettings().conference
        prefs(context).edit().remove(KEY).apply()
        return "$id@$domain"
    }

    /** A chat name only: the value comes from a link anybody can make. */
    internal fun validId(value: String?): String? = value?.trim()?.takeIf { CHAT_ID.matches(it) }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

/**
 * Hands the chat of a pending QR link to [onOpenRoom] (RN `useQRCodeChat`).
 * Returns true once a chat was opened this way.
 */
@Composable
fun useQrCodeChat(conference: String? = null, onOpenRoom: (roomJid: String) -> Unit): Boolean {
    val context = LocalContext.current
    val open by rememberUpdatedState(onOpenRoom)
    var wasAutoSelected by remember { mutableStateOf(false) }
    LaunchedEffect(conference) {
        QrChat.takePendingRoomJid(context, conference)?.let {
            open(it)
            wasAutoSelected = true
        }
    }
    return wasAutoSelected
}
