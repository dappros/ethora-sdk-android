package com.ethora.chat.ui.call

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.call.CallStore
import com.ethora.chat.core.config.VideoCallIcons
import com.ethora.chat.ui.components.ChatAvatar
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette

internal enum class CallVideoSource { REMOTE, LOCAL }

internal val TabularNums = TextStyle(fontFeatureSettings = "tnum")

@Composable
internal fun callTopInset(): Dp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

/**
 * The 1:1 call screen (RN `VideoCallSession`), the same for LiveKit and peer to peer: the
 * transport only draws its video through [video] (`fit` shows the whole picture, else it fills).
 */
@Composable
internal fun OneToOneCallStage(
    name: String,
    isVideo: Boolean,
    hasRemoteVideo: Boolean,
    hasLocalVideo: Boolean,
    icons: VideoCallIcons?,
    onMinimize: () -> Unit,
    onHangup: () -> Unit,
    video: @Composable (source: CallVideoSource, fit: Boolean, modifier: Modifier) -> Unit
) {
    val t = rememberChatTranslator()
    val palette = chatPalette()
    val top = callTopInset()
    val media by CallMedia.snapshot.collectAsState()
    val call by CallStore.state.collectAsState()
    val elapsed = rememberCallElapsed(call.connectedAt)
    var swapped by rememberSaveable { mutableStateOf(false) }
    // A web camera is landscape: filling a portrait phone would crop most of it away.
    var fillRemote by rememberSaveable { mutableStateOf(false) }

    val displayName = name.ifBlank { media.remoteName ?: t("call.unknownCaller") }
    val showRemote = isVideo && hasRemoteVideo
    val showLocal = isVideo && media.cameraOn && hasLocalVideo
    val canSwap = showRemote && showLocal
    val isSwapped = swapped && canSwap
    val main = when {
        isSwapped -> CallVideoSource.LOCAL
        showRemote -> CallVideoSource.REMOTE
        else -> null
    }
    val pip = when {
        isSwapped -> CallVideoSource.REMOTE
        showLocal -> CallVideoSource.LOCAL
        else -> null
    }
    val status = callStatusText(t, media, isGroup = false, elapsed = elapsed)
    val peerMuted = t("call.peerMuted", mapOf("name" to displayName))

    Column(Modifier.fillMaxSize().background(CallCanvas)) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
            if (main != null) {
                Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                    video(main, main == CallVideoSource.REMOTE && !fillRemote, Modifier.fillMaxSize())
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.35f))
                        .padding(start = 108.dp, end = 108.dp, top = 14.dp + top, bottom = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(displayName, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(status, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp, style = TabularNums)
                    if (media.remoteMicMuted) {
                        CallPill(peerMuted, Modifier.padding(top = 4.dp), background = Color.Black.copy(alpha = 0.45f), micOff = true)
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
                ) {
                    ChatAvatar(name = displayName, imageUrl = null, size = 120.dp)
                    Text(displayName, color = Color.White, fontSize = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 16.dp))
                    Text(
                        text = if (isVideo && media.remoteJoined && elapsed != null && !media.reconnecting) t("call.status.cameraOff") else status,
                        color = CallTextMuted,
                        fontSize = 14.sp,
                        style = TabularNums
                    )
                    if (!media.connected) {
                        CircularProgressIndicator(Modifier.padding(top = 8.dp).size(20.dp), color = palette.primary, strokeWidth = 2.dp)
                    }
                    if (!media.micOn) {
                        CallPill(
                            text = t("call.selfMuted"),
                            background = CallDanger.copy(alpha = 0.18f),
                            border = CallDanger.copy(alpha = 0.45f),
                            color = Color(0xFFFF8A80)
                        )
                    }
                    if (media.remoteMicMuted) CallPill(peerMuted)
                }
            }

            if (pip != null) {
                PipTile(
                    stageWidth = maxWidth,
                    stageHeight = maxHeight,
                    topInset = top,
                    swapLabel = t("call.action.swapVideo"),
                    onTap = if (canSwap) ({ swapped = !swapped }) else null
                ) {
                    video(pip, false, Modifier.fillMaxSize())
                }
            }

            OverlayButton(ChatIcons.CallMinimize, t("call.action.minimize"), start = 16.dp, top = 16.dp + top, onClick = onMinimize)
            if (main == CallVideoSource.REMOTE) {
                OverlayButton(
                    icon = if (fillRemote) ChatIcons.CallFitVideo else ChatIcons.CallFillVideo,
                    description = t(if (fillRemote) "call.action.fitVideo" else "call.action.fillVideo"),
                    start = 60.dp,
                    top = 16.dp + top,
                    onClick = { fillRemote = !fillRemote }
                )
            }
            media.deviceError?.let {
                DeviceErrorBanner(it, Modifier.padding(start = 16.dp, end = 16.dp, top = 64.dp + top))
            }
        }
        CallControlBar(isVideo = isVideo, icons = icons, onHangup = onHangup)
    }
}

/** Round 36 dp button over the picture. */
@Composable
internal fun OverlayButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    start: Dp,
    top: Dp,
    background: Color = Color.Black.copy(alpha = 0.45f),
    onClick: () -> Unit
) {
    ControlCircle(
        icon = icon,
        description = description,
        background = background,
        onClick = onClick,
        size = 36,
        iconSize = 20,
        modifier = Modifier.padding(start = start, top = top)
    )
}

/** The camera or microphone did not come up; the call goes on. A tap dismisses it. */
@Composable
internal fun DeviceErrorBanner(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CallDanger.copy(alpha = 0.92f))
            .clickable(onClick = CallMedia::dismissDeviceError)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    )
}

@Composable
private fun CallPill(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = CallControlIdle,
    border: Color? = null,
    color: Color = Color.White,
    micOff: Boolean = false
) {
    val shape = RoundedCornerShape(percent = 50)
    Row(
        modifier = modifier
            .clip(shape)
            .background(background)
            .then(if (border != null) Modifier.border(1.dp, border, shape) else Modifier)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (micOff) Icon(ChatIcons.CallMicOff, null, Modifier.size(14.dp), tint = color)
        Text(text, color = color, fontSize = 12.sp)
    }
}
