package com.ethora.chat.core.media

import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.max

/** Works out the waveform of a clip whose sender attached none. */
object AudioDecoder {
    class Analysis(val peaks: List<Float>, val durationMillis: Long)

    private const val MAX_FILE_BYTES = 10L * 1024 * 1024
    private const val TIMEOUT_US = 10_000L
    /** One level per this many samples: plenty for 64 bars, small enough for a long clip. */
    private const val SAMPLES_PER_LEVEL = 1024

    /** Null when the file is too large or has no audio this device can decode. */
    suspend fun analyze(file: File): Analysis? = withContext(Dispatchers.IO) {
        if (file.length() !in 1..MAX_FILE_BYTES) return@withContext null
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            extractor.setDataSource(file.path)
            val track = (0 until extractor.trackCount).firstOrNull {
                extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
            } ?: return@withContext null
            val format = extractor.getTrackFormat(track)
            extractor.selectTrack(track)
            val decoder = MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME)!!)
            codec = decoder
            decoder.configure(format, null, null, 0)
            decoder.start()
            val levels = decodeLevels(extractor, decoder)
            val durationUs = if (format.containsKey(MediaFormat.KEY_DURATION)) format.getLong(MediaFormat.KEY_DURATION) else 0L
            if (levels.isEmpty()) null
            else Analysis(AudioWaveform.buildPeaks(levels.toFloatArray(), AudioWaveform.RESOLUTION), durationUs / 1000)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        } finally {
            runCatching { codec?.stop() }
            codec?.release()
            extractor.release()
        }
    }

    private suspend fun decodeLevels(extractor: MediaExtractor, codec: MediaCodec): List<Float> {
        val levels = ArrayList<Float>()
        val info = MediaCodec.BufferInfo()
        var inputDone = false
        var isFloat = false
        var level = 0f
        var samples = 0
        while (true) {
            currentCoroutineContext().ensureActive()
            if (!inputDone) {
                val index = codec.dequeueInputBuffer(TIMEOUT_US)
                if (index >= 0) {
                    val size = extractor.readSampleData(codec.getInputBuffer(index)!!, 0)
                    if (size < 0) {
                        codec.queueInputBuffer(index, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                        inputDone = true
                    } else {
                        codec.queueInputBuffer(index, 0, size, extractor.sampleTime, 0)
                        extractor.advance()
                    }
                }
            }
            val out = codec.dequeueOutputBuffer(info, TIMEOUT_US)
            if (out == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                val format = codec.outputFormat
                isFloat = format.containsKey(MediaFormat.KEY_PCM_ENCODING) &&
                    format.getInteger(MediaFormat.KEY_PCM_ENCODING) == AudioFormat.ENCODING_PCM_FLOAT
            }
            if (out < 0) continue
            val buffer = codec.getOutputBuffer(out)!!.order(ByteOrder.LITTLE_ENDIAN)
            buffer.position(info.offset).limit(info.offset + info.size)
            val count = info.size / (if (isFloat) 4 else 2)
            repeat(count) {
                val sample = if (isFloat) abs(buffer.float) else abs(buffer.short.toInt()) / 32768f
                level = max(level, sample)
                if (++samples == SAMPLES_PER_LEVEL) {
                    levels += level
                    level = 0f
                    samples = 0
                }
            }
            codec.releaseOutputBuffer(out, false)
            if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) return levels
        }
    }
}
