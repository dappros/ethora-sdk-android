package com.ethora.chat.core.notifications

import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class InAppNotificationsTest {
    private var now = 0L
    private val queue = InAppNotificationQueue { now }
    private fun message(id: String, body: String = "hi") =
        Message(id = id, user = User(id = "bob"), date = Date(0), body = body, roomJid = "r@c")

    @Test
    fun `only another, unmuted chat shows while the app is open`() {
        assertTrue(InAppNotificationPolicy.shouldShow("a@c", "b@c", appActive = true, muted = false))
        assertTrue(InAppNotificationPolicy.shouldShow("a@c", null, appActive = true, muted = null))
        assertFalse(InAppNotificationPolicy.shouldShow("a@c", "A@C/nick", appActive = true, muted = false))
        assertFalse(InAppNotificationPolicy.shouldShow("a@c", "b@c", appActive = true, muted = true))
        assertFalse(InAppNotificationPolicy.shouldShow("a@c", "b@c", appActive = false, muted = false))
    }

    @Test
    fun `the same message shows once within five seconds`() {
        val seen = mutableListOf<String>()
        queue.addListener { seen += it.message.id }
        assertTrue(queue.post(message("m1"), "r@c", "Bob"))
        now = 4_999
        assertFalse(queue.post(message("m1"), "r@c", "Bob"))
        assertTrue("another room", queue.post(message("m1"), "s@c", "Bob"))
        assertFalse("nothing to read", queue.post(message("m2", " "), "r@c", "Bob"))
        now = 5_000
        assertTrue(queue.post(message("m1"), "r@c", "Bob"))
        assertEquals(3, seen.size)
    }

    @Test
    fun `messages wait for a screen, not longer than half a minute and not more than fifty`() {
        queue.post(message("old"), "r@c", "Bob")
        now = 30_001
        repeat(60) { queue.post(message("m$it"), "r@c", "Bob") }
        val seen = mutableListOf<String>()
        val remove = queue.addListener { seen += it.message.id }
        assertEquals((10..59).map { "m$it" }, seen)
        remove()
        queue.addListener { seen += "again" }
        assertEquals("handed over once", 50, seen.size)
    }
}
