package com.ethora.chat.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class MediaSizingTest {
    @Test
    fun landscapeFitsTheWidthAndPortraitTheHeight() {
        assertEquals(260f to 130f, fitMediaDimensions(2000f, 1000f, 411f))
        assertEquals(160f to 320f, fitMediaDimensions(1000f, 2000f, 411f))
    }

    @Test
    fun narrowScreenLimitsTheWidth() {
        assertEquals(192f, fitMediaDimensions(1000f, 1000f, 300f).first, 0.1f)
    }

    @Test
    fun unknownSizeIsFourByThree() {
        assertEquals(260f to 195f, fitMediaDimensions(0f, 0f, 411f))
    }

    @Test
    fun tinyPicturesReachTheMinimum() {
        val (w, h) = fitMediaDimensions(20f, 20f, 411f)
        assertEquals(140f, w, 0.1f)
        assertEquals(140f, h, 0.1f)
    }

    @Test
    fun longNamesKeepTheirExtension() {
        assertEquals("short.pdf", shortFileName("short.pdf"))
        assertEquals("a-very-long-n....pdf", shortFileName("a-very-long-name-of-a-report.pdf"))
        assertEquals("averyveryverylong...", shortFileName("averyveryverylongnamewithoutextension"))
    }
}
