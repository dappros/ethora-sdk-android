package com.ethora.chat.core.xmpp

import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.Moderation
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.User
import com.ethora.chat.core.networking.FileAccess
import com.ethora.chat.core.networking.TrustSafetyAPIHelper
import com.ethora.chat.core.networking.blockedUsernames
import com.ethora.chat.core.store.AccountStatus
import com.ethora.chat.core.store.BlockedUsers
import com.ethora.chat.core.store.ChatLinks
import com.ethora.chat.core.store.MessageStore
import com.ethora.chat.core.store.RoomManagementLogic
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.TrustSafetyStore
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class TrustSafetyRulesTest {
    @Test
    fun `moderation marker and notice are told apart`() {
        val marker = TrustSafetyXml.marker("""<message><body>x</body><moderation xmlns="urn:ethora:moderation" action="blurred" category="pii" by="auto"/></message>""")
        assertEquals(Moderation.BLUR, marker?.action)
        assertTrue(marker!!.isPersonal)
        val notice = TrustSafetyXml.notice("""<message type="groupchat" from="r@c/x"><moderation xmlns="urn:ethora:moderation" action="hide" stanza-id="123" mask-name="true"/></message>""")
        assertEquals(Moderation.HIDDEN, notice?.action)
        assertEquals("123", notice?.stanzaId)
        assertTrue(notice!!.maskName)
        assertNull("a message with a body is not a notice", TrustSafetyXml.notice("""<message><body>hi</body><moderation xmlns="urn:ethora:moderation" action="blur" user="u"/></message>"""))
        assertNull(TrustSafetyXml.marker("""<message><moderation xmlns="other" action="blur"/></message>"""))
    }

    @Test
    fun `sensitive flags, masked senders and suspended bounces`() {
        assertEquals(true to "nudity", TrustSafetyXml.sensitiveOf("""<data isSensitive="true" sensitiveCategory="nudity"/>"""))
        assertEquals(false to null, TrustSafetyXml.sensitiveOf("""<data sensitiveCategory="nudity"/>"""))
        assertTrue(TrustSafetyXml.isMaskedSender(" Suspended ", "account", null))
        assertTrue(TrustSafetyXml.isMaskedSender(null, null, "Suspended account"))
        assertFalse(TrustSafetyXml.isMaskedSender("Ann", "Lee", null))
        assertTrue(TrustSafetyXml.isSuspendedBounce("""<message type="error" id="m1"><error type="cancel"><suspended xmlns="urn:ethora:moderation"/></error></message>"""))
    }

    @Test
    fun `hidden notice strips content and restore lifts blur only`() {
        MessageStore.clear()
        RoomStore.clear()
        val m = Message(id = "123", user = User(id = "u", xmppUsername = "app_u"), date = Date(1L), body = "rude", roomJid = "r@c")
        MessageStore.addMessage("r@c", m)
        MessageStore.applyModerationNotice("r@c", TrustSafetyXml.Notice(Moderation.BLUR, null, null, "123", null, null, false))
        assertEquals(Moderation.BLUR, MessageStore.getMessagesForRoom("r@c").first { it.id == "123" }.moderation?.action)
        MessageStore.applyModerationNotice("r@c", TrustSafetyXml.Notice(Moderation.RESTORE, null, null, null, null, "APP_U", false))
        assertNull(MessageStore.getMessagesForRoom("r@c").first { it.id == "123" }.moderation)
        MessageStore.applyModerationNotice("r@c", TrustSafetyXml.Notice(Moderation.HIDDEN, null, null, "123", null, null, true))
        val hidden = MessageStore.getMessagesForRoom("r@c").first { it.id == "123" }
        assertEquals("", hidden.body)
        assertTrue(hidden.senderMasked)
    }

    @Test
    fun `rest payloads are normalized`() {
        val policy = TrustSafetyAPIHelper.parsePolicy(JsonParser.parseString("""{"success":true,"data":{"enabled":"true","effective":{"ageGate":false}}}"""))
        assertTrue(policy.enabled)
        assertFalse(policy.ageGate)
        assertTrue("unknown gate counts as on", TrustSafetyAPIHelper.parsePolicy(null).ageGate)
        val age = TrustSafetyAPIHelper.parseAge(JsonParser.parseString("""{"result":{"age":{"birthYear":0,"isAdult":null}}}"""))
        assertNull(age.birthYear)
        assertNull(age.isAdult)
        assertEquals(setOf("a", "b"), TrustSafetyAPIHelper.parseSuspended(JsonParser.parseString("""{"suspended":["a","b@host"]}""")))
        assertEquals(FileAccess.AGE_REQUIRED, TrustSafetyAPIHelper.classifyProbe(403, "age-required"))
        assertEquals(FileAccess.OK, TrustSafetyAPIHelper.classifyProbe(302, null))
        assertEquals(FileAccess.UNKNOWN, TrustSafetyAPIHelper.classifyProbe(404, null))
        assertEquals(listOf("app_x"), blockedUsernames(JsonParser.parseString("""{"items":[{"xmppUsername":"app_x"}]}""")))
    }

    @Test
    fun `account block is read from 403 codes only`() {
        val info = AccountStatus.parse(403, """{"error":{"code":"USER_SUSPENDED"},"details":{"suspension":{"until":"2030-01-01T00:00:00Z"}}}""")
        assertEquals("suspended", info?.blocked)
        assertEquals("other", info?.suspension?.reasonCode)
        assertNull(AccountStatus.parse(403, """{"code":"FORBIDDEN"}"""))
        assertNull(AccountStatus.parse(401, """{"code":"USER_ARCHIVED"}"""))
        assertTrue(AccountStatus.isAllowedWhileBlocked("/v1/users/login-with-email"))
        assertEquals("mailto:help@x.com", AccountStatus.supportLink("help@x.com"))
        assertEquals("https://help.x.com", AccountStatus.supportLink("help.x.com"))
        assertNull(AccountStatus.supportLink("javascript:alert(1)"))
    }

    @Test
    fun `room rules, block keys, chat links, age dates and room access`() {
        val defaults = listOf(Room(id = "a", jid = "A@conf", name = "a", title = "a"), Room(id = "b", jid = "b@conf", name = "b", title = "b", removable = true))
        assertFalse(RoomManagementLogic.canLeaveRoom("a@conf", defaults))
        assertTrue(RoomManagementLogic.canLeaveRoom("b@conf", defaults))
        assertTrue(RoomManagementLogic.canLeaveRoom("other@conf", defaults))
        assertEquals("u1", BlockedUsers.keyOf("app_u1@host"))
        assertEquals(BlockedUsers.keyOf("u1"), BlockedUsers.keyOf("app_u1"))
        assertEquals(ChatLinks.Target("room@conf", "42"), ChatLinks.parse("https://x.com/?chatId=room&msgId=42", "conf"))
        assertEquals("r@c", ChatLinks.parse("https://x.com/?qrChatId=r%40c", null)?.roomJid)
        assertNull(ChatLinks.parse("ftp://x.com/?chatId=room", "conf"))
        assertTrue(TrustSafetyStore.isValidDateOfBirth("2000-02-29", "2026-01-01"))
        assertFalse(TrustSafetyStore.isValidDateOfBirth("2001-02-29", "2026-01-01"))
        assertFalse(TrustSafetyStore.isValidDateOfBirth("1899-01-01", "2026-01-01"))
        assertEquals(RoomAccess.MEMBERS_ONLY, RoomAccess.classify("result", """<iq><query><feature var="muc_membersonly"/></query></iq>"""))
        assertEquals(RoomAccess.NOT_FOUND, RoomAccess.classify("error", """<iq type="error"><error><item-not-found xmlns="urn:ietf:params:xml:ns:xmpp-stanzas"/></error></iq>"""))
    }
}
