package com.ethora.chat.core.util

import com.ethora.chat.QrChat
import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.config.MessageTextFilterConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MessageTextFilterTest {
    private fun config(enabled: Boolean, filter: (String) -> String) =
        ChatConfig(messageTextFilter = MessageTextFilterConfig(enabled, filter))

    @Test
    fun `the filter is applied only when it is on`() {
        assertEquals("HI", MessageTextFilter.apply("hi", config(true) { it.uppercase() }))
        assertEquals("hi", MessageTextFilter.apply("hi", config(false) { it.uppercase() }))
        assertEquals("hi", MessageTextFilter.apply("hi", null))
        assertEquals("hi", MessageTextFilter.apply("hi", config(true) { error("bug") }))
    }

    @Test
    fun `a QR link names a chat and nothing else`() {
        assertEquals("app_room-1", QrChat.validId(" app_room-1 "))
        assertNull(QrChat.validId("a@evil.test"))
        assertNull(QrChat.validId("a/b"))
        assertNull(QrChat.validId(""))
    }
}
