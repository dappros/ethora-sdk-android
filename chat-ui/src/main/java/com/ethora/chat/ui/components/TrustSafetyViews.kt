package com.ethora.chat.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ethora.chat.core.config.AccountBlockedInfo
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.Moderation
import com.ethora.chat.core.networking.SecureFileUrl
import com.ethora.chat.core.store.AccountStatus
import com.ethora.chat.core.store.TrustSafetyStore
import com.ethora.chat.ui.i18n.rememberChatTranslator
import kotlinx.coroutines.launch

/**
 * Sensitive media (web `SensitiveMedia.tsx`, F2): a flagged attachment is drawn only as its
 * server-blurred preview, blurred again here, until the viewer taps through the reveal checks.
 * The original is never loaded while covered. Revealed media gets a "Hide" control.
 */
@Composable
fun SensitiveMediaGate(message: Message, isOwn: Boolean, content: @Composable () -> Unit) {
    val t = rememberChatTranslator()
    val revealed by TrustSafetyStore.revealed.collectAsState()
    val blocked by TrustSafetyStore.blocked.collectAsState()
    val scope = rememberCoroutineScope()
    var checking by remember(message.id) { mutableStateOf(false) }
    var unavailable by remember(message.id) { mutableStateOf(false) }
    var askAge by remember(message.id) { mutableStateOf(false) }

    val removed = blocked[message.id] == "moderation"
    val covered = (message.isSensitive || blocked[message.id] == "age-required") && message.id !in revealed

    if (removed) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(t("ts.media.removed"), style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
        }
        return
    }
    if (!covered) {
        Column {
            content()
            if (message.isSensitive) {
                Text(
                    text = t("ts.sensitive.hide"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(4.dp)
                        .clickable { TrustSafetyStore.hide(message.id) }
                )
            }
        }
        return
    }

    fun run(afterDialog: Boolean) {
        if (checking) return
        checking = true
        scope.launch {
            when (TrustSafetyStore.reveal(message, isOwn, afterDialog)) {
                TrustSafetyStore.Reveal.NEEDS_AGE -> askAge = true
                TrustSafetyStore.Reveal.UNAVAILABLE -> unavailable = true
                else -> Unit
            }
            checking = false
        }
    }

    val preview = (message.attachments?.firstOrNull { !it.locationPreview.isNullOrBlank() }?.locationPreview
        ?: message.locationPreview)?.takeIf { it.isNotBlank() }
    Box(
        modifier = Modifier
            .widthIn(max = 280.dp)
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF2B2B2B))
            .clickable(enabled = !unavailable && !checking) { run(afterDialog = false) },
        contentAlignment = Alignment.Center
    ) {
        if (preview != null) {
            AsyncImage(
                model = SecureFileUrl.withFileToken(preview),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().blur(24.dp)
            )
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x99000000))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Text(
                text = when {
                    unavailable -> t("ts.sensitive.unavailable")
                    checking -> t("ts.sensitive.checking")
                    else -> t("ts.sensitive.overlay")
                },
                color = Color.White,
                fontSize = 13.sp
            )
        }
    }
    if (askAge) {
        AgeDialog(
            onDismiss = { askAge = false },
            onConfirmed = {
                askAge = false
                run(afterDialog = true)
            }
        )
    }
}

/** Web `AgeDialog` (F3): date of birth; only the birth year is kept by the server. */
@Composable
fun AgeDialog(onDismiss: () -> Unit, onConfirmed: () -> Unit) {
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    var value by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(t("ts.age.title")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(t("ts.age.description"))
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it; error = null },
                    label = { Text(t("ts.age.dateOfBirth")) },
                    placeholder = { Text("YYYY-MM-DD") },
                    singleLine = true,
                    isError = error != null
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
            }
        },
        confirmButton = {
            TextButton(enabled = !saving, onClick = {
                val today = java.time.LocalDate.now().toString()
                if (!TrustSafetyStore.isValidDateOfBirth(value, today)) {
                    error = t("ts.age.invalid")
                    return@TextButton
                }
                saving = true
                scope.launch {
                    val failure = TrustSafetyStore.declareAge(value.trim())
                    saving = false
                    if (failure == null) onConfirmed() else error = t(failure)
                }
            }) { Text(t("ts.age.confirm")) }
        },
        dismissButton = { TextButton(enabled = !saving, onClick = onDismiss) { Text(t("ts.age.cancel")) } }
    )
}

/**
 * Moderated message body (web `ModeratedMessage.tsx`, F4): hidden is a dashed pill, blur is a
 * collapsed button that this bubble can expand.
 */
@Composable
fun ModeratedBody(moderation: Moderation, content: @Composable () -> Unit) {
    val t = rememberChatTranslator()
    var expanded by remember(moderation) { mutableStateOf(false) }
    when (moderation.action) {
        Moderation.HIDDEN -> Row(
            modifier = Modifier
                .padding(12.dp)
                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(t("ts.message.hidden"), fontSize = 13.sp, fontStyle = FontStyle.Italic)
        }
        Moderation.BLUR -> if (expanded) content() else Row(
            modifier = Modifier
                .padding(12.dp)
                .clickable { expanded = true },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Default.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(
                t(if (moderation.isPersonal) "ts.message.blurredPersonal" else "ts.message.blurred"),
                fontSize = 13.sp
            )
        }
        else -> content()
    }
}

/** Neutral avatar for a masked ("Suspended account") sender (F5). */
@Composable
fun MaskedSenderAvatar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** "Suspended" badge (F6). */
@Composable
fun SuspendedBadge(modifier: Modifier = Modifier) {
    val t = rememberChatTranslator()
    Text(
        text = t("peer.suspended.badge"),
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.error,
        modifier = modifier
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.error), RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 1.dp)
    )
}

/**
 * Own account suspended or archived (web `AccountBlockedNotice`, F7): replaces the chat.
 * [onSignOut] is shown only when the SDK runs its own login form.
 */
@Composable
fun AccountBlockedNotice(info: AccountBlockedInfo, onSignOut: (() -> Unit)?, modifier: Modifier = Modifier) {
    val t = rememberChatTranslator()
    val uri = LocalUriHandler.current
    Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (info.blocked == "archived") {
                Text(t("account.archived.title"), style = MaterialTheme.typography.titleLarge)
                Text(t("account.archived.description"))
            } else {
                val s = info.suspension
                Text(t("account.suspended.title"), style = MaterialTheme.typography.titleLarge)
                val until = s?.until?.let { formatUntil(it) }
                Text(
                    if (until != null) t("account.suspended.descriptionUntil", mapOf("date" to until))
                    else t("account.suspended.description")
                )
                val reason = s?.reasonCode ?: "other"
                val known = reason in setOf("child_safety", "terms_violation", "spam", "security", "other")
                Text("${t("account.suspended.reasonLabel")}: ${t("account.suspended.reason.${if (known) reason else "other"}")}")
                s?.message?.takeIf { it.isNotBlank() }?.let {
                    Text(t("account.suspended.messageLabel"), fontWeight = FontWeight.Medium)
                    Text(it)
                }
                s?.supportContact?.takeIf { it.isNotBlank() }?.let { contact ->
                    val link = AccountStatus.supportLink(contact)
                    Text(t("account.suspended.supportLabel"), fontWeight = FontWeight.Medium)
                    Text(
                        text = contact.removePrefix("mailto:"),
                        color = if (link != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.clickable(enabled = link != null) { link?.let { runCatching { uri.openUri(it) } } }
                    )
                }
            }
            if (onSignOut != null) Button(onClick = onSignOut) { Text(t("account.blocked.signOut")) }
        }
    }
}

private fun formatUntil(iso: String): String? = try {
    val instant = java.time.Instant.parse(iso)
    java.time.format.DateTimeFormatter.ofLocalizedDateTime(java.time.format.FormatStyle.MEDIUM, java.time.format.FormatStyle.SHORT)
        .withZone(java.time.ZoneId.systemDefault())
        .format(instant)
} catch (e: Exception) {
    null
}

/**
 * Block confirm (RN `useBlockUser`, App Store 1.2): block, hide the private chats with them,
 * tell the moderators with a report (best effort), toast the result.
 */
@Composable
fun BlockUserDialog(peer: String, displayName: String, roomJidForReport: String? = null, onDismiss: () -> Unit, onBlocked: () -> Unit = {}) {
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(t("modal.block.title")) },
        text = { Text(t("modal.block.message")) },
        confirmButton = {
            TextButton(enabled = !busy, onClick = {
                busy = true
                scope.launch {
                    val removed = com.ethora.chat.core.store.BlockedUsers.block(peer)
                    busy = false
                    if (removed == null) {
                        com.ethora.chat.core.store.ChatToasts.showKey("toast.blockFailed", isError = true)
                        return@launch
                    }
                    removed.forEach { com.ethora.chat.core.store.RoomRemoval.notifyRemoved(it) }
                    val reportRoom = removed.firstOrNull() ?: roomJidForReport
                    if (reportRoom != null) {
                        runCatching {
                            com.ethora.chat.core.networking.RoomManagementAPIHelper.reportRoom(
                                chatName = reportRoom.substringBefore('@'),
                                category = "other",
                                text = "Blocked user: $displayName (${peer.substringBefore('@')})"
                            )
                        }
                    }
                    com.ethora.chat.core.store.ChatToasts.showKey("toast.blockedSuccess", long = true)
                    onDismiss()
                    onBlocked()
                }
            }) { Text(t("action.block"), color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(enabled = !busy, onClick = onDismiss) { Text(t("action.cancel")) } }
    )
}
