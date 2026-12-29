package com.ethora.chat.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.ethora.chat.core.media.AudioDecoder
import com.ethora.chat.core.media.AudioWaveform
import com.ethora.chat.core.media.RemoteFiles
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.delay
import java.util.concurrent.ConcurrentHashMap

private const val LOAD_TIMEOUT_MS = 25_000L
private const val TICK_MS = 50L
private val SPEEDS = listOf(1f, 1.5f, 2f)

/** Waveforms worked out this session, by URL without its token. */
private val analysisCache = ConcurrentHashMap<String, AudioDecoder.Analysis>()

/** The clip now playing: starting one pauses the other. */
private var activeClip: AudioClip? = null

/** Playback of one voice message. The player exists only from the first tap on. */
@Stable
private class AudioClip(private val context: android.content.Context, private val url: () -> String) {
    var isPlaying by mutableStateOf(false)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var failed by mutableStateOf(false)
        private set
    var position by mutableLongStateOf(0L)
        private set
    var duration by mutableLongStateOf(0L)
        private set
    var speed by mutableFloatStateOf(1f)
        private set
    private var player: ExoPlayer? = null

    fun toggle() {
        if (isPlaying) player?.pause() else play()
    }

    fun play(fraction: Float? = null, knownDuration: Long = 0L) {
        failed = false
        activeClip?.takeIf { it !== this }?.pause()
        activeClip = this
        val current = player ?: create().also { player = it }
        val total = duration.takeIf { it > 0 } ?: knownDuration
        if (fraction != null && total > 0) {
            position = (fraction * total).toLong()
            current.seekTo(position)
        }
        current.setPlaybackSpeed(speed)
        current.play()
    }

    fun pause() {
        player?.pause()
    }

    fun nextSpeed() {
        speed = SPEEDS[(SPEEDS.indexOf(speed) + 1) % SPEEDS.size]
        player?.setPlaybackSpeed(speed)
    }

    fun tick() {
        player?.let { position = it.currentPosition.coerceAtLeast(0L) }
    }

    fun fail() {
        release()
        failed = true
    }

    fun release() {
        if (activeClip === this) activeClip = null
        player?.release()
        player = null
        isPlaying = false
        isLoading = false
    }

    private fun create(): ExoPlayer = ExoPlayer.Builder(context).build().apply {
        this@AudioClip.isLoading = true
        setMediaItem(MediaItem.fromUri(url()))
        addListener(object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                this@AudioClip.isPlaying = playing
            }

            override fun onPlaybackStateChanged(state: Int) {
                this@AudioClip.isLoading = state == Player.STATE_BUFFERING
                if (state == Player.STATE_READY && this@apply.duration > 0) this@AudioClip.duration = this@apply.duration
                if (state == Player.STATE_ENDED) {
                    this@apply.pause()
                    this@apply.seekTo(0)
                    position = 0
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                android.util.Log.w("AudioPlayerView", "voice message cannot be played", error)
                fail()
            }
        })
        prepare()
    }
}

/**
 * A voice message: round play button, waveform that fills while it plays (tap it to jump), its
 * length and the speed. Same as RN `AudioMessage`.
 *
 * @param duration seconds, when the sender attached it
 * @param waveForm bars the sender attached; without them the clip is decoded once
 */
@Composable
fun AudioPlayerView(
    audioUrl: String,
    modifier: Modifier = Modifier,
    duration: String? = null,
    waveForm: String? = null,
    isUser: Boolean = false
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val context = LocalContext.current
    // The URL's token rotates; the clip stays the same.
    val key = audioUrl.substringBefore('?')
    val latestUrl by rememberUpdatedState(audioUrl)
    val clip = remember(key) { AudioClip(context.applicationContext) { latestUrl } }
    val sent = remember(waveForm) { AudioWaveform.parse(waveForm) }
    var analysis by remember(key) { mutableStateOf(analysisCache[key]) }
    val length = clip.duration.takeIf { it > 0 }
        ?: AudioWaveform.durationMillis(duration).takeIf { it > 0 }
        ?: analysis?.durationMillis ?: 0L

    DisposableEffect(clip) { onDispose { clip.release() } }
    LaunchedEffect(clip.isPlaying) {
        while (clip.isPlaying) {
            clip.tick()
            delay(TICK_MS)
        }
    }
    LaunchedEffect(clip.isLoading) {
        if (clip.isLoading) {
            delay(LOAD_TIMEOUT_MS)
            clip.fail()
        }
    }
    if (sent == null && analysis == null && audioUrl.isNotBlank()) {
        LaunchedEffect(key) {
            val file = runCatching { RemoteFiles.fetch(context, latestUrl) }.getOrNull() ?: return@LaunchedEffect
            analysis = AudioDecoder.analyze(file)?.also { analysisCache[key] = it }
        }
    }

    val started = clip.isPlaying || clip.position > 0
    val metaColor = (if (isUser) palette.messageTextUser else palette.textSecondary).copy(alpha = 0.85f)
    val buttonLabel = t(if (clip.isPlaying) "media.audioPause" else "media.audioPlay")
    Row(
        modifier = modifier.width(250.dp).padding(start = 10.dp, end = 12.dp, top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(palette.icon)
                .clickable(enabled = audioUrl.isNotBlank()) { clip.toggle() }
                .semantics { contentDescription = buttonLabel },
            contentAlignment = Alignment.Center
        ) {
            if (clip.isLoading) {
                CircularProgressIndicator(Modifier.size(22.dp), color = palette.textOnPrimary, strokeWidth = 2.dp)
            } else {
                Icon(
                    imageVector = if (clip.isPlaying) ChatIcons.Pause else ChatIcons.Play,
                    contentDescription = null,
                    tint = palette.textOnPrimary,
                    modifier = Modifier.size(if (clip.isPlaying) 24.dp else 26.dp)
                )
            }
        }
        Column(Modifier.weight(1f)) {
            Waveform(
                peaks = sent ?: analysis?.peaks,
                played = if (length > 0) (clip.position.toFloat() / length).coerceIn(0f, 1f) else 0f,
                color = palette.icon,
                onSeek = { clip.play(it, length) }
            )
            Row(
                modifier = Modifier.padding(top = 6.dp).heightIn(min = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (clip.failed) t("media.audioUnavailable")
                    else AudioWaveform.formatClipTime(if (started) clip.position else length),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = metaColor
                )
                if (started) {
                    val speedLabel = t("media.audioSpeed")
                    Text(
                        text = if (clip.speed == 1.5f) "1.5×" else "${clip.speed.toInt()}×",
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.icon,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.icon.copy(alpha = 0.15f))
                            .clickable { clip.nextSpeed() }
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                            .semantics { contentDescription = speedLabel }
                    )
                }
            }
        }
    }
}

/** The bars, always left to right. Without [peaks] they are all at the minimum height. */
@Composable
private fun Waveform(peaks: List<Float>?, played: Float, color: Color, onSeek: (Float) -> Unit) {
    val seek by rememberUpdatedState(onSeek)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(24.dp)
            .pointerInput(Unit) { detectTapGestures { seek((it.x / size.width).coerceIn(0f, 1f)) } }
    ) {
        val bar = 3.dp.toPx()
        val step = 5.dp.toPx()
        val count = maxOf(8, ((size.width + 2.dp.toPx()) / step).toInt())
        val heights = peaks?.let { AudioWaveform.resamplePeaks(it, count) } ?: List(count) { AudioWaveform.MIN_BAR }
        heights.forEachIndexed { index, level ->
            val h = maxOf(bar, level.coerceIn(0f, 1f) * size.height)
            drawRoundRect(
                color = color,
                topLeft = Offset(index * step, size.height - h),
                size = Size(bar, h),
                cornerRadius = CornerRadius(bar / 2),
                alpha = if (played > 0f && index < played * count) 1f else 0.35f
            )
        }
    }
}
