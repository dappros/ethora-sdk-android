package com.ethora.chat.core.networking

import com.ethora.chat.core.models.User
import com.ethora.chat.core.networking.XmppCredentialRecovery.Renewal
import com.ethora.chat.core.xmpp.SessionLoss
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class XmppCredentialRecoveryTest {
    private val user = User(id = "1", xmppUsername = "app_1", xmppPassword = "old")

    private suspend fun recover(refresh: Renewal?, mint: Renewal) =
        XmppCredentialRecovery.recover({ refresh }, { mint }, { user })

    @Test
    fun `an outage is not a refusal`() = runTest {
        for ((refresh, mint) in listOf(null to Renewal.Unknown, Renewal.Unknown to Renewal.Refused, Renewal.Refused to Renewal.Unknown)) {
            try {
                recover(refresh, mint)
                fail("expected 'cannot tell'")
            } catch (e: CredentialsUnavailableException) {
                // the session is kept
            }
        }
    }

    @Test
    fun `a refusal gives the rejected password back and counts`() = runTest {
        val result = recover(null, Renewal.Refused)
        assertEquals("app_1" to "old", result)
        assertTrue(SessionLoss.recoveryFailed("old", result?.second))
    }

    @Test
    fun `a new password from either request is used`() = runTest {
        assertEquals("app_1" to "a", recover(Renewal.Fresh("a"), Renewal.Refused))
        assertEquals("app_1" to "b", recover(Renewal.Unknown, Renewal.Fresh("b")))
        assertEquals("app_1" to "b", recover(null, Renewal.Fresh("b")))
    }

    @Test
    fun `only an answer about the session is a refusal`() {
        listOf(400, 401, 403, 404).forEach { assertTrue(XmppCredentialRecovery.isRefusal(it)) }
        listOf(408, 429, 500, 502, 503).forEach { assertFalse(XmppCredentialRecovery.isRefusal(it)) }
        fun classify(e: Exception) = XmppCredentialRecovery.classifyRefreshFailure(e)
        assertEquals(Renewal.Refused, classify(RefreshFatalError(RefreshErrorCode.NOT_FOUND)))
        assertEquals(Renewal.Refused, classify(RefreshRefusedException("none")))
        assertEquals(Renewal.Refused, classify(RefreshHttpException(null, "x", 401)))
        assertEquals(Renewal.Unknown, classify(RefreshHttpException(null, "x", 503)))
        assertEquals(Renewal.Unknown, classify(RefreshHttpException(RefreshErrorCode.IN_PROGRESS, "x", 401)))
        assertEquals(Renewal.Unknown, classify(java.io.IOException("offline")))
    }
}
