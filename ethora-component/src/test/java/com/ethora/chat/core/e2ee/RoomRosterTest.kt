package com.ethora.chat.core.e2ee

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class RoomRosterTest {
    private var now = 0L
    private var calls = 0

    private fun roster(total: Int? = null, answer: () -> List<String>) =
        RoomRoster(now = { now }) { calls++; RoomRoster.Answer(answer(), total) }

    @Test
    fun `a complete list needs no request`() = runTest {
        assertEquals(listOf("a", "b"), roster { error("no") }.resolve("r", listOf("a", "b"), 2))
        assertEquals(0, calls)
        assertFalse(RoomRoster.isComplete(emptyList(), 0))
    }

    @Test
    fun `a partial list is completed and kept for a minute`() = runTest {
        val roster = roster { listOf("a", "b", "c") }
        repeat(2) { assertEquals(3, roster.resolve("r", listOf("a"), 3).size) }
        assertEquals(1, calls)
        now = 60_000
        roster.resolve("r", listOf("a"), 3)
        assertEquals(2, calls)
    }

    @Test
    fun `an answer that is still short stops the send`() = runTest {
        for (roster in listOf(roster { listOf("a", "b") }, roster(total = 9) { (1..8).map { "u$it" } })) {
            try {
                roster.resolve("r", listOf("a"), 5)
                fail("expected a refusal")
            } catch (e: RoomRoster.UnknownMembersException) {
                assertTrue(e.message!!.contains("members returned"))
            }
        }
    }

    @Test
    fun `the server's count of now wins over an old one from the room list`() = runTest {
        assertEquals(listOf("a", "b"), roster(total = 2) { listOf("a", "b") }.resolve("r", listOf("a"), 5))
        assertEquals(listOf("a", "b"), roster(total = 2) { listOf("a") }.resolve("r", listOf("a", "b"), 5))
    }

    @Test
    fun `a changed count asks again before the minute is over`() = runTest {
        val roster = roster { listOf("a", "b", "c", "d") }
        roster.resolve("r", listOf("a"), 3)
        roster.resolve("r", listOf("a"), 4)
        assertEquals(2, calls)
    }

    private fun room(e2ee: Boolean, known: Boolean = true, placeholder: Boolean = false) = com.ethora.chat.core.models.Room(
        id = "r", jid = "r@c", name = "r", title = "r", e2ee = e2ee, e2eeKnown = known, isPlaceholder = placeholder
    )

    @Test
    fun `an attachment goes in clear only to a room known to be clear`() {
        fun route(queued: Boolean?, room: com.ethora.chat.core.models.Room?, enabled: Boolean = true) =
            AttachmentRoute.of(enabled, queued, room)
        assertEquals(AttachmentRoute.HOLD, route(null, null))
        assertEquals(AttachmentRoute.HOLD, route(false, room(false, placeholder = true)))
        assertEquals(AttachmentRoute.HOLD, route(null, room(false, known = false)))
        assertEquals(AttachmentRoute.CLEAR, route(null, room(false)))
        assertEquals(AttachmentRoute.SEALED, route(null, room(true)))
        assertEquals(AttachmentRoute.SEALED, route(true, room(false)))
        assertEquals(AttachmentRoute.HOLD, route(true, room(true), enabled = false))
        assertEquals(AttachmentRoute.CLEAR, route(null, null, enabled = false))
    }

    @Test
    fun `what the server said about encryption is not taken from storage and not lost to a placeholder`() {
        val gson = com.google.gson.Gson()
        val restored = gson.fromJson(gson.toJson(room(true)), com.ethora.chat.core.models.Room::class.java)
        assertTrue(restored.e2ee)
        assertFalse(restored.e2eeKnown)
        val merged = com.ethora.chat.core.store.mergeSingleRoomPlaceholder(room(false, known = false, placeholder = true), room(true))
        assertTrue(merged.e2ee && merged.e2eeKnown)
        val refreshed = com.ethora.chat.core.store.mergeSingleRoomPlaceholder(room(false), room(true))
        assertFalse(refreshed.e2ee)
    }

    @Test
    fun `unknown members stop the send`() = runTest {
        for (answer in listOf<() -> List<String>>({ emptyList() }, { throw java.io.IOException("offline") })) {
            try {
                roster(answer = answer).resolve("r", listOf("a"), 3)
                fail("expected a refusal")
            } catch (e: RoomRoster.UnknownMembersException) {
                assertTrue(E2eeRuntime.Outcome.Failed(e.message!!).mustNotSend)
            }
        }
        assertFalse(E2eeRuntime.Outcome.Failed("omemo_not_ready").mustNotSend)
    }

    @Test
    fun `outside encrypted rooms every message can be edited`() {
        val message = com.ethora.chat.core.models.Message(
            id = "1", user = com.ethora.chat.core.models.User(id = "u"), date = java.util.Date(0), body = "b", roomJid = "r@c"
        )
        assertTrue(E2eeRuntime.canEditMessage(message))
        assertTrue(E2eeRuntime.canEditMessage(message.copy(unencrypted = true)))
    }

    @Test
    fun `a text waits while nobody knows whether the room is encrypted`() {
        val room = com.ethora.chat.core.models.Room(id = "r", jid = "r@c", name = "R", title = "R")
        org.junit.Assert.assertFalse(E2eeRuntime.textRouteKnown(true, null))
        org.junit.Assert.assertFalse(E2eeRuntime.textRouteKnown(true, room.copy(isPlaceholder = true)))
        org.junit.Assert.assertTrue(E2eeRuntime.textRouteKnown(true, room.copy(isPlaceholder = false)))
        org.junit.Assert.assertTrue(E2eeRuntime.textRouteKnown(false, null))
    }
}
