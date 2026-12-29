package com.ethora.chat.core.reactions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmojiDataTest {
    @Test
    fun tablesParse() {
        assertEquals(8, EmojiData.CATEGORIES.size)
        assertTrue(EmojiData.CATEGORIES.sumOf { it.emojis.size } > 1800)
        assertTrue(EmojiData.CATEGORIES.flatMap { it.emojis }.none { it.id.isBlank() || it.glyph.isBlank() })
    }

    @Test
    fun quickReactionsHaveGlyphs() {
        assertTrue(ReactionEmojis.DEFAULT_QUICK_REACTIONS.all(ReactionEmojis::hasGlyph))
        assertEquals("👍", ReactionEmojis.glyphFor("+1"))
        assertEquals("custom", ReactionEmojis.glyphFor("custom"))
    }

    @Test
    fun searchMatchesNameAndKeywords() {
        assertTrue(EmojiData.search("TEARS").any { it.id == "joy" })
        assertEquals(5, EmojiData.search("face", limit = 5).size)
        assertTrue(EmojiData.search(" ").isEmpty())
    }
}
