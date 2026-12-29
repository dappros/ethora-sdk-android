package com.ethora.chat.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette

/** One-line or growing text field: bordered, optionally with a label above and an error below. */
@Composable
internal fun ChatTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minHeight: Dp = 48.dp,
    maxLines: Int = if (singleLine) 1 else 5,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val palette = chatPalette()
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null) {
            Text(label, color = palette.textSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
        val borderColor = when {
            error != null -> palette.danger
            focused -> palette.primary
            else -> palette.border
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            maxLines = maxLines,
            textStyle = LocalTextStyle.current.copy(color = palette.text, fontSize = 16.sp),
            cursorBrush = SolidColor(palette.primary),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = source,
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { field ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = minHeight)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surface)
                        .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
                ) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(placeholder, color = palette.textMuted, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    field()
                }
            }
        )
        if (error != null) Text(error, color = palette.danger, fontSize = 13.sp)
    }
}

/** Search field on a filled ground, with a clear button. */
@Composable
internal fun ChatSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
    background: Color = chatPalette().surfaceSecondary
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(ChatIcons.Search, null, Modifier.size(20.dp), tint = palette.textMuted)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(color = palette.text, fontSize = 16.sp),
            cursorBrush = SolidColor(palette.primary),
            modifier = fieldModifier.weight(1f).padding(horizontal = 10.dp),
            decorationBox = { field ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(placeholder, color = palette.textMuted, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    field()
                }
            }
        )
        if (value.isNotEmpty()) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).clickable(role = Role.Button) { onValueChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(ChatIcons.Close, t("search.clear"), Modifier.size(12.dp), tint = palette.textMuted)
            }
        }
    }
}

internal enum class ChatButtonKind { PRIMARY, SECONDARY, DANGER, OUTLINED }

/** Full-colour button. While [busy] it shows a spinner and ignores taps. */
@Composable
internal fun ChatButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ChatButtonKind = ChatButtonKind.PRIMARY,
    enabled: Boolean = true,
    busy: Boolean = false,
    minHeight: Dp = 44.dp,
    radius: Dp = 12.dp,
    icon: ImageVector? = null
) {
    val palette = chatPalette()
    val active = enabled || busy
    val background = when {
        !active -> palette.surfaceSecondary
        kind == ChatButtonKind.PRIMARY -> palette.primary
        kind == ChatButtonKind.DANGER -> palette.danger
        kind == ChatButtonKind.SECONDARY -> palette.surfaceSecondary
        else -> Color.Transparent
    }
    val foreground = when {
        !active -> palette.textMuted
        kind == ChatButtonKind.PRIMARY -> palette.textOnPrimary
        kind == ChatButtonKind.DANGER -> Color.White
        kind == ChatButtonKind.SECONDARY -> palette.text
        else -> palette.primary
    }
    Surface(
        onClick = onClick,
        enabled = enabled && !busy,
        modifier = modifier,
        color = background,
        contentColor = foreground,
        shape = RoundedCornerShape(radius),
        border = if (kind == ChatButtonKind.OUTLINED) BorderStroke(1.dp, if (active) palette.primary else palette.border) else null
    ) {
        Row(
            modifier = Modifier.heightIn(min = minHeight).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (busy) {
                CircularProgressIndicator(Modifier.size(18.dp), color = foreground, strokeWidth = 2.dp)
            } else {
                if (icon != null) Icon(icon, null, Modifier.size(18.dp), tint = foreground)
                Text(
                    text,
                    color = foreground,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Confirmation card: title, text, Cancel and the action. Cannot be dismissed while [busy]. */
@Composable
internal fun ChatConfirmDialog(
    title: String,
    message: String?,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = false,
    busy: Boolean = false,
    cancelText: String? = null,
    header: (@Composable () -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    Dialog(
        onDismissRequest = { if (!busy) onDismiss() },
        properties = DialogProperties(dismissOnClickOutside = !busy, dismissOnBackPress = !busy)
    ) {
        ChatDialogCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                header?.invoke()
                Text(title, color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
            if (!message.isNullOrBlank()) {
                Text(
                    message,
                    color = palette.textSecondary,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            content?.invoke(this)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ChatButton(
                    text = cancelText ?: t("action.cancel"),
                    onClick = onDismiss,
                    enabled = !busy,
                    kind = ChatButtonKind.SECONDARY,
                    modifier = Modifier.weight(1f)
                )
                ChatButton(
                    text = confirmText,
                    onClick = onConfirm,
                    busy = busy,
                    kind = if (danger) ChatButtonKind.DANGER else ChatButtonKind.PRIMARY,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
