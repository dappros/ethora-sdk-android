package com.ethora.chat.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class MessageMenuLayoutTest {
    private fun stack(top: Float, height: Float, bar: Float = 48f) =
        layoutMenuStack(top, height, bar, menuHeight = 150f, areaTop = 8f, areaBottom = 788f, gap = 8f, minPreviewHeight = 64f)

    @Test
    fun bubbleStaysWhenThereIsRoom() {
        assertEquals(MenuStack(barTop = 244f, previewTop = 300f, previewHeight = 60f, menuTop = 368f), stack(300f, 60f))
    }

    @Test
    fun nearTheBottomTheStackLifts() {
        val s = stack(700f, 60f)
        assertEquals(788f, s.menuTop + 150f, 0.01f)
        assertEquals(60f, s.previewHeight, 0.01f)
    }

    @Test
    fun nearTheTopTheBarStaysInside() {
        assertEquals(8f, stack(0f, 60f).barTop, 0.01f)
        assertEquals(8f, stack(-40f, 60f, bar = 0f).previewTop, 0.01f)
    }

    @Test
    fun aTallBubbleIsCropped() {
        val s = stack(-500f, 2000f)
        assertEquals(780f - 56f - 158f, s.previewHeight, 0.01f)
        assertEquals(788f, s.menuTop + 150f, 0.01f)
    }
}
