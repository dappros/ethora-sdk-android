package com.ethora.chat.core.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioWaveformTest {
    @Test
    fun `encode and parse round trip`() {
        val bars = AudioWaveform.parse(AudioWaveform.encode(listOf(0.1f, 0.5f, 1f)))!!
        assertEquals(listOf(0.1f, 0.5f, 1f), bars)
    }

    @Test
    fun `parse accepts a JSON array and fractions, and rejects junk`() {
        assertEquals(listOf(0.2f, 0.9f), AudioWaveform.parse("[0.2, 0.9]"))
        assertEquals(AudioWaveform.MIN_BAR, AudioWaveform.parse("0,100")!!.first())
        listOf(null, "", "5", "1,x", "[1,", "-1,2").forEach { assertNull("$it", AudioWaveform.parse(it)) }
    }

    @Test
    fun `resample keeps the loudest bar and stretches`() {
        assertEquals(listOf(0.9f, 0.4f), AudioWaveform.resamplePeaks(listOf(0.1f, 0.9f, 0.4f, 0.2f), 2))
        assertEquals(6, AudioWaveform.resamplePeaks(listOf(0.1f, 0.9f), 6).size)
    }

    @Test
    fun `a recording becomes 64 bars and silence becomes nothing`() {
        val encoded = AudioWaveform.encodeRecording(List(200) { if (it % 2 == 0) 0.5f else 0.1f })!!
        assertEquals(AudioWaveform.RESOLUTION, encoded.split(',').size)
        assertNull(AudioWaveform.encodeRecording(List(20) { 0f }))
        assertNull(AudioWaveform.encodeRecording(emptyList()))
    }

    @Test
    fun `amplitude below -60 dB is silence`() {
        assertEquals(0f, AudioWaveform.amplitudeToLevel(0))
        assertEquals(0f, AudioWaveform.amplitudeToLevel(30))
        assertEquals(1f, AudioWaveform.amplitudeToLevel(32767))
        assertTrue(AudioWaveform.amplitudeToLevel(3000) in 0.09f..0.1f)
    }

    @Test
    fun `duration and clip time`() {
        assertEquals(7000L, AudioWaveform.durationMillis("7"))
        assertEquals(0L, AudioWaveform.durationMillis("NaN"))
        assertEquals("0:07", AudioWaveform.formatClipTime(7_900))
        assertEquals("12:05", AudioWaveform.formatClipTime(725_000))
    }
}
