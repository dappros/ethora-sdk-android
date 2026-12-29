package com.ethora.chat.core.service

import com.ethora.chat.core.models.User
import com.ethora.chat.core.networking.JwtClaims
import com.ethora.chat.core.networking.MyUserHelper
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class SessionRulesTest {
    private fun jwt(iat: Long) =
        "h." + Base64.getUrlEncoder().withoutPadding().encodeToString("""{"iat":$iat}""".toByteArray()) + ".s"

    private val stored = User(
        id = "1", xmppUsername = "app_1", xmppPassword = "p", token = "t-new", refreshToken = jwt(200), fileToken = "f"
    )

    @Test
    fun `the same account is recognised by id or by xmpp username`() {
        assertTrue(SessionRules.sameAccount(stored, User(id = "1")))
        assertTrue(SessionRules.sameAccount(stored, User(id = "", xmppUsername = "APP_1@host")))
        assertFalse(SessionRules.sameAccount(stored, User(id = "2", xmppUsername = "app_2")))
        assertFalse(SessionRules.sameAccount(stored, User(id = "")))
        assertFalse(SessionRules.sameAccount(null, stored))
    }

    @Test
    fun `the token pair issued later wins, for the same account only`() {
        val host = User(id = "1", token = "t-old", refreshToken = jwt(100))
        assertEquals("t-new", SessionRules.adoptFresher(host, stored).token)
        assertEquals("f", SessionRules.adoptFresher(host, stored).fileToken)
        val newer = host.copy(token = "t-host", refreshToken = jwt(300))
        assertEquals("t-host", SessionRules.adoptFresher(newer, stored).token)
        val other = host.copy(id = "2")
        assertEquals(other, SessionRules.adoptFresher(other, stored))
    }

    @Test
    fun `a wallet address stands in for a missing xmpp username`() {
        assertEquals("0x_ab1_c", SessionRules.withXmppUsername(User(id = "1", walletAddress = "0xAb1C")).xmppUsername)
        assertEquals("app_1", SessionRules.withXmppUsername(stored.copy(walletAddress = "0xA")).xmppUsername)
        assertFalse(SessionRules.hasXmppCredentials(stored.copy(xmppPassword = "")))
    }

    @Test
    fun `a fresh profile keeps the session's tokens and password`() {
        val merged = SessionRules.mergeProfile(stored, User(id = "1", firstName = "Ann", token = "x"))
        assertEquals("Ann", merged.firstName)
        assertEquals(listOf("t-new", "p", "app_1"), listOf(merged.token, merged.xmppPassword, merged.xmppUsername))
    }

    @Test
    fun `stored data is dropped only when the app really changed`() {
        assertNull(ChatDataScope.keyOf(null, " "))
        assertEquals(ChatDataScope.keyOf("a", "https://x/v1/"), ChatDataScope.keyOf("a", "https://x/v1"))
        assertFalse(ChatDataScope.isChanged(null, "a|x"))
        assertFalse(ChatDataScope.isChanged("a|x", "a|x"))
        assertFalse(ChatDataScope.isChanged("a|x", null))
        assertTrue(ChatDataScope.isChanged("a|x", "b|x"))
    }

    @Test
    fun `the profile endpoint is a path or an absolute url`() {
        assertEquals("https://api.test/v1/users/my", MyUserHelper.resolveUrl(null, "https://api.test/"))
        assertEquals("https://api.test/v2/me", MyUserHelper.resolveUrl("v2/me", "https://api.test"))
        assertEquals("https://other.test/me", MyUserHelper.resolveUrl("https://other.test/me", "https://api.test"))
    }

    @Test
    fun `the profile is read wrapped or bare`() {
        val bare = """{"_id":"1","firstName":"Ann"}"""
        assertEquals("Ann", MyUserHelper.parse(JsonParser.parseString(bare))?.firstName)
        assertEquals("1", MyUserHelper.parse(JsonParser.parseString("""{"user":$bare}"""))?.id)
        assertNull(MyUserHelper.parse(JsonParser.parseString("""{"ok":true}""")))
        assertNull(MyUserHelper.parse(null))
    }

    @Test
    fun `the issue time of a token is read`() {
        assertEquals(200_000L, JwtClaims.issuedAtEpochMillis(jwt(200)))
        assertNull(JwtClaims.issuedAtEpochMillis("opaque"))
    }

    @Test
    fun `the socket stays open in the background only for a call, an upload or by config`() {
        fun decide(keep: Boolean = false, call: Boolean = false, upload: Boolean = false) =
            BackgroundRule.decide(keep, call, upload)
        assertEquals(BackgroundRule.Action.SUSPEND, decide())
        assertEquals(BackgroundRule.Action.WAIT, decide(call = true))
        assertEquals(BackgroundRule.Action.WAIT, decide(upload = true))
        assertEquals(BackgroundRule.Action.WAIT, BackgroundRule.decide(false, false, false, processVisible = true))
        assertEquals(BackgroundRule.Action.KEEP, decide(keep = true, call = true))
    }
}
