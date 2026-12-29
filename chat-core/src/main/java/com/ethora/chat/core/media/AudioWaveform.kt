package com.ethora.chat.core.media

import com.google.gson.JsonParser
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Waveform of a voice message: the bars a bubble draws, the `waveForm` attribute the sender
 * attaches, and the recorder's level turned into the same bars. Port of RN
 * `helpers/audioWaveform.ts`, so a clip looks the same on every client.
 */
object AudioWaveform {
    /** Floor for a bar, as a fraction of the box: silence is still a dot. */
    const val MIN_BAR = 0.08f

    /** Resolution a waveform is computed and sent at; bubbles resample it. */
    const val RESOLUTION = 64

    private const val MAX_RECORDER_AMPLITUDE = 32767.0
    private const val SILENCE_DB = -60.0

    /** Bars from PCM samples (-1..1): RMS per bucket, then [scaleLevels]. */
    fun buildPeaks(samples: FloatArray, barCount: Int): List<Float> {
        val bars = max(1, barCount)
        val bucket = samples.size / bars
        if (bucket < 1) return List(bars) { MIN_BAR }
        return scaleLevels(List(bars) { bar ->
            var sum = 0.0
            for (i in bar * bucket until (bar + 1) * bucket) sum += samples[i] * samples[i].toDouble()
            sqrt(sum / bucket).toFloat()
        })
    }

    /**
     * Raw levels to 0..1 bars, against the 95th percentile (so one click cannot set the scale),
     * with a square-root curve and the [MIN_BAR] floor.
     */
    fun scaleLevels(levels: List<Float>): List<Float> {
        if (levels.isEmpty()) return emptyList()
        val sorted = levels.sorted()
        val percentile = sorted[(sorted.size * 0.95).toInt().coerceAtMost(sorted.size - 1)]
        val reference = if (percentile > 0f) percentile else sorted.last()
        if (reference <= 0f) return levels.map { MIN_BAR }
        return levels.map { min(1f, MIN_BAR + sqrt(min(it / reference, 1f)) * (1 - MIN_BAR)) }
    }

    /** Stretch or squeeze bars to [count], keeping the loudest bar of each slot. */
    fun resamplePeaks(peaks: List<Float>, count: Int): List<Float> {
        val target = max(1, count)
        if (peaks.isEmpty()) return List(target) { MIN_BAR }
        if (peaks.size == target) return peaks
        return List(target) { i ->
            val from = i * peaks.size / target
            val to = max(from + 1, (i + 1) * peaks.size / target)
            (from until min(to, peaks.size)).maxOf { peaks[it] }
        }
    }

    /** `MediaRecorder.maxAmplitude` to a linear level; anything at or below -60 dB is silence. */
    fun amplitudeToLevel(maxAmplitude: Int): Float {
        val level = maxAmplitude / MAX_RECORDER_AMPLITUDE
        return if (level <= 10.0.pow(SILENCE_DB / 20)) 0f else min(level, 1.0).toFloat()
    }

    /** The `waveForm` attribute: comma-separated bar heights, 0..100. */
    fun encode(peaks: List<Float>): String =
        peaks.joinToString(",") { (it.coerceIn(0f, 1f) * 100).roundToInt().toString() }

    /** The attribute for the levels of one recording, or null when nothing was audible. */
    fun encodeRecording(levels: List<Float>): String? =
        if (levels.none { it > 0f }) null else encode(scaleLevels(resamplePeaks(levels, RESOLUTION)))

    /** Bars from a message's `waveForm` (comma list or JSON array, 0..1 or 0..100), or null. */
    fun parse(value: String?): List<Float>? {
        val text = value?.trim().orEmpty()
        if (text.isEmpty()) return null
        val raw: List<String> = if (text.startsWith("[")) {
            runCatching { JsonParser.parseString(text).asJsonArray.map { it.asString } }.getOrNull() ?: return null
        } else {
            text.split(',')
        }
        val numbers = raw.map { it.trim().toFloatOrNull()?.takeIf { n -> n.isFinite() && n >= 0f } ?: return null }
        if (numbers.size < 2) return null
        val scale = if (numbers.max() > 1f) 100f else 1f
        return numbers.map { (it / scale).coerceIn(MIN_BAR, 1f) }
    }

    /** Milliseconds from a message's `duration` attribute (seconds), or 0 when absent. */
    fun durationMillis(value: String?): Long =
        value?.trim()?.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }?.let { (it * 1000).toLong() } ?: 0L

    /** `0:07`, `1:23`, `12:05`. */
    fun formatClipTime(millis: Long): String {
        val seconds = max(0L, millis) / 1000
        return String.format(Locale.US, "%d:%02d", seconds / 60, seconds % 60)
    }
}
