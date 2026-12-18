package com.ethora.chat.core.store

import com.ethora.chat.core.config.ChatColorScheme
import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.config.RemoteAppearanceConfig
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteAppearanceTest {
    @Test
    fun `only allowlisted keys with valid values are kept`() {
        val record = RemoteAppearance.parseRecord(
            JsonParser.parseString(
                """{"colors.primary":"#ff0000","colors.secondary":"url(x)","disableHeader":"yes","typography.fontSize":"1.5rem",
                   "appId":"evil","colorScheme":"DARK","customTypingIndicator.position":"sideways"}"""
            )
        )
        assertEquals("#ff0000", record["colors.primary"])
        assertFalse(record.containsKey("colors.secondary"))
        assertEquals(true, record["disableHeader"])
        assertEquals(24.0, record["typography.fontSize"])
        assertFalse(record.containsKey("appId"))
        assertEquals("dark", record["colorScheme"])
        assertNull(record["customTypingIndicator.position"])
    }

    @Test
    fun `record is laid over the host config`() {
        val host = ChatConfig(disableHeader = false, disableMedia = true)
        val applied = RemoteAppearance.apply(host, mapOf("disableHeader" to true, "colorScheme" to "dark", "colors.primary" to "#123"))
        assertEquals(true, applied.disableHeader)
        assertEquals(true, applied.disableMedia)
        assertEquals(ChatColorScheme.DARK, applied.colorScheme)
        assertEquals("#123", applied.colors?.primary)
        assertTrue(RemoteAppearance.apply(host, emptyMap()) === host)
    }

    @Test
    fun `origin strips the api version`() {
        val c = ChatConfig(baseUrl = "https://api.chat.ethora.com/v1/", remoteAppearance = RemoteAppearanceConfig(appId = "a"))
        assertEquals("https://api.chat.ethora.com", RemoteAppearance.origin(c))
    }
}
