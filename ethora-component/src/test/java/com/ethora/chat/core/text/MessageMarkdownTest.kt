package com.ethora.chat.core.text

import org.junit.Assert.assertEquals
import org.junit.Test

class MessageMarkdownTest {
    @Test
    fun plainLinesAreParagraphs() {
        assertEquals(
            listOf(MarkdownBlock.Paragraph("one"), MarkdownBlock.Paragraph("two")),
            MessageMarkdown.blocks("one\n\ntwo")
        )
    }

    @Test
    fun headingsRulesAndCode() {
        assertEquals(
            listOf(
                MarkdownBlock.Heading(2, "Title"),
                MarkdownBlock.Rule,
                MarkdownBlock.Code("val a = 1\n  # not a heading")
            ),
            MessageMarkdown.blocks("## Title\n---\n```kotlin\nval a = 1\n  # not a heading\n```")
        )
    }

    @Test
    fun unclosedCodeKeepsItsText() {
        assertEquals(listOf(MarkdownBlock.Code("a\nb")), MessageMarkdown.blocks("```\na\nb"))
    }

    @Test
    fun nestedListsAndCheckboxes() {
        assertEquals(
            listOf(
                MarkdownBlock.ListItem(0, "a"),
                MarkdownBlock.ListItem(1, "b"),
                MarkdownBlock.ListItem(0, "done", checked = true),
                MarkdownBlock.ListItem(0, "todo", checked = false)
            ),
            MessageMarkdown.blocks("- a\n  - b\n- [x] done\n- [ ] todo")
        )
    }

    @Test
    fun tableWithAlignmentAndShortRows() {
        val table = MessageMarkdown.blocks("| A | B | C |\n|:--|:-:|--:|\n| 1 | 2 |\nafter")
        assertEquals(
            listOf(
                MarkdownBlock.Table(
                    listOf("A", "B", "C"),
                    listOf(MarkdownBlock.Align.START, MarkdownBlock.Align.CENTER, MarkdownBlock.Align.END),
                    listOf(listOf("1", "2", ""))
                ),
                MarkdownBlock.Paragraph("after")
            ),
            table
        )
    }

    @Test
    fun aLinePipeWithoutSeparatorIsText() {
        assertEquals(listOf(MarkdownBlock.Paragraph("a | b")), MessageMarkdown.blocks("a | b"))
    }

    @Test
    fun inlineStylesNestAndEntitiesDecode() {
        assertEquals(
            listOf(
                InlineSpan("a & "),
                InlineSpan("bold ", bold = true),
                InlineSpan("both", bold = true, italic = true),
                InlineSpan(" "),
                InlineSpan("code", code = true)
            ),
            MessageMarkdown.inline("a &amp; **bold *both*** `code`").filter { it.text.isNotEmpty() }.let(::merge)
        )
    }

    @Test
    fun linksKeepTheirMarkupCharacters() {
        assertEquals(
            listOf(InlineSpan("see "), InlineSpan("https://x.io/a_*b*", url = "https://x.io/a_*b*"), InlineSpan(" ok")),
            MessageMarkdown.inline("see https://x.io/a_*b* ok")
        )
        assertEquals("https://www.x.io", MessageMarkdown.firstUrl("go www.x.io now"))
    }

    @Test
    fun loneAsterisksAreText() {
        assertEquals("2 * 3", MessageMarkdown.inline("2 * 3").joinToString("") { it.text })
        assertEquals("a ** b", MessageMarkdown.inline("a ** b").joinToString("") { it.text })
    }

    private fun merge(spans: List<InlineSpan>): List<InlineSpan> = spans
}
