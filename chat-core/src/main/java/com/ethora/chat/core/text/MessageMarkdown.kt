package com.ethora.chat.core.text

/** One block of a message body, in reading order. Inline markup stays in the text (see [MessageMarkdown.inline]). */
sealed interface MarkdownBlock {
    data class Paragraph(val text: String) : MarkdownBlock
    data class Quote(val text: String) : MarkdownBlock
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class Code(val text: String) : MarkdownBlock
    data object Rule : MarkdownBlock

    /** [checked] is null for a plain bullet, else the state of the checkbox. */
    data class ListItem(val depth: Int, val text: String, val checked: Boolean? = null) : MarkdownBlock
    data class Table(val headers: List<String>, val aligns: List<Align>, val rows: List<List<String>>) : MarkdownBlock

    enum class Align { START, CENTER, END }
}

/** A run of text with one style; [url] is set for links. */
data class InlineSpan(
    val text: String,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val code: Boolean = false,
    val url: String? = null
)

/** Message body markdown. Port of RN `helpers/parseMessageBody.tsx`. */
object MessageMarkdown {
    private val HEADING = Regex("^(#{1,6})\\s+(.*)")
    private val RULE = Regex("^([*\\-_]){3,}$")
    private val CHECKBOX = Regex("^(\\s*)(?:[-*+])?\\s*(\\[[\\sxX]])\\s*(.*)")
    private val BULLET = Regex("^(\\s*)([-*+])\\s+(.*)")
    private val TABLE_SEPARATOR = Regex("^\\|?\\s*[-:]+[\\s|\\-:]*\\|?\\s*$")
    private val CELL_BREAK = Regex("(?<!\\\\)\\|")
    // In a run of stars the last ones close: `**bold *both***`.
    private val INLINE = Regex("(\\*\\*\\*|\\*\\*|\\*|`)(.*?)\\1(?!(?<=\\*)\\*)")
    private val URL = Regex(
        "(?i)\\b(https?://[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+|www\\.[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+)"
    )
    private val ENTITY = Regex("&[a-zA-Z0-9#]+;")
    private val ENTITIES = mapOf(
        "&amp;" to "&", "&lt;" to "<", "&gt;" to ">", "&quot;" to "\"", "&#39;" to "'", "&nbsp;" to " ",
        "&ndash;" to "–", "&mdash;" to "—", "&hellip;" to "…", "&#8209;" to "-"
    )

    fun decodeEntities(text: String): String = ENTITY.replace(text) { ENTITIES[it.value] ?: it.value }

    fun firstUrl(text: String): String? = URL.find(text)?.value?.let(::fullUrl)

    fun blocks(text: String): List<MarkdownBlock> {
        val lines = text.lines()
        val out = mutableListOf<MarkdownBlock>()
        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            val trimmed = line.trim()
            i++
            if (trimmed.isEmpty()) continue
            if (trimmed.startsWith("```")) {
                val code = mutableListOf<String>()
                while (i < lines.size && !lines[i].trim().startsWith("```")) code += lines[i++]
                i++ // the closing fence; an unclosed block runs to the end
                out += MarkdownBlock.Code(code.joinToString("\n"))
                continue
            }
            val heading = HEADING.find(trimmed)
            if (heading != null) {
                out += MarkdownBlock.Heading(heading.groupValues[1].length, heading.groupValues[2])
                continue
            }
            if (RULE.matches(trimmed)) {
                out += MarkdownBlock.Rule
                continue
            }
            val table = tableAt(lines, i - 1)
            if (table != null) {
                out += table.first
                i = table.second
                continue
            }
            val checkbox = CHECKBOX.find(line)
            if (checkbox != null) {
                val (indent, box, content) = checkbox.destructured
                out += MarkdownBlock.ListItem(indent.length / 2, content, box.equals("[x]", ignoreCase = true))
                continue
            }
            val bullet = BULLET.find(line)
            if (bullet != null && bullet.groupValues[3].isNotBlank()) {
                out += MarkdownBlock.ListItem(bullet.groupValues[1].length / 2, bullet.groupValues[3])
                continue
            }
            out += if (trimmed.startsWith("> ")) {
                MarkdownBlock.Quote(trimmed.drop(2))
            } else {
                MarkdownBlock.Paragraph(trimmed)
            }
        }
        return out
    }

    /** Bold, italic, code and links of one line. */
    fun inline(text: String): List<InlineSpan> = inlineSpans(decodeEntities(text), InlineSpan(""))

    private fun inlineSpans(text: String, style: InlineSpan): List<InlineSpan> {
        val out = mutableListOf<InlineSpan>()
        // Links first: a `*` inside a URL is not markup.
        var from = 0
        for (match in URL.findAll(text)) {
            out += markupSpans(text.substring(from, match.range.first), style)
            out += style.copy(text = match.value, url = fullUrl(match.value))
            from = match.range.last + 1
        }
        if (from == 0) return markupSpans(text, style)
        out += markupSpans(text.substring(from), style)
        return out
    }

    private fun markupSpans(text: String, style: InlineSpan): List<InlineSpan> {
        val out = mutableListOf<InlineSpan>()
        var rest = text
        while (rest.isNotEmpty()) {
            val match = INLINE.find(rest)?.takeIf { it.groupValues[2].isNotEmpty() }
            if (match == null) {
                out += style.copy(text = rest)
                break
            }
            if (match.range.first > 0) out += style.copy(text = rest.substring(0, match.range.first))
            val content = match.groupValues[2]
            when (match.groupValues[1]) {
                "`" -> out += style.copy(text = content, code = true)
                "***" -> out += markupSpans(content, style.copy(bold = true, italic = true))
                "**" -> out += markupSpans(content, style.copy(bold = true))
                else -> out += markupSpans(content, style.copy(italic = true))
            }
            rest = rest.substring(match.range.last + 1)
        }
        return out
    }

    private fun fullUrl(raw: String): String = if (raw.startsWith("www.", ignoreCase = true)) "https://$raw" else raw

    private fun isSeparator(line: String): Boolean = '-' in line && TABLE_SEPARATOR.matches(line)

    private fun isTableLine(line: String): Boolean = '|' in line && !isSeparator(line) && CHECKBOX.find(line) == null

    private fun cells(line: String): List<String> =
        decodeEntities(line.trim()).removePrefix("|").removeSuffix("|")
            .split(CELL_BREAK).map { it.replace("\\|", "|").trim() }

    /** The table whose header is at [start], with the index of the first line after it. */
    private fun tableAt(lines: List<String>, start: Int): Pair<MarkdownBlock.Table, Int>? {
        if (!isTableLine(lines[start].trim())) return null
        var at = start + 1
        while (at < lines.size && lines[at].isBlank()) at++
        if (at >= lines.size || !isSeparator(lines[at].trim())) return null
        val headers = cells(lines[start])
        val marks = cells(lines[at])
        val aligns = headers.indices.map { column ->
            val mark = marks.getOrElse(column) { "" }
            when {
                mark.startsWith(":") && mark.endsWith(":") -> MarkdownBlock.Align.CENTER
                mark.endsWith(":") -> MarkdownBlock.Align.END
                else -> MarkdownBlock.Align.START
            }
        }
        val rows = mutableListOf<List<String>>()
        at++
        while (at < lines.size) {
            val line = lines[at].trim()
            if (line.isNotEmpty()) {
                if (!isTableLine(line)) break
                val row = cells(line)
                rows += headers.indices.map { row.getOrElse(it) { "" } }
            }
            at++
        }
        return MarkdownBlock.Table(headers, aligns, rows) to at
    }
}
