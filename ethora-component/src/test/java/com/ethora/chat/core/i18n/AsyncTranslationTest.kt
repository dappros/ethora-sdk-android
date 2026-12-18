package com.ethora.chat.core.i18n

import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.MessageTranslation
import com.ethora.chat.core.models.User
import com.ethora.chat.core.store.MessageStore
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.xmpp.MessageTranslationXml
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Date

class AsyncTranslationTest {
    private val value = "{&quot;translates&quot;:[{&quot;translatedText&quot;:&quot;Bonjour&quot;,&quot;language&quot;:&quot;fr&quot;,&quot;languageName&quot;:&quot;French&quot;}]}"

    @Before
    fun reset() {
        MessageStore.clear()
        RoomStore.clear()
    }

    private fun message(id: String, pending: Boolean = false, since: Long? = null) = Message(
        id = id, user = User(id = "u"), date = Date(1_000L), body = "hello everyone", roomJid = "r@c",
        langSource = "en", translationPending = pending, translationPendingSince = since
    )

    @Test
    fun `pending mark counts only in the translate namespace`() {
        assertTrue(MessageTranslationXml.hasPendingMark("""<message><translation-pending xmlns="ethora:translate"/></message>"""))
        assertFalse(MessageTranslationXml.hasPendingMark("""<message><translation-pending/></message>"""))
    }

    @Test
    fun `translation update carries ids and translations only when done`() {
        val done = MessageTranslationXml.parseTranslationUpdate(
            """<message type="headline" from="r@c"><translation-update xmlns="ethora:translate" id="123" xmppId="msg-1" status="done" value="$value"/></message>"""
        )!!
        assertEquals(listOf("123", "msg-1"), done.ids)
        assertEquals("Bonjour", done.translations?.get("fr")?.translatedText)
        val failed = MessageTranslationXml.parseTranslationUpdate(
            """<message><translation-update xmlns="ethora:translate" id="123" status="failed"/></message>"""
        )!!
        assertNull(failed.translations)
        assertEquals(emptyMap<String, MessageTranslation>(), MessageTranslationXml.parseTranslationsValue("{bad"))
        assertNull(MessageTranslationXml.parseTranslationsValue(""))
    }

    @Test
    fun `pending lasts three minutes from the archive time and never with a translation`() {
        val m = message("1700000000000123", pending = true)
        val r = resolveMessageTranslation(m, "fr", now = 1_700_000_010_000L)
        assertTrue(r.isPending)
        assertEquals(1_700_000_000_000L + TRANSLATION_PENDING_MAX_AGE_MS, r.pendingUntil)
        assertFalse(resolveMessageTranslation(m, "fr", now = 1_700_000_200_000L).isPending)
        val translated = m.copy(translations = mapOf("fr" to MessageTranslation("Bonjour", targetLanguage = "fr", languageName = "French")))
        assertFalse(resolveMessageTranslation(translated, "fr", now = 1_700_000_010_000L).isPending)
    }

    @Test
    fun `update clears pending and an edit drops stale translations`() {
        MessageStore.addMessage("r@c", message("m1", pending = true, since = 5L))
        MessageStore.applyTranslationUpdate("r@c", listOf("m1"), mapOf("fr" to MessageTranslation("Bonjour", targetLanguage = "fr", languageName = "French")))
        val updated = MessageStore.getMessagesForRoom("r@c").first { it.id == "m1" }
        assertFalse(updated.translationPending)
        assertEquals("Bonjour", updated.translations?.get("fr")?.translatedText)
        MessageStore.editMessage("r@c", "m1", "new text")
        assertNull(MessageStore.getMessagesForRoom("r@c").first { it.id == "m1" }.translations)
        MessageStore.applyEditTranslations("r@c", "m1", null, pending = true, now = 9L)
        val edited = MessageStore.getMessagesForRoom("r@c").first { it.id == "m1" }
        assertTrue(edited.translationPending)
        assertEquals(9L, edited.translationPendingSince)
    }

    @Test
    fun `an update that arrives before its message is applied on insert`() {
        MessageStore.applyTranslationUpdate("r@c", listOf("late"), mapOf("fr" to MessageTranslation("Salut", targetLanguage = "fr", languageName = "French")))
        MessageStore.addMessage("r@c", message("late"))
        assertEquals("Salut", MessageStore.getMessagesForRoom("r@c").first { it.id == "late" }.translations?.get("fr")?.translatedText)
    }

    @Test
    fun `language lists follow settings, then get-config languages, then built-ins`() {
        assertEquals(listOf("en-CA", "fr-CA"), chatLanguageChoices(null, listOf("en-ca", "fr_CA", "bad tag!", "en-CA")).map { it.id })
        assertTrue("an empty server list means no translation", chatLanguageChoices(null, emptyList()).isEmpty())
        assertEquals(LANGUAGE_OPTIONS, chatLanguageChoices(null, null))
        assertEquals(listOf("de"), chatLanguageChoices(listOf("de"), listOf("fr")).map { it.id })
        assertEquals("only languages with captions", listOf("fr-CA"), appLanguageChoices(null, listOf("de-DE", "fr-CA")).map { it.id })
        assertTrue(isLanguageSelected("fr-CA", "fr", listOf(LanguageOption("fr-CA", "Français"))))
    }

    @Test
    fun `on-demand asks only numeric archive ids`() {
        OnDemandTranslation.reset()
        OnDemandTranslation.requester = { _, _, _ -> TranslationRequestResult.Unsupported }
        assertTrue(OnDemandTranslation.canRequest("1700000000000123"))
        assertFalse(OnDemandTranslation.canRequest("send-text-message-1"))
        OnDemandTranslation.requester = null
    }
}
