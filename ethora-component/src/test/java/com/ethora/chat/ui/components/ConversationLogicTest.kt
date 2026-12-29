package com.ethora.chat.ui.components

import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomMember
import com.ethora.chat.core.models.User
import com.ethora.chat.core.store.SenderDirectory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import java.util.Date

class ConversationLogicTest {
    private val jid = "room@conference.example.com"

    private fun msg(id: String, at: Long, user: User = User(id = "u")) =
        Message(id = id, user = user, date = Date(at), timestamp = at, body = id, roomJid = jid)

    private fun picture(id: String, at: Long) = msg(id, at).copy(
        isMediafile = "true", location = "https://files.example.com/$id.jpg", mimetype = "image/jpeg", fileName = "$id.jpg"
    )

    @Test
    fun localDividerGoesBeforeTheFirstUnseenMessage() {
        val messages = listOf(msg("a", 1), msg("b", 2), msg("c", 3))
        assertEquals(
            listOf("a", "b", "delimiter-new-local", "c"),
            withLocalDivider(messages, seenUpTo = 2).map { it.id }
        )
    }

    @Test
    fun noLocalDividerWithoutUnseenMessagesOrNextToAnother() {
        val messages = listOf(msg("a", 1), msg("b", 2))
        assertSame(messages, withLocalDivider(messages, null))
        assertSame(messages, withLocalDivider(messages, 2))
        assertSame(messages, withLocalDivider(messages, 0))
        val marked = listOf(msg("a", 1), msg("delimiter-new", 1), msg("b", 2))
        assertSame(marked, withLocalDivider(marked, 1))
    }

    @Test
    fun copyPrefersCaptionThenFileNameThenText() {
        val file = picture("cat", 1)
        assertEquals("cat.jpg", copyTextOf(file))
        assertEquals("My cat", copyTextOf(file.copy(caption = "My cat")))
        assertEquals("hello", copyTextOf(msg("hello", 1)))
    }

    @Test
    fun viewerFeedIsOrderedAndSkipsWhatIsNotShown() {
        val feed = collectMedia(
            listOf(
                picture("late", 3), picture("early", 1), msg("text", 2),
                picture("deleted", 4).copy(isDeleted = true),
                picture("pending", 5).copy(pending = true),
                picture("hidden", 6),
                picture("pdf", 7).copy(location = "https://files.example.com/a.pdf", mimetype = "application/pdf", fileName = "a.pdf")
            )
        ) { it.id != "hidden" }
        assertEquals(listOf("early", "late"), feed.map { it.message.id })
    }

    @Test
    fun senderNameComesFromTheMembersAndNeverIsAnId() {
        val room = Room(
            id = "r", jid = jid, name = "r", title = "R",
            members = listOf(RoomMember(id = "1", xmppUsername = "App_Ann", firstName = "Ann", lastName = "Lee"))
        )
        val people = SenderDirectory.membersOf(listOf(room))
        assertEquals("Ann Lee", SenderDirectory.nameOf(User(id = "app_ann", name = "old"), people))
        assertEquals("Bob", SenderDirectory.nameOf(User(id = "x", name = "Bob"), people))
        assertNull(SenderDirectory.nameOf(User(id = "646cc8dc96d4a4dc8f7b2f2d_646cc8d396d4a4dc8f7b2f25"), people))
    }
}
