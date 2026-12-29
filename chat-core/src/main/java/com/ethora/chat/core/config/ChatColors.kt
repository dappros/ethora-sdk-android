package com.ethora.chat.core.config

/**
 * Chat color configuration
 */
data class ChatColors(
    val primary: String,
    val secondary: String,
    /** Optional dark-mode override for [primary]. When null, [primary] is used in both modes. */
    val primaryDark: String? = null,
    /** Optional dark-mode override for [secondary]. When null, [secondary] is used in both modes. */
    val secondaryDark: String? = null,
    /** Header (toolbar) background colour. When null, falls back to Material surface. */
    val headerColor: String? = null,
    val headerColorDark: String? = null,
    /** Input bar background colour. When null, falls back to Material surface. */
    val inputBarColor: String? = null,
    val inputBarColorDark: String? = null,
    /** Input text colour. When null, falls back to Material onSurface. */
    val inputTextColor: String? = null,
    val inputTextColorDark: String? = null,
    /** Tint for the chat's icons (attach, file-type glyphs). Mirrors web `colors.icons`; null = primary. */
    val icons: String? = null,
    /** Own message bubble fill. Mirrors web `colors.ownMessageBackground`; bubble style wins when both are set. */
    val ownMessageBackground: String? = null,
    /** Other users' message bubble fill. Mirrors web `colors.otherMessageBackground`; bubble style wins when both are set. */
    val otherMessageBackground: String? = null,
    /** Input bar fill. Mirrors web `colors.inputBackground`; `inputBarColor` wins when both are set. */
    val inputBackground: String? = null,
    /** Input text colour. Mirrors web `colors.colorInput`; `inputTextColor` wins when both are set. */
    val colorInput: String? = null,
    /** One background for every initials avatar (RN `colors.avatar`). Null = a pastel picked by name. */
    val avatar: String? = null
)
