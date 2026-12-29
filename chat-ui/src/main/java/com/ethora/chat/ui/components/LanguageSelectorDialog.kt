package com.ethora.chat.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ethora.chat.core.config.TranslateMode
import com.ethora.chat.core.i18n.canonicalLocale
import com.ethora.chat.core.i18n.canReaderChooseTranslateMode
import com.ethora.chat.core.i18n.resolveTranslateMode
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.ReaderLanguageStore
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette

/**
 * Globe button in the chat header that opens [LanguageSelectorDialog]. Shown when translation
 * is on and the host did not hide the selector (web `shouldShowLanguageSelector`).
 */
@Composable
fun LanguageSelectorButton(modifier: Modifier = Modifier) {
    val t = rememberChatTranslator()
    var open by remember { mutableStateOf(false) }
    IconButton(onClick = { open = true }, modifier = modifier.size(40.dp)) {
        Icon(
            imageVector = Icons.Default.Language,
            contentDescription = t("language.select")
        )
    }
    if (open) {
        LanguageSelectorDialog(onDismiss = { open = false })
    }
}

/**
 * Reader's language picker (web `LanguageSelectorModal`): the "Translate my messages" switch,
 * the auto/manual switch (unless the host pins the mode), and the language list. Picks apply
 * at once through [ReaderLanguageStore].
 */
@Composable
fun LanguageSelectorDialog(onDismiss: () -> Unit) {
    val t = rememberChatTranslator()
    val config by ChatStore.config.collectAsState()
    val chatLanguage by ReaderLanguageStore.chatLanguage.collectAsState()
    val sendEnabledPick by ReaderLanguageStore.translateSendEnabled.collectAsState()
    val readerMode by ReaderLanguageStore.translateMode.collectAsState()

    val translates = config?.translates
    val translatesEnabled = translates?.enabled == true
    // Undefined (never touched) reads as on, matching the send path.
    val sendEnabled = sendEnabledPick != false
    val canChooseMode = canReaderChooseTranslateMode(translates)
    val effectiveMode = resolveTranslateMode(translates, readerMode)
    val choices = com.ethora.chat.core.i18n.chatLanguageChoices(
        config?.settings?.languages?.chatLanguages, translates?.languages
    )
    val showLanguageList = translates?.showLanguageList != false && choices.isNotEmpty()
    val selected = chatLanguage?.let { canonicalLocale(it) }

    val palette = chatPalette()

    Dialog(onDismissRequest = onDismiss) {
        ChatDialogCard(maxWidth = 420.dp, radius = 20.dp) {
            Text(t("language.select"), color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            if (translatesEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        t("translation.enableToggleLabel"),
                        color = palette.text,
                        fontSize = 16.sp,
                        modifier = Modifier.weight(1f).padding(end = 12.dp)
                    )
                    Switch(
                        checked = sendEnabled,
                        onCheckedChange = { ReaderLanguageStore.setTranslateSendEnabled(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = palette.primary,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = palette.textMuted,
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }
                Text(
                    t("translation.enableToggleDisclaimer"),
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
                if (canChooseMode) {
                    SegmentedControl(
                        options = listOf(
                            TranslateMode.AUTO to t("translation.modeAuto"),
                            TranslateMode.MANUAL to t("translation.modeManual")
                        ),
                        selected = effectiveMode,
                        onSelect = ReaderLanguageStore::setTranslateMode,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            }
            if (showLanguageList) {
                Column(
                    Modifier.padding(top = 12.dp).heightIn(max = 260.dp).verticalScroll(rememberScrollState())
                ) {
                    choices.forEachIndexed { index, option ->
                        val isSelected = com.ethora.chat.core.i18n.isLanguageSelected(option.id, selected, choices)
                        if (index > 0) HorizontalDivider(thickness = 0.5.dp, color = palette.divider)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(selected = isSelected, role = Role.RadioButton) {
                                    ReaderLanguageStore.setChatLanguage(option.id)
                                    onDismiss()
                                }
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(option.name, color = palette.text, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            if (isSelected) Icon(ChatIcons.SingleTick, null, Modifier.size(18.dp), tint = palette.primary)
                        }
                    }
                }
            }
        }
    }
}
