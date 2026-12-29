package com.ethora.chat.core.push

import org.bouncycastle.util.encoders.Base64
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Boxes made by libsodium (`crypto_box_seal`, libsodium-wrappers from the RN component). */
class SealedPushTest {
    private fun b64(s: String) = Base64.decode(s)
    private val secret = b64("AAECAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8=")
    private val public = b64("j0DFrbaPJWJK5bIU6nZ6bslNgp09e14a0bpvPiE4KF8=")
    private val key = SealedPush.Key(public, secret)
    private val kid = "eedd883da0a94515"
    private val sealed = "jGrUYH3u58tuNF3ahkNfQmZL/TzBkaqCp5uR1P1rjgYj3F7hNI2NVJGu6zhhQEdUCwjaECjMNZulUjSlRegBgFI9NE2fIgBMKUE9tSMuCj3Ml9YImnlMS7Ob8SGfvsMlV6KS8spjdLIebMlWmqiWl3JI5qM+DMh2NdjnWOf6AxlXp6MNrcga1v4ik9VajN65sp/GtdEd75XnPTXvB3lGlA4FDM2UD3O1Anh/zQJyop1GF9AHvW256nIpndAs3uMgklSo1s3wnZC6VrV8UX0CO+/sINiWOmhmd9Co5TiHu30TEPMm0UpmrQk="
    private val sealedText = "YGyYcELcxiGmmWAudX0ghk7t8jKUZ6N5nsfpj0pidgMyRdgiEkLrEA+L/Uuv/VGomdq01IWNW67UYw=="
    private val sealedLong = "Mjwt4MbJufzLRKSD30GUpUBdqJgDGRrNcrBTyZ6qdFallAarKnQQd7h1PZhizEG6dr0d1wU8B1gdRzNVgbsKwdn9Ry+BZGZyd1Z6aDR8xKM/dK/k+oHIGaAH7KtzrKgph8PxLcqReMjkgOi4lQ7gXulfGRMhDGorWdxcjrSPYSiPlppvNvFdgngTg+irIB8u2jko8Zv7MFCBF2HcBKSNzTguWjAh9KMgRgZA0jpUttPGnxbOPffSJfBnXrlNMAGzhS+z4lachlUha+kq1lSvMDC1ieYzAmkFSvs50hI1ySP9pqnWDmtMepvnpTjVcKJAZTUvAt/YJzU="
    private val sealedForOther = "fEFxMqM9iXPItFoy5wPCZr78qPm2jlwfcUQzNsFf0l+mWOM4lDIGauLzthDrxqG0krI="

    private fun push(enc: String?, kid: String = this.kid, type: String? = null) = SealedPush.envelopeOf(
        mapOf("v" to "1", "alg" to "sealed-box-x25519", "kid" to kid, "jid" to "team@conference.xmpp.test", "msgID" to "17", "enc" to enc, "type" to type)
    )!!

    private fun failure(result: SealedPush.Result) = (result as? SealedPush.Result.Failed)?.reason

    @Test
    fun `the public key and its id match libsodium and the service`() {
        assertArrayEquals(public, SealedBox.publicKeyOf(secret))
        assertEquals(kid, SealedBox.keyId(public))
    }

    @Test
    fun `boxes of every length open, across the cipher's block border too`() {
        assertEquals("plain text", String(SealedBox.open(b64(sealedText), public, secret)!!))
        assertEquals("x".repeat(200), String(SealedBox.open(b64(sealedLong), public, secret)!!))
    }

    @Test
    fun `a damaged, short or foreign box does not open`() {
        val box = b64(sealedText)
        listOf(0, 40, box.size - 1).forEach { at ->
            val damaged = box.copyOf().also { it[at] = (it[at].toInt() xor 1).toByte() }
            assertNull("byte $at", SealedBox.open(damaged, public, secret))
        }
        assertNull(SealedBox.open(box.copyOf(47), public, secret))
        assertNull(SealedBox.open(b64(sealedForOther), public, secret))
    }

    @Test
    fun `the content of a push is read`() {
        val content = (SealedPush.open(push(sealed), key) as SealedPush.Result.Opened).content
        assertEquals("Alice", content.title)
        assertEquals("h\u00e9llo \uD83D\uDC4B See you at 5", content.body)
        assertEquals("team@conference.xmpp.test", content.chatJid)
        assertNull(content.reaction)
    }

    @Test
    fun `every failure is named`() {
        assertEquals(SealedPush.Failure.NO_KEY, failure(SealedPush.open(push(sealed), null)))
        assertEquals(SealedPush.Failure.KEY_MISMATCH, failure(SealedPush.open(push(sealed, kid = "0000000000000000"), key)))
        assertEquals(SealedPush.Failure.NO_CIPHERTEXT, failure(SealedPush.open(push(null), key)))
        assertEquals(SealedPush.Failure.BAD_CIPHERTEXT, failure(SealedPush.open(push("%%"), key)))
        assertEquals(SealedPush.Failure.BAD_CIPHERTEXT, failure(SealedPush.open(push(sealedForOther), key)))
        assertEquals(SealedPush.Failure.BAD_CONTENT, failure(SealedPush.open(push(sealedText), key)))
    }

    @Test
    fun `only pushes with this algorithm are encrypted ones, reactions have their own notification`() {
        assertNull(SealedPush.envelopeOf(mapOf("jid" to "r@c", "title" to "Bob")))
        assertNotNull(push(sealed))
        assertEquals("team@conference.xmpp.test", push(sealed).notificationTag)
        assertEquals("team@conference.xmpp.test#reaction", push(sealed, type = "reaction").notificationTag)
    }
}
