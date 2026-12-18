package com.ethora.chat.core.call

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CallTimingTest {

    @Before
    fun reset() {
        CallStore.reset()
        HandledCalls.clear()
    }

    @Test
    fun `answer deadline comes from the server ring end, else the token time`() {
        assertEquals(95_000L, CallTiming.answerUntil(ringExpiresAt = 100_000L, tokenIssuedAt = 1_000L))
        assertEquals(56_000L, CallTiming.answerUntil(ringExpiresAt = null, tokenIssuedAt = 1_000L))
        assertEquals("jwt exp caps it", 15_000L, CallTiming.answerUntil(null, 1_000L, jwtExpiresAt = 20_000L))
    }

    @Test
    fun `outgoing result deadline is ring end plus five seconds`() {
        assertEquals(65_000L, CallTiming.outgoingResultDeadline(null, 0L))
        assertEquals(45_000L, CallTiming.outgoingResultDeadline(40_000L, 0L))
    }

    @Test
    fun `a duplicate token only lowers the deadline and never restarts the ring`() {
        assertTrue(CallStore.setIncomingCallToken("r@c", "A", "r", "t", CallKind.AUDIO, "c1", "a", now = 1_000L, answerUntil = 50_000L))
        assertFalse(CallStore.setIncomingCallToken("r@c", "A", "r", "t", CallKind.AUDIO, "c1", "a", now = 2_000L, answerUntil = 40_000L))
        val s = CallStore.snapshot()
        assertEquals(40_000L, s.answerUntil)
        assertEquals(1_000L, s.startedAt)
    }

    @Test
    fun `a different call id replaces a ring, a late token never interrupts a live call`() {
        CallStore.setIncomingCallToken("r@c", null, "r", "t", CallKind.AUDIO, "c1", null, now = 1L)
        assertTrue(CallStore.setIncomingCallToken("r@c", null, "r", "t", CallKind.AUDIO, "c2", null, now = 2L))
        CallStore.acceptIncomingCall(now = 3L)
        assertFalse(CallStore.setIncomingCallToken("r@c", null, "r", "t", CallKind.AUDIO, "c3", null, now = 4L))
        assertEquals(CallPhase.CONNECTING, CallStore.snapshot().phase)
    }

    @Test
    fun `an expired token does not ring and accept after the deadline is ignored`() {
        assertFalse(CallStore.setIncomingCallToken("r@c", null, "r", "t", CallKind.AUDIO, "c1", null, now = 10_000L, answerUntil = 9_000L))
        assertEquals(CallPhase.IDLE, CallStore.snapshot().phase)
        CallStore.setIncomingCallToken("r@c", null, "r", "t", CallKind.AUDIO, "c1", null, now = 1_000L, answerUntil = 5_000L)
        CallStore.acceptIncomingCall(now = 6_000L)
        assertEquals(CallPhase.RINGING_INCOMING, CallStore.snapshot().phase)
    }

    @Test
    fun `handled calls are remembered for two minutes by call id`() {
        HandledCalls.mark("c1", "room", now = 0L)
        assertTrue(HandledCalls.isHandled("c1", "other", now = 60_000L))
        assertFalse("another call in the same room still rings", HandledCalls.isHandled("c2", "room", now = 60_000L))
        assertFalse(HandledCalls.isHandled("c1", "room", now = 200_000L))
        assertEquals("room:abc", HandledCalls.key(null, "abc@conf"))
    }

    @Test
    fun `call-state missed and declined outcomes are parsed and logged`() {
        val missed = CallStanzas.parseSignal("""<message><data type="call-state" callId="c1" missed="true"/></message>""") as CallStanzas.Signal.State
        assertTrue(missed.missed)
        assertTrue("an outcome with a callId is a call log", missed.hasLogData)
        assertEquals(CallLogs.Outcome.MISSED, CallLogs.outcomeOf(missed))
        val declined = CallStanzas.parseSignal("""<message><data type="call-state" callId="c1" declined="1"/></message>""") as CallStanzas.Signal.State
        assertEquals(CallLogs.Outcome.DECLINED, CallLogs.outcomeOf(declined))
        assertEquals("Declined", CallLogs.body(CallDirection.INCOMING, 0, CallLogs.Outcome.DECLINED))
        assertEquals("No answer", CallLogs.body(CallDirection.OUTGOING, 0, CallLogs.Outcome.MISSED))
        assertEquals("Missed call", CallLogs.body(CallDirection.INCOMING, 0))
    }

    @Test
    fun `call token expiresAt is parsed`() {
        val token = CallStanzas.parseSignal("""<message><data type="call-token" token="x" room="r" expiresAt="1700000060000"/></message>""") as CallStanzas.Signal.Token
        assertEquals(1_700_000_060_000L, token.expiresAt)
    }

    @Test
    fun `raw room names are never call names`() {
        val a = "0123456789abcdef01234567_0123456789abcdef01234567"
        assertEquals("", CallStanzas.sanitizeCallName("$a-$a"))
        assertEquals("", CallStanzas.sanitizeCallName("0123456789abcdef01234567_123e4567-e89b-12d3-a456-426614174000"))
        assertEquals("Ann", CallStanzas.sanitizeCallName("Ann"))
    }

    @Test
    fun `push defaults to audio and its window is the earliest deadline`() {
        val noKind = CallPush.parse(mapOf("callId" to "c", "callToken" to "t"))
        assertEquals(CallKind.AUDIO, noKind.kind)
        val parsed = CallPush.parse(mapOf("callId" to "c", "expiresAt" to "60000", "answerUntil" to "58000"))
        assertEquals(55_000L, CallPush.answerUntil(parsed))
        assertNull(CallPush.answerUntil(CallPush.parse(mapOf("callId" to "c"))))
    }
}
