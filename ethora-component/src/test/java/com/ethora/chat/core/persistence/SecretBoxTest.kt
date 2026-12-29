package com.ethora.chat.core.persistence

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.KeyGenerator

class SecretBoxTest {
    private fun box() = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey().let { key -> SecretBox { key } }

    @Test
    fun `a sealed value opens again and never repeats`() {
        val box = box()
        val sealed = box.seal("token-é")
        assertTrue(SecretBox.isSealed(sealed))
        assertFalse(sealed.contains("token"))
        assertNotEquals(sealed, box.seal("token-é"))
        assertEquals("token-é", box.open(sealed))
    }

    @Test
    fun `a value stored before encryption is read as it is`() {
        assertEquals("plain", box().open("plain"))
        assertNull(box().open(null))
    }

    @Test
    fun `a value of a lost key or a broken one gives nothing`() {
        assertNull(box().open(box().seal("x")))
        assertNull(box().open(SecretBox.PREFIX + "???"))
    }
}
