package com.ethora.chat.core.reactions

/**
 * Reaction shortcodes and their native glyphs.
 *
 * Wire values are shortcodes (`+1`, `heart`, `joy`, ...), never Unicode, so every client agrees.
 * The table is [EmojiData]. Unknown shortcodes render as their own text.
 */
object ReactionEmojis {
    /** Quick bar of the long-press menu, same six and order as RN `DEFAULT_QUICK_REACTIONS`. */
    val DEFAULT_QUICK_REACTIONS: List<String> = listOf("+1", "heart", "joy", "open_mouth", "cry", "pray")

    /** Glyph for a shortcode, or the shortcode itself when it is not in the table. */
    fun glyphFor(shortcode: String): String = EmojiData.find(shortcode)?.glyph ?: shortcode

    fun hasGlyph(shortcode: String): Boolean = EmojiData.find(shortcode) != null
}
