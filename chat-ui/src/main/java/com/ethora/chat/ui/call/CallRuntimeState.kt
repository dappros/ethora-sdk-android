package com.ethora.chat.ui.call

import android.content.Context
import com.ethora.chat.core.call.AudioRoute
import com.ethora.chat.core.call.CallAudioRouter
import com.ethora.chat.core.call.CallStore
import com.ethora.chat.core.call.p2p.P2PRuntime
import com.ethora.chat.core.call.p2p.P2PSnapshot
import com.ethora.chat.core.call.p2p.P2PStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** UI state of the active call that outlives the call screen. */
object CallUi {
    /** Outlives every screen: callbacks of the media session run here, minimised or not. */
    internal val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _minimized = MutableStateFlow(false)

    /** The call screen is collapsed to a strip; the call itself keeps running. */
    val minimized: StateFlow<Boolean> = _minimized.asStateFlow()

    private val _permissionsEpoch = MutableStateFlow(0)

    /** Bumped when the user answered a camera or microphone prompt (the foreground service type depends on them). */
    val permissionsEpoch: StateFlow<Int> = _permissionsEpoch.asStateFlow()

    /** Headers on screen that can carry the strip; the newest one does. */
    private val _barHosts = MutableStateFlow<List<Any>>(emptyList())
    internal val barHosts: StateFlow<List<Any>> = _barHosts.asStateFlow()

    /** Where the strip sits on screen, in pixels from the top; the collapse animation aims at it. */
    internal val barAnchorY = MutableStateFlow<Float?>(null)

    init {
        CallStore.addReleaseHook { _minimized.value = false }
    }

    fun setMinimized(value: Boolean) {
        _minimized.value = value
    }

    fun permissionsChanged() {
        _permissionsEpoch.value = _permissionsEpoch.value + 1
    }

    internal fun registerBarHost(host: Any) {
        _barHosts.value = _barHosts.value + host
    }

    internal fun unregisterBarHost(host: Any) {
        _barHosts.value = _barHosts.value - host
        if (_barHosts.value.isEmpty()) barAnchorY.value = null
    }
}

/** What the strip, the ongoing-call notification and the call screen show of the media session. */
data class CallMediaSnapshot(
    /** Our side is up (LiveKit joined, or the p2p offer is out). */
    val connected: Boolean = false,
    val remoteJoined: Boolean = false,
    val remoteName: String? = null,
    val remoteMicMuted: Boolean = false,
    val reconnecting: Boolean = false,
    val micOn: Boolean = true,
    val cameraOn: Boolean = false,
    /** Dismissible: the camera or microphone did not come up, the call goes on. */
    val deviceError: String? = null
)

/** The media session of the active call, LiveKit or peer to peer, behind one surface. */
object CallMedia {
    @OptIn(ExperimentalCoroutinesApi::class)
    val snapshot: StateFlow<CallMediaSnapshot> =
        combine(LiveKitRuntime.session, P2PRuntime.controller) { liveKit, p2p -> liveKit to p2p }
            .flatMapLatest { (liveKit, p2p) ->
                when {
                    liveKit != null -> liveKit.snapshot.map { it.media }
                    p2p != null -> p2p.snapshot.map { fromP2p(it) }
                    else -> flowOf(CallMediaSnapshot())
                }
            }
            .stateIn(CallUi.scope, SharingStarted.Eagerly, CallMediaSnapshot())

    internal fun fromP2p(snap: P2PSnapshot): CallMediaSnapshot {
        val media = snap.status == P2PStatus.CONNECTED || snap.status == P2PStatus.RECONNECTING
        return CallMediaSnapshot(
            connected = media || snap.status == P2PStatus.WAITING,
            remoteJoined = media,
            reconnecting = snap.status == P2PStatus.RECONNECTING,
            micOn = snap.micEnabled,
            cameraOn = snap.camEnabled,
            deviceError = snap.notice
        )
    }

    fun toggleMic() {
        LiveKitRuntime.active()?.toggleMic() ?: P2PRuntime.controller.value?.toggleMic()
    }

    fun toggleCamera() {
        LiveKitRuntime.active()?.toggleCamera() ?: P2PRuntime.controller.value?.toggleCamera()
    }

    fun flipCamera() {
        LiveKitRuntime.active()?.flipCamera() ?: P2PRuntime.controller.value?.switchCamera()
    }

    fun dismissDeviceError() {
        LiveKitRuntime.active()?.dismissDeviceError() ?: P2PRuntime.controller.value?.dismissNotice()
    }
}

/** Owns the [CallAudioRouter] of the active call; released with the call. */
object CallAudioRoute {
    private val _router = MutableStateFlow<CallAudioRouter?>(null)
    val router: StateFlow<CallAudioRouter?> = _router.asStateFlow()

    /** The route in use, or null while no call runs. */
    @OptIn(ExperimentalCoroutinesApi::class)
    internal val selected: StateFlow<AudioRoute?> = _router
        .flatMapLatest { it?.selected ?: flowOf(null) }
        .stateIn(CallUi.scope, SharingStarted.Eagerly, null)

    init {
        CallStore.addReleaseHook { stop() }
    }

    /** Starts routing for the call (idempotent). */
    @Synchronized
    fun start(context: Context, isVideo: Boolean) {
        if (_router.value != null) return
        val created = CallAudioRouter(context)
        created.start(isVideo)
        _router.value = created
    }

    @Synchronized
    fun stop() {
        _router.value?.stop()
        _router.value = null
    }
}
