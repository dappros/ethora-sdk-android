package com.ethora.chat.core.push

import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.config.I18nConfig
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.User
import com.ethora.chat.core.networking.PushSubscriptionPayload
import com.ethora.chat.core.xmpp.ReactionStanza
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class PushInstallRulesTest {
    private val full = PushSubscriptionPayload("t", "android", "fcm", language = "fr-CA", deviceId = "0".repeat(32))

    @Test
    fun `422 drops the named field first, then language, then tokenType`() {
        val noDevice = PushRegistration.retryPayload(full, PushHttpResult(422, """{"error":"\"deviceId\" is not allowed"}"""))
        assertNull(noDevice!!.deviceId)
        assertEquals("fr-CA", noDevice.language)
        val noLanguage = PushRegistration.retryPayload(noDevice, PushHttpResult(422, """{"error":"\"language\" is not allowed"}"""))
        assertNull(noLanguage!!.language)
        assertEquals("fcm", noLanguage.tokenType)
        assertNull(PushRegistration.retryPayload(full, PushHttpResult(500, "boom")))
    }

    @Test
    fun `push language prefers reader locale, then i18n locale, then chat language`() {
        assertEquals("de", PushRegistration.resolvePushLanguage(ChatConfig(i18n = I18nConfig(locale = "de")), "fr"))
        assertEquals("fr", PushRegistration.resolvePushLanguage(null, " fr "))
        assertNull(PushRegistration.resolvePushLanguage(null, " "))
        assertEquals("uk", PushRegistration.resolvePushLanguage(null, null, "uk"))
        assertEquals("fr", PushRegistration.resolvePushLanguage(null, "fr", "uk"))
    }

    @Test
    fun `stale tokens are only this account and server and slot`() {
        val cur = PushInstall.Registration("new", "fcm", "app", "me", "s1")
        val all = listOf(
            PushInstall.Registration("old", "fcm", "app", "me", "s1"),
            PushInstall.Registration("other-account", "fcm", "app", "you", "s1"),
            PushInstall.Registration("other-server", "fcm", "app", "me", "s2"),
            PushInstall.Registration("voip", "apns-voip", "app", "me", "s1")
        )
        assertEquals(listOf("old"), PushInstall.staleFor(cur, all).map { it.token })
    }

    @Test
    fun `reaction push hints only when adding to someone else's message`() {
        val target = Message(id = "1", user = User(id = "bob", xmppUsername = "bob"), date = Date(), body = "x".repeat(200), roomJid = "r@c")
        val add = ReactionStanza.reactionData("me@h", "r@c", null, target, emptyList(), listOf("👍"), "me", e2ee = false)
        assertEquals("true", add["push"])
        assertEquals(120, add["messageText"]!!.length)
        val remove = ReactionStanza.reactionData("me@h", "r@c", null, target, listOf("👍"), emptyList(), "me", e2ee = false)
        assertFalse(remove.containsKey("push"))
        val e2ee = ReactionStanza.reactionData("me@h", "r@c", null, target, emptyList(), listOf("👍"), "me", e2ee = true)
        assertEquals("", e2ee["messageText"])
        val own = ReactionStanza.reactionData("me@h", "r@c", null, target.copy(user = User(id = "me", xmppUsername = "me")), emptyList(), listOf("👍"), "me", false)
        assertFalse(own.containsKey("push"))
    }

    @Test
    fun `a tapped push opens its room, named in full or not`() {
        assertEquals("room@conf.test", PushNotificationManager.normalizeRoomJid("room", "conf.test"))
        assertEquals("room@conf.test", PushNotificationManager.normalizeRoomJid(" room@conf.test/nick ", "other"))
        assertEquals("room", PushNotificationManager.normalizeRoomJid("room", null))
        PushNotificationManager.setPendingNotificationJid("Room@conf.test")
        assertTrue(PushNotificationManager.isPendingRoom("room@conf.test"))
        assertFalse(PushNotificationManager.isPendingRoom("room2@conf.test"))
        PushNotificationManager.clearPendingNotificationJid()
        assertFalse(PushNotificationManager.isPendingRoom("room@conf.test"))
    }
}
