package com.ahmedramadan.visuals

// Pure dashboard maths and labels, kept out of the screens so they can be tested.

internal data class CrmTotals(
    val signedEgp: Long,
    val signedUsd: Long,
    val signedDeals: Int,
    val openDeals: Int
)

internal fun crmTotals(deals: List<CrmDealItem>): CrmTotals {
    val signed = deals.filter { it.isSigned }
    return CrmTotals(
        signedEgp = signed.sumOf { it.signedAmountEgp }.toLong(),
        signedUsd = signed.sumOf { it.signedMrrUsd }.toLong(),
        signedDeals = signed.size,
        openDeals = deals.size - signed.size
    )
}

internal fun caseStudyBadge(cs: CaseStudyItem, isArabic: Boolean): String = when {
    cs.isIllustrative -> if (isArabic) "سيناريو توضيحي" else "Illustrative"
    cs.isAnonymized -> if (isArabic) "عمل لعميل · بدون ذكر الاسم" else "Client Work · Anonymized"
    cs.slug == "khem-brand" || cs.slug == "nafees-system" -> if (isArabic) "تجربة من الاستوديو" else "Studio Exploration"
    else -> if (isArabic) "منشور · متاح للعامة" else "Live · Public"
}

internal fun caseStudyOutcomeLine(cs: CaseStudyItem, isArabic: Boolean): String {
    if (cs.slug == "wasl-network") {
        return if (isArabic) {
            "النتيجة: 120+ مؤسس معتمد، 21 شركة ناشئة، 140+ مستثمر وصندوق"
        } else {
            "Outcome: 120+ approved founders, 21 startups, 140+ VCs & angels"
        }
    }
    val demonstrates = cs.isIllustrative || cs.slug == "khem-brand" || cs.slug == "nafees-system"
    val prefix = if (demonstrates) {
        if (isArabic) "ما يوضحه:" else "What it demonstrates:"
    } else {
        if (isArabic) "النتيجة:" else "Outcome:"
    }
    return prefix + " " + if (isArabic) cs.outcomeAr else cs.outcomeEn
}
