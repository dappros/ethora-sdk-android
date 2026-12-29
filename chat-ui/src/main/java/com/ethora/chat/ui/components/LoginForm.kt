package com.ethora.chat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.ethora.chat.core.networking.ApiClient
import com.ethora.chat.core.networking.AuthAPIHelper
import com.ethora.chat.core.networking.TokenManager
import com.ethora.chat.core.service.SessionRules
import com.ethora.chat.core.store.ChatToasts
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.core.xmpp.SessionLoss
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val EMAIL = Regex("\\S+@\\S+\\.\\S+")

/** String key of what is wrong with [email], or null. */
internal fun emailError(email: String): String? = if (EMAIL.matches(email.trim())) null else "validation.invalidEmail"

/** String key of what is wrong with [password], or null. */
internal fun passwordError(password: String): String? = if (password.length >= 6) null else "validation.passwordTooShort"

/** The SDK's own sign-in, shown with `defaultLogin` while nobody is signed in (RN `LoginForm`). */
@Composable
internal fun LoginForm(modifier: Modifier = Modifier) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(false) }
    var rejected by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    fun submit() {
        checked = true
        rejected = false
        if (busy || emailError(email) != null || passwordError(password) != null) return
        busy = true
        scope.launch {
            try {
                val login = AuthAPIHelper.loginWithEmail(email.trim(), password)
                val user = SessionRules.withXmppUsername(
                    login.user.toUser().copy(token = login.token, refreshToken = login.refreshToken, fileToken = login.fileToken)
                )
                check(SessionRules.hasXmppCredentials(user)) { "The account has no chat credentials" }
                SessionLoss.setExpired(false)
                ApiClient.setUserToken(login.token)
                UserStore.setUser(user)
                if (!login.refreshToken.isNullOrBlank()) TokenManager.startAutoRefresh()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("LoginForm", "Sign-in failed", e)
                if (e.message.orEmpty().startsWith("Login failed: 4")) rejected = true
                else ChatToasts.showKey("toast.loginErrorMessage", isError = true, titleKey = "toast.loginErrorTitle")
            } finally {
                busy = false
            }
        }
    }

    Box(
        modifier.fillMaxSize().background(palette.listBackground).imePadding().verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Surface(Modifier.width(300.dp), shape = RoundedCornerShape(8.dp), color = palette.surface) {
            Column(Modifier.padding(30.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ChatTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = t("field.email"),
                    error = if (checked) emailError(email)?.let { t(it) } else null,
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
                )
                ChatTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        rejected = false
                    },
                    placeholder = t("field.password"),
                    error = when {
                        rejected -> t("validation.wrongCredentials")
                        checked -> passwordError(password)?.let { t(it) }
                        else -> null
                    },
                    enabled = !busy,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() })
                )
                ChatButton(t("auth.loginButton"), onClick = ::submit, busy = busy, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
