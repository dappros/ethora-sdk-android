package com.ethora.chat.ui.components

import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.MessageAttachment
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomMember
import com.ethora.chat.core.models.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Date

class RoomScreensLogicTest {
    private fun at(year: Int, month: Int, day: Int, hour: Int) =
        Calendar.getInstance().apply { clear(); set(year, month - 1, day, hour, 5) }.timeInMillis

    @Test
    fun roomTime() {
        val now = at(2026, 12, 29, 12)
        assertEquals("09:05", formatRoomTime(at(2026, 12, 29, 9), now))
        assertEquals("12/28", formatRoomTime(at(2026, 12, 28, 9), now))
        assertEquals("2025/12/29", formatRoomTime(at(2025, 12, 29, 9), now))
    }

    @Test
    fun emptyRoomIsDatedByItsCreation() {
        val room = Room(id = "a", jid = "a@c", name = "a", title = "A", createdAt = "2026-01-02T03:04:05.000Z")
        assertEquals(isoToMillis("2026-01-02T03:04:05.000Z"), roomActivityMillis(room))
        assertNotNull(roomActivityMillis(room))
    }

    @Test
    fun swipeClosesFarOrFast() {
        assertTrue(shouldCloseOnRelease(0.4f, 0f))
        assertTrue(shouldCloseOnRelease(0.1f, 700f))
        assertFalse(shouldCloseOnRelease(0.3f, 500f))
    }

    @Test
    fun membersMergeAcrossUsernameForms() {
        val known = listOf(RoomMember(id = "1", xmppUsername = "app_1", role = "moderator"))
        val directory = listOf(RoomMember(id = "x", xmppUsername = "1"), RoomMember(id = "2", xmppUsername = "app_2"))
        val merged = mergeMembers(known, directory)
        assertEquals(listOf("app_1", "app_2"), merged.map { it.xmppUsername })
        assertEquals("moderator", merged[0].role)
    }

    @Test
    fun peopleToPickExcludeMeAndPresentMembers() {
        val members = listOf("app_1" to "Zed", "app_2" to "Bob", "app_3" to "Al").map { (id, name) ->
            RoomMember(id = id, xmppUsername = id, firstName = name)
        }
        val rooms = List(2) { Room(id = "$it", jid = "$it@c", name = "", title = "", members = members) }
        assertEquals(listOf("app_3", "app_2"), knownPeople(rooms, "app_1@host").map { it.xmppUsername })
        assertEquals(listOf("app_2"), knownPeople(rooms, "app_1", exclude = setOf("app_3")).map { it.xmppUsername })
    }

    @Test
    fun mediaGridIsNewestFirstAndSkipsWhatCannotBeShown() {
        fun message(id: String) = Message(id, User(id = "u"), Date(1), "", "r", mimetype = "image/png", location = id)
        val album = message("c").copy(
            attachments = listOf(
                MessageAttachment(location = "c1", mimetype = "video/mp4"),
                MessageAttachment(location = "c2", mimetype = "application/pdf")
            )
        )
        val media = roomMedia(
            listOf(message("a"), message("b").copy(isDeleted = true), message("s").copy(clientEncrypted = "true"), album)
        )
        assertEquals(listOf("c1", "a"), media.map { it.location })
    }

    @Test
    fun loginChecks() {
        assertNull(emailError("a@b.co"))
        assertEquals("validation.invalidEmail", emailError("a@b"))
        assertNull(passwordError("123456"))
        assertNotNull(passwordError("12345"))
    }

    @Test
    fun shareTextAndFingerprint() {
        assertEquals("Ann\napp_1", profileShareText("Ann", "app_1"))
        assertEquals("Ann", profileShareText("Ann", null))
        assertEquals("a b\nc", fingerprintLines("a b c"))
    }
}
