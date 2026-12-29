package com.ethora.chat.ui.components

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ethora.chat.core.media.AudioWaveform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

/** One finished voice take, ready to send. */
data class VoiceClip(val file: File, val durationSeconds: Int, val waveForm: String?) {
    companion object {
        const val MIME_TYPE = "audio/m4a"
    }
}

/**
 * Microphone recording for the composer: AAC in an M4A file, with the level sampled every 100 ms
 * so the message carries its waveform. Not thread-safe: use from the main thread.
 */
internal class VoiceRecorder(private val context: Context, private val scope: CoroutineScope) {
    var isRecording by mutableStateOf(false)
        private set
    var elapsedSeconds by mutableIntStateOf(0)
        private set

    private var recorder: MediaRecorder? = null
    private var file: File? = null
    private var sampler: Job? = null
    private var startedAt = 0L
    private val levels = mutableListOf<Float>()

    fun start(): Boolean {
        if (isRecording) return true
        val target = ComposerMedia.uniqueFile(
            ComposerMedia.uploadsDir(context), "voice-${System.currentTimeMillis()}.m4a"
        )
        @Suppress("DEPRECATION")
        val next = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()
        try {
            next.setAudioSource(MediaRecorder.AudioSource.MIC)
            next.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            next.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            next.setAudioSamplingRate(44_100)
            next.setAudioEncodingBitRate(128_000)
            next.setOutputFile(target.absolutePath)
            next.prepare()
            next.start()
        } catch (e: Exception) {
            Log.w("VoiceRecorder", "Could not start recording", e)
            next.release()
            target.delete()
            return false
        }
        recorder = next
        file = target
        levels.clear()
        startedAt = SystemClock.elapsedRealtime()
        elapsedSeconds = 0
        isRecording = true
        sampler = scope.launch {
            while (isActive) {
                delay(100)
                runCatching { levels += AudioWaveform.amplitudeToLevel(next.maxAmplitude) }
                elapsedSeconds = ((SystemClock.elapsedRealtime() - startedAt) / 1000).toInt()
            }
        }
        return true
    }

    fun cancel() {
        finish()?.delete()
    }

    /** Stops and returns the take; null (and nothing kept) when it is shorter than a second or broken. */
    fun stop(): VoiceClip? {
        val millis = SystemClock.elapsedRealtime() - startedAt
        val take = finish() ?: return null
        if (millis < 1000 || take.length() == 0L) {
            take.delete()
            return null
        }
        return VoiceClip(take, max(1, (millis / 1000.0).roundToInt()), AudioWaveform.encodeRecording(levels.toList()))
    }

    private fun finish(): File? {
        sampler?.cancel()
        sampler = null
        isRecording = false
        elapsedSeconds = 0
        val active = recorder ?: return null
        recorder = null
        val take = file
        file = null
        // stop() throws when nothing was recorded yet: the file is unusable then.
        val stopped = runCatching { active.stop() }.isSuccess
        active.release()
        if (!stopped) take?.delete()
        return take?.takeIf { stopped }
    }
}
