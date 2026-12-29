package com.ethora.chat.core.store

import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.config.HistoryPreloadConfig
import com.ethora.chat.core.config.HistoryPreloadMode
import com.ethora.chat.core.models.HistoryPreloadState
import com.ethora.chat.core.models.LastMessage
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.User
import com.ethora.chat.core.models.mapApiLastMessage
import com.ethora.chat.core.models.readApiUnreadCount
import com.google.gson.JsonParser
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryRulesTest {
    private fun room(jid: String, at: Long, state: HistoryPreloadState? = null, body: String? = null) = Room(
        id = jid, jid = jid, name = jid, title = jid, lastMessageTimestamp = at,
        lastMessage = body?.let { LastMessage(body = it) }
    ).let { if (state != null) it.copy(historyPreloadState = state) else it }

    private fun message(id: String, at: Long, pending: Boolean? = null, failed: Boolean? = null, user: User = User(id = "u")) =
        Message(id = id, user = user, date = Date(at), body = id, roomJid = "r@c", timestamp = at, pending = pending, sendFailed = failed)

    // ---- preload ----

    @Test
    fun `preload settings fall back to the defaults`() {
        val defaults = ResolvedHistoryPreload.of(null)
        assertEquals(ResolvedHistoryPreload(HistoryPreloadMode.STAGED, 8, 3, 1, 15), defaults)
        val all = ResolvedHistoryPreload.of(ChatConfig(historyPreload = HistoryPreloadConfig(mode = HistoryPreloadMode.ALL, topRooms = 4)))
        assertEquals(0, all.topRooms)
        assertEquals(4, ResolvedHistoryPreload.of(ChatConfig(historyPreload = HistoryPreloadConfig(topRooms = 4))).topRooms)
    }

    @Test
    fun `the top rooms are cut before the finished ones are dropped`() {
        val rooms = listOf(room("a", 3, HistoryPreloadState.DONE), room("b", 2), room("c", 1))
        assertEquals(listOf("b"), HistoryPreloadPlan.full(rooms, null, 2))
        assertEquals(listOf("c", "b"), HistoryPreloadPlan.full(rooms, "c", 0))
    }

    @Test
    fun `the preview pass takes only rooms with nothing to show`() {
        val rooms = listOf(room("a", 3, body = "hi"), room("b", 2), room("c", 1), room("d", 0))
        assertEquals(listOf("b", "d"), HistoryPreloadPlan.preview(rooms, null, 1) { it == "c" })
    }

    @Test
    fun `an opened room jumps the queue and a full unread page asks for more`() {
        assertEquals("b", HistoryPreloadPlan.pickNext(listOf("a", "b"), "b"))
        assertEquals("a", HistoryPreloadPlan.pickNext(listOf("a", "b"), "x"))
        val page = listOf(message("1", 10), message("2", 20))
        assertTrue(HistoryPreloadPlan.needsMoreForUnread(page, 2, lastViewed = 5))
        assertFalse(HistoryPreloadPlan.needsMoreForUnread(page, 2, lastViewed = 15))
        assertFalse(HistoryPreloadPlan.needsMoreForUnread(page, 3, lastViewed = 5))
        assertFalse(HistoryPreloadPlan.needsMoreForUnread(page, 2, lastViewed = 0))
    }

    // ---- catch-up ----

    @Test
    fun `a replaced cache keeps what was not sent yet`() {
        val cached = listOf(message("old", 1), message("p", 5, pending = true), message("f", 6, failed = true))
        assertEquals(listOf("p", "f", "new"), IncrementalHistoryLoader.replacement(listOf(message("new", 9)), cached).map { it.id })
        assertEquals(listOf("p"), IncrementalHistoryLoader.replacement(listOf(message("p", 9)), listOf(cached[1])).map { it.id })
    }

    @Test
    fun `rooms are retried until the wanted one is listed`() = runTest {
        var calls = 0
        val partial = ArrayList<Int>()
        val result = RoomsRetry.load(true, "b@c", onPartial = { partial.add(it.size) }) {
            if (++calls < 3) listOf(room("a@c", 1)) else listOf(room("a@c", 1), room("b@c", 1))
        }
        assertEquals(2, result.size)
        assertEquals(listOf(1, 1), partial)
        assertEquals(2 * RoomsRetry.DELAY_MS, currentTime)
    }

    @Test
    fun `without the option a list is loaded once and a failure is reported`() = runTest {
        var calls = 0
        assertTrue(RoomsRetry.load(false, null) { calls++; emptyList() }.isEmpty())
        assertEquals(1, calls)
        try {
            RoomsRetry.load(true, null, maxRetries = 2) { calls++; error("down") }
            fail("expected an error")
        } catch (e: IllegalStateException) {
            assertEquals("down", e.message)
        }
        assertEquals(4, calls)
    }

    // ---- read markers and unread ----

    @Test
    fun `the marker is the newest message the server has`() {
        assertEquals(10L, ReadMarkers.newestAcked(listOf(message("a", 10), message("b", 99, pending = true), message("c", 98, failed = true))))
        assertEquals(0L, ReadMarkers.newestAcked(emptyList()))
        assertEquals(10L, ReadMarkers.onLeave(10, existing = 5, boundary = null))
        assertEquals(7L, ReadMarkers.onLeave(10, existing = 5, boundary = 7))
        assertEquals(5L, ReadMarkers.onLeave(0, existing = 5, boundary = null))
        assertEquals(0L, ReadMarkers.onLeave(0, existing = 0, boundary = 7))
    }

    @Test
    fun `markers move forward only, except over one from a fast clock`() {
        val now = 1_000_000_000L
        val hour = 3_600_000L
        assertTrue(ReadMarkers.shouldReplace(5, 6, newestAcked = 10, now = now))
        assertFalse(ReadMarkers.shouldReplace(6, 5, newestAcked = 10, now = now))
        assertFalse(ReadMarkers.shouldReplace(6, 0, newestAcked = 10, now = now))
        assertTrue(ReadMarkers.shouldReplace(now + hour, now, newestAcked = now, now = now))
        assertFalse(ReadMarkers.shouldReplace(5, now + hour, newestAcked = now, now = now))
    }

    @Test
    fun `the server's count is a floor until the reader has passed it`() {
        assertEquals(12, UnreadRules.withServerCount(3, 10, newerThanSeed = 2, lastViewed = 0, serverLastMessageAt = 50))
        assertEquals(3, UnreadRules.withServerCount(3, 10, newerThanSeed = 2, lastViewed = 50, serverLastMessageAt = 50))
        assertEquals(3, UnreadRules.withServerCount(3, null, 0, 0, 0))
        assertTrue(UnreadRules.needsSeed(null, 0))
        assertFalse(UnreadRules.needsSeed(0, 4))
        assertFalse(UnreadRules.needsSeed(9, 0))
    }

    @Test
    fun `room list fields of any shape are read safely`() {
        fun json(value: String) = JsonParser.parseString(value)
        assertEquals(4, readApiUnreadCount(json("4")))
        assertNull(readApiUnreadCount(json("-1")))
        assertNull(readApiUnreadCount(json("\"4\"")))
        assertNull(readApiUnreadCount(null))
        assertEquals("hi", mapApiLastMessage(json("""{"body":" hi "}"""))?.body)
        assertNull(mapApiLastMessage(json("""{"body":""}""")))
        assertNull(mapApiLastMessage(json("\"hi\"")))
    }

    // ---- senders ----

    @Test
    fun `failed lookups wait, errors longer each time`() {
        val cache = NegativeUserCache()
        cache.mark("a", NegativeUserCache.Kind.ERROR, 0)
        assertTrue(cache.blocks("a", 4_999))
        assertFalse(cache.blocks("a", 5_000))
        cache.mark("a", NegativeUserCache.Kind.ERROR, 5_000)
        assertTrue(cache.blocks("a", 34_999))
        cache.mark("b", NegativeUserCache.Kind.NOT_FOUND, 0)
        assertTrue(cache.blocks("b", 599_999))
        cache.forget("b")
        assertFalse(cache.blocks("b", 1))
    }

    @Test
    fun `many unknown senders are read as one member list`() {
        val many = (1..11).associate { "app_$it" to "big@c" } + ("app_x" to "small@c")
        assertEquals("big@c", UserDirectory.roomToFetch(many) { false })
        assertNull(UserDirectory.roomToFetch(many) { it == "big@c" })
        assertNull(UserDirectory.roomToFetch(mapOf("app_1" to "small@c")) { false })
    }

    @Test
    fun `a raw id is not a name`() {
        val id = "646cc8dc96d4a4dc8f7b2f2d_646cc8dc96d4a4dc8f7b2f2e"
        assertFalse(UserDirectory.hasName(message("1", 1, user = User(id = id))))
        assertFalse(UserDirectory.hasName(message("1", 1, user = User(id = id, name = id))))
        assertTrue(UserDirectory.hasName(message("1", 1, user = User(id = id, name = "Ann"))))
        assertTrue(UserDirectory.hasName(message("1", 1, user = User(id = id, firstName = "Ann"))))
    }
}
