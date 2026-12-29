package com.ethora.chat.core.call

import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.config.VideoCallsConfig
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.User
import com.ethora.chat.core.store.ChatStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Date

/** The call timer, the group flag, call-log wording and what a call push does. */
class CallFlowRulesTest {
    private val t = { key: String, vars: Map<String, Any>? -> key + vars.orEmpty().values.joinToString("") { "[$it]" } }

    @Before
    fun setUp() {
        CallStore.reset()
        CallPushActions.resetForTests()
        ChatStore.setConfig(ChatConfig(videoCalls = VideoCallsConfig(enabled = true, livekitUrl = "wss://lk.test")))
    }

    @After
    fun tearDown() = CallStore.reset()

    @Test
    fun `joining alone does not start the timer, the other person does`() {
        CallStore.setIncomingCallToken("r@c", null, "r", "t", CallKind.VIDEO, "c", null, now = 1L)
        CallStore.acceptIncomingCall(now = 2L)
        CallStore.markSessionUp()
        assertEquals(CallPhase.IN_CALL, CallStore.snapshot().phase)
        assertNull(CallStore.snapshot().connectedAt)
        CallStore.markInCall(now = 50L)
        assertEquals(50L, CallStore.snapshot().connectedAt)
    }

    @Test
    fun `both sides anchor the timer at the same moment`() {
        val a = 1_800_000_000L
        assertNull(CallAnchor.anchor(false, a, emptyList(), now = a * 1000 + 9_000))
        // Seconds from the server; the later join counts, whichever side it is.
        assertEquals((a + 5) * 1000, CallAnchor.anchor(false, a, listOf(a + 5), now = a * 1000 + 9_000))
        assertEquals((a + 5) * 1000, CallAnchor.anchor(false, a + 5, listOf(a), now = a * 1000 + 9_000))
        // A group call runs since its first participant.
        assertEquals(a * 1000, CallAnchor.anchor(true, a + 60, listOf(a, a + 30), now = (a + 61) * 1000))
        // Unknown join times and clocks ahead of ours never give a time in the future.
        assertEquals(7L, CallAnchor.anchor(false, null, listOf(null), now = 7L))
        assertEquals(a * 1000, CallAnchor.anchor(false, a, listOf(a + 5), now = a * 1000))
    }

    @Test
    fun `a group call stays a group call when the server does not say`() {
        CallStore.startOutgoingCall("r@c", "Team", "r", CallKind.VIDEO, null, now = 1L, isGroup = true)
        assertTrue(CallStore.setOutgoingRoute(1L, "c1", CallStanzas.MODE_LIVEKIT, null, null, emptyList()))
        assertTrue(CallStore.snapshot().isGroup)
        assertTrue(CallStore.setOutgoingRoute(1L, "c1", CallStanzas.MODE_LIVEKIT, false, null, emptyList()))
        assertFalse(CallStore.snapshot().isGroup)
    }

    @Test
    fun `no answer is a flag, not a text`() {
        CallStore.startOutgoingCall("r@c", null, "r", CallKind.AUDIO, null, now = 1L)
        CallStore.setCallError("Keine Antwort", now = 2L, noAnswer = true)
        assertTrue(CallStore.snapshot().noAnswer)
        CallStore.reset()
        assertFalse(CallStore.snapshot().noAnswer)
    }

    @Test
    fun `call rows are worded in the reader's language`() {
        val row = CallLogs.buildLocal("c1", CallDirection.OUTGOING, 65_000, "r@c", "me@host", now = 9L)
        assertEquals("call.outgoing · call.durationMinSec[1][5]", CallLogs.label(row, t))
        assertEquals("call.incoming · call.durationSec[12]", CallLogs.label(CallLogs.buildFromServer("c", "bob", 12_000, "r@c", "me@h"), t))
        assertEquals("call.missed", CallLogs.label(CallLogs.buildFromServer("c", "bob", 0, "r@c", "me@h"), t))
        assertEquals("call.declined", CallLogs.label(CallLogs.buildFromServer("c", "bob", 0, "r@c", "me@h", outcome = CallLogs.Outcome.DECLINED), t))
    }

    @Test
    fun `a cached row is read back from its stored text`() {
        listOf(0L, 12_000L, 60_000L, 65_000L).forEach { ms ->
            listOf(CallDirection.OUTGOING, CallDirection.INCOMING).forEach { direction ->
                val row = CallLogs.buildLocal("c1", direction, ms, "r@c", "me@host", now = 9L)
                assertEquals(CallLogs.label(row, t), CallLogs.label(row.copy(callLog = null), t))
            }
        }
        val text = Message(id = "m1", user = User(id = "u"), date = Date(0), body = "Missed call", roomJid = "r@c")
        assertEquals("an ordinary message keeps its text", "Missed call", CallLogs.label(text, t))
    }

    private fun push(callId: String) = mapOf(
        "callId" to callId, "callToken" to "tok", "kind" to "video", "room" to "flow-$callId@conf.test", "callerName" to "Bob"
    )

    @Test
    fun `a tap only rings, answering takes the button`() {
        assertTrue(CallPushActions.handle(push("tap1"), CallPushIntent.RING))
        assertEquals(CallPhase.RINGING_INCOMING, CallStore.snapshot().phase)
        // The same call rings already: the second push answers it instead of being dropped.
        assertTrue(CallPushActions.handle(push("tap1"), CallPushIntent.ANSWER))
        assertEquals(CallPhase.CONNECTING, CallStore.snapshot().phase)
        // A late repeat of the ring does not touch the answered call.
        CallPushActions.handle(push("tap1"), CallPushIntent.RING)
        assertEquals(CallPhase.CONNECTING, CallStore.snapshot().phase)
    }

    @Test
    fun `an ordinary push is not a call`() {
        assertFalse(CallPushActions.handle(mapOf("jid" to "r@conf.test", "title" to "Bob")))
        assertEquals(CallPhase.IDLE, CallStore.snapshot().phase)
    }

    @Test
    fun `a repeated ring keeps the answer the user already tapped`() {
        val answered = CallPushActions.Held(push("h1"), CallPushIntent.ANSWER, answerUntil = 100L)
        val again = CallPushActions.merge(answered, CallPushActions.Held(push("h1"), CallPushIntent.RING, answerUntil = 200L))
        assertEquals(CallPushIntent.ANSWER, again.intent)
        assertEquals("the first deadline holds", 100L, again.answerUntil)
        val other = CallPushActions.merge(answered, CallPushActions.Held(push("h2"), CallPushIntent.RING, answerUntil = 200L))
        assertEquals("another call replaces it", CallPushIntent.RING, other.intent)
    }

    @Test
    fun `starting a room call says why it did not start`() {
        val config = VideoCallsConfig(enabled = true, livekitUrl = "wss://lk.test")
        assertEquals(CallService.StartOutcome.DISABLED, CallService.startRoomCall("r@c", CallKind.VIDEO, config = VideoCallsConfig(enabled = false)))
        assertEquals(CallService.StartOutcome.NO_ROOM, CallService.startRoomCall("nowhere@c", CallKind.VIDEO, config = config))
        CallStore.setIncomingCallToken("r@c", null, "r", "t", CallKind.VIDEO, "c", null)
        assertEquals(CallService.StartOutcome.BUSY, CallService.startRoomCall("other@c", CallKind.VIDEO, config = config))
        assertEquals(CallService.StartOutcome.ANSWERED, CallService.startRoomCall("r@c", CallKind.VIDEO, config = config))
        assertEquals(CallPhase.CONNECTING, CallStore.snapshot().phase)
    }
}
