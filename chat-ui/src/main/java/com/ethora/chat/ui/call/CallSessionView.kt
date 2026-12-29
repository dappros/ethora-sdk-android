package com.ethora.chat.ui.call

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.ethora.chat.core.call.CallKind
import com.ethora.chat.core.call.CallService
import com.ethora.chat.core.call.CallStore
import com.ethora.chat.core.call.GroupCallTiles
import com.ethora.chat.core.call.GroupTileInput
import com.ethora.chat.core.config.VideoCallIcons
import com.ethora.chat.ui.components.ChatAvatar
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import io.livekit.android.renderer.TextureViewRenderer
import io.livekit.android.room.track.CameraPosition
import io.livekit.android.room.track.VideoTrack
import livekit.org.webrtc.EglBase
import livekit.org.webrtc.RendererCommon

private const val GRID_GAP = 8
private const val GRID_PADDING = 12

internal fun scalingOf(fit: Boolean): RendererCommon.ScalingType =
    if (fit) RendererCommon.ScalingType.SCALE_ASPECT_FIT else RendererCommon.ScalingType.SCALE_ASPECT_FILL

/**
 * Active LiveKit call screen. The room lives in [LiveKitRuntime] (so minimising or recreating
 * the screen does not drop the call); this composable asks for the devices, starts the session
 * and draws it: the 1:1 stage, or a grid of everybody for a group call.
 *
 * Camera and microphone access are requested first. A refusal does not fail the call: the user
 * stays connected and can turn devices on later.
 */
@Composable
internal fun CallSessionView(
    token: String,
    livekitUrl: String,
    kind: CallKind,
    isGroup: Boolean,
    title: String,
    startWithCameraOn: Boolean,
    startWithMicOn: Boolean,
    icons: VideoCallIcons?,
    onMinimize: () -> Unit,
    onHangup: () -> Unit
) {
    val context = LocalContext.current
    val isVideo = kind == CallKind.VIDEO
    val permissions = rememberCallPermissions(token, isVideo)

    val session = remember(token) {
        LiveKitRuntime.acquire(token) {
            LiveKitCallSession(context, token, livekitUrl, isVideo, isGroup) { CallService.clientProvider?.invoke() }
        }
    }
    LaunchedEffect(session, permissions.resolved) {
        if (permissions.resolved) {
            session.start(permissions.mic, permissions.camera, startWithMicOn, startWithCameraOn)
        }
    }
    val snap by session.snapshot.collectAsState()

    if (isGroup) {
        GroupCallView(session, snap, title, isVideo, icons, onMinimize, onHangup)
        return
    }
    OneToOneCallStage(
        name = title,
        isVideo = isVideo,
        hasRemoteVideo = snap.remoteVideo != null,
        hasLocalVideo = snap.localVideo != null,
        icons = icons,
        onMinimize = onMinimize,
        onHangup = onHangup
    ) { source, fit, modifier ->
        val local = source == CallVideoSource.LOCAL
        VideoView(
            track = if (local) snap.localVideo else snap.remoteVideo,
            eglContext = session.eglBase.eglBaseContext,
            mirror = local && snap.facing == CameraPosition.FRONT,
            modifier = modifier,
            fit = fit
        )
    }
}

/** Everybody in the room as a scrolling grid of tiles, whoever speaks outlined (RN `GroupCallView`). */
@Composable
private fun GroupCallView(
    session: LiveKitCallSession,
    snapshot: LiveKitCallSnapshot,
    title: String,
    isVideo: Boolean,
    icons: VideoCallIcons?,
    onMinimize: () -> Unit,
    onHangup: () -> Unit
) {
    val t = rememberChatTranslator()
    val top = callTopInset()
    val call by CallStore.state.collectAsState()
    val elapsed = rememberCallElapsed(call.connectedAt)
    val media = snapshot.media
    val you = t("call.participant.you")
    val people = remember(snapshot.participants) { GroupCallTiles.ordered(snapshot.participants) }
    val videoIds = remember(people, isVideo) { if (isVideo) GroupCallTiles.pickVideoTiles(people) else emptySet() }
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val columns = GroupCallTiles.columns(people.size, landscape)
    val status = callStatusText(t, media, isGroup = true, elapsed = elapsed).let {
        if (elapsed != null && media.remoteJoined && !media.reconnecting) {
            "${t("call.status.participants", mapOf("count" to people.size))} · $it"
        } else {
            it
        }
    }
    val speaking = GroupCallTiles.speakingNames(people, you)

    Box(Modifier.fillMaxSize().background(CallCanvas)) {
        Column(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = 64.dp, end = 64.dp, top = 14.dp + top, bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title.ifBlank { t(if (isVideo) "call.groupVideoCall" else "call.groupAudioCall") },
                    color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(status, color = CallTextMuted, fontSize = 13.sp, style = TabularNums, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (speaking.isNotEmpty()) {
                    Text(
                        t("call.status.speaking", mapOf("names" to speaking.joinToString(", "))),
                        color = CallTextMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            media.deviceError?.let { DeviceErrorBanner(it, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val tileWidth = (maxWidth - (GRID_PADDING * 2).dp - (GRID_GAP * (columns - 1)).dp) / columns
                val tileHeight = tileWidth * GroupCallTiles.heightRatio(columns, isVideo)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = GRID_PADDING.dp, end = GRID_PADDING.dp, bottom = GRID_PADDING.dp),
                    verticalArrangement = Arrangement.spacedBy(GRID_GAP.dp)
                ) {
                    people.chunked(columns).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(GRID_GAP.dp, Alignment.CenterHorizontally)
                        ) {
                            row.forEach { person ->
                                key(person.id) {
                                    ParticipantTile(
                                        person = person,
                                        name = if (person.isLocal) you else person.name,
                                        video = snapshot.videoById[person.id].takeIf { person.id in videoIds },
                                        eglContext = session.eglBase.eglBaseContext,
                                        mirror = person.isLocal && snapshot.facing == CameraPosition.FRONT,
                                        width = tileWidth,
                                        height = tileHeight
                                    )
                                }
                            }
                        }
                    }
                }
            }
            CallControlBar(isVideo = isVideo, icons = icons, onHangup = onHangup)
        }
        OverlayButton(
            icon = ChatIcons.CallMinimize,
            description = t("call.action.minimize"),
            start = 16.dp,
            top = 12.dp + top,
            background = Color.White.copy(alpha = 0.14f),
            onClick = onMinimize
        )
    }
}

/** One participant: live video or an avatar, the name, a mic-off badge, and an outline while speaking. */
@Composable
private fun ParticipantTile(
    person: GroupTileInput,
    name: String,
    video: VideoTrack?,
    eglContext: EglBase.Context,
    mirror: Boolean,
    width: Dp,
    height: Dp
) {
    val t = rememberChatTranslator()
    val shape = RoundedCornerShape(16.dp)
    val micOff = t("call.participant.micOff")
    Box(
        modifier = Modifier.size(width, height).clip(shape).background(Color(0xFF111827)),
        contentAlignment = Alignment.Center
    ) {
        if (video != null) {
            VideoView(track = video, eglContext = eglContext, mirror = mirror, modifier = Modifier.fillMaxSize())
        } else {
            ChatAvatar(name = name, imageUrl = null, size = (width * 0.4f).coerceIn(48.dp, 96.dp))
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .widthIn(max = width * 0.9f)
                .clip(RoundedCornerShape(percent = 50))
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (person.micMuted) {
                Box(
                    modifier = Modifier.size(18.dp).clip(CircleShape).background(CallDanger).semantics { contentDescription = micOff },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(ChatIcons.CallMicOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                }
            }
            Text(name, color = Color.White, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        // On top of the picture, so the outline is never covered.
        Box(
            Modifier.fillMaxSize().border(
                width = if (person.speaking) 3.dp else 1.dp,
                color = if (person.speaking) chatPalette().primary else Color.White.copy(alpha = 0.12f),
                shape = shape
            )
        )
    }
}

/** Renders one video track. The track is attached on entry and detached on change or exit. */
@Composable
private fun VideoView(
    track: VideoTrack?,
    eglContext: EglBase.Context,
    mirror: Boolean,
    modifier: Modifier,
    fit: Boolean = false
) {
    var renderer by remember { mutableStateOf<TextureViewRenderer?>(null) }

    AndroidView(
        // Shown whole: the view may take less than the stage, so it keeps the picture's own shape.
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
            try { track.addRenderer(view) } catch (_: Exception) { /* track already released */ }
        }
        onDispose {
            if (track != null && view != null) {
                try { track.removeRenderer(view) } catch (_: Exception) { /* track already released */ }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { renderer?.release() }
    }
}
