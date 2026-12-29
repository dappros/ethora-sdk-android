package com.ethora.chat.ui.components

import kotlin.math.max
import kotlin.math.min

internal const val MEDIA_MAX_WIDTH = 260f
private const val MEDIA_MAX_SCREEN_SHARE = 0.64f
private const val MEDIA_MAX_HEIGHT = 320f
private const val MEDIA_MIN_WIDTH = 140f
private const val MEDIA_MIN_HEIGHT = 120f

/**
 * Size of a picture or video in a bubble, in dp: fitted into 260x320 (64% of a narrow screen),
 * never enlarged except to reach a tappable minimum. Unknown sizes get 4:3. Port of RN
 * `fitMediaDimensions`.
 */
internal fun fitMediaDimensions(width: Float, height: Float, screenWidth: Float): Pair<Float, Float> {
    val maxWidth = min(MEDIA_MAX_WIDTH, screenWidth * MEDIA_MAX_SCREEN_SHARE)
    if (width <= 0f || height <= 0f) return maxWidth to maxWidth * 3f / 4f
    val fit = minOf(maxWidth / width, MEDIA_MAX_HEIGHT / height, 1f)
    var w = width * fit
    var h = height * fit
    if (w < MEDIA_MIN_WIDTH || h < MEDIA_MIN_HEIGHT) {
        val grow = max(MEDIA_MIN_WIDTH / w, MEDIA_MIN_HEIGHT / h)
        w = min(w * grow, maxWidth)
        h = min(h * grow, MEDIA_MAX_HEIGHT)
    }
    return w to h
}

/** Shortens a file name to [maxLength] and keeps its extension. */
internal fun shortFileName(name: String, maxLength: Int = 20): String {
    if (name.length <= maxLength) return name
    val extension = name.substringAfterLast('.', "").let { if (it.isEmpty() || it.length > 8) "" else ".$it" }
    return name.removeSuffix(extension).take(maxLength - extension.length - 3) + "..." + extension
}
