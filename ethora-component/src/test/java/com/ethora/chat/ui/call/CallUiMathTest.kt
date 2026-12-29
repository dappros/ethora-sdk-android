package com.ethora.chat.ui.call

import com.ethora.chat.core.call.CallDirection
import com.ethora.chat.core.call.CallKind
import com.ethora.chat.core.call.CallPhase
import com.ethora.chat.core.call.CallState
import com.ethora.chat.core.call.CallStanzas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CallUiMathTest {
    @Test
    fun `the small video starts top right and snaps to the corner a flick aims at`() {
        assertEquals(400f - 104 - 12 to 12f + 24, PipMath.rest(PipMath.Corner(), false, 400f, 700f, 24f))
        assertEquals(12f to 700f - 148 - 12, PipMath.rest(PipMath.Corner(right = false, bottom = true), false, 400f, 700f, 24f))
        // Let go in the top right half, but thrown to the bottom left.
        assertEquals(PipMath.Corner(false, true), PipMath.nearest(250f, 100f, -2f, 3f, false, 400f, 700f))
        assertEquals(PipMath.Corner(true, false), PipMath.nearest(250f, 100f, 0f, 0f, false, 400f, 700f))
    }

    @Test
    fun `a pinch switches between the two sizes`() {
        assertTrue(PipMath.afterPinch(false, 1.2f))
        assertFalse(PipMath.afterPinch(true, 0.8f))
        assertTrue(PipMath.afterPinch(true, 1f))
    }

    @Test
    fun `the screen turns into the strip past a quarter or on a flick`() {
        assertFalse(CallMorph.collapses(0.2f, 0f))
        assertTrue(CallMorph.collapses(0.3f, 0f))
        assertTrue(CallMorph.collapses(0.05f, -1f))
        assertEquals(0f, CallMorph.radius(0f), 0f)
        assertEquals(18f, CallMorph.radius(1f), 0f)
        assertEquals(1f, CallMorph.contentAlpha(0f), 0f)
        assertEquals(0f, CallMorph.contentAlpha(1f), 0f)
        assertEquals(0f, CallMorph.barAlpha(0.3f), 0f)
        assertEquals(1f, CallMorph.barAlpha(1f), 0f)
    }

    @Test
    fun `durations are written with two digits`() {
        assertEquals("00:05", formatCallDuration(5))
        assertEquals("12:34", formatCallDuration(754))
        assertEquals("1:00:01", formatCallDuration(3601))
    }

    @Test
    fun `media starts with a token, or for p2p once the server answered the dial`() {
        val dial = CallState(phase = CallPhase.REQUESTING, direction = CallDirection.OUTGOING, kind = CallKind.VIDEO, callId = "c")
        assertNull(callTransport(dial, "wss://lk"))
        assertEquals(CallTransport.P2P, callTransport(dial.copy(mode = CallStanzas.MODE_P2P), "wss://lk"))
        assertNull(callTransport(dial.copy(mode = CallStanzas.MODE_P2P, callId = null), "wss://lk"))
        val joined = dial.copy(phase = CallPhase.CONNECTING, token = "t")
        assertEquals(CallTransport.LIVEKIT, callTransport(joined, "wss://lk"))
        assertNull("no server address, no session", callTransport(joined, ""))
    }

    @Test
    fun `a call notification is matched by id, else by room`() {
        assertTrue(IncomingCallNotifier.isSameCall("c1", "r", "c1", "other"))
        assertFalse(IncomingCallNotifier.isSameCall("c1", "r", "c2", "r"))
        assertTrue(IncomingCallNotifier.isSameCall("c1", "r", null, "r"))
        assertFalse(IncomingCallNotifier.isSameCall(null, null, null, null))
    }
}
