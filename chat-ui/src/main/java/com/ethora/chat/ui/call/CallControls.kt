package com.ethora.chat.ui.call

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ethora.chat.core.call.AudioRoute
import com.ethora.chat.core.config.VideoCallIcons
import com.ethora.chat.ui.i18n.ChatTranslator
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import java.util.Locale
import kotlinx.coroutines.delay

internal val CallDanger = Color(0xFFE53935)
internal val CallAccept = Color(0xFF10B981)
internal val CallCanvas = Color(0xFF0B1220)
internal val CallTextMuted = Color(0xFF9AA4B2)
internal val CallControlIdle = Color.White.copy(alpha = 0.16f)

/** `mm:ss`, or `h:mm:ss` from an hour on. */
internal fun formatCallDuration(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hours = safe / 3600
    val minutes = (safe % 3600) / 60
    val seconds = safe % 60
    return if (hours > 0) "%d:%02d:%02d".format(Locale.ROOT, hours, minutes, seconds)
    else "%02d:%02d".format(Locale.ROOT, minutes, seconds)
}

/** Seconds since both sides were in the call; null until then. */
@Composable
internal fun rememberCallElapsed(anchorAt: Long?): Long? {
    val now by produceState(System.currentTimeMillis(), anchorAt) {
        while (anchorAt != null) {
            value = System.currentTimeMillis()
            delay(1_000L - (value - anchorAt).mod(1_000L) + 5L)
        }
    }
    return anchorAt?.let { ((now - it) / 1000).coerceAtLeast(0L) }
}

/** What the call is doing right now: reconnecting, the running time, connecting, waiting. */
internal fun callStatusText(t: ChatTranslator, media: CallMediaSnapshot, isGroup: Boolean, elapsed: Long?): String = when {
    media.reconnecting -> t("call.status.reconnecting")
    elapsed != null && (!isGroup || media.remoteJoined) -> formatCallDuration(elapsed)
    !media.connected -> t("call.status.connecting")
    !media.remoteJoined -> t(if (isGroup) "call.status.waitingForOthers" else "call.status.waitingForPeer")
    else -> t("call.status.inCall")
}

/** Mic, camera, flip, speaker and hang up. Shared by the 1:1 and the group screens. */
@Composable
internal fun CallControlBar(isVideo: Boolean, icons: VideoCallIcons?, onHangup: () -> Unit) {
    val t = rememberChatTranslator()
    val media by CallMedia.snapshot.collectAsState()
    val route by CallAudioRoute.selected.collectAsState()
    val router by CallAudioRoute.router.collectAsState()
    val speakerOn = route == AudioRoute.SPEAKER
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ControlCircle(
            icon = if (media.micOn) ChatIcons.CallMicOn else ChatIcons.CallMicOff,
            description = t(if (media.micOn) "call.action.muteMic" else "call.action.unmuteMic"),
            background = if (media.micOn) CallControlIdle else CallDanger,
            onClick = CallMedia::toggleMic,
            custom = if (media.micOn) icons?.micOn else icons?.micOff
        )
        if (isVideo) {
            ControlCircle(
                icon = if (media.cameraOn) ChatIcons.CallCameraOn else ChatIcons.CallCameraOff,
                description = t(if (media.cameraOn) "call.action.stopCamera" else "call.action.startCamera"),
                background = if (media.cameraOn) CallControlIdle else CallDanger,
                onClick = CallMedia::toggleCamera,
                custom = if (media.cameraOn) icons?.cameraOn else icons?.cameraOff
            )
            if (media.cameraOn) {
                ControlCircle(
                    icon = ChatIcons.CallSwitchCamera,
                    description = t("call.action.switchCamera"),
                    background = CallControlIdle,
                    onClick = CallMedia::flipCamera
                )
            }
        }
        ControlCircle(
            icon = if (speakerOn) ChatIcons.CallSpeaker else ChatIcons.CallSpeakerOff,
            description = t(if (speakerOn) "call.action.speakerOff" else "call.action.speakerOn"),
            background = CallControlIdle,
            onClick = { router?.toggle() }
        )
        ControlCircle(
            icon = ChatIcons.CallHangUp,
            description = t("call.action.hangUp"),
            background = CallDanger,
            onClick = onHangup,
            custom = icons?.hangup
        )
    }
}

@Composable
internal fun ControlCircle(
    icon: ImageVector,
    description: String,
    background: Color,
    onClick: () -> Unit,
    size: Int = 56,
    iconSize: Int = 24,
    modifier: Modifier = Modifier,
    custom: (@Composable () -> Unit)? = null
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        if (custom != null) custom()
        else Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(iconSize.dp))
    }
}
