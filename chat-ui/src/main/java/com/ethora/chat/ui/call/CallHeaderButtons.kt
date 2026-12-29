package com.ethora.chat.ui.call

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ethora.chat.core.call.CallKind
import com.ethora.chat.core.call.CallPhase
import com.ethora.chat.core.call.CallService
import com.ethora.chat.core.call.CallStore
import com.ethora.chat.core.config.VideoCallsConfig
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.xmpp.XMPPClient
import com.ethora.chat.ui.call.booking.ScheduleCallButton
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette

/**
 * Schedule, audio and video call buttons of a room header (RN `CallButtons`). Renders nothing
 * when calls are not allowed in this room, and nothing while another call is on.
 */
@Composable
fun CallHeaderButtons(
    room: Room,
    xmppClient: XMPPClient?,
    videoCalls: VideoCallsConfig?
) {
    if (!CallService.canCall(room, videoCalls)) return
    val call by CallStore.state.collectAsState()
    if (call.phase != CallPhase.IDLE) return
    val t = rememberChatTranslator()

    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        ScheduleCallButton(room)
        if (CallService.canPlaceAudioCall(room, videoCalls)) {
            HeaderCallButton(ChatIcons.AudioCall, t("call.action.startAudioCall")) {
                CallService.placeCall(room, CallKind.AUDIO, xmppClient, videoCalls)
            }
        }
        HeaderCallButton(ChatIcons.VideoCall, t("call.action.startVideoCall")) {
            CallService.placeCall(room, CallKind.VIDEO, xmppClient, videoCalls)
        }
    }
}

@Composable
internal fun HeaderCallButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(36.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = chatPalette().icon, modifier = Modifier.size(22.dp))
    }
}
