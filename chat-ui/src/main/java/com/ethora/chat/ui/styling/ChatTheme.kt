package com.ethora.chat.ui.styling

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.ethora.chat.core.config.BackgroundChatConfig
import com.ethora.chat.core.config.MessageBubbleStyle
import com.ethora.chat.core.config.ChatColors as ConfigColors
import com.ethora.chat.core.config.ChatTypographyConfig
import com.ethora.chat.core.config.typographyFontScale
import com.ethora.chat.core.i18n.isRtlLocale
import com.ethora.chat.ui.i18n.rememberChatTranslator

/** Light Material scheme derived from [ChatPalette]. */
fun lightChatColorScheme(colors: ConfigColors? = null): ColorScheme =
    resolvePalette(colors, resolveOverrides(null, null, colors, false), darkTheme = false)
        .toColorScheme(parseHexColor(colors?.secondary))

/** Dark Material scheme derived from [ChatPalette]. */
fun darkChatColorScheme(colors: ConfigColors? = null): ColorScheme =
    resolvePalette(colors, resolveOverrides(null, null, colors, true), darkTheme = true)
        .toColorScheme(parseHexColor(colors?.secondaryDark ?: colors?.secondary))

/** Material roles for the components that read `MaterialTheme.colorScheme`. */
private fun ChatPalette.toColorScheme(secondaryOverride: Color?): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = textOnPrimary,
        primaryContainer = messageBackgroundUser,
        onPrimaryContainer = messageTextUser,
        secondary = secondaryOverride ?: ChatColors.Secondary,
        onSecondary = ChatColors.OnSecondary,
        secondaryContainer = dateLabelBackground,
        onSecondaryContainer = dateLabel,
        background = chatBackground,
        onBackground = text,
        surface = surface,
        onSurface = text,
        surfaceVariant = surfaceSecondary,
        onSurfaceVariant = textSecondary,
        surfaceTint = surface,
        surfaceContainerLowest = surface,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = surfaceSecondary,
        outline = textMuted,
        outlineVariant = border,
        error = danger,
        onError = textOnPrimary
    )
}

/**
 * Chat theme composable. Wraps content in MaterialTheme and additionally
 * publishes a [LocalChatThemeOverrides] so individual components (bubbles,
 * chat background) can pick up host-provided per-mode hex overrides without
 * each one having to read [com.ethora.chat.core.config.ChatConfig] directly.
 *
 * @param darkTheme  Whether to render in dark mode. Defaults to system pref.
 *                   Hosts can wire `config.forceDarkTheme` here.
 * @param colors     Brand `primary` / `secondary` (and optional `*Dark`).
 * @param bubble     Per-bubble override (sent/received background + text,
 *                   with optional `*Dark` siblings).
 * @param background Chat-screen background colour/image (with `*Dark`).
 */
@Composable
fun ChatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colors: ConfigColors? = null,
    bubble: MessageBubbleStyle? = null,
    background: BackgroundChatConfig? = null,
    typography: ChatTypographyConfig? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) darkChatColorScheme(colors) else lightChatColorScheme(colors)
    val overrides = resolveOverrides(bubble, background, colors, darkTheme)
    val palette = resolvePalette(colors, overrides, darkTheme)
    // The chat reads in its own interface language's direction; no chosen language keeps the host's.
    val direction = rememberChatTranslator().locale?.let {
        if (isRtlLocale(it)) LayoutDirection.Rtl else LayoutDirection.Ltr
    } ?: LocalLayoutDirection.current

    // Resolve the host-provided font (Google Font by name or bundled res/font);
    // null keeps the platform default, identical to prior behaviour.
    val fontFamily = rememberChatFontFamily(typography)
    val fontScale = typographyFontScale(typography?.fontSize)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = chatTypography(fontFamily, fontScale)
    ) {
        // Also publish the family on LocalTextStyle so that bare `Text("…")`
        // calls — those that don't reference a MaterialTheme.typography token —
        // inherit the configured font too. This is the Compose equivalent of
        // the web SDK's `--ethora-font-family` cascade. When no font is
        // configured, leave LocalTextStyle untouched (default behaviour).
        val baseTextStyle = LocalTextStyle.current
        val resolvedTextStyle = if (fontFamily != null) {
            baseTextStyle.copy(fontFamily = fontFamily)
        } else {
            baseTextStyle
        }
        CompositionLocalProvider(
            LocalChatThemeOverrides provides overrides,
            LocalChatPalette provides palette,
            LocalLayoutDirection provides direction,
            LocalTextStyle provides resolvedTextStyle,
            // Bare Text() calls with no explicit colour would otherwise fall back
            // to Material's default black, which is invisible on the dark surface.
            LocalContentColor provides colorScheme.onSurface
        ) {
            content()
        }
    }
}
