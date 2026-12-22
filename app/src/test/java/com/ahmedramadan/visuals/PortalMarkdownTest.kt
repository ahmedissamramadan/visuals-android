package com.ahmedramadan.visuals

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The board reader's markdown pass: what the status file uses has to come out as real
 * headings, tables, lists and quotes, and anything that looks like markup in the source
 * has to stay text.
 */
class PortalMarkdownTest {

    @Test
    fun headingsBecomeHeadingTags() {
        assertEquals("<h1>عقل أحمد التاني</h1>\n<h2>مستني منك</h2>\n", PortalMarkdown.toHtml("# عقل أحمد التاني\n## مستني منك\n"))
    }

    @Test
    fun aTableKeepsItsHeaderAndRowsAndDropsTheSeparator() {
        val html = PortalMarkdown.toHtml("| المشروع | المطلوب |\n| --- | --- |\n| KHEM | الدور |\n")
        assertTrue(html.contains("<th>المشروع</th><th>المطلوب</th>"))
        assertTrue(html.contains("<td>KHEM</td><td>الدور</td>"))
        assertFalse(html.contains("---"))
        assertEquals(1, Regex("<table>").findAll(html).count())
    }

    @Test
    fun bulletsBecomeOneList() {
        assertEquals("<ul>\n<li>أول</li>\n<li>تاني</li>\n</ul>\n", PortalMarkdown.toHtml("- أول\n- تاني\n"))
    }

    @Test
    fun quotedLinesBecomeOneBlockquote() {
        assertEquals("<blockquote>نسخة محفوظة الحالة الحية</blockquote>\n", PortalMarkdown.toHtml("> نسخة محفوظة\n> الحالة الحية\n"))
    }

    @Test
    fun markupInTheSourceStaysText() {
        val html = PortalMarkdown.toHtml("خطر <script>alert(1)</script> & تمام")
        assertTrue(html.contains("&lt;script&gt;"))
        assertTrue(html.contains("&amp;"))
        assertFalse(html.contains("<script>"))
    }

    @Test
    fun boldAndLinksBecomeTags() {
        val html = PortalMarkdown.toHtml("**مهم** و [اللوحة](https://example.com/x)")
        assertTrue(html.contains("<strong>مهم</strong>"))
        assertTrue(html.contains("<a href=\"https://example.com/x\">اللوحة</a>"))
    }

    @Test
    fun anUnfamiliarLineStillShowsAsText() {
        val html = PortalMarkdown.toHtml("سطر عادي مالوش شكل")
        assertEquals("<p>سطر عادي مالوش شكل</p>\n", html)
    }
}
