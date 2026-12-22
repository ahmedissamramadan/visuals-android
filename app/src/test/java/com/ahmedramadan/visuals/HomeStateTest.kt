package com.ahmedramadan.visuals

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeStateTest {

    private val sample = """
        {
          "date": "2026-12-22",
          "updated_label_ar": "٤:٣٥ ص",
          "updated_label_en": "04:35",
          "running": [
            {"title_ar": "تطبيق الأندرويد", "title_en": "Android app", "detail_ar": "شغال على الرئيسية", "detail_en": "Working on home"}
          ],
          "waiting": [
            {"title_ar": "قرار مفتوح", "title_en": "An open decision"}
          ],
          "done_today": [
            {"title_ar": "صفحات المجموعات", "title_en": "Collection pages", "detail_ar": "٥ صفحات", "detail_en": "5 pages"}
          ]
        }
    """.trimIndent()

    @Test
    fun arabicScreenReadsTheArabicLines() {
        val state = parseHomeState(sample, true)!!
        assertEquals("تطبيق الأندرويد", state.running.first().title)
        assertEquals("شغال على الرئيسية", state.running.first().detail)
        assertEquals("٤:٣٥ ص", state.updatedLabel)
    }

    @Test
    fun englishScreenReadsTheEnglishLinesAndNoArabic() {
        val state = parseHomeState(sample, false)!!
        assertEquals("Android app", state.running.first().title)
        assertEquals("04:35", state.updatedLabel)
        val all = (state.running + state.waiting + state.done).flatMap { listOf(it.title, it.detail) }
        assertFalse(all.any { line -> line.any { it.code in 0x0600..0x06FF } })
    }

    @Test
    fun aMissingTranslationFallsBackToTheOtherLanguage() {
        val state = parseHomeState(sample, false)!!
        assertEquals("An open decision", state.waiting.first().title)
        assertEquals("", state.waiting.first().detail)
        val arabic = parseHomeState("""{"waiting":[{"title_en":"Only English"}]}""", true)!!
        assertEquals("Only English", arabic.waiting.first().title)
    }

    @Test
    fun emptyListsMeanNothingRecorded() {
        val state = parseHomeState("""{"running":[],"waiting":[],"done_today":[]}""", true)!!
        assertTrue(state.isEmpty)
    }

    @Test
    fun textThatIsNotJsonIsNotAnEmptyState() {
        assertNull(parseHomeState("not json at all", true))
        assertNull(parseHomeState("", true))
        assertNull(parseHomeState(null, true))
    }

    @Test
    fun aFileFromAnotherDayIsNotCalledToday() {
        assertTrue(parseHomeState(sample, true, "2026-12-22")!!.doneIsToday)
        assertFalse(parseHomeState(sample, true, "2026-12-23")!!.doneIsToday)
    }

    @Test
    fun theCommandBoxEncodesTheSentenceForTelegram() {
        assertEquals(
            "https://t.me/instinct_telegram_bot?text=%D8%A7%D8%B9%D9%85%D9%84%20%D8%AD%D8%A7%D8%AC%D8%A9",
            AgentDoor.draftUrl("اعمل حاجة")
        )
        assertEquals("a%20b", AgentDoor.encode("a b"))
        assertEquals("a-b_c.d~e", AgentDoor.encode("a-b_c.d~e"))
    }
}
