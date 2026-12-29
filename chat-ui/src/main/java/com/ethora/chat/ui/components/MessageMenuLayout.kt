package com.ethora.chat.ui.components

/** Where the long-press stack goes, all in px of the area it is drawn in. */
internal data class MenuStack(val barTop: Float, val previewTop: Float, val previewHeight: Float, val menuTop: Float)

/**
 * The reaction bar, the copy of the bubble and the action list, one above the other.
 * The bubble keeps its place unless the stack would not fit, and is cropped when it is too tall.
 * Port of RN `layoutStack`.
 */
internal fun layoutMenuStack(
    bubbleTop: Float,
    bubbleHeight: Float,
    barHeight: Float,
    menuHeight: Float,
    areaTop: Float,
    areaBottom: Float,
    gap: Float,
    minPreviewHeight: Float
): MenuStack {
    val above = if (barHeight > 0f) barHeight + gap else 0f
    val below = gap + menuHeight
    val room = areaBottom - areaTop - above - below
    val previewHeight = if (bubbleHeight <= room) bubbleHeight else maxOf(minPreviewHeight, room)
    var previewTop = bubbleTop
    val overflow = previewTop + previewHeight + below - areaBottom
    if (overflow > 0f) previewTop -= overflow
    if (previewTop - above < areaTop) previewTop = areaTop + above
    return MenuStack(previewTop - above, previewTop, previewHeight, previewTop + previewHeight + gap)
}
