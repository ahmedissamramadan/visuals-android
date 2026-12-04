package com.ahmedramadan.visuals

import org.junit.Assert.assertEquals
import org.junit.Test

class InsightsTest {

    private fun deal(egp: Double, usd: Double, signed: Boolean) = CrmDealItem(
        id = "d",
        companyName = "Acme",
        decisionMaker = "",
        sector = "factories",
        stage = if (signed) "signed" else "queued",
        nextActionAr = "",
        proposedEgp = 40000.0,
        signedAmountEgp = egp,
        signedMrrUsd = usd,
        isSigned = signed
    )

    private fun caseStudy(
        slug: String,
        illustrative: Boolean = false,
        anonymized: Boolean = false,
        outcomeAr: String = "ع",
        outcomeEn: String = "E"
    ) = CaseStudyItem(
        id = "cs",
        slug = slug,
        titleAr = "ع",
        titleEn = "E",
        anonTitleAr = "",
        anonTitleEn = "",
        isAnonymized = anonymized,
        isIllustrative = illustrative,
        isPublished = true,
        sectorAr = "",
        sectorEn = "",
        problemAr = "",
        problemEn = "",
        solutionAr = "",
        solutionEn = "",
        outcomeAr = outcomeAr,
        outcomeEn = outcomeEn,
        deliverablesAr = emptyList(),
        deliverablesEn = emptyList(),
        evidenceNoteAr = "",
        evidenceNoteEn = "",
        collectionSlug = "",
        externalUrl = "",
        coverUrl = ""
    )

    @Test
    fun crmTotalsOnlyCountSignedDeals() {
        val totals = crmTotals(listOf(deal(120000.0, 900.0, true), deal(0.0, 0.0, false), deal(80000.0, 100.0, true)))
        assertEquals(200000L, totals.signedEgp)
        assertEquals(1000L, totals.signedUsd)
        assertEquals(2, totals.signedDeals)
        assertEquals(1, totals.openDeals)
    }

    @Test
    fun crmTotalsOfNothingAreZero() {
        val totals = crmTotals(emptyList())
        assertEquals(0L, totals.signedEgp)
        assertEquals(0L, totals.signedUsd)
        assertEquals(0, totals.signedDeals)
        assertEquals(0, totals.openDeals)
    }

    @Test
    fun badgePrefersIllustrativeThenAnonymized() {
        assertEquals("Illustrative", caseStudyBadge(caseStudy("x", illustrative = true, anonymized = true), false))
        assertEquals("Client Work · Anonymized", caseStudyBadge(caseStudy("x", anonymized = true), false))
        assertEquals("Studio Exploration", caseStudyBadge(caseStudy("khem-brand"), false))
        assertEquals("Live · Public", caseStudyBadge(caseStudy("wasl-network"), false))
        assertEquals("سيناريو توضيحي", caseStudyBadge(caseStudy("x", illustrative = true), true))
    }

    @Test
    fun waslKeepsItsOwnOutcomeLine() {
        val line = caseStudyOutcomeLine(caseStudy("wasl-network", outcomeEn = "ignored"), false)
        assertEquals("Outcome: 120+ approved founders, 21 startups, 140+ VCs & angels", line)
    }

    @Test
    fun illustrativeCaseStudiesSayWhatTheyDemonstrate() {
        assertEquals("What it demonstrates: E", caseStudyOutcomeLine(caseStudy("x", illustrative = true), false))
        assertEquals("Outcome: E", caseStudyOutcomeLine(caseStudy("x"), false))
        assertEquals("ما يوضحه: ع", caseStudyOutcomeLine(caseStudy("nafees-system"), true))
        assertEquals("النتيجة: ع", caseStudyOutcomeLine(caseStudy("x"), true))
    }
}
