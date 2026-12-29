package com.ethora.chat.ui.call

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.ethora.chat.core.call.CallDirection
import com.ethora.chat.core.call.CallKind
import com.ethora.chat.core.call.CallPhase
import com.ethora.chat.core.call.CallPushText
import com.ethora.chat.core.call.CallService
import com.ethora.chat.core.call.CallState
import com.ethora.chat.core.call.CallStore
import com.ethora.chat.core.config.VideoCallIcons
import com.ethora.chat.core.config.VideoCallsConfig
import com.ethora.chat.core.xmpp.XMPPClient
import com.ethora.chat.ui.components.ChatAvatar
import com.ethora.chat.ui.i18n.ChatTranslator
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette

/**
 * Call UI: incoming ring, outgoing ring, error card and the active session.
 * Mount once at the root of the chat so a call rings on any screen. Port of RN
 * `VideoCallOverlay`. Renders nothing while idle or when calls are off.
 *
 * During the media session the screen can be minimised to a strip (back press, the minimise
 * button or a swipe up) and the call goes on; the audio route, the ongoing-call notification
 * and the session itself are owned by the call, not by this screen.
 */
@Composable
fun CallOverlayHost(
    videoCalls: VideoCallsConfig?,
    xmppClient: XMPPClient?
) {
    val call by CallStore.state.collectAsState()
    val minimized by CallUi.minimized.collectAsState()
    val permissionsEpoch by CallUi.permissionsEpoch.collectAsState()
    val appContext = LocalContext.current.applicationContext
    var wasMinimized by remember { mutableStateOf(false) }

    // Actions without a screen (notification buttons) signal the peer through the live client.
    SideEffect { if (xmppClient != null) CallService.clientProvider = { xmppClient } }

    val enabled = videoCalls?.enabled == true
    if (enabled && call.phase == CallPhase.RINGING_INCOMING) RingVibration()

    val livekitUrl = livekitUrlOf(call, videoCalls)
    val transport = if (enabled) callTransport(call, livekitUrl) else null
    val inMedia = transport != null

    // Audio routing and the ongoing-call notification belong to the media session. Both are
    // released by the call itself (see CallStore.addReleaseHook), not by this screen.
    LaunchedEffect(inMedia) {
        if (inMedia) CallAudioRoute.start(appContext, call.kind == CallKind.VIDEO)
    }
    LaunchedEffect(inMedia, permissionsEpoch) {
        if (inMedia) CallForegroundService.start(appContext)
    }
    LaunchedEffect(inMedia, minimized) {
        if (!inMedia) wasMinimized = false else if (minimized) wasMinimized = true
    }

    if (!enabled || call.phase == CallPhase.IDLE) return

    if (inMedia && minimized) {
        // The session screens stay composed only while expanded; the call lives in its runtime.
        DockedCallBar()
        return
    }

    var collapse by remember(inMedia) { mutableStateOf(false) }
    // Back press = Esc on web: decline a ring, dismiss an error, minimise a live call.
    val onBack: () -> Unit = {
        when {
            call.phase == CallPhase.RINGING_INCOMING -> CallService.declineIncoming(xmppClient)
            call.phase == CallPhase.ERROR -> CallService.dismissError()
            inMedia -> collapse = true
            else -> CallService.hangUp(xmppClient)
        }
    }

    Dialog(
        onDismissRequest = onBack,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
            decorFitsSystemWindows = false
        )
    ) {
        // The scrim is ours: the window's own dimming would show around the shrinking screen.
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { window?.setDimAmount(0f) }

        if (transport != null) {
            CollapsibleCallSurface(
                enterFromBar = wasMinimized,
                collapseRequested = collapse,
                barColor = chatPalette().success,
                onCollapsed = { CallUi.setMinimized(true) }
            ) {
                val hangUp = { CallService.hangUp(xmppClient); Unit }
                when (transport) {
                    CallTransport.LIVEKIT -> CallSessionView(
                        token = call.token.orEmpty(),
                        livekitUrl = livekitUrl,
                        kind = call.kind,
                        isGroup = call.isGroup,
                        title = call.roomName.orEmpty(),
                        startWithCameraOn = videoCalls?.startWithCameraOn != false,
                        startWithMicOn = videoCalls?.startWithMicOn != false,
                        icons = videoCalls?.icons,
                        onMinimize = { collapse = true },
                        onHangup = hangUp
                    )
                    CallTransport.P2P -> P2PSessionView(
                        call = call,
                        title = call.roomName.orEmpty(),
                        startWithCameraOn = videoCalls?.startWithCameraOn != false,
                        startWithMicOn = videoCalls?.startWithMicOn != false,
                        icons = videoCalls?.icons,
                        onMinimize = { collapse = true },
                        onHangup = hangUp
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize().background(chatPalette().overlay),
                contentAlignment = Alignment.Center
            ) {
                RingScreen(call, livekitUrl, videoCalls?.icons, xmppClient)
            }
        }
    }
}

/** The card of a call without media: ringing, dialling or failed. */
@Composable
private fun RingScreen(call: CallState, livekitUrl: String, icons: VideoCallIcons?, client: XMPPClient?) {
    val t = rememberChatTranslator()
    val missingUrl = call.phase == CallPhase.CONNECTING && !call.isP2p && livekitUrl.isEmpty()
    when {
        call.phase == CallPhase.RINGING_INCOMING -> RingCard(
            title = t(CallPushText.incomingTitleKey(call.kind, call.isGroup)),
            subtitle = ringSubtitle(call, t),
            call = call,
            icons = icons,
            onAccept = { CallService.acceptIncoming() },
            onDecline = { CallService.declineIncoming(client) }
        )
        call.phase == CallPhase.ERROR && call.noAnswer -> RingCard(
            title = t("call.noAnswer"),
            subtitle = ringSubtitle(call, t),
            call = call,
            icons = icons,
            onDismiss = { CallService.dismissError() }
        )
        call.phase == CallPhase.ERROR || missingUrl -> RingCard(
            title = t("call.failed"),
            subtitle = t("call.tryAgainLater"),
            call = call,
            icons = icons,
            errorMessage = if (missingUrl) t("call.error.missingLivekitUrl") else call.error,
            onDismiss = { CallService.dismissError() }
        )
        else -> RingCard(
            title = t(if (call.phase == CallPhase.CONNECTING) "call.connecting" else "call.calling"),
            subtitle = when {
                call.phase != CallPhase.CONNECTING -> ringSubtitle(call, t)
                call.isP2p -> t("call.connecting")
                else -> t("call.connectingToRoom")
            },
            call = call,
            icons = icons,
            onCancel = { CallService.hangUp(client) }
        )
    }
}

/** "<person> is calling in <room>" for a group ring once both are known, else the kind of call. */
internal fun ringSubtitle(call: CallState, t: ChatTranslator): String {
    val caller = call.callerName.orEmpty()
    val room = call.roomName.orEmpty()
    if (call.direction == CallDirection.INCOMING && call.isGroup && caller.isNotBlank() && room.isNotBlank()) {
        return t("call.callingIn", mapOf("caller" to caller, "room" to room))
    }
    val audio = call.kind == CallKind.AUDIO
    return t(
        when {
            call.isGroup -> if (audio) "call.groupAudioCall" else "call.groupVideoCall"
            else -> if (audio) "call.audioCall" else "call.videoCall"
        }
    )
}

@Composable
private fun RingCard(
    title: String,
    subtitle: String,
    call: CallState,
    icons: VideoCallIcons?,
    errorMessage: String? = null,
    onAccept: (() -> Unit)? = null,
    onDecline: (() -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null
) {
    val t = rememberChatTranslator()
    val palette = chatPalette()
    val incoming = onAccept != null
    val name = call.roomName?.takeIf { it.isNotBlank() } ?: t(if (incoming) "call.incomingNeutral" else "call.title")
    val kindIcon = if (call.kind == CallKind.AUDIO) ChatIcons.AudioCall else ChatIcons.VideoCall
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.surface)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(title, fontSize = 14.sp, letterSpacing = 0.2.sp, color = palette.textSecondary)

        Box(Modifier.size(160.dp), contentAlignment = Alignment.Center) {
            if (onDismiss == null) {
                PulseRing(palette.primary.copy(alpha = 0.45f), 0)
                PulseRing(palette.primary.copy(alpha = 0.3f), 900)
            }
            ChatAvatar(name = name, imageUrl = null, size = 120.dp)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(name, fontSize = 24.sp, color = palette.text, textAlign = TextAlign.Center)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(kindIcon, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                Text(subtitle, fontSize = 14.sp, color = palette.textSecondary)
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            val shape = RoundedCornerShape(12.dp)
            Text(
                text = errorMessage,
                color = CallDanger,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(CallDanger.copy(alpha = 0.06f))
                    .border(1.dp, CallDanger.copy(alpha = 0.18f), shape)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        if (onAccept != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                ControlCircle(ChatIcons.CallHangUp, t("call.action.decline"), CallDanger, { onDecline?.invoke() }, custom = icons?.decline)
                ControlCircle(kindIcon, t("call.action.accept"), CallAccept, onAccept, custom = icons?.accept)
            }
        }
        if (onCancel != null) {
            ControlCircle(ChatIcons.CallHangUp, t("call.action.cancel"), CallDanger, onCancel, custom = icons?.hangup)
        }
        if (onDismiss != null) {
            Box(
                modifier = Modifier
                    .widthIn(min = 120.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.primary)
                    .clickable(role = Role.Button, onClick = onDismiss)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(t("call.action.dismiss"), color = palette.textOnPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** One of the rings that spread from behind the avatar while a call rings. */
@Composable
private fun PulseRing(color: Color, delayMs: Int) {
    val transition = rememberInfiniteTransition(label = "ring")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = CubicBezierEasing(0f, 0f, 0.58f, 1f)),
            RepeatMode.Restart,
            StartOffset(delayMs)
        ),
        label = "ring"
    )
    Box(
        Modifier
            .size(160.dp)
            .graphicsLayer {
                alpha = CallMorph.interpolate(progress, listOf(0f to 0.55f, 0.7f to 0f, 1f to 0f))
                val scale = CallMorph.interpolate(progress, listOf(0f to 0.92f, 0.7f to 1.4f, 1f to 0.92f))
                scaleX = scale
                scaleY = scale
            }
            .border(2.dp, color, CircleShape)
    )
}

/** Vibrates (0.7 s on, 0.9 s off) for as long as it is composed: the ring on screen. */
@Composable
private fun RingVibration() {
    val context by rememberUpdatedState(LocalContext.current.applicationContext)
    DisposableEffect(Unit) {
        val vibrator = vibratorOf(context)
        // Without the permission (a host may remove it) the call rings silently.
        runCatching { vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 700, 900), 0)) }
        onDispose { runCatching { vibrator?.cancel() } }
    }
}

private fun vibratorOf(context: Context): Vibrator? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
