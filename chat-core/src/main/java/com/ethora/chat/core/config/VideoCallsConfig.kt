package com.ethora.chat.core.config

import androidx.compose.runtime.Composable

/**
 * 1:1 audio and video calls on LiveKit. Mirrors web `config.videoCalls`
 * (ethora-chat-component `VideoCallsConfig`) so an Android user can call a
 * web user in the same room.
 *
 * Calls are off by default: nothing is shown or signalled unless [enabled] is
 * true and [livekitUrl] is set.
 */
data class VideoCallsConfig(
    val enabled: Boolean = false,
    /** LiveKit server URL, e.g. `wss://your-project.livekit.cloud`. */
    val livekitUrl: String = "",
    /** Room types that can host a call. Web default: `["private", "group"]`. */
    val allowedRoomTypes: List<String> = listOf("private", "group"),
    /** Show the audio-only call button next to the video call button. Off by default. */
    val enableAudioCalls: Boolean = false,
    /** Start a video call with the camera already on. Default true. */
    val startWithCameraOn: Boolean = true,
    /** Start a call with the microphone already on. Default true. */
    val startWithMicOn: Boolean = true,
    /** Replaces the SDK's call glyphs. Each null keeps the built-in one. */
    val icons: VideoCallIcons? = null
)

/** Host glyphs of the call buttons (RN `VideoCallIcons`); drawn as they are, inside the round button. */
data class VideoCallIcons(
    val micOn: (@Composable () -> Unit)? = null,
    val micOff: (@Composable () -> Unit)? = null,
    val cameraOn: (@Composable () -> Unit)? = null,
    val cameraOff: (@Composable () -> Unit)? = null,
    val hangup: (@Composable () -> Unit)? = null,
    val accept: (@Composable () -> Unit)? = null,
    val decline: (@Composable () -> Unit)? = null
)
