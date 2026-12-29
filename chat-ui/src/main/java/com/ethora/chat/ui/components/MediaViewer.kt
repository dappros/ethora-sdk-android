package com.ethora.chat.ui.components

import android.view.TextureView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import coil3.compose.AsyncImage
import com.ethora.chat.core.media.AudioWaveform
import com.ethora.chat.core.media.FileKind
import com.ethora.chat.core.media.RemoteFiles
import com.ethora.chat.core.networking.SecureFileUrl
import com.ethora.chat.core.store.ChatToasts
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

private val BAR = Color.Black.copy(alpha = 0.45f)
private const val CLOSE_DISTANCE = 0.15f
private const val CLOSE_VELOCITY_DP = 900f
private const val AUTO_HIDE_MS = 3000L
private const val MAX_ZOOM = 5f
private const val DOUBLE_TAP_ZOOM = 2.5f

/** What the viewer can do with the message on screen. A null action hides its button. */
internal class ViewerActions(
    val onReply: ((MediaItemRef) -> Unit)? = null,
    val canDelete: (MediaItemRef) -> Boolean = { false },
    val onDelete: (MediaItemRef) -> Unit = {},
    /** Changes when more history arrived, so an oldest page without new media asks again. */
    val historyKey: Any? = null,
    /** The oldest loaded file is on screen: load older history. */
    val onReachedOldest: () -> Unit = {}
)

/** Saves a chat file to Downloads and says so. */
internal suspend fun saveChatFile(context: android.content.Context, url: String, name: String, mimetype: String?) {
    try {
        RemoteFiles.saveToDownloads(context, url, name, mimetype)
        ChatToasts.showKey("toast.saveSuccessful")
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        android.util.Log.w("ChatFiles", "saving a file failed", e)
        ChatToasts.showKey("toast.saveFailedNamed", isError = true, vars = mapOf("name" to name))
    }
}

/**
 * Full-screen pictures and videos of a chat, as RN `MediaViewer`: a tap hides everything but the
 * media, a drag up or down closes it, a sideways swipe turns the page. Pinch and double tap zoom.
 *
 * @param items oldest first; it may grow at the start while the viewer is open
 */
@Composable
internal fun MediaViewer(items: List<MediaItemRef>, initialKey: String, actions: ViewerActions, onDismiss: () -> Unit) {
    if (items.isEmpty()) return
    val t = rememberChatTranslator()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appear = remember { Animatable(0f) }
    val dragY = remember { Animatable(0f) }
    var closing by remember { mutableStateOf(false) }
    var chromeVisible by remember { mutableStateOf(true) }
    var playing by remember { mutableStateOf(false) }
    // Bumped by every touch on the controls: restarts the countdown that hides them.
    var activity by remember { mutableIntStateOf(0) }
    var saving by remember { mutableStateOf(false) }
    val pager = rememberPagerState(items.indexOfFirst { it.key == initialKey }.coerceAtLeast(0)) { items.size }
    val current = items[pager.currentPage.coerceIn(items.indices)]

    LaunchedEffect(Unit) { appear.animateTo(1f, tween(220)) }
    LaunchedEffect(playing, chromeVisible, activity) {
        if (playing && chromeVisible) {
            delay(AUTO_HIDE_MS)
            chromeVisible = false
        }
    }
    LaunchedEffect(pager.currentPage, items.size, actions.historyKey) {
        if (pager.currentPage == 0) actions.onReachedOldest()
    }

    fun close(direction: Float = 0f, height: Float = 0f, then: () -> Unit = {}) {
        if (closing) return
        closing = true
        scope.launch {
            if (direction != 0f) launch { dragY.animateTo(direction * height, tween(200)) }
            appear.animateTo(0f, tween(200))
            onDismiss()
            then()
        }
    }

    Dialog(
        onDismissRequest = { close() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        LaunchedEffect(window) { window?.setDimAmount(0f) }
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                alpha = appear.value
            }
        ) {
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    alpha = 1f - 0.85f * (abs(dragY.value) / (size.height / 2f)).coerceIn(0f, 1f)
                }.background(Color.Black)
            )
            HorizontalPager(
                state = pager,
                key = { items.getOrNull(it)?.key ?: it },
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    translationY = dragY.value
                    val shrink = 1f - 0.15f * (abs(dragY.value) / size.height).coerceIn(0f, 1f)
                    scaleX = (0.92f + 0.08f * appear.value) * shrink
                    scaleY = scaleX
                }
            ) { page ->
                val item = items.getOrNull(page) ?: return@HorizontalPager
                val active = page == pager.currentPage
                ViewerPage(
                    zoomable = item.kind == FileKind.IMAGE,
                    active = active,
                    onTap = {
                        chromeVisible = !chromeVisible
                        activity++
                    },
                    onDrag = { delta -> scope.launch { dragY.snapTo(dragY.value + delta) } },
                    onDragEnd = { velocity, height, closeVelocity ->
                        if (abs(dragY.value) > height * CLOSE_DISTANCE || abs(velocity) > closeVelocity) {
                            close(sign(dragY.value).takeIf { it != 0f } ?: 1f, height)
                        } else {
                            scope.launch { dragY.animateTo(0f, spring()) }
                        }
                    }
                ) {
                    if (item.kind == FileKind.IMAGE) {
                        ViewerImage(item)
                    } else {
                        ViewerVideo(
                            item = item,
                            active = active && !closing,
                            chromeVisible = chromeVisible,
                            hasBottomBar = actions.onReply != null || actions.canDelete(item),
                            onPlaying = { if (active) playing = it },
                            onActivity = { activity++ }
                        )
                    }
                }
            }

            val chrome by animateFloatAsState(if (chromeVisible) 1f else 0f, tween(180), label = "viewer-chrome")
            if (chrome > 0f) {
                val fade = Modifier.graphicsLayer { alpha = chrome * (1f - abs(dragY.value) / 60.dp.toPx()).coerceIn(0f, 1f) }
                Row(
                    fade.fillMaxWidth().background(BAR).statusBarsPadding().padding(start = 8.dp, end = 8.dp, top = 6.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ViewerButton(ChatIcons.Back, t("action.close")) { close() }
                    Column(Modifier.weight(1f).padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        val sender = rememberSender(current.message.user)
                        Text(
                            if (sender.resolved) sender.name else t("modal.filePreview.title"),
                            color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        val sentAt = remember(current.key, t.locale) {
                            val pattern = android.text.format.DateFormat.getBestDateTimePattern(t.dateLocale, "dMMMHHmm")
                            SimpleDateFormat(pattern, t.dateLocale).format(current.message.date)
                        }
                        val position = if (items.size > 1) {
                            " · " + t("attachment.position", mapOf("index" to pager.currentPage + 1, "total" to items.size))
                        } else ""
                        Text(sentAt + position, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp, maxLines = 1)
                    }
                    if (saving) {
                        Box(Modifier.size(44.dp), Alignment.Center) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        }
                    } else {
                        ViewerButton(ChatIcons.Save, t("action.save")) {
                            val item = current
                            scope.launch {
                                saving = true
                                try {
                                    saveChatFile(context, item.attachment.location, item.name, item.attachment.mimetype)
                                } finally {
                                    saving = false
                                }
                            }
                        }
                    }
                }
                val canDelete = actions.canDelete(current)
                if (actions.onReply != null || canDelete) {
                    Row(
                        fade.align(Alignment.BottomCenter).fillMaxWidth().background(BAR).navigationBarsPadding()
                            .padding(start = 8.dp, end = 8.dp, top = 10.dp, bottom = 8.dp)
                    ) {
                        if (actions.onReply != null) {
                            ViewerButton(ChatIcons.Reply, t("action.reply")) { val item = current; close { actions.onReply.invoke(item) } }
                        }
                        Spacer(Modifier.weight(1f))
                        if (canDelete) {
                            ViewerButton(ChatIcons.Delete, t("action.delete")) { val item = current; close { actions.onDelete(item) } }
                        }
                    }
                }
            }
            ChatToastHost()
        }
    }
}

@Composable
private fun ViewerButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onClick), Alignment.Center) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

/** Zoom, drag-to-close and tap of one page. Sideways drags are left to the pager. */
@Composable
private fun ViewerPage(
    zoomable: Boolean,
    active: Boolean,
    onTap: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: (velocity: Float, height: Float, closeVelocity: Float) -> Unit,
    content: @Composable () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val tap by rememberUpdatedState(onTap)
    val drag by rememberUpdatedState(onDrag)
    val dragEnd by rememberUpdatedState(onDragEnd)
    // A page left behind goes back to its own size.
    LaunchedEffect(active) {
        if (!active) {
            scale = 1f
            offset = Offset.Zero
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(zoomable) {
                detectTapGestures(
                    onDoubleTap = if (!zoomable) null else { at ->
                        if (scale > 1f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = DOUBLE_TAP_ZOOM
                            val centre = Offset(size.width / 2f, size.height / 2f)
                            offset = (centre - at) * (DOUBLE_TAP_ZOOM - 1f)
                        }
                    },
                    onTap = { tap() }
                )
            }
            .pointerInput(zoomable) {
                val slop = 12.dp.toPx()
                fun limited(value: Offset, zoom: Float): Offset {
                    val x = size.width * (zoom - 1f) / 2f
                    val y = size.height * (zoom - 1f) / 2f
                    return Offset(value.x.coerceIn(-x, x), value.y.coerceIn(-y, y))
                }
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val velocity = VelocityTracker()
                    var travelled = Offset.Zero
                    var closing = false
                    var given = false // the pager has this drag
                    while (true) {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.count { it.pressed }
                        if (pressed == 0) break
                        if (given || event.changes.any { it.isConsumed }) continue
                        val pan = event.calculatePan()
                        if (zoomable && !closing && (pressed > 1 || scale > 1f)) {
                            val next = (scale * event.calculateZoom()).coerceIn(1f, MAX_ZOOM)
                            val centre = Offset(size.width / 2f, size.height / 2f)
                            val focus = event.calculateCentroid(useCurrent = true)
                                .let { if (it == Offset.Unspecified) Offset.Zero else it - centre }
                            val moved = limited((offset - focus) * (next / scale) + focus + pan, next)
                            // At the edge of a zoomed picture a sideways drag turns the page.
                            if (pressed == 1 && moved.x == offset.x && abs(pan.x) > abs(pan.y)) {
                                given = true
                                continue
                            }
                            scale = next
                            offset = moved
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                            continue
                        }
                        travelled += pan
                        if (!closing && travelled.getDistance() > slop) {
                            if (abs(travelled.y) > abs(travelled.x)) closing = true else given = true
                        }
                        if (closing) {
                            event.changes.firstOrNull { it.id == down.id }?.let { velocity.addPosition(it.uptimeMillis, it.position) }
                            drag(pan.y)
                            event.changes.forEach { it.consume() }
                        }
                    }
                    if (closing) dragEnd(velocity.calculateVelocity().y, size.height.toFloat(), CLOSE_VELOCITY_DP.dp.toPx())
                }
            }
    ) {
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
            }
        ) { content() }
    }
}

@Composable
private fun ViewerImage(item: MediaItemRef) {
    val t = rememberChatTranslator()
    val url = rememberSecureFileUrl(item.attachment.location)
    var state by remember(item.key) { mutableIntStateOf(0) } // 0 loading, 1 shown, 2 failed
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        AsyncImage(
            model = coilModelFor(url),
            contentDescription = item.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
            onSuccess = { state = 1 },
            onError = { state = 2 }
        )
        when (state) {
            0 -> CircularProgressIndicator(color = Color.White)
            2 -> ViewerNotice(t("media.imageUnavailable"), t("media.imageUnavailableHint"))
        }
    }
}

@Composable
private fun ViewerNotice(title: String, hint: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(
            hint, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp, textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}

/**
 * A video page: streams, and when the stream fails plays a downloaded copy, which later openings
 * reuse. The player exists only while the page is on screen.
 */
@Composable
private fun ViewerVideo(
    item: MediaItemRef,
    active: Boolean,
    chromeVisible: Boolean,
    hasBottomBar: Boolean,
    onPlaying: (Boolean) -> Unit,
    onActivity: () -> Unit
) {
    if (!active) return
    val t = rememberChatTranslator()
    val context = LocalContext.current
    val url = item.attachment.location
    val report by rememberUpdatedState(onPlaying)
    var failed by remember { mutableStateOf(false) }
    var ready by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var download by remember { mutableStateOf<Float?>(null) }
    var needsCopy by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var ratio by remember { mutableFloatStateOf(16f / 9f) }
    var scrub by remember { mutableStateOf<Float?>(null) }

    val player = remember {
        val kept = RemoteFiles.findCached(context, url)
        ExoPlayer.Builder(context).build().apply {
            addListener(object : Player.Listener {
                var fromCopy = kept != null
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                    report(playing)
                }

                override fun onPlaybackStateChanged(state: Int) {
                    if (state == Player.STATE_READY) {
                        ready = true
                        duration = this@apply.duration.coerceAtLeast(0L)
                    }
                }

                override fun onVideoSizeChanged(size: VideoSize) {
                    if (size.width > 0 && size.height > 0) ratio = size.width * size.pixelWidthHeightRatio / size.height
                }

                override fun onPlayerError(error: PlaybackException) {
                    ready = false
                    if (fromCopy) failed = true else needsCopy = true
                    fromCopy = true
                }
            })
            setMediaItem(MediaItem.fromUri(kept?.let(android.net.Uri::fromFile) ?: android.net.Uri.parse(SecureFileUrl.withFileToken(url))))
            playWhenReady = true
            prepare()
        }
    }
    DisposableEffect(player) {
        onDispose {
            report(false)
            player.release()
        }
    }
    LaunchedEffect(needsCopy) {
        if (!needsCopy) return@LaunchedEffect
        download = 0f
        try {
            val file = RemoteFiles.fetch(context, url) { download = it }
            player.setMediaItem(MediaItem.fromUri(android.net.Uri.fromFile(file)))
            player.prepare()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.w("MediaViewer", "video download failed", e)
            failed = true
        } finally {
            download = null
        }
    }
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            position = player.currentPosition
            delay(100)
        }
    }

    Box(Modifier.fillMaxSize(), Alignment.Center) {
        AndroidView(
            factory = { TextureView(it).also(player::setVideoTextureView) },
            modifier = Modifier.aspectRatio(ratio, matchHeightConstraintsFirst = false).fillMaxSize()
        )
        val chrome by animateFloatAsState(if (chromeVisible) 1f else 0f, tween(180), label = "video-chrome")
        when {
            failed -> ViewerNotice(t("video.cantPlay"), t("video.cantPlayHint"))
            !ready -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(64.dp).background(Color.Black.copy(alpha = 0.55f), CircleShape), Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(28.dp), color = Color.White, strokeWidth = 3.dp)
                }
                download?.takeIf { it > 0f }?.let {
                    Text(
                        "${(it * 100).toInt()}%", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
            chrome > 0f -> {
                val fade = Modifier.graphicsLayer { alpha = chrome }
                Box(
                    fade.size(64.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.55f)).clickable {
                        onActivity()
                        when {
                            isPlaying -> player.pause()
                            player.playbackState == Player.STATE_ENDED -> {
                                player.seekTo(0)
                                player.play()
                            }
                            else -> player.play()
                        }
                    },
                    Alignment.Center
                ) {
                    Icon(
                        if (isPlaying) ChatIcons.Pause else ChatIcons.Play,
                        contentDescription = t(if (isPlaying) "media.audioPause" else "media.videoPlay"),
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                val shown = scrub?.let { (it * duration).toLong() } ?: position
                // Playback runs left to right in every language.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        fade.align(Alignment.BottomCenter).navigationBarsPadding()
                            .padding(start = 12.dp, end = 12.dp, bottom = if (hasBottomBar) 70.dp else 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TimeText(shown)
                        Scrubber(
                            fraction = if (duration > 0) (shown.toFloat() / duration).coerceIn(0f, 1f) else 0f,
                            onScrub = {
                                scrub = it
                                onActivity()
                            },
                            onSeek = {
                                position = (it * duration).toLong()
                                player.seekTo(position)
                                scrub = null
                                onActivity()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        TimeText(duration)
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeText(millis: Long) {
    Text(
        AudioWaveform.formatClipTime(millis),
        color = Color.White,
        textAlign = TextAlign.Center,
        style = TextStyle(fontSize = 12.sp, fontFeatureSettings = "tnum"),
        modifier = Modifier.widthIn(min = 36.dp)
    )
}

@Composable
private fun Scrubber(fraction: Float, onScrub: (Float) -> Unit, onSeek: (Float) -> Unit, modifier: Modifier) {
    val scrub by rememberUpdatedState(onScrub)
    val seek by rememberUpdatedState(onSeek)
    var width by remember { mutableIntStateOf(0) }
    Box(
        modifier
            .height(32.dp)
            .pointerInput(Unit) {
                // Takes the touch at once, so neither the pager nor drag-to-close sees it.
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    width = size.width
                    var at = (down.position.x / size.width).coerceIn(0f, 1f)
                    scrub(at)
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        change.consume()
                        at = (change.position.x / size.width).coerceIn(0f, 1f)
                        if (!change.pressed) break
                        scrub(at)
                    }
                    seek(at)
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.35f))) {
            Box(Modifier.fillMaxWidth(fraction).height(3.dp).background(Color.White))
        }
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
            val track = constraints.maxWidth
            Box(
                Modifier.offset { IntOffset((fraction * track).roundToInt() - 7.dp.roundToPx(), 0) }
                    .size(14.dp).background(Color.White, CircleShape)
            )
        }
    }
}
