package com.ethora.chat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.i18n.ChatI18n
import com.ethora.chat.core.i18n.OnDemandTranslation
import com.ethora.chat.core.store.MessageStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethora.chat.core.config.TranslateContext
import com.ethora.chat.core.config.TranslateMode
import com.ethora.chat.core.config.TranslationsConfig
import com.ethora.chat.ui.styling.chatPalette
import androidx.compose.runtime.rememberCoroutineScope
import com.ethora.chat.core.i18n.resolveMessageTranslation
import com.ethora.chat.core.i18n.resolveReaderLocale
import com.ethora.chat.core.i18n.resolveTranslateMode
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.ReaderLanguageStore
import com.ethora.chat.ui.i18n.rememberChatTranslator

/**
 * Message body with the web translation rules (`Message.tsx`, `TranslatedMessageBody`,
 * `MessageTranslate.tsx`).
 *
 *  - Translation off, or nothing translated for this reader: [content] shows the body as sent.
 *  - Auto: a real translation replaces the body, with the original quoted above it.
 *  - Manual: the body stays as sent, with a "Translate" link on incoming messages. The link shows
 *    the translation under the original, and "Show original" closes it again.
 *  - An async server marks a message pending: "Translating..." shows until the update arrives.
 *  - An on-demand server is asked per message once the bubble stays on screen for 700 ms.
 *
 * @param content Renders the given text, typically the formatted message text.
 */
@Composable
fun MessageTranslationBlock(
    message: Message,
    isUser: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable (text: String) -> Unit
) {
    val t = rememberChatTranslator()
    val config by ChatStore.config.collectAsState()
    val chatLanguage by ReaderLanguageStore.chatLanguage.collectAsState()
    val readerMode by ReaderLanguageStore.translateMode.collectAsState()
    var phase by remember(message.id) { mutableStateOf(ManualPhase.IDLE) }
    // Bumped when a pending mark lapses so the bubble drops "Translating...".
    var clock by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val latest by rememberUpdatedState(message)

    val translates = config?.translates
    if (translates?.enabled != true) {
        Box(modifier) { content(message.body) }
        return
    }

    val mode = resolveTranslateMode(translates, readerMode)
    val readerLocale = resolveReaderLocale(config, chatLanguage)
    val resolved = resolveMessageTranslation(message, readerLocale, clock)
    val showNotice = translates.showMachineTranslationNotice != false && !isUser
    val archiveId = (message.archiveId ?: message.id).takeIf { OnDemandTranslation.canRequest(it) }
    val roomJid = message.roomJid

    if (resolved.pendingUntil > 0) {
        LaunchedEffect(resolved.pendingUntil) {
            val wait = resolved.pendingUntil - System.currentTimeMillis()
            if (wait > 0) delay(wait)
            clock = System.currentTimeMillis()
        }
    }

    // Auto mode, on-demand server (T3): ask once the bubble has stayed on screen for 700 ms.
    val wantsOnDemand = mode == TranslateMode.AUTO && !isUser && readerLocale != null &&
        resolved.needsTranslation && !resolved.hasTranslation && archiveId != null && roomJid.isNotBlank()
    if (wantsOnDemand) {
        DisposableEffect(message.id, readerLocale) {
            var release: (() -> Unit)? = null
            val job = kotlinx.coroutines.MainScope().launch {
                delay(OnDemandTranslation.ON_DEMAND_DWELL_MS)
                // Read the mark at fire time: an async server may already have one coming.
                if (latest.translationPending) return@launch
                release = requestOnDemand(roomJid, archiveId!!, readerLocale!!, force = false)
            }
            onDispose {
                job.cancel()
                release?.invoke()
            }
        }
    }

    val hostTranslate = translates.onTranslate
    if (mode == TranslateMode.MANUAL && hostTranslate != null) {
        HostTranslation(message, isUser, translates, readerLocale ?: "en", showNotice, accentColor, modifier, hostTranslate, content)
        return
    }

    if (mode == TranslateMode.MANUAL) {
        val canAskServer = archiveId != null && roomJid.isNotBlank() && OnDemandTranslation.isAvailable()
        // Own messages never get a Translate link (web: showsTranslateRow requires !isUser).
        if (isUser || translates.showTranslateForMessage?.invoke(message) == false || !resolved.needsTranslation ||
            !(resolved.hasTranslation || resolved.isPending || canAskServer || phase != ManualPhase.IDLE)
        ) {
            Box(modifier) { content(message.body) }
            return
        }
        // Awaiting an async result: it arrived, or the wait lapsed without one.
        if (phase == ManualPhase.AWAITING) {
            if (resolved.hasTranslation) phase = ManualPhase.DONE
            else if (!resolved.isPending) phase = ManualPhase.IDLE
        }
        if (phase == ManualPhase.LOADING && resolved.hasTranslation) phase = ManualPhase.DONE
        Column(modifier = modifier) {
            content(resolved.originalText)
            if (phase == ManualPhase.DONE && resolved.hasTranslation) {
                RevealedTranslation(resolved.displayText, showNotice, content)
            }
            val label = when (phase) {
                ManualPhase.IDLE -> t("action.translate")
                ManualPhase.AWAITING, ManualPhase.LOADING -> t("translation.translating")
                ManualPhase.DONE -> t("action.showOriginal")
                ManualPhase.FAILED -> t("translation.failed")
            }
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clickable(enabled = phase != ManualPhase.AWAITING && phase != ManualPhase.LOADING) {
                        phase = when {
                            // "Show original" closes the translation (web T4).
                            phase == ManualPhase.DONE -> ManualPhase.IDLE
                            resolved.hasTranslation -> ManualPhase.DONE
                            resolved.isPending -> ManualPhase.AWAITING
                            canAskServer && readerLocale != null -> {
                                requestOnDemand(roomJid, archiveId!!, readerLocale, force = true) { ok ->
                                    phase = if (ok) ManualPhase.DONE else ManualPhase.FAILED
                                }
                                ManualPhase.LOADING
                            }
                            else -> ManualPhase.FAILED
                        }
                    }
            )
        }
        return
    }

    // Auto
    if (!resolved.hasTranslation) {
        if (resolved.isPending && !isUser) {
            Column(modifier = modifier) {
                content(message.body)
                Text(
                    text = t("translation.translating"),
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        } else {
            Box(modifier) { content(message.body) }
        }
        return
    }
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .height(IntrinsicSize.Min)
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = resolved.originalText,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = chatPalette().textSecondary
            )
        }
        content(resolved.displayText)
        if (showNotice) MachineTranslationNotice(t("translation.machineNotice"))
    }
}

/** A translation shown on request, under the original it belongs to. */
@Composable
private fun RevealedTranslation(text: String, showNotice: Boolean, content: @Composable (String) -> Unit) {
    val t = rememberChatTranslator()
    HorizontalDivider(Modifier.padding(vertical = 8.dp), 1.dp, chatPalette().divider)
    content(text)
    if (showNotice) MachineTranslationNotice(t("translation.machineNotice"))
}

/** Manual mode with the host's own translator (`translates.onTranslate`): asked on tap, kept after. */
@Composable
private fun HostTranslation(
    message: Message,
    isUser: Boolean,
    translates: TranslationsConfig,
    targetLocale: String,
    showNotice: Boolean,
    accentColor: Color,
    modifier: Modifier,
    translate: suspend (String, TranslateContext) -> String?,
    content: @Composable (String) -> Unit
) {
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    var phase by remember(message.id, message.body, targetLocale) { mutableStateOf(ManualPhase.IDLE) }
    var translated by remember(message.id, message.body, targetLocale) { mutableStateOf<String?>(null) }
    val source = message.langSource
    val offered = !isUser && message.body.isNotBlank() && (
        translates.showTranslateForMessage?.invoke(message)
            ?: (!source.isNullOrBlank() && ChatI18n.toBaseLanguage(source) != ChatI18n.toBaseLanguage(targetLocale))
        )
    Column(modifier) {
        content(message.body)
        if (!offered) return@Column
        val result = translated
        if (phase == ManualPhase.DONE && result != null) RevealedTranslation(result, showNotice, content)
        Text(
            text = t(
                when (phase) {
                    ManualPhase.DONE -> "action.showOriginal"
                    ManualPhase.LOADING, ManualPhase.AWAITING -> "translation.translating"
                    ManualPhase.FAILED -> "translation.failed"
                    ManualPhase.IDLE -> "action.translate"
                }
            ),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = accentColor,
            modifier = Modifier.padding(top = 4.dp).clickable(enabled = phase != ManualPhase.LOADING) {
                when {
                    phase == ManualPhase.DONE -> phase = ManualPhase.IDLE
                    result != null -> phase = ManualPhase.DONE
                    else -> {
                        phase = ManualPhase.LOADING
                        scope.launch {
                            translated = try {
                                translate(message.body, TranslateContext(source, targetLocale, message))
                            } catch (e: kotlinx.coroutines.CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                null
                            }?.takeIf { it.isNotBlank() }
                            phase = if (translated != null) ManualPhase.DONE else ManualPhase.FAILED
                        }
                    }
                }
            }
        )
    }
}

private enum class ManualPhase { IDLE, AWAITING, LOADING, DONE, FAILED }

/** Web `MachineTranslationNotice`: 12 sp italic, muted, under the translated text. */
@Composable
private fun MachineTranslationNotice(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontStyle = FontStyle.Italic,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        modifier = Modifier.padding(top = 4.dp)
    )
}

/**
 * Queues an on-demand translation; the store marks the bubble pending and stores the answer
 * (web `useOnDemandTranslation`). Returns the hold's release handle.
 */
private fun requestOnDemand(
    roomJid: String,
    archiveId: String,
    readerLocale: String,
    force: Boolean,
    onResult: (Boolean) -> Unit = {}
): (() -> Unit)? {
    val lang = ChatI18n.toBaseLanguage(readerLocale)
    return OnDemandTranslation.request(
        roomJid = roomJid,
        archiveId = archiveId,
        lang = lang,
        force = force,
        onStart = { MessageStore.markTranslationRequested(roomJid, archiveId) },
        onSettle = { translations ->
            MessageStore.applyTranslationUpdate(roomJid, listOf(archiveId), translations)
            val hit = translations?.get(readerLocale) ?: translations?.get(lang)
            kotlinx.coroutines.MainScope().launch { onResult(hit != null) }
        }
    )
}
