package com.ethora.chat.ui.styling

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.ethora.chat.core.config.ChatColors as ConfigColors

/**
 * Every surface, text and accent colour of the chat. Same tokens and default values as the
 * React Native component's `src/theme/theme.ts`, so both render the same screens.
 *
 * [ChatTheme] resolves it from the host config and publishes it as [LocalChatPalette]; the
 * Material colour scheme is derived from it.
 */
data class ChatPalette(
    /** Brand accent: buttons, active states, links. */
    val primary: Color,
    val secondary: Color,
    /** Tint for chrome icons (attach, send, burger, back). */
    val icon: Color,
    /** Sender name above incoming bubbles. */
    val senderName: Color,
    /** Day-separator pill text (also system-message pills). */
    val dateLabel: Color,
    val dateLabelBackground: Color,
    /** Ground of the room list screen. */
    val listBackground: Color,
    /** Ground of the conversation. */
    val chatBackground: Color,
    /** Headers, composer, drawer, modals, sheets. */
    val surface: Color,
    /** Fields and chips on a surface: text input, search box, menu rows. */
    val surfaceSecondary: Color,
    /** Pressed / selected row. */
    val surfaceHighlight: Color,
    val text: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textOnPrimary: Color,
    val border: Color,
    val divider: Color,
    val shadow: Color,
    /** Scrim behind modals and sheets. */
    val overlay: Color,
    val messageBackground: Color,
    val messageBackgroundUser: Color,
    val messageText: Color,
    val messageTextUser: Color,
    val systemMessageBackground: Color,
    val danger: Color,
    val success: Color,
    val dark: Boolean,
    /** Host-set background of initials avatars; null = by name. */
    val avatar: Color? = null
) {
    companion object {
        val Light = ChatPalette(
            primary = Color(0xFF0052CD),
            secondary = Color(0xFF141414),
            icon = Color(0xFF0052CD),
            senderName = Color(0xFF0052CD),
            dateLabel = Color(0xFF0052CD),
            dateLabelBackground = Color(0xFFE7EDF9),
            listBackground = Color(0xFFE8EDF2),
            chatBackground = Color(0xFFF3F6FC),
            surface = Color(0xFFFFFFFF),
            surfaceSecondary = Color(0xFFF5F7F9),
            surfaceHighlight = Color(0x0D0052CD),
            text = Color(0xFF141414),
            textSecondary = Color(0xFF8C8C8C),
            textMuted = Color(0xFF999999),
            textOnPrimary = Color(0xFFFFFFFF),
            border = Color(0xFFE5E7EB),
            divider = Color(0xFFC6CFDA),
            shadow = Color(0xFF101828),
            overlay = Color(0x4D000000),
            messageBackground = Color(0xFFFFFFFF),
            messageBackgroundUser = Color(0xFFD1E7FF),
            messageText = Color(0xFF333333),
            messageTextUser = Color(0xFF333333),
            systemMessageBackground = Color(0xFFF5F5F5),
            danger = Color(0xFFE53935),
            success = Color(0xFF22C55E),
            dark = false
        )

        val Dark = ChatPalette(
            primary = Color(0xFF4C8DFF),
            secondary = Color(0xFFF2F4F7),
            icon = Color(0xFF4C8DFF),
            senderName = Color(0xFF7FB0FF),
            dateLabel = Color(0xFF7FB0FF),
            dateLabelBackground = Color(0xFF26303D),
            listBackground = Color(0xFF0F1216),
            chatBackground = Color(0xFF141A21),
            surface = Color(0xFF1C2430),
            surfaceSecondary = Color(0xFF26303D),
            surfaceHighlight = Color(0x264C8DFF),
            text = Color(0xFFF2F4F7),
            textSecondary = Color(0xFFA0A8B3),
            textMuted = Color(0xFF7A8391),
            textOnPrimary = Color(0xFFFFFFFF),
            border = Color(0xFF2F3A47),
            divider = Color(0xFF2F3A47),
            shadow = Color(0xFF000000),
            overlay = Color(0x99000000),
            messageBackground = Color(0xFF1F2833),
            messageBackgroundUser = Color(0xFF1E3A5F),
            messageText = Color(0xFFF2F4F7),
            messageTextUser = Color(0xFFF2F4F7),
            systemMessageBackground = Color(0xFF26303D),
            danger = Color(0xFFF87171),
            success = Color(0xFF4ADE80),
            dark = true
        )
    }
}

val LocalChatPalette = compositionLocalOf { ChatPalette.Light }

/** The palette of the surrounding [ChatTheme]. */
@Composable
@ReadOnlyComposable
fun chatPalette(): ChatPalette = LocalChatPalette.current

/**
 * The defaults with the host's colours applied. Accents that are not set follow `primary`, as in
 * React Native. In dark mode a host that sets `primary` without `primaryDark` keeps its brand
 * colour, lifted toward white so it stays legible.
 */
internal fun resolvePalette(
    colors: ConfigColors?,
    overrides: ChatThemeOverrides,
    darkTheme: Boolean
): ChatPalette {
    val base = if (darkTheme) ChatPalette.Dark else ChatPalette.Light
    val brand: Color? = if (darkTheme) {
        parseHexColor(colors?.primaryDark) ?: parseHexColor(colors?.primary)?.let { tintTowardWhite(it, 0.2f) }
    } else {
        parseHexColor(colors?.primary)
    }
    return base.copy(
        primary = brand ?: base.primary,
        icon = overrides.iconTint ?: brand ?: base.icon,
        senderName = brand ?: base.senderName,
        dateLabel = brand ?: base.dateLabel,
        chatBackground = overrides.chatBackground ?: base.chatBackground,
        messageBackground = overrides.incomingBubbleBackground ?: base.messageBackground,
        messageBackgroundUser = overrides.outgoingBubbleBackground ?: base.messageBackgroundUser,
        messageText = overrides.incomingBubbleText ?: base.messageText,
        messageTextUser = overrides.outgoingBubbleText ?: base.messageTextUser,
        avatar = parseHexColor(colors?.avatar)
    )
}

/** Mix [color] toward white by [amount] (0-1). Same as web `tintColor`. */
internal fun tintTowardWhite(color: Color, amount: Float): Color = mixColors(color, Color.White, amount)

/** Mix [from] toward [to] by [amount] (0-1). Same as web `mixColor`. */
internal fun mixColors(from: Color, to: Color, amount: Float): Color =
    // Per-channel in sRGB, like web: Compose's own lerp interpolates in Oklab and gives other colours.
    Color(
        red = from.red + (to.red - from.red) * amount,
        green = from.green + (to.green - from.green) * amount,
        blue = from.blue + (to.blue - from.blue) * amount,
        alpha = from.alpha + (to.alpha - from.alpha) * amount
    )

/** True when the scheme's surface is dark. Used where a literal colour would otherwise be light-only. */
internal fun isDarkSurface(surface: Color): Boolean = surface.luminance() < 0.5f
