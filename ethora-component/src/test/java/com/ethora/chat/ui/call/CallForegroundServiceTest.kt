package com.ethora.chat.ui.call

import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import com.ethora.chat.core.call.CallKind
import com.ethora.chat.core.call.CallStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Starting and stopping around the window in which the system waits for `startForeground`. */
class CallForegroundServiceTest {
    private class FakeContext : ContextWrapper(null) {
        var starts = 0
        var stops = 0
        override fun getApplicationContext(): Context = this
        override fun startService(service: Intent?): ComponentName? { starts++; return null }
        override fun startForegroundService(service: Intent?): ComponentName? { starts++; return null }
        override fun stopService(name: Intent?): Boolean { stops++; return true }
    }

    private val context = FakeContext()

    @Before
    fun setUp() {
        CallStore.reset()
        CallForegroundService.startPending = false
    }

    @After
    fun tearDown() {
        CallStore.reset()
        CallForegroundService.startPending = false
    }

    @Test
    fun `a call that is already over starts no service`() {
        CallForegroundService.start(context)
        assertEquals(0, context.starts)
        assertFalse(CallForegroundService.startPending)
    }

    @Test
    fun `a call ending before the service is up does not stop it from outside`() {
        CallStore.startOutgoingCall("r@c", null, "r", CallKind.AUDIO, null, now = 1L)
        CallForegroundService.start(context)
        assertEquals(1, context.starts)
        assertTrue(CallForegroundService.startPending)
        CallStore.reset()
        assertEquals("left to onStartCommand", 0, context.stops)
    }

    @Test
    fun `a running service is stopped with its call`() {
        CallStore.startOutgoingCall("r@c", null, "r", CallKind.AUDIO, null, now = 1L)
        CallForegroundService.start(context)
        CallForegroundService.startPending = false // startForeground was called
        CallStore.reset()
        assertEquals(1, context.stops)
    }
}
