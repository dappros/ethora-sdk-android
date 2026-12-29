package com.ethora.chat.ui.components

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomType
import com.ethora.chat.core.models.createRoomFromApi
import com.ethora.chat.core.networking.AuthAPIHelper
import com.ethora.chat.core.networking.RoomsAPIHelper
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.ChatToasts
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.UserStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

/** Creates chats for the room list. The list itself is loaded once, globally, in EthoraChat.kt. */
class RoomListViewModel : ViewModel() {
    private val _creating = MutableStateFlow(false)

    /** A chat is being created: the form stays open until it is done. */
    val creating: StateFlow<Boolean> = _creating.asStateFlow()

    /**
     * Creates a room (web `NewChatModal.handleCreateRoom`): picture first, then the room.
     * [onCreated] runs only on success; a failed picture upload stops before the room is made.
     */
    fun createRoom(
        title: String,
        type: RoomType,
        description: String? = null,
        picturePath: String? = null,
        members: List<String>? = null,
        onCreated: (Room) -> Unit = {}
    ) {
        if (_creating.value) return
        _creating.value = true
        viewModelScope.launch {
            try {
                val picture = picturePath?.let { path ->
                    uploadPicture(File(path)) ?: run {
                        ChatToasts.showKey("toast.failedToUploadImage", isError = true)
                        return@launch
                    }
                }
                val api = RoomsAPIHelper.createRoom(
                    title = title,
                    type = type,
                    description = description ?: "No description",
                    picture = picture.orEmpty(),
                    members = members
                )
                val room = createRoomFromApi(api, ChatStore.getEffectiveConference(), members?.size ?: 0)
                RoomStore.addRoom(room)
                ChatToasts.showKey("toast.roomCreatedSuccess", isSuccess = true)
                onCreated(RoomStore.getRoomByJid(room.jid) ?: room)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RoomListViewModel", "Failed to create room", e)
                ChatToasts.showKey("toast.failedToCreateRoom", isError = true)
            } finally {
                _creating.value = false
            }
        }
    }

    private suspend fun uploadPicture(file: File): String? {
        val token = UserStore.token.value ?: return null
        return try {
            AuthAPIHelper.uploadFile(file = file, mimeType = imageMimeType(file.name), token = token)
                ?.location?.takeIf { it.isNotBlank() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("RoomListViewModel", "Picture upload failed", e)
            null
        }
    }

    private fun imageMimeType(fileName: String): String = when (fileName.substringAfterLast('.', "").lowercase()) {
        "png" -> "image/png"
        "gif" -> "image/gif"
        "webp" -> "image/webp"
        else -> "image/jpeg"
    }
}
