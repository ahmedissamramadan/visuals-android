package com.ahmedramadan.visuals

/**
 * Turns the markdown of the status board into plain HTML for the in-app reader.
 *
 * It covers exactly what the board files use: headings, tables, bullet lists, quotes,
 * bold, inline code and links. A line it does not recognise still comes out as a
 * paragraph, so nothing silently disappears from the board.
 */
internal object PortalMarkdown {

    private val separatorCells = Regex("^:?-{2,}:?$")
    private val bold = Regex("\\*\\*(.+?)\\*\\*")
    private val code = Regex("`(.+?)`")
    private val link = Regex("\\[(.+?)\\]\\((https?://[^)]+)\\)")

    fun toHtml(markdown: String): String {
        val out = StringBuilder()
        val lines = markdown.replace("\r\n", "\n").split("\n")
        var inList = false
        var i = 0

        fun closeList() {
            if (inList) {
                out.append("</ul>\n")
                inList = false
            }
        }

        while (i < lines.size) {
            val line = lines[i].trim()
            when {
                line.isEmpty() -> closeList()
                line.startsWith("#") -> {
                    closeList()
                    val level = line.takeWhile { it == '#' }.length.coerceIn(1, 3)
                    out.append("<h").append(level).append(">")
                        .append(inline(line.drop(level).trim()))
                        .append("</h").append(level).append(">\n")
                }
                line == "---" || line == "***" -> {
                    closeList()
                    out.append("<hr/>\n")
                }
                line.startsWith("|") -> {
                    closeList()
                    val rows = mutableListOf<List<String>>()
                    while (i < lines.size && lines[i].trim().startsWith("|")) {
                        val cells = lines[i].trim().trim('|').split("|").map { it.trim() }
                        if (!cells.all { separatorCells.matches(it) }) rows.add(cells)
                        i++
                    }
                    out.append("<table>\n")
                    rows.forEachIndexed { rowIndex, cells ->
                        val tag = if (rowIndex == 0) "th" else "td"
                        out.append("<tr>")
                        for (cell in cells) out.append("<").append(tag).append(">").append(inline(cell)).append("</").append(tag).append(">")
                        out.append("</tr>\n")
                    }
                    out.append("</table>\n")
                    continue
                }
                line.startsWith(">") -> {
                    closeList()
                    val quoted = mutableListOf<String>()
                    while (i < lines.size && lines[i].trim().startsWith(">")) {
                        quoted.add(lines[i].trim().removePrefix(">").trim())
                        i++
                    }
                    out.append("<blockquote>").append(inline(quoted.joinToString(" "))).append("</blockquote>\n")
                    continue
                }
                line.startsWith("- ") || line.startsWith("* ") -> {
                    if (!inList) {
                        out.append("<ul>\n")
                        inList = true
                    }
                    out.append("<li>").append(inline(line.drop(2))).append("</li>\n")
                }
                else -> {
                    closeList()
                    out.append("<p>").append(inline(line)).append("</p>\n")
                }
            }
            i++
        }
        closeList()
        return out.toString()
    }

    /** Escapes the characters HTML would read as markup. */
    fun escape(value: String): String = value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")

    private fun inline(text: String): String {
        var value = escape(text)
        value = bold.replace(value) { "<strong>${it.groupValues[1]}</strong>" }
        value = code.replace(value) { "<code>${it.groupValues[1]}</code>" }
        value = link.replace(value) { "<a href=\"${it.groupValues[2]}\">${it.groupValues[1]}</a>" }
        return value
    }
}
