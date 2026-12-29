package com.ethora.chat.ui.call

import androidx.compose.foundation.layout.wrapContentSize
import com.ethora.chat.core.call.CallService
import com.ethora.chat.core.call.p2p.remoteEndNotice
import com.ethora.chat.core.config.VideoCallIcons
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.ethora.chat.core.call.CallDirection
import com.ethora.chat.core.call.CallKind
import com.ethora.chat.core.call.CallState
import com.ethora.chat.core.call.IceServerConfig
import com.ethora.chat.core.call.p2p.P2PCallController
import com.ethora.chat.core.call.p2p.P2PCallDeps
import com.ethora.chat.core.call.p2p.P2PCallEvents
import com.ethora.chat.core.call.p2p.P2PCallParams
import com.ethora.chat.core.call.p2p.P2PPayload
import com.ethora.chat.core.call.p2p.P2PRole
import com.ethora.chat.core.call.p2p.P2PRuntime
import com.ethora.chat.core.call.p2p.P2PSignalName
import com.ethora.chat.core.call.p2p.P2PSnapshot
import com.ethora.chat.core.networking.CallsAPIHelper
import io.livekit.android.renderer.TextureViewRenderer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import livekit.org.webrtc.EglBase
import livekit.org.webrtc.VideoTrack

/**
 * Active screen of a peer to peer call (1:1, our own WebRTC connection, no LiveKit). The
 * mirror of [CallSessionView] for `mode=p2p`: it asks for the devices, then runs a
 * [P2PCallController] from [P2PRuntime] and shows remote and local video with mute, camera,
 * flip and end controls. Port of web `P2PCallSession`.
 *
 * A refused camera does not fail the call: it continues without our video. A refused
 * microphone leaves the call muted. The outcome goes straight to [CallService].
 */
@Composable
internal fun P2PSessionView(
    call: CallState,
    title: String,
    startWithCameraOn: Boolean,
    startWithMicOn: Boolean,
    icons: VideoCallIcons?,
    onMinimize: () -> Unit,
    onHangup: () -> Unit
) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val isVideo = call.kind == CallKind.VIDEO
    val callId = call.callId.orEmpty()
    val role = if (call.direction == CallDirection.INCOMING) P2PRole.CALLEE else P2PRole.CALLER
    val key = "$callId:$role"

    val permissions = rememberCallPermissions(key, isVideo)
    var controller by remember(key) { mutableStateOf<P2PCallController?>(null) }

    // The controller outlives a recreated screen (rotation): it is looked up by call.
    LaunchedEffect(key, permissions.resolved) {
        if (!permissions.resolved || callId.isEmpty()) return@LaunchedEffect
        val peer = call.peerXmppUsername.orEmpty()
        val created = P2PRuntime.acquire(key) {
            P2PCallController(
                context = appContext,
                params = P2PCallParams(
                    callId = callId,
                    role = role,
                    kind = call.kind,
                    peerLocal = peer,
                    iceServers = call.iceServers,
                    startWithMicOn = startWithMicOn && permissions.mic,
                    startWithCameraOn = startWithCameraOn && permissions.camera
                ),
                deps = object : P2PCallDeps {
                    override suspend fun fetchIceServers(): List<IceServerConfig>? =
                        CallsAPIHelper.fetchIceServers()

                    override fun sendSignal(signal: P2PSignalName, payload: P2PPayload) {
                        P2PRuntime.sendSignal(CallService.clientProvider?.invoke(), peer, callId, signal, payload)
                    }

                    override fun log(message: String, error: Throwable?) {
                        Log.d("P2PCall", message, error)
                    }
                },
                events = P2PCallEvents(
                    // On the call's own scope: the screen may be minimised when these arrive.
                    onConnected = { CallUi.scope.launch { CallService.markConnected() } },
                    onRemoteEnd = { reason ->
                        CallUi.scope.launch {
                            // A failure on the peer's side is shown; a normal hang up just closes the call.
                            val notice = remoteEndNotice(reason)
                            if (notice != null) CallService.reportError(notice) else CallService.hangUp(null)
                        }
                    },
                    onFailed = { message -> CallUi.scope.launch { CallService.reportError(message) } }
                )
            )
        }
        controller = created
        created.start()
    }

    val active = controller
    val snapshotFlow = remember(active) { active?.snapshot ?: MutableStateFlow(P2PSnapshot()) }
    val snap by snapshotFlow.collectAsState()
    val eglContext = active?.eglBase?.eglBaseContext

    OneToOneCallStage(
        name = title,
        isVideo = isVideo,
        hasRemoteVideo = snap.remoteVideo != null && snap.remoteVideoLive && eglContext != null,
        hasLocalVideo = snap.localVideo != null && eglContext != null,
        icons = icons,
        onMinimize = onMinimize,
        onHangup = onHangup
    ) { source, fit, modifier ->
        val local = source == CallVideoSource.LOCAL
        if (eglContext != null) {
            P2PVideoView(
                track = if (local) snap.localVideo else snap.remoteVideo,
                eglContext = eglContext,
                mirror = local && snap.frontCamera,
                modifier = modifier,
                fit = fit
            )
        }
    }
}

/** Renders one WebRTC video track. The track is attached on entry and detached on change or exit. */
@Composable
private fun P2PVideoView(
    track: VideoTrack?,
    eglContext: EglBase.Context,
    mirror: Boolean,
    modifier: Modifier,
    fit: Boolean = false
) {
    var renderer by remember { mutableStateOf<TextureViewRenderer?>(null) }

    AndroidView(
        modifier = if (fit) modifier.wrapContentSize() else modifier,
        factory = { ctx ->
            TextureViewRenderer(ctx).apply {
                init(eglContext, null)
                setMirror(mirror)
                setScalingType(scalingOf(fit))
                renderer = this
            }
        },
        update = { view ->
            view.setMirror(mirror)
            view.setScalingType(scalingOf(fit))
        }
    )

    DisposableEffect(track, renderer) {
        val view = renderer
        if (track != null && view != null) {
            try { track.addSink(view) } catch (_: Exception) { /* track already released */ }
        }
        onDispose {
            if (track != null && view != null) {
                try { track.removeSink(view) } catch (_: Exception) { /* track already released */ }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { renderer?.release() }
    }
}
