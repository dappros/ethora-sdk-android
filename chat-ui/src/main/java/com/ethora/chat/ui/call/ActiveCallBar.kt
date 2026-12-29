package com.ethora.chat.ui.call

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.ethora.chat.core.call.CallDirection
import com.ethora.chat.core.call.CallPhase
import com.ethora.chat.core.call.CallService
import com.ethora.chat.core.call.CallState
import com.ethora.chat.core.call.CallStore
import com.ethora.chat.core.config.VideoCallsConfig
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette

internal const val CALL_BAR_HEIGHT = 52
internal const val CALL_BAR_SIDE = 8
internal const val CALL_BAR_TOP = 6
internal const val CALL_BAR_RADIUS = 18

/** Which media session the call is in, if any. */
internal enum class CallTransport { LIVEKIT, P2P }

internal fun callTransport(call: CallState, livekitUrl: String): CallTransport? {
    val joined = call.phase == CallPhase.CONNECTING || call.phase == CallPhase.IN_CALL
    if (!call.isP2p) {
        return CallTransport.LIVEKIT.takeIf { joined && call.token != null && livekitUrl.isNotEmpty() }
    }
    // A p2p call has no LiveKit token: its own WebRTC session runs from the moment the
    // server answered the dial (caller) or the callee accepted.
    val dialing = call.direction == CallDirection.OUTGOING && call.phase == CallPhase.REQUESTING
    return CallTransport.P2P.takeIf { !call.callId.isNullOrBlank() && call.direction != null && (joined || dialing) }
}

/** The server may publish its own LiveKit URL with the call-token (system account only); else the configured one. */
internal fun livekitUrlOf(call: CallState, config: VideoCallsConfig?): String =
    (call.livekitUrl ?: config?.livekitUrl).orEmpty().trim()

@Composable
private fun showCallBar(): Boolean {
    val call by CallStore.state.collectAsState()
    val minimized by CallUi.minimized.collectAsState()
    val config by ChatStore.config.collectAsState()
    val videoCalls = config?.videoCalls
    return minimized && videoCalls?.enabled == true && callTransport(call, livekitUrlOf(call, videoCalls)) != null
}

/**
 * The slot of the minimised call under an SDK header (chat and room list). The newest header on
 * screen draws the strip; without any the call host docks it to the top of the screen.
 */
@Composable
fun HeaderCallBar() {
    val host = remember { Any() }
    val hosts by CallUi.barHosts.collectAsState()
    val isHost = hosts.lastOrNull() === host
    DisposableEffect(host) {
        CallUi.registerBarHost(host)
        onDispose { CallUi.unregisterBarHost(host) }
    }
    Column(Modifier.fillMaxWidth()) {
        // Zero-height marker at the top of the slot: the collapse animation aims here.
        Box(Modifier.fillMaxWidth().onGloballyPositioned { if (isHost) CallUi.barAnchorY.value = it.positionOnScreen().y })
        if (isHost && showCallBar()) ActiveCallBar()
    }
}

/** The same strip at the top of the screen, when no SDK header is there to carry it. */
@Composable
internal fun DockedCallBar() {
    val hosts by CallUi.barHosts.collectAsState()
    if (hosts.isNotEmpty() || !showCallBar()) return
    Popup(alignment = Alignment.TopCenter, properties = PopupProperties(focusable = false)) {
        Box(Modifier.statusBarsPadding()) { ActiveCallBar() }
    }
}

/** The minimised call: name, running time, microphone, expand and hang up (RN `ActiveCallBar`). */
@Composable
private fun ActiveCallBar() {
    val t = rememberChatTranslator()
    val call by CallStore.state.collectAsState()
    val media by CallMedia.snapshot.collectAsState()
    val config by ChatStore.config.collectAsState()
    val icons = config?.videoCalls?.icons
    val name = call.roomName?.takeIf { it.isNotBlank() } ?: media.remoteName ?: t("call.unknownCaller")
    val status = callStatusText(t, media, call.isGroup, rememberCallElapsed(call.connectedAt)) +
        if (media.remoteMicMuted) " · ${t("call.peerMuted", mapOf("name" to name))}" else ""
    val expand = { CallUi.setMinimized(false) }
    val idle = Color.White.copy(alpha = 0.2f)
    val shape = RoundedCornerShape(CALL_BAR_RADIUS.dp)
    Row(
        modifier = Modifier
            .padding(start = CALL_BAR_SIDE.dp, end = CALL_BAR_SIDE.dp, top = CALL_BAR_TOP.dp, bottom = 2.dp)
            .fillMaxWidth()
            .height(CALL_BAR_HEIGHT.dp)
            .shadow(3.dp, shape)
            .clip(shape)
            .background(chatPalette().success)
            .clickable(onClickLabel = t("call.action.expand"), onClick = expand)
            .padding(start = 16.dp, end = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(status, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, style = TabularNums, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        ControlCircle(
            icon = if (media.micOn) ChatIcons.CallMicOn else ChatIcons.CallMicOff,
            description = t(if (media.micOn) "call.action.muteMic" else "call.action.unmuteMic"),
            background = if (media.micOn) idle else CallDanger,
            onClick = CallMedia::toggleMic,
            size = 34,
            iconSize = 18,
            custom = if (media.micOn) icons?.micOn else icons?.micOff
        )
        ControlCircle(ChatIcons.CallExpand, t("call.action.expand"), idle, expand, size = 34, iconSize = 18)
        ControlCircle(
            icon = ChatIcons.CallHangUp,
            description = t("call.action.hangUp"),
            background = CallDanger,
            onClick = { CallService.hangUp(null) },
            size = 34,
            iconSize = 18,
            custom = icons?.hangup
        )
    }
}
