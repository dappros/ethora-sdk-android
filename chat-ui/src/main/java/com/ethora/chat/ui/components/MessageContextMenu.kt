package com.ethora.chat.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.models.Message
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/** Photos, files and voice: only their caption could change, so Edit is not offered. */
internal fun Message.isMedia(): Boolean =
    isMediafile == "true" || !location.isNullOrBlank() || !fileName.isNullOrBlank()

/**
 * The long-press menu: a pill of quick reactions, the pressed bubble and the actions, over a scrim.
 * Same layout as RN `MessageInteractions`.
 *
 * Bounds are the bubble's, in px of the container the menu is placed in.
 *
 * @param quickReactions shortcodes of the reaction pill (null or empty hides it)
 * @param myReactions    my shortcodes on this message, highlighted in the pill
 * @param onReaction     called with the picked shortcode (the caller toggles it)
 * @param onOpenPicker   opens the full emoji picker; "+" shows when it is set and [pickerEnabled]
 * @param onReply        shows Reply when non-null (opens the thread)
 * @param canEdit        false hides Edit (encrypted rooms cannot rewrite a message)
 * @param preview        the pressed bubble, drawn above the scrim where the original was
 */
@Composable
fun MessageContextMenu(
    message: Message,
    isUser: Boolean,
    visible: Boolean,
    tapX: Float,
    tapY: Float,
    boundsLeft: Float,
    boundsTop: Float,
    boundsRight: Float,
    boundsBottom: Float,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onResend: (() -> Unit)? = null,
    containerWidthPx: Float = 0f,
    containerHeightPx: Float = 0f,
    quickReactions: List<String>? = null,
    myReactions: Set<String> = emptySet(),
    pickerEnabled: Boolean = true,
    onReaction: ((String) -> Unit)? = null,
    onReply: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    onOpenPicker: (() -> Unit)? = null,
    canEdit: Boolean = true,
    preview: (@Composable () -> Unit)? = null
) {
    if (!visible || message.isDeleted == true) return
    val palette = chatPalette()
    val t = rememberChatTranslator()

    // Offered for any own message the server has not confirmed. A tap retries regardless of
    // RetryConfig.autoRetry, which is only about silent retries.
    val canResend = isUser && (message.pending == true || message.sendFailed == true) && onResend != null

    fun action(run: () -> Unit): () -> Unit = {
        run()
        onDismiss()
    }
    val actions = buildList {
        if (onReply != null) add(MenuAction(t("action.reply"), ChatIcons.Reply, action(onReply)))
        add(MenuAction("Copy", ChatIcons.Copy, action(onCopy)))
        if (canResend) add(MenuAction(t("action.retry"), Icons.Default.Refresh, action { onResend?.invoke() }))
        if (isUser && !canResend && canEdit && !message.isMedia()) {
            add(MenuAction(t("action.edit"), ChatIcons.Edit, action(onEdit)))
        }
        if (isUser) add(MenuAction(t("action.delete"), ChatIcons.Delete, action(onDelete)))
    }

    val shown = remember(message.id) { Animatable(0f) }
    LaunchedEffect(message.id) {
        shown.animateTo(1f, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow))
    }
    val origin = TransformOrigin(if (isUser) 1f else 0f, 0f)
    val pop = Modifier.graphicsLayer {
        alpha = shown.value.coerceIn(0f, 1f)
        scaleX = 0.6f + 0.4f * shown.value
        scaleY = scaleX
        transformOrigin = origin
    }

    Layout(
        modifier = modifier.fillMaxSize(),
        content = {
            Box(
                Modifier
                    .layoutId("scrim")
                    .fillMaxSize()
                    .graphicsLayer { alpha = shown.value.coerceIn(0f, 1f) }
                    .background(palette.overlay)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = onDismiss
                    )
            )
            if (preview != null) {
                Box(
                    Modifier.layoutId("preview").clipToBounds().graphicsLayer {
                        val lift = 1f + 0.03f * sin(PI.toFloat() * shown.value.coerceIn(0f, 1f))
                        scaleX = lift
                        scaleY = lift
                    }
                ) {
                    // Cropped, not squeezed, when it is taller than the room it gets.
                    Box(Modifier.wrapContentHeight(Alignment.Top, unbounded = true)) { preview() }
                    // The copy is a picture: taps on it close the menu, never open its media.
                    Box(
                        Modifier.matchParentSize().clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() },
                            onClick = onDismiss
                        )
                    )
                }
            }
            if (onReaction != null && !quickReactions.isNullOrEmpty()) {
                QuickReactionBar(
                    quickReactions = quickReactions,
                    mine = myReactions,
                    onReact = { shortcode -> action { onReaction(shortcode) }() },
                    onOpenPicker = onOpenPicker?.takeIf { pickerEnabled }?.let(::action),
                    modifier = Modifier.layoutId("bar").then(pop)
                )
            }
            Column(
                Modifier
                    .layoutId("menu")
                    .then(pop)
                    .shadow(6.dp, RoundedCornerShape(12.dp))
                    .background(palette.surface, RoundedCornerShape(12.dp))
                    .width(IntrinsicSize.Max)
                    .widthIn(min = 180.dp)
                    .padding(vertical = 4.dp, horizontal = 8.dp)
            ) {
                actions.forEachIndexed { index, item ->
                    if (index > 0) HorizontalDivider(color = palette.divider, thickness = 1.dp)
                    MenuRow(item)
                }
            }
        }
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val side = 8.dp.roundToPx()
        val loose = Constraints(maxWidth = (width - 2 * side).coerceAtLeast(0), maxHeight = height)
        fun find(id: String) = measurables.firstOrNull { it.layoutId == id }
        val scrim = find("scrim")!!.measure(Constraints.fixed(width, height))
        val bar = find("bar")?.measure(loose)
        val menu = find("menu")!!.measure(loose)
        val stack = layoutMenuStack(
            bubbleTop = boundsTop,
            bubbleHeight = boundsBottom - boundsTop,
            barHeight = bar?.height?.toFloat() ?: 0f,
            menuHeight = menu.height.toFloat(),
            areaTop = 8.dp.toPx(),
            areaBottom = height - 12.dp.toPx(),
            gap = 8.dp.toPx(),
            minPreviewHeight = 64.dp.toPx()
        )
        val previewWidth = (boundsRight - boundsLeft).roundToInt().coerceAtLeast(0)
        val copy = find("preview")?.measure(
            Constraints(previewWidth, previewWidth, 0, stack.previewHeight.roundToInt().coerceAtLeast(0))
        )
        fun sideX(itemWidth: Int): Int {
            val wanted = if (isUser) boundsRight - itemWidth else boundsLeft
            return wanted.roundToInt().coerceIn(side, (width - itemWidth - side).coerceAtLeast(side))
        }
        layout(width, height) {
            scrim.place(0, 0)
            val glide = shown.value.coerceIn(0f, 1f)
            copy?.place(boundsLeft.roundToInt(), (boundsTop + (stack.previewTop - boundsTop) * glide).roundToInt())
            bar?.place(sideX(bar.width), stack.barTop.roundToInt())
            menu.place(sideX(menu.width), stack.menuTop.roundToInt())
        }
    }
}

private class MenuAction(val text: String, val icon: ImageVector, val onClick: () -> Unit)

@Composable
private fun MenuRow(item: MenuAction) {
    val palette = chatPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = item.onClick)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(item.text, fontSize = 16.sp, color = palette.text, modifier = Modifier.padding(end = 16.dp))
        Icon(item.icon, contentDescription = null, tint = palette.text, modifier = Modifier.size(20.dp))
    }
}
