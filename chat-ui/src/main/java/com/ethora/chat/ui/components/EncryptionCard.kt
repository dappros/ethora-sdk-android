package com.ethora.chat.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ethora.chat.core.e2ee.E2eeRuntime
import com.ethora.chat.core.e2ee.OmemoDeviceInfo
import com.ethora.chat.core.e2ee.OmemoTrust
import com.ethora.chat.core.store.BlockedUsers
import com.ethora.chat.core.store.ChatToasts
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private sealed interface Devices {
    data object Loading : Devices
    data object Unavailable : Devices
    class Ready(val jid: String, val own: Boolean, val list: List<OmemoDeviceInfo>) : Devices
}

/** A fingerprint in two lines of equal length. */
internal fun fingerprintLines(fingerprint: String): String {
    val groups = fingerprint.split(' ')
    val half = (groups.size + 1) / 2
    return listOf(groups.take(half), groups.drop(half)).filter { it.isNotEmpty() }.joinToString("\n") { it.joinToString(" ") }
}

/** The encryption keys of one person's devices, and what this user trusts (RN `EncryptionCard`). */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun EncryptionCard(xmppUsername: String) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var devices by remember(xmppUsername) { mutableStateOf<Devices>(Devices.Loading) }
    var version by remember { mutableIntStateOf(0) }
    var asking by remember { mutableStateOf<OmemoDeviceInfo?>(null) }

    LaunchedEffect(xmppUsername, version) {
        devices = try {
            val manager = E2eeRuntime.ready()
            if (manager == null) Devices.Unavailable else {
                val jid = "${BlockedUsers.accountOf(xmppUsername).lowercase()}@${manager.jid.substringAfter('@')}"
                val list = manager.devices(jid)
                Devices.Ready(jid, own = jid == manager.jid, list = list.sortedByDescending { it.trust == OmemoTrust.OWN })
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.w("EncryptionCard", "Could not list devices", e)
            Devices.Unavailable
        }
    }

    fun copy(device: OmemoDeviceInfo) {
        clipboard.setText(AnnotatedString(device.fingerprint))
        ChatToasts.showKey("e2ee.devices.copied", isSuccess = true)
    }

    ProfileCard {
        Row(
            Modifier.padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(ChatIcons.Lock, null, Modifier.size(18.dp), tint = palette.textSecondary)
            Text(t("e2ee.devices.title"), color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        when (val state = devices) {
            Devices.Loading -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(Modifier.size(16.dp), color = palette.textSecondary, strokeWidth = 2.dp)
                Text(t("e2ee.devices.loading"), color = palette.textSecondary, fontSize = 14.sp)
            }
            Devices.Unavailable -> Text(t("e2ee.devices.unavailable"), color = palette.textSecondary, fontSize = 14.sp)
            is Devices.Ready -> {
                state.list.forEach { device ->
                    HorizontalDivider(thickness = 0.5.dp, color = palette.border)
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onLongClick = { copy(device) },
                                onClick = { if (state.own) copy(device) else asking = device }
                            )
                            .padding(vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                if (device.trust == OmemoTrust.OWN) t("e2ee.devices.thisDevice")
                                else t("e2ee.trust.prompt", mapOf("id" to device.id.toString())),
                                color = palette.text,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            if (!state.own) {
                                Text(
                                    t(
                                        when (device.trust) {
                                            OmemoTrust.VERIFIED -> "e2ee.trust.verified"
                                            OmemoTrust.UNTRUSTED -> "e2ee.trust.untrusted"
                                            else -> "e2ee.trust.blind"
                                        }
                                    ),
                                    color = when (device.trust) {
                                        OmemoTrust.VERIFIED -> palette.primary
                                        OmemoTrust.UNTRUSTED -> palette.danger
                                        else -> palette.textSecondary
                                    },
                                    fontSize = 13.sp
                                )
                            }
                        }
                        Text(
                            fingerprintLines(device.fingerprint),
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                if (state.list.none { !state.own || it.trust != OmemoTrust.OWN }) {
                    Text(
                        t(if (state.own) "e2ee.devices.noneOwn" else "e2ee.devices.none"),
                        color = palette.textSecondary,
                        fontSize = 14.sp
                    )
                } else if (!state.own) {
                    Text(t("e2ee.devices.hint"), color = palette.textMuted, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
        }
    }

    val device = asking
    val jid = (devices as? Devices.Ready)?.jid
    if (device != null && jid != null) {
        Dialog(onDismissRequest = { asking = null }) {
            ChatDialogCard {
                Text(
                    t("e2ee.trust.prompt", mapOf("id" to device.id.toString())),
                    color = palette.text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    fingerprintLines(device.fingerprint),
                    color = palette.text,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Text(
                    t("e2ee.devices.hint"),
                    color = palette.textSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 12.dp, bottom = 16.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        OmemoTrust.VERIFIED to "e2ee.trust.verify",
                        OmemoTrust.UNTRUSTED to "e2ee.trust.distrust",
                        OmemoTrust.BLIND to "e2ee.trust.reset"
                    ).filter { it.first != device.trust }.forEach { (trust, label) ->
                        ChatButton(
                            t(label),
                            onClick = {
                                asking = null
                                scope.launch {
                                    try {
                                        E2eeRuntime.ready()?.setTrust(jid, device.id, trust)
                                    } catch (e: CancellationException) {
                                        throw e
                                    } catch (e: Exception) {
                                        android.util.Log.w("EncryptionCard", "Could not change trust", e)
                                        ChatToasts.showKey("toast.error", isError = true)
                                    }
                                    version++
                                }
                            },
                            kind = when (trust) {
                                OmemoTrust.VERIFIED -> ChatButtonKind.PRIMARY
                                OmemoTrust.UNTRUSTED -> ChatButtonKind.DANGER
                                else -> ChatButtonKind.SECONDARY
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    ChatButton(
                        t("action.cancel"),
                        onClick = { asking = null },
                        kind = ChatButtonKind.SECONDARY,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
