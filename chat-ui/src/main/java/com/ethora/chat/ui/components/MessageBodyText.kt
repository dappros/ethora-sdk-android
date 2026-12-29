package com.ethora.chat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.store.ChatLinks
import com.ethora.chat.core.text.MarkdownBlock
import com.ethora.chat.core.text.MessageMarkdown
import com.ethora.chat.ui.styling.ChatPalette
import com.ethora.chat.ui.styling.chatPalette

private val HEADING_SIZES = listOf(32, 24, 20, 18, 16, 14)
private val HEADING_TOP = listOf(24, 20, 16, 14, 12, 12)
private val HEADING_BOTTOM = listOf(16, 14, 12, 10, 8, 8)

/** A message body with its markdown and links. Looks as RN `parseMessageBody`. */
@Composable
internal fun MessageBodyText(text: String, color: Color, modifier: Modifier = Modifier) {
    val palette = chatPalette()
    val style = MaterialTheme.typography.bodyLarge.copy(color = color)
    val blocks = remember(text) { MessageMarkdown.blocks(text) }
    Column(modifier) {
        blocks.forEachIndexed { index, block ->
            // The bubble's own padding is the space before the first and after the last block.
            val first = index == 0
            val last = index == blocks.lastIndex
            fun space(top: Int, bottom: Int = top) =
                Modifier.padding(top = if (first) 0.dp else top.dp, bottom = if (last) 0.dp else bottom.dp)
            when (block) {
                is MarkdownBlock.Paragraph -> InlineText(block.text, style, space(3))
                is MarkdownBlock.Quote -> InlineText("❝ ${block.text}", style.copy(fontStyle = FontStyle.Italic), space(3))
                is MarkdownBlock.Heading -> {
                    val level = block.level - 1
                    InlineText(
                        block.text,
                        style.copy(
                            fontSize = HEADING_SIZES[level].sp,
                            lineHeight = (HEADING_SIZES[level] * 1.25f).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        space(HEADING_TOP[level], HEADING_BOTTOM[level])
                    )
                }
                is MarkdownBlock.Code -> Box(
                    space(8)
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.surfaceSecondary)
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    Text(
                        block.text, fontFamily = FontFamily.Monospace, fontSize = 14.sp, lineHeight = 20.sp,
                        color = palette.text, softWrap = false
                    )
                }
                MarkdownBlock.Rule -> HorizontalDivider(space(20).fillMaxWidth(), 1.dp, palette.border)
                is MarkdownBlock.ListItem -> ListRow(block, style, palette, space(3))
                is MarkdownBlock.Table -> TableBlock(block, color, palette, space(8))
            }
        }
    }
}

@Composable
private fun InlineText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    val palette = chatPalette()
    val uriHandler = LocalUriHandler.current
    val annotated = remember(text, palette) {
        inlineMarkdown(text, palette) { url ->
            if (!ChatLinks.handle(url)) runCatching { uriHandler.openUri(url) }
        }
    }
    Text(annotated, modifier, style = style)
}

internal fun inlineMarkdown(text: String, palette: ChatPalette, onLink: (String) -> Unit): AnnotatedString =
    buildAnnotatedString {
        MessageMarkdown.inline(text).forEach { span ->
            val url = span.url
            if (url != null) {
                withLink(
                    LinkAnnotation.Clickable(
                        tag = url,
                        styles = TextLinkStyles(SpanStyle(color = palette.primary, textDecoration = TextDecoration.Underline))
                    ) { onLink(url) }
                ) { append(span.text) }
                return@forEach
            }
            withStyle(
                SpanStyle(
                    fontWeight = if (span.bold) FontWeight.Bold else null,
                    fontStyle = if (span.italic) FontStyle.Italic else null,
                    fontFamily = if (span.code) FontFamily.Monospace else null,
                    fontSize = if (span.code) 13.sp else androidx.compose.ui.unit.TextUnit.Unspecified,
                    background = if (span.code) palette.surfaceSecondary else Color.Unspecified,
                    color = if (span.code) palette.text else Color.Unspecified
                )
            ) { append(span.text) }
        }
    }

@Composable
private fun ListRow(item: MarkdownBlock.ListItem, style: TextStyle, palette: ChatPalette, modifier: Modifier) {
    Row(modifier.padding(start = (item.depth * 16).dp)) {
        Box(Modifier.widthIn(min = 22.dp).padding(end = 6.dp)) {
            val checked = item.checked
            if (checked == null) {
                Text("•", style = style)
            } else {
                Box(
                    Modifier
                        .padding(top = 4.dp)
                        .size(16.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (checked) palette.primary else Color.Transparent)
                        .border(1.dp, if (checked) palette.primary else palette.textMuted, RoundedCornerShape(3.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (checked) {
                        Text("✓", color = palette.textOnPrimary, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        InlineText(item.text, style)
    }
}

@Composable
private fun TableBlock(table: MarkdownBlock.Table, color: Color, palette: ChatPalette, modifier: Modifier) {
    val shape = RoundedCornerShape(6.dp)
    val rows = listOf(table.headers) + table.rows
    // Column by column, so every cell of a column shares its width; rows line up on one-line cells.
    Row(
        modifier
            .clip(shape)
            .border(1.dp, palette.border, shape)
            .horizontalScroll(rememberScrollState())
            .height(IntrinsicSize.Min)
    ) {
        table.headers.indices.forEach { column ->
            if (column > 0) Box(Modifier.width(1.dp).fillMaxHeight().background(palette.border))
            Column(Modifier.width(IntrinsicSize.Max), verticalArrangement = Arrangement.Top) {
                rows.forEachIndexed { index, row ->
                    if (index > 0) HorizontalDivider(color = palette.border, thickness = 1.dp)
                    val annotated = remember(row[column], palette) { inlineMarkdown(row[column], palette) { ChatLinks.handle(it) } }
                    Text(
                        text = annotated,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = if (index == 0) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (index == 0) palette.text else color,
                        textAlign = when (table.aligns[column]) {
                            MarkdownBlock.Align.START -> TextAlign.Start
                            MarkdownBlock.Align.CENTER -> TextAlign.Center
                            MarkdownBlock.Align.END -> TextAlign.End
                        },
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (index == 0) Modifier.background(palette.surfaceSecondary) else Modifier)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
