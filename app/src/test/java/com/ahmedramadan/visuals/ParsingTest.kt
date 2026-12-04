package com.ahmedramadan.visuals

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ParsingTest {

    private fun work(json: String) = parseWork(JSONObject(json))

    @Test
    fun workPrefersThe480ThumbAndKeepsThe1200Full() {
        val w = work(
            """{"id":"w1","slug":"s","title_en":"T","title_ar":"ت","origin":"studio","chapter":"c",
               "collection_id":"col","image_urls":{"480":"https://x/480.webp","1200":"https://x/1200.webp"},
               "is_published":true,"is_featured":false,"is_curated":true,"quality_score":91}"""
        )
        assertEquals("https://x/480.webp", w.thumbUrl)
        assertEquals("https://x/1200.webp", w.fullUrl)
        assertEquals(91, w.qualityScore)
        assertTrue(w.isCurated)
        assertFalse(w.isFeatured)
    }

    @Test
    fun workFallsBackTo1200WhenThereIsNo480() {
        val w = work(
            """{"id":"w1","slug":"s","origin":"studio","collection_id":"col",
               "image_urls":{"1200":"https://x/1200.webp"}}"""
        )
        assertEquals("https://x/1200.webp", w.thumbUrl)
        assertEquals("https://x/1200.webp", w.fullUrl)
    }

    @Test
    fun workWithoutImagesStillParses() {
        val w = work("""{"id":"w1","slug":"s","origin":"studio","collection_id":"col"}""")
        assertEquals("", w.thumbUrl)
        assertEquals("", w.fullUrl)
        assertEquals(85, w.qualityScore)
        assertTrue(w.isPublished)
    }

    @Test
    fun collectionDefaultsToPersonalAndPublished() {
        val c = parseCollection(JSONObject("""{"id":"c1","slug":"s","title_en":"T","title_ar":"ت"}"""))
        assertEquals("personal", c.category)
        assertTrue(c.isPublished)
        assertEquals("", c.descEn)
    }

    @Test
    fun inquiryTimestampIsShortenedForDisplay() {
        val i = parseInquiry(
            JSONObject(
                """{"id":"i1","sender_name":"S","sender_contact":"+20","message":"m",
                   "is_resolved":true,"created_at":"2026-12-04T03:07:54.123456+00:00"}"""
            )
        )
        assertEquals("2026-12-04 03:07", i.createdAt)
        assertTrue(i.isResolved)
    }

    @Test
    fun crmDealKeepsItsDefaults() {
        val d = parseCrmDeal(JSONObject("""{"id":"d1","company_name":"Acme"}"""))
        assertEquals("queued", d.stage)
        assertEquals("factories", d.sector)
        assertEquals(40000.0, d.proposedEgp, 0.001)
        assertFalse(d.isSigned)
    }

    @Test
    fun caseStudyDeliverablesDropBlankEntries() {
        val cs = parseCaseStudy(
            JSONObject(
                """{"id":"cs1","slug":"s","title_ar":"ع","title_en":"E","sector_ar":"ق","sector_en":"S",
                   "problem_ar":"","problem_en":"","solution_ar":"","solution_en":"","outcome_ar":"","outcome_en":"",
                   "deliverables_ar":["a","","b"],"deliverables_en":[]}"""
            )
        )
        assertEquals(listOf("a", "b"), cs.deliverablesAr)
        assertTrue(cs.deliverablesEn.isEmpty())
        assertFalse(cs.isAnonymized)
    }
}
