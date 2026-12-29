package com.ethora.chat.core.xmpp

import com.ethora.chat.core.xmpp.ReconnectPolicy.WatchdogAction
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectionRulesTest {
    @After fun tearDown() = OutboundSendQueue.clear()

    @Test
    fun `backoff doubles, stops at 30 seconds and never ends`() {
        assertEquals(listOf(2_000L, 4_000L, 8_000L, 16_000L, 30_000L), (1..5).map(ReconnectPolicy::delayMs))
        assertEquals(30_000L, ReconnectPolicy.delayMs(500))
        assertEquals(2_000L, ReconnectPolicy.delayMs(0))
    }

    @Test
    fun `forced reconnects are debounced`() {
        assertFalse(ReconnectPolicy.canForce(now = 10_000, lastForcedAt = 8_001))
        assertTrue(ReconnectPolicy.canForce(now = 10_000, lastForcedAt = 8_000))
    }

    @Test
    fun `the watchdog acts only on a dead or stuck stream`() {
        fun tick(status: ConnectionStatus, connectingFor: Long = 0, suppressed: Boolean = false, awaiting: Boolean = false) =
            ReconnectPolicy.watchdog(status, connectingFor, suppressed, awaiting)
        assertEquals(WatchdogAction.NONE, tick(ConnectionStatus.OFFLINE, suppressed = true))
        assertEquals(WatchdogAction.RECONNECT, tick(ConnectionStatus.OFFLINE))
        assertEquals(WatchdogAction.PROBE, tick(ConnectionStatus.ONLINE))
        assertEquals(WatchdogAction.NONE, tick(ConnectionStatus.ONLINE, awaiting = true))
        assertEquals(WatchdogAction.NONE, tick(ConnectionStatus.CONNECTING, connectingFor = 5_000))
        assertEquals(WatchdogAction.RECONNECT, tick(ConnectionStatus.CONNECTING, connectingFor = 30_000))
    }

    @Test
    fun `one connect at a time, and none after a logout`() {
        fun may(status: ConnectionStatus, replace: Boolean = false, suppressed: Boolean = false, connecting: Long = 0, newer: Boolean = false) =
            ReconnectPolicy.mayOpen(status, connecting, suppressed, replace, newer)
        assertTrue(may(ConnectionStatus.OFFLINE))
        assertTrue(may(ConnectionStatus.DISCONNECTING))
        ConnectionStatus.values().forEach {
            assertFalse(may(it, suppressed = true))
            assertFalse(may(it, replace = true, suppressed = true))
        }
        assertFalse(may(ConnectionStatus.ONLINE))
        assertFalse(may(ConnectionStatus.CONNECTING, connecting = 99_000))
        assertTrue(may(ConnectionStatus.ONLINE, replace = true))
        assertFalse(may(ConnectionStatus.ONLINE, replace = true, newer = true))
        assertFalse(may(ConnectionStatus.CONNECTING, replace = true, connecting = 5_000))
        assertTrue(may(ConnectionStatus.CONNECTING, replace = true, connecting = 30_000))
    }

    private fun item(id: String, at: Long) = OutboundSendQueue.Item(id, "r@c", at, ttlMs = 100) { null }

    @Test
    fun `a buffered send is either replayed or expired, never both`() {
        OutboundSendQueue.enqueue(item("a", 0))
        OutboundSendQueue.enqueue(item("b", 50))
        assertNull(OutboundSendQueue.takeExpired("a", 99))
        assertEquals("b", OutboundSendQueue.poll(120)?.id)
        assertNull(OutboundSendQueue.poll(120))
        assertEquals("a", OutboundSendQueue.takeExpired("a", 120)?.id)
        assertNull(OutboundSendQueue.takeExpired("a", 120))
    }

    @Test
    fun `sends keep their order, also after a failed replay`() {
        OutboundSendQueue.enqueue(item("a", 0))
        OutboundSendQueue.enqueue(item("b", 0))
        OutboundSendQueue.enqueue(item("a", 1))
        assertEquals(2, OutboundSendQueue.size())
        val first = OutboundSendQueue.poll(10)!!
        assertEquals("a", first.id)
        OutboundSendQueue.requeueFirst(first)
        assertEquals(listOf("a", "b"), listOf(OutboundSendQueue.poll(10)?.id, OutboundSendQueue.poll(10)?.id))
    }

    @Test
    fun `rooms are joined by activity, the open one first`() {
        val order = RoomJoinPlan.order(listOf("a" to 1L, "b" to 3L, "c" to 2L, "d" to 9L)) { it == "d" }
        assertEquals(listOf("b", "c", "a"), order)
        val queue = order.toMutableList()
        assertEquals("a", RoomJoinPlan.pickNext(queue, "a"))
        assertEquals("b", RoomJoinPlan.pickNext(queue, "gone"))
        assertEquals("c", RoomJoinPlan.pickNext(queue, null))
        assertNull(RoomJoinPlan.pickNext(queue, null))
    }

    @Test
    fun `the session is lost on the second failed recovery in a row`() {
        assertFalse(SessionLoss.isLost(1))
        assertTrue(SessionLoss.isLost(2))
        assertTrue(SessionLoss.recoveryFailed("old", "old"))
        assertTrue(SessionLoss.recoveryFailed("old", null))
        assertFalse(SessionLoss.recoveryFailed("old", "new"))
    }

    @Test
    fun `pinned event senders narrow the rule and never widen it`() {
        fun trusted(from: String, allowed: List<String>) = EthoraEventParser.isTrustedSender(from, "xmpp.test", allowed)
        assertTrue(trusted("admin@xmpp.test", emptyList()))
        assertTrue(trusted("admin@xmpp.test", listOf("Admin")))
        assertTrue(trusted("admin@xmpp.test", listOf("admin@xmpp.test")))
        assertFalse(trusted("other@xmpp.test", listOf("admin")))
        assertFalse(trusted("admin@evil.test", listOf("admin@evil.test")))
        assertFalse(trusted("admin@xmpp.test/phone", listOf("admin")))
    }
}
