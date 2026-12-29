package com.ethora.chat.core.store

import com.ethora.chat.core.models.LastMessage
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.MessageAttachment
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomMember
import com.ethora.chat.core.models.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Date

class RoomPreviewTest {
    private val room = Room(
        id = "r", jid = "r@conf", name = "r", title = "Room",
        members = listOf(RoomMember(id = "1", firstName = "Ann", lastName = "Lee", xmppUsername = "app_1"))
    )
    private val t: (String, Map<String, Any>?) -> String = { key, vars -> if (vars == null) key else "$key$vars" }

    private fun message(body: String = "", change: Message.() -> Message = { this }) = Message(
        id = "m", user = User(id = "app_1", xmppUsername = "app_1"), date = Date(1), body = body, roomJid = "r@conf"
    ).change()

    @Test
    fun textDropsMarkupAndNamesTheSender() {
        val preview = RoomPreview.of(message("**Hi** [there](https://x.y)\n- `one`"), room, t)
        assertEquals("Hi there one", preview.text)
        assertEquals("Ann Lee", preview.sender)
    }

    @Test
    fun snakeCaseAndMathStayAsTyped() {
        assertEquals("my_file_name 2 * 3 * 4", RoomPreview.plainText("my_file_name 2 * 3 * 4"))
    }

    @Test
    fun senderWithoutNameIsLeftOut() {
        val unknown = message("x") { copy(user = User(id = "app_9", xmppUsername = "app_9")) }
        assertNull(RoomPreview.of(unknown, room, t).sender)
    }

    @Test
    fun mediaKinds() {
        val image = RoomPreview.of(message { copy(mimetype = "image/png", location = "u", originalName = "a.png") }, room, t)
        assertEquals(RoomPreview.Kind.IMAGE, image.kind)
        assertEquals("a.png", image.text)
        assertEquals("u", image.thumbnail)
        val voice = RoomPreview.of(message { copy(mimetype = "application/octet-stream", originalName = "v") }, room, t)
        assertEquals("lastMessage.voice", voice.text)
    }

    @Test
    fun sensitivePictureHasNoThumbnail() {
        assertNull(RoomPreview.of(message { copy(mimetype = "image/png", location = "u", isSensitive = true) }, room, t).thumbnail)
    }

    @Test
    fun severalFilesAreCounted() {
        val files = List(3) { MessageAttachment(location = "u$it", mimetype = "image/png") }
        assertEquals("attachment.count{count=3}", RoomPreview.of(message { copy(attachments = files) }, room, t).text)
    }

    @Test
    fun latestSkipsDeletedAndTheSeparator() {
        val shown = message("a")
        val list = listOf(shown, message("b") { copy(id = "2", isDeleted = true) }, message { copy(id = "delimiter-new") })
        assertEquals(shown, RoomPreview.latest(list))
    }

    @Test
    fun storedLastMessage() {
        assertEquals("a b", RoomPreview.of(LastMessage(body = "a\nb"), t).text)
    }
}
