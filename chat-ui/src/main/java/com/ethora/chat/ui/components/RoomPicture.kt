package com.ethora.chat.ui.components

import android.content.Context
import android.net.Uri
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.networking.AuthAPIHelper
import com.ethora.chat.core.networking.RoomManagementAPIHelper
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.UserStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Room picture from the chat profile (web F16): upload, then `PATCH /v1/chats/my/{name}`
 * with the location, and only then change the local room. The legacy XMPP room-image IQ is
 * not sent from here (it can make the server emit a destroy presence).
 */
internal object RoomPicture {
    suspend fun replace(context: Context, uri: Uri, room: Room): Boolean = withContext(Dispatchers.IO) {
        val token = UserStore.token.value ?: return@withContext false
        val mime = context.contentResolver.getType(uri) ?: "image/png"
        val file = File(context.cacheDir, "room-avatar-${System.currentTimeMillis()}")
        try {
            context.contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { input.copyTo(it) } }
                ?: return@withContext false
            val uploaded = runCatching {
                AuthAPIHelper.uploadFile(file, mime, token, chatName = room.jid.substringBefore('@'))
            }.getOrNull() ?: return@withContext false
            val location = uploaded.location.takeIf { it.isNotBlank() } ?: return@withContext false
            val ok = runCatching { RoomManagementAPIHelper.patchRoom(room.jid.substringBefore('@'), picture = location) }.isSuccess
            if (ok) RoomStore.getRoomByJid(room.jid)?.let { RoomStore.updateRoom(it.copy(icon = location, picture = location)) }
            ok
        } finally {
            file.delete()
        }
    }

    suspend fun remove(room: Room): Boolean = withContext(Dispatchers.IO) {
        val ok = runCatching { RoomManagementAPIHelper.patchRoom(room.jid.substringBefore('@'), picture = "") }.isSuccess
        if (ok) RoomStore.getRoomByJid(room.jid)?.let { RoomStore.updateRoom(it.copy(icon = null, picture = "")) }
        ok
    }
}
