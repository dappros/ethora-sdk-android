package com.ethora.chat.core.call.booking

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.ZoneId

class ScheduledCallRulesTest {
    private val slug = "AbCdEfGhIjKlMnOpQr_-12"
    private val start = "2030-01-01T12:00:00Z"
    private val startMs = 1_893_499_200_000L

    @Test
    fun `phase follows the 15 minute join window`() {
        assertEquals(ScheduledCallPhase.UPCOMING, ScheduledCallRules.phase("scheduled", start, 30, startMs - 16 * 60_000))
        assertEquals(ScheduledCallPhase.JOINABLE, ScheduledCallRules.phase("updated", start, 30, startMs - 15 * 60_000))
        assertEquals(ScheduledCallPhase.ENDED, ScheduledCallRules.phase("scheduled", start, 30, startMs + 30 * 60_000))
        assertEquals(ScheduledCallPhase.CANCELLED, ScheduledCallRules.phase("cancelled", start, 30, 0))
        assertEquals(ScheduledCallPhase.ENDED, ScheduledCallRules.phase("scheduled", "bad", 30, 0))
        assertEquals(startMs - 15 * 60_000, ScheduledCallRules.nextTransition(start, 30, 0))
    }

    @Test
    fun `default start rounds up to the next quarter hour after 15 minutes`() {
        assertEquals(30 * 60_000L, ScheduledCallRules.defaultStart(60_000L))
        assertEquals(30 * 60_000L, ScheduledCallRules.defaultStart(15 * 60_000L))
    }

    @Test
    fun `form validation mirrors the server`() {
        val utc = ZoneId.of("UTC")
        assertEquals("title", ScheduledCallRules.validate("x".repeat(201), "", "2030-01-01", "12:00", 30, utc, 0))
        assertEquals("start", ScheduledCallRules.validate("", "", "2030-02-30", "12:00", 30, utc, 0))
        assertEquals("startPast", ScheduledCallRules.validate("", "", "2020-01-01", "12:00", 30, utc, startMs))
        assertNull(ScheduledCallRules.validate("", "", "2020-01-01", "12:00", 30, utc, startMs, skipPastCheck = true))
        assertEquals("duration", ScheduledCallRules.validate("", "", "2030-01-01", "12:00", 4, utc, 0))
        assertEquals("1 h 30 min", ScheduledCallRules.formatDuration(90, { "$it min" }, { "$it h" }, { h, m -> "$h h $m min" }))
    }

    @Test
    fun `room message meta needs a valid slug and start`() {
        val meta = ScheduledCallRules.parseMeta(mapOf(
            "type" to "scheduledCall", "scheduledCallSlug" to slug, "scheduledCallStartAt" to start,
            "scheduledCallDurationMinutes" to "-3", "scheduledCallKind" to "AUDIO", "scheduledCallStatus" to "canceled"
        ))!!
        assertEquals(30, meta.durationMinutes)
        assertEquals("audio", meta.kind)
        assertEquals("cancelled", meta.status)
        assertNull(ScheduledCallRules.parseMeta(mapOf("type" to "scheduledCall", "scheduledCallSlug" to "short", "scheduledCallStartAt" to start)))
    }

    @Test
    fun `links and calendar urls are checked`() {
        assertEquals(slug, ScheduledCallRules.parseLink("https://app.chat.ethora.com/call/$slug/?x=1#y"))
        assertNull(ScheduledCallRules.parseLink("http://app.chat.ethora.com/call/$slug"))
        assertNull(ScheduledCallRules.parseLink("https://evil@app.chat.ethora.com/call/$slug"))
        assertNull(ScheduledCallRules.parseLink("https://other.com/call/$slug"))
        assertEquals(slug, ScheduledCallRules.parseLink("https://other.com/call/$slug", hosts = listOf("other.com")))
        assertEquals(slug, ScheduledCallRules.parseLink("myapp://call/$slug"))
        assertEquals(slug, ScheduledCallRules.parseLink("myapp:///call/$slug"))
        assertNull(ScheduledCallRules.parseLink("javascript://call/$slug"))
        assertNull(ScheduledCallRules.parseLink("myapp://call/$slug", schemes = listOf("other")))
        assertEquals(slug, ScheduledCallRules.slugFromPush(mapOf("type" to "scheduledCallReminder", "joinUrl" to "https://app.chat.ethora.com/call/$slug")))
        assertTrue(ScheduledCallRules.safeCalendarLink("google", "https://calendar.google.com/x", slug, null) != null)
        assertNull(ScheduledCallRules.safeCalendarLink("google", "https://evil.com/x", slug, null))
        assertTrue(ScheduledCallRules.safeCalendarLink("ics", "https://api.x.com/v1/chats/calls/scheduled/$slug.ics", slug, "https://api.x.com") != null)
        assertNull(ScheduledCallRules.safeCalendarLink("ics", "https://evil.com/v1/chats/calls/scheduled/$slug.ics", slug, "https://api.x.com"))
    }

    @Test
    fun `who manages and how the api answers`() {
        assertTrue(ScheduledCallRules.canManage("u1", "u1", null, null))
        assertTrue(ScheduledCallRules.canManage("u1", null, null, "owner"))
        assertFalse(ScheduledCallRules.canManage("u1", null, null, "participant"))
        assertTrue(ScheduledCallRules.canManage("u1", null, null, "moderator"))
        assertEquals("not-found", ScheduledCallsAPIHelper.errorFor(404, null).reason)
        assertEquals("forbidden", ScheduledCallsAPIHelper.errorFor(403, """{"error":"FORBIDDEN","code":"FORBIDDEN"}""").reason)
        assertEquals("START_IN_PAST", ScheduledCallsAPIHelper.errorFor(400, """{"error":"x","code":"START_IN_PAST"}""").code)
        val (call, links) = ScheduledCallsAPIHelper.parseCallEnvelope(JsonParser.parseString(
            """{"scheduledCall":{"slug":"$slug","chatName":"r","title":"T","startAt":"$start","durationMinutes":45,"kind":"audio"},"links":{"ics":"i"}}"""
        ))
        assertEquals(45, call.durationMinutes)
        assertEquals("i", links.ics)
    }
}
