package com.ethora.chat.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.config.ChatColorScheme
import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.config.isUserBlockEnabled
import com.ethora.chat.core.i18n.LanguageOption
import com.ethora.chat.core.i18n.appLanguageChoices
import com.ethora.chat.core.i18n.canonicalLocale
import com.ethora.chat.core.i18n.chatLanguageChoices
import com.ethora.chat.core.i18n.isLanguageSelected
import com.ethora.chat.core.networking.AccountException
import com.ethora.chat.core.networking.AccountService
import com.ethora.chat.core.networking.BlockedUser
import com.ethora.chat.core.networking.RoomManagementAPIHelper
import com.ethora.chat.core.push.PushPreferenceStore
import com.ethora.chat.core.service.LogoutService
import com.ethora.chat.core.store.BlockedUsers
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.ChatToasts
import com.ethora.chat.core.store.PasswordRules
import com.ethora.chat.core.store.ReaderLanguageStore
import com.ethora.chat.core.store.ThemePreference
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class SettingsPage(val titleKey: String) {
    MANAGE_DATA("settings.manageData.title"),
    VISIBILITY("settings.visibility.title"),
    PASSWORD("settings.password.title"),
    BLOCKED("settings.blockedUsers.title")
}

/**
 * Account settings (RN `UserSettingsModal`): appearance, push switch, languages, and pages for the
 * account's data, visibility, password and blocked users.
 *
 * Appearance and push hide with `hideAppearance` and `hidePushToggle`. Languages and the password
 * page show only when enabled in [ChatConfig.settings], blocked users when blocking is enabled.
 */
@Composable
fun AccountSettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = rememberChatTranslator()
    val config by ChatStore.config.collectAsState()
    var page by remember { mutableStateOf<SettingsPage?>(null) }

    Box(modifier.fillMaxSize()) {
        SettingsPageLayout(t("settings.menu.title"), onBack) {
            if (config?.hideAppearance != true) AppearanceCard(config)
            if (config?.pushNotifications?.enabled == true && config?.hidePushToggle != true) PushCard(config)
            if (config?.settings?.languages?.enabled == true) LanguagesCard(config)
            buildList {
                add(SettingsPage.MANAGE_DATA)
                add(SettingsPage.VISIBILITY)
                if (config?.settings?.changePassword == true) add(SettingsPage.PASSWORD)
                if (config.isUserBlockEnabled()) add(SettingsPage.BLOCKED)
            }.forEach { entry -> SettingsRow(t(entry.titleKey)) { page = entry } }
        }
        PageOver(page, onBack = { page = null }) { open ->
            SettingsPageLayout(t(open.titleKey), onBack = { page = null }) {
                when (open) {
                    SettingsPage.MANAGE_DATA -> ManageDataPage(config)
                    SettingsPage.VISIBILITY -> VisibilityPage()
                    SettingsPage.PASSWORD -> PasswordPage(onDone = { page = null })
                    SettingsPage.BLOCKED -> BlockedUsersPage()
                }
            }
        }
    }
}

@Composable
private fun SettingsPageLayout(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(chatPalette().listBackground)) {
        ChatPageHeader(title = title, onBack = onBack)
        Column(
            Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
private fun SettingsCard(
    onClick: (() -> Unit)? = null,
    gap: Int = 0,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = chatPalette()
    val shape = RoundedCornerShape(20.dp)
    Surface(
        Modifier.fillMaxWidth(),
        shape = shape,
        color = palette.surface,
        contentColor = palette.text,
        shadowElevation = 3.dp
    ) {
        Column(
            Modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(gap.dp),
            content = content
        )
    }
}

@Composable
private fun CardTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, color = chatPalette().text, fontSize = 17.sp, fontWeight = FontWeight.Medium, modifier = modifier)

@Composable
private fun CardHint(text: String, modifier: Modifier = Modifier) =
    Text(text, color = chatPalette().textSecondary, fontSize = 13.sp, lineHeight = 18.sp, modifier = modifier)

@Composable
private fun SettingsRow(label: String, onClick: () -> Unit) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    SettingsCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CardTitle(label, Modifier.weight(1f))
            Icon(ChatIcons.ArrowDown, null, Modifier.size(20.dp).rotate(if (rtl) 90f else -90f), tint = chatPalette().textSecondary)
        }
    }
}

@Composable
private fun AppearanceCard(config: ChatConfig?) {
    val t = rememberChatTranslator()
    val picked by ThemePreference.picked.collectAsState()
    SettingsCard(gap = 14) {
        CardTitle(t("settings.appearance.title"))
        SegmentedControl(
            options = listOf(
                ChatColorScheme.LIGHT to t("settings.appearance.light"),
                ChatColorScheme.DARK to t("settings.appearance.dark"),
                ChatColorScheme.SYSTEM to t("settings.appearance.system")
            ),
            selected = ThemePreference.effective(config, picked),
            onSelect = ThemePreference::set
        )
    }
}

@Composable
private fun PushCard(config: ChatConfig?) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val enabled by PushPreferenceStore.enabled.collectAsState()
    SettingsCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 16.dp)) {
                CardTitle(t("settings.notifications.push"))
                CardHint(
                    t(
                        if (config?.videoCalls?.enabled == true) "settings.notifications.pushHint"
                        else "settings.notifications.pushHintNoCalls"
                    ),
                    Modifier.padding(top = 4.dp)
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = { value ->
                    PushPreferenceStore.setEnabled(value)
                    // A host callback must not break the switch.
                    runCatching { config?.eventHandlers?.onPushNotificationsToggle?.invoke(value) }
                        .onFailure { android.util.Log.w("AccountSettings", "onPushNotificationsToggle failed", it) }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = palette.primary,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = palette.textMuted,
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
private fun LanguagesCard(config: ChatConfig?) {
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    val uiLanguage by ReaderLanguageStore.uiLanguage.collectAsState()
    val chatLanguage by ReaderLanguageStore.chatLanguage.collectAsState()
    val languages = config?.settings?.languages
    val appChoices = appLanguageChoices(languages?.appLanguages, config?.translates?.languages)
    val chatChoices = chatLanguageChoices(languages?.chatLanguages, config?.translates?.languages)
    val appCurrent = uiLanguage ?: config?.i18n?.locale
    SettingsCard(gap = 18) {
        LanguagePills(t("settings.language.app"), t("settings.language.appHint"), appChoices, appCurrent) { id ->
            scope.launch { AccountService.setAppLanguage(id) }
        }
        if (chatChoices.isNotEmpty()) {
            // Unset follows the interface language, the backend's own rule.
            LanguagePills(t("settings.language.chat"), t("settings.language.chatHint"), chatChoices, chatLanguage ?: appCurrent) { id ->
                scope.launch { AccountService.setChatLanguage(id) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LanguagePills(
    title: String,
    hint: String,
    choices: List<LanguageOption>,
    current: String?,
    onPick: (String) -> Unit
) {
    val palette = chatPalette()
    val selected = current?.let { canonicalLocale(it) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        CardTitle(title)
        CardHint(hint)
        FlowRow(
            Modifier.padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            choices.forEach { option ->
                val active = isLanguageSelected(option.id, selected, choices)
                Text(
                    option.name,
                    color = if (active) palette.textOnPrimary else palette.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) palette.primary else palette.surfaceSecondary)
                        .border(1.dp, if (active) palette.primary else palette.border, CircleShape)
                        .selectable(selected = active, role = Role.RadioButton) { onPick(option.id) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun ManageDataPage(config: ChatConfig?) {
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var exporting by remember { mutableStateOf(false) }
    var pendingExport by remember { mutableStateOf<ByteArray?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }

    val saveExport = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val bytes = pendingExport
        pendingExport = null
        if (uri != null && bytes != null) scope.launch {
            val saved = withContext(Dispatchers.IO) {
                runCatching { context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) } != null }.getOrDefault(false)
            }
            if (saved) ChatToasts.showKey("settings.export.saved", isSuccess = true)
            else ChatToasts.showKey("settings.export.failed", isError = true)
        }
    }

    SettingsCard(gap = 10) {
        CardTitle(t("settings.manageData.downloadLabel"))
        CardHint(t("settings.manageData.downloadDescription"))
        ChatButton(
            t("settings.manageData.downloadLabel"),
            onClick = {
                exporting = true
                scope.launch {
                    val result = AccountService.exportData()
                    exporting = false
                    result.onSuccess {
                        pendingExport = it
                        saveExport.launch("mydata.json")
                    }.onFailure { ChatToasts.showKey("settings.manageData.downloadFailed", isError = true) }
                }
            },
            busy = exporting,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
        )
    }
    SettingsCard(gap = 10) {
        CardTitle(t("settings.manageData.deleteLabel"))
        CardHint(t("settings.manageData.deleteDescription"))
        CardHint(t("settings.manageData.deleteDisclosure"))
        ChatButton(
            t("action.deleteMyAccount"),
            onClick = { confirmDelete = true },
            kind = ChatButtonKind.DANGER,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
        )
    }
    if (confirmDelete) {
        ChatConfirmDialog(
            title = t("settings.manageData.deleteConfirmTitle"),
            message = t("settings.manageData.deleteConfirmDescription"),
            confirmText = t("action.deleteMyAccount"),
            danger = true,
            busy = deleting,
            onConfirm = {
                deleting = true
                scope.launch {
                    val result = AccountService.deleteAccount()
                    deleting = false
                    confirmDelete = false
                    if (result.isSuccess) LogoutService.performLogout(onComplete = { afterLogout(config?.logout) })
                    else ChatToasts.showKey("settings.manageData.deleteFailed", isError = true)
                }
            },
            onDismiss = { confirmDelete = false }
        )
    }
}

@Composable
private fun VisibilityPage() {
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    val user by UserStore.currentUser.collectAsState()
    // What was tapped, until the server answers; then the profile itself is the truth again.
    var profilePending by remember { mutableStateOf<Boolean?>(null) }
    var assetsPending by remember { mutableStateOf<Boolean?>(null) }

    fun report(result: Result<Unit>) {
        if (result.isSuccess) ChatToasts.showKey("toast.success", isSuccess = true)
        else ChatToasts.showKey("toast.error", isError = true)
    }
    VisibilityGroup(
        title = t("settings.visibility.profileLabel"),
        value = profilePending ?: (user?.isProfileOpen != false),
        open = t("settings.visibility.open") to t("settings.visibility.openDescription"),
        closed = t("settings.visibility.restricted") to t("settings.visibility.restrictedDescription"),
        enabled = profilePending == null
    ) { value ->
        profilePending = value
        scope.launch {
            report(AccountService.setProfileOpen(value))
            profilePending = null
        }
    }
    VisibilityGroup(
        title = t("settings.visibility.documentsLabel"),
        value = assetsPending ?: (user?.isAssetsOpen != false),
        open = t("settings.visibility.full") to t("settings.visibility.fullDescription"),
        closed = t("settings.visibility.individual") to t("settings.visibility.individualDescription"),
        enabled = assetsPending == null
    ) { value ->
        assetsPending = value
        scope.launch {
            report(AccountService.setAssetsOpen(value))
            assetsPending = null
        }
    }
}

@Composable
private fun VisibilityGroup(
    title: String,
    value: Boolean,
    open: Pair<String, String>,
    closed: Pair<String, String>,
    enabled: Boolean,
    onPick: (Boolean) -> Unit
) {
    val palette = chatPalette()
    SettingsCard(gap = 14) {
        CardTitle(title)
        listOf(true to open, false to closed).forEach { (option, texts) ->
            val active = option == value
            Row(
                Modifier.fillMaxWidth().selectable(selected = active, enabled = enabled, role = Role.RadioButton) {
                    if (!active) onPick(option)
                },
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    Modifier
                        .padding(top = 1.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (active) palette.primary else Color.Transparent)
                        .border(2.dp, palette.primary, CircleShape)
                )
                Column(Modifier.weight(1f)) {
                    Text(texts.first, color = palette.text, fontSize = 16.sp)
                    CardHint(texts.second, Modifier.padding(top = 2.dp))
                }
            }
        }
    }
}

@Composable
private fun PasswordPage(onDone: () -> Unit) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var again by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<String?>(null) }
    val rules = PasswordRules(current, next, again)

    @Composable
    fun field(value: String, onChange: (String) -> Unit, labelKey: String, errorKey: String?) = ChatTextField(
        value = value,
        onValueChange = {
            onChange(it)
            failure = null
        },
        label = t(labelKey),
        error = errorKey?.let { t(it, mapOf("min" to PasswordRules.MIN_LENGTH)) },
        enabled = !saving,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
    )

    SettingsCard(gap = 16) {
        field(current, { current = it }, "settings.password.current", null)
        field(next, { next = it }, "settings.password.new", rules.nextError)
        field(again, { again = it }, "settings.password.again", rules.againError)
        failure?.let { Text(it, color = palette.danger, fontSize = 14.sp) }
        ChatButton(
            t("settings.password.submit"),
            enabled = rules.ready,
            busy = saving,
            minHeight = 48.dp,
            radius = 14.dp,
            onClick = {
                saving = true
                failure = null
                scope.launch {
                    val result = AccountService.changePassword(current, next)
                    saving = false
                    result.onSuccess {
                        ChatToasts.showKey("settings.password.changed", isSuccess = true)
                        onDone()
                    }.onFailure {
                        val error = it as? AccountException
                        failure = error?.serverMessage ?: t(PasswordRules.failureKey(error?.status))
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        CardHint(t("settings.password.hint"))
    }
}

@Composable
private fun BlockedUsersPage() {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    var users by remember { mutableStateOf<List<BlockedUser>?>(null) }
    var failed by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(Unit) {
        try {
            users = RoomManagementAPIHelper.getBlockedProfiles()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.w("AccountSettings", "Could not load blocked users", e)
            failed = true
        }
    }
    CardHint(t("settings.blockedUsers.hint"), Modifier.padding(horizontal = 8.dp))
    val list = users
    when {
        failed -> Text(t("settings.blockedUsers.loadFailed"), color = palette.danger, fontSize = 15.sp, modifier = Modifier.padding(8.dp))
        list == null -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = palette.primary)
        }
        list.isEmpty() -> Text(
            t("settings.blockedUsers.emptyState"),
            color = palette.textSecondary,
            fontSize = 15.sp,
            modifier = Modifier.padding(8.dp)
        )
        else -> list.forEach { person ->
            val name = person.displayName?.takeIf { it.isNotBlank() } ?: t("message.blockedUserName")
            Surface(shape = RoundedCornerShape(20.dp), color = palette.surface, shadowElevation = 3.dp) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ChatAvatar(name = name, imageUrl = person.profileImage, size = 40.dp)
                    Text(
                        name,
                        color = palette.text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (person.xmppUsername in busy) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = palette.primary, strokeWidth = 2.dp)
                    } else {
                        Text(
                            t("action.unblock"),
                            color = palette.primary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                busy = busy + person.xmppUsername
                                scope.launch {
                                    if (BlockedUsers.unblock(person.xmppUsername)) {
                                        users = users?.filterNot { it.xmppUsername == person.xmppUsername }
                                    } else {
                                        ChatToasts.showKey("toast.unblockFailed", isError = true)
                                    }
                                    busy = busy - person.xmppUsername
                                }
                            }.padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}
