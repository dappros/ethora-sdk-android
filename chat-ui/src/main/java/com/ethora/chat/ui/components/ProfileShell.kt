package com.ethora.chat.ui.components

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import coil3.compose.AsyncImage
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.launch

/** Geometry of RN `ProfileHeader`. */
private val HERO_HEIGHT = 320.dp
private val BAR_BUTTONS = 60.dp
private val BAR_NAME = 92.dp
private val COLLAPSE_RAMP = 48.dp

/** One button of a profile: round in the hero, a row in the "more" menu. */
internal class ProfileAction(
    val icon: ImageVector,
    val label: String,
    val destructive: Boolean = false,
    val onClick: () -> Unit
)

/**
 * A profile page (RN `ProfileHero` + `ProfileTopBar`): the picture as a tall hero with the name and
 * round actions, collapsing into a bar with a small avatar as the page scrolls.
 *
 * [menu] gets whether the header is collapsed: the hero's buttons are out of reach then, so the
 * menu carries them.
 */
@Composable
internal fun ProfileScaffold(
    title: String,
    imageUrl: String?,
    onBack: () -> Unit,
    actions: List<ProfileAction>,
    menu: (collapsed: Boolean) -> List<ProfileAction>,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    titleBadge: (@Composable () -> Unit)? = null,
    scroll: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = chatPalette()
    val density = LocalDensity.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val barHeight = topInset + BAR_BUTTONS + BAR_NAME
    val collapse = (HERO_HEIGHT - barHeight).coerceAtLeast(1.dp)
    val collapsePx = with(density) { collapse.roundToPx() }
    val rampPx = with(density) { COLLAPSE_RAMP.toPx() }
    val heroPx = with(density) { HERO_HEIGHT.toPx() }

    val url = rememberSecureFileUrl(imageUrl?.takeIf { it.isNotBlank() && it != "none" })
    var failed by remember(url) { mutableStateOf(false) }
    val photo = coilModelFor(url).takeIf { !failed }
    val fill = palette.avatar ?: palette.primary
    val onFill = if (photo != null || fill.luminance() <= 0.4f) Color.White else Color(0xFF141414)

    /** 0 while the hero shows, 1 once only the bar is left. */
    fun collapsed(): Float = ((scroll.value - (collapsePx - rampPx)) / rampPx).coerceIn(0f, 1f)
    val isCollapsed by remember(collapsePx) { derivedStateOf { scroll.value >= collapsePx - 8 } }

    // A header released part-way settles fully open or fully collapsed.
    LaunchedEffect(scroll.isScrollInProgress, collapsePx) {
        if (!scroll.isScrollInProgress && scroll.value in 1 until collapsePx) {
            scroll.animateScrollTo(if (scroll.value < collapsePx / 2) 0 else collapsePx)
        }
    }

    BoxWithConstraints(modifier.fillMaxSize().background(palette.listBackground)) {
        // A short page must still be able to scroll to the collapsed state.
        val minHeight = maxHeight + collapse
        Column(Modifier.fillMaxSize().imePadding().verticalScroll(scroll)) {
            Column(Modifier.fillMaxWidth().heightIn(min = minHeight)) {
                Box(Modifier.fillMaxWidth().height(HERO_HEIGHT).clipToBounds().background(fill)) {
                    Box(Modifier.fillMaxSize().graphicsLayer { translationY = minOf(scroll.value.toFloat(), heroPx) * 0.35f }) {
                        if (photo != null) {
                            AsyncImage(photo, title, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, onError = { failed = true })
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                AsyncImage(
                                    photo, null,
                                    Modifier.fillMaxSize().graphicsLayer { alpha = collapsed() }.blur(25.dp),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        } else {
                            Text(
                                avatarInitials(title),
                                color = onFill,
                                fontSize = 64.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.align(Alignment.Center).padding(bottom = 120.dp)
                            )
                        }
                    }
                    if (photo != null) {
                        Box(
                            Modifier.fillMaxSize().graphicsLayer { alpha = collapsed() }.background(Color.Black.copy(alpha = 0.5f))
                        )
                        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(220.dp).background(SCRIM))
                    }
                    Column(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .graphicsLayer { alpha = (1f - scroll.value / (heroPx * 0.4f)).coerceIn(0f, 1f) }
                            .padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                title,
                                color = onFill,
                                fontSize = 26.sp,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            titleBadge?.invoke()
                        }
                        if (!subtitle.isNullOrBlank()) {
                            Text(subtitle, color = onFill.copy(alpha = 0.85f), fontSize = 14.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                        if (actions.isNotEmpty()) {
                            val circle = if (onFill == Color.White) Color(0x38FFFFFF) else Color(0x38000000)
                            Row(
                                Modifier.fillMaxWidth().padding(top = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(
                                    if (actions.size > 4) 4.dp else 16.dp,
                                    Alignment.CenterHorizontally
                                )
                            ) {
                                actions.forEach { action ->
                                    HeroButton(action, circle, onFill, enabled = !isCollapsed, Modifier.weight(1f, fill = false))
                                }
                            }
                        }
                    }
                }
                Column(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = content
                )
            }
        }

        Box(Modifier.fillMaxWidth().height(barHeight)) {
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = collapsed() }.clipToBounds().background(fill)) {
                if (photo != null) {
                    AsyncImage(
                        photo, null,
                        Modifier.fillMaxSize().then(
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Modifier.blur(25.dp) else Modifier
                        ),
                        contentScale = ContentScale.Crop
                    )
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)))
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(top = topInset).height(BAR_BUTTONS).padding(horizontal = 20.dp).padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                BarButton(ChatIcons.Back, rememberChatTranslator()("action.back"), onBack)
                ProfileMenu(menu(isCollapsed))
            }
            Row(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(BAR_NAME)
                    .graphicsLayer {
                        alpha = collapsed()
                        translationY = (1f - collapsed()) * 10.dp.toPx()
                    }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0x33FFFFFF)), contentAlignment = Alignment.Center) {
                    if (photo != null) {
                        AsyncImage(photo, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Text(avatarInitials(title), color = onFill, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        title,
                        color = onFill,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(subtitle, color = onFill.copy(alpha = 0.8f), fontSize = 13.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

/** Darkens the bottom of a photo so white text stays readable, along a square curve. */
private val SCRIM = Brush.verticalGradient(
    *Array(9) { step ->
        val at = step / 8f
        at to Color.Black.copy(alpha = 0.45f * at * at)
    }
)

@Composable
private fun HeroButton(action: ProfileAction, circle: Color, textColor: Color, enabled: Boolean, modifier: Modifier) {
    Column(
        modifier
            .widthIn(min = 56.dp, max = 96.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = action.onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(56.dp).clip(CircleShape).background(circle), contentAlignment = Alignment.Center) {
            Icon(action.icon, null, Modifier.size(24.dp), tint = Color.White)
        }
        Text(
            action.label,
            color = textColor,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun BarButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(CircleShape).background(Color(0x47000000)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, label, Modifier.size(24.dp), tint = Color.White)
    }
}

/** The "more" button and the card that grows out of it (RN `ProfileMenu`). Hidden without [items]. */
@Composable
private fun ProfileMenu(items: List<ProfileAction>) {
    if (items.isEmpty()) return
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    val offsetY = with(LocalDensity.current) { 48.dp.roundToPx() }
    var open by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }

    fun close(then: () -> Unit = {}) {
        scope.launch {
            progress.animateTo(0f, tween(140))
            open = false
            then()
        }
    }
    Box {
        BarButton(ChatIcons.More, t("action.moreOptions")) { open = true }
        if (open) {
            LaunchedEffect(Unit) { progress.animateTo(1f, tween(180)) }
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(0, offsetY),
                onDismissRequest = { close() },
                properties = PopupProperties(focusable = true)
            ) {
                Surface(
                    modifier = Modifier.graphicsLayer {
                        val scale = 0.2f + 0.8f * progress.value
                        alpha = progress.value
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin(1f, 0f)
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surface,
                    shadowElevation = 12.dp
                ) {
                    Column(Modifier.width(IntrinsicSize.Max).widthIn(min = 200.dp).padding(vertical = 4.dp)) {
                        items.forEachIndexed { index, item ->
                            if (index > 0) {
                                HorizontalDivider(thickness = 0.5.dp, color = if (palette.dark) palette.divider else Color(0xFFEFEFF2))
                            }
                            val color = if (item.destructive) palette.danger else palette.text
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { close(item.onClick) }
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                Text(item.label, color = color, fontSize = 16.sp, modifier = Modifier.weight(1f))
                                Icon(item.icon, null, Modifier.size(18.dp), tint = color)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** White card of a profile page. */
@Composable
internal fun ProfileCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val palette = chatPalette()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        contentColor = palette.text,
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
internal fun ProfileFact(label: String, value: String) {
    val palette = chatPalette()
    ProfileCard {
        Text(label, color = palette.textSecondary, fontSize = 14.sp)
        Text(value, color = palette.text, fontSize = 16.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

/** Underlined tabs on top of a card; [trailing] sits at the end of the row. */
@Composable
internal fun <T> ProfileTabs(
    tabs: List<Pair<T, String>>,
    active: T?,
    onPick: (T) -> Unit,
    badge: (T) -> Int = { 0 },
    trailing: @Composable () -> Unit = {}
) {
    val palette = chatPalette()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            tabs.forEach { (value, label) ->
                val selected = value == active
                Column(Modifier.width(IntrinsicSize.Max).clickable { onPick(value) }) {
                    Row(
                        Modifier.padding(bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            label,
                            color = if (selected) palette.primary else palette.textSecondary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                        val count = badge(value)
                        if (count > 0) {
                            Box(
                                Modifier.widthIn(min = 20.dp).clip(CircleShape).background(palette.primary).padding(horizontal = 5.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(count.toString(), color = palette.textOnPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(2.dp).background(if (selected) palette.primary else Color.Transparent))
                }
            }
        }
        trailing()
    }
    HorizontalDivider(Modifier.padding(bottom = 12.dp), thickness = 0.5.dp, color = palette.border)
}
