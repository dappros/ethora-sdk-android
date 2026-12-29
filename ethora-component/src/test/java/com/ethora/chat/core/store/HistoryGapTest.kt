package com.ethora.chat.core.store

import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.User
import com.ethora.chat.core.store.IncrementalHistoryLoader.GapResult
import com.ethora.chat.core.xmpp.HistoryPage
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Date

class HistoryGapTest {
    private val jid = "r@c"

    @Before fun setUp() = clear()
    @After fun tearDown() = clear()

    private fun clear() {
        MessageStore.clear()
        RoomStore.clear()
    }

    private fun message(at: Long) =
        Message(id = "m$at", user = User(id = "u"), date = Date(at), body = "b", roomJid = jid, timestamp = at)

    /** The server has 1..newest; a page is the [size] messages before the cursor. */
    private fun server(newest: Long, failAt: Int = -1): suspend (Int, Long?) -> HistoryPage {
        var call = 0
        return { size, before ->
            val to = (before ?: (newest + 1)) - 1
            val from = maxOf(1, to - size + 1)
            if (call++ == failAt) HistoryPage.FAILED
            else HistoryPage(true, (from..to).map(::message), complete = from == 1L, first = from)
        }
    }

    private suspend fun close(anchorAt: Long, open: Boolean, stored: MutableList<Message>, fetch: suspend (Int, Long?) -> HistoryPage) =
        IncrementalHistoryLoader.closeGap(
            IncrementalHistoryLoader.anchorOf(listOf(message(anchorAt)))!!, 5, { open }, { stored += it }, fetch
        )

    @Test
    fun `the anchor of the gap survives live messages and a second disconnect`() {
        MessageStore.setMessagesForRoom(jid, listOf(message(10)))
        IncrementalHistoryLoader.captureAnchors()
        MessageStore.addMessage(jid, message(50))
        IncrementalHistoryLoader.captureAnchors()
        assertEquals(10L, IncrementalHistoryLoader.openGap(jid)?.timestamp)
        MessageStore.clear()
        assertFalse(IncrementalHistoryLoader.hasOpenGaps())
    }

    @Test
    fun `pages go back until the anchor`() = runTest {
        val stored = ArrayList<Message>()
        assertEquals(GapResult.Closed, close(10, false, stored, server(22)))
        assertTrue((11L..22L).all { at -> stored.any { it.timestamp == at } })
    }

    @Test
    fun `a failed page leaves the gap open`() = runTest {
        assertEquals(GapResult.Open, close(10, false, ArrayList(), server(22, failAt = 1)))
    }

    @Test
    fun `a page without progress does not loop`() = runTest {
        val same: suspend (Int, Long?) -> HistoryPage = { _, _ -> HistoryPage(true, listOf(message(90)), false, 90) }
        assertEquals(GapResult.Open, close(10, true, ArrayList(), same))
    }

    @Test
    fun `a long gap is replaced in a closed room and read to the end in the open one`() = runTest {
        val result = close(10, false, ArrayList(), server(500))
        assertEquals(20, (result as GapResult.Replace).fetched.size)
        val stored = ArrayList<Message>()
        assertEquals(GapResult.Closed, close(10, true, stored, server(500)))
        assertTrue((11L..500L).all { at -> stored.any { it.timestamp == at } })
    }

    @Test
    fun `a replaced cache keeps what arrived live meanwhile`() {
        val result = IncrementalHistoryLoader.replacement(listOf(message(20), message(21)), listOf(message(5), message(21), message(30)))
        assertEquals(listOf(20L, 21L, 30L), result.map { it.timestamp })
    }

    @Test
    fun `the archive's time wins over the device's`() {
        val anchor = IncrementalHistoryLoader.anchorOf(listOf(message(9_999_999_999_999).copy(archiveId = "1700000000000123")))
        assertEquals(1_700_000_000_000L, anchor?.timestamp)
    }

    // ---- leaving a room ----

    private fun openRoom() {
        RoomStore.setRooms(listOf(Room(id = "r", jid = jid, name = "r", title = "r")))
        MessageStore.setMessagesForRoom(jid, listOf(message(10), message(20)))
        RoomStore.setCurrentRoom(RoomStore.getRoomByJid(jid))
        RoomStore.setLastViewedTimestamp(jid, 0)
    }

    @Test
    fun `leaving twice while scrolled up keeps the unseen messages unread`() {
        openRoom()
        RoomStore.setReadBoundary(jid, 10)
        assertEquals(10L, RoomStore.markRoomLeft(jid))
        RoomStore.setCurrentRoom(null)
        RoomStore.setReadBoundary(jid, null)
        assertEquals(10L, RoomStore.markRoomLeft(jid))
        assertEquals(10L, RoomStore.getRoomByJid(jid)?.lastViewedTimestamp)
    }

    @Test
    fun `a message that arrives between the two calls stays unread`() {
        openRoom()
        assertEquals(20L, RoomStore.markRoomLeft(jid))
        RoomStore.setCurrentRoom(null)
        MessageStore.addMessage(jid, message(30))
        assertEquals(20L, RoomStore.markRoomLeft(jid))
    }

    @Test
    fun `opening the room again starts a new visit`() {
        openRoom()
        RoomStore.setReadBoundary(jid, 10)
        RoomStore.markRoomLeft(jid)
        RoomStore.setCurrentRoom(null)
        RoomStore.setCurrentRoom(RoomStore.getRoomByJid(jid))
        RoomStore.setLastViewedTimestamp(jid, 0)
        assertEquals(20L, RoomStore.markRoomLeft(jid))
    }

    // ---- a separate caption goes where its media went ----

    @Test
    fun `a queued attachment keeps its thread and its encryption mark`() {
        val item = PendingMediaSend(
            roomJid = jid, messageId = "1", localFilePath = "/f", fileName = "f", mimeType = "image/png",
            replyToMessageId = "p", threadOnly = true, e2ee = true
        )
        val restored = PendingMediaSendCodec.decodeList(PendingMediaSendCodec.encodeList(listOf(item))).single()
        assertEquals(item, restored)
        assertTrue(restored.isReply)
        assertFalse(restored.replyShownInChannel)
        assertTrue(restored.copy(threadOnly = false).replyShownInChannel)
        assertFalse(restored.copy(replyToMessageId = null, threadOnly = false).replyShownInChannel)
    }
}
