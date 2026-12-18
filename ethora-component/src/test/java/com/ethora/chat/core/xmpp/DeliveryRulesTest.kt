package com.ethora.chat.core.xmpp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeliveryRulesTest {
    private val entry = SendWatchdog.Entry("m1", "r@c", "<message/>", sentAt = 0L)

    @Test
    fun `watchdog resends while online, extends once offline, fails at 60 s`() {
        assertEquals(SendWatchdog.Action.Drop, SendWatchdog.decide(entry, 10_000L, online = true, stillPending = false))
        assertEquals(SendWatchdog.Action.Resend, SendWatchdog.decide(entry, 10_000L, online = true, stillPending = true))
        assertEquals(SendWatchdog.Action.Extend, SendWatchdog.decide(entry, 10_000L, online = false, stillPending = true))
        val offline = SendWatchdog.decide(entry.copy(extendedOffline = true), 20_000L, online = false, stillPending = true)
        assertEquals(SendWatchdog.FAIL_NO_CONNECTION, (offline as SendWatchdog.Action.Fail).reason)
        val timeout = SendWatchdog.decide(entry, 60_000L, online = true, stillPending = true)
        assertTrue((timeout as SendWatchdog.Action.Fail).reconnect)
    }

    @Test
    fun `message error condition and text are read`() {
        val conflict = MessageErrorXml.parse(
            """<message type="error" id="x"><error type="cancel"><conflict xmlns="urn:ietf:params:xml:ns:xmpp-stanzas"/><text xmlns="urn:ietf:params:xml:ns:xmpp-stanzas">Duplicate message: already received</text></error></message>"""
        )
        assertEquals("conflict", conflict?.condition)
        assertEquals("Duplicate message: already received", conflict?.text)
        assertNull(MessageErrorXml.parse("<message/>"))
        assertEquals("Server rejected the message: forbidden (no)", SendWatchdog.rejectionReason("forbidden", "no"))
    }

    @Test
    fun `forced exit covers destroy, outcast and own removal but not other occupants`() {
        val destroy = """<presence type="unavailable" from="r@conf/bob"><x xmlns="http://jabber.org/protocol/muc#user"><item affiliation="none" role="none"/><destroy/></x></presence>"""
        assertEquals("r@conf", RoomExitRules.forcedExitRoom(destroy, "r@conf/bob", "unavailable", "me"))
        val outcast = """<presence type="unavailable" from="r@conf/me"><x xmlns="http://jabber.org/protocol/muc#user"><item affiliation="outcast"/></x></presence>"""
        assertEquals("r@conf", RoomExitRules.forcedExitRoom(outcast, "r@conf/ME", "unavailable", "me"))
        val kicked = """<presence type="unavailable" from="r@conf/x"><x xmlns="http://jabber.org/protocol/muc#user"><item affiliation="none"/><status code="110"/><status code="321"/></x></presence>"""
        assertEquals("r@conf", RoomExitRules.forcedExitRoom(kicked, "r@conf/x", "unavailable", "me"))
        val otherLeft = """<presence type="unavailable" from="r@conf/bob"><x xmlns="http://jabber.org/protocol/muc#user"><item affiliation="member"/></x></presence>"""
        assertNull(RoomExitRules.forcedExitRoom(otherLeft, "r@conf/bob", "unavailable", "me"))
        val refused = """<presence type="error" from="r@conf/me"><error type="auth"><forbidden xmlns="urn:ietf:params:xml:ns:xmpp-stanzas"/></error></presence>"""
        assertEquals("r@conf", RoomExitRules.joinRefusedRoom(refused, "r@conf/me", "error"))
    }
}
