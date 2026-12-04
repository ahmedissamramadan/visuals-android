package com.ahmedramadan.visuals

import org.json.JSONObject

// Pure JSON -> model mappers extracted from MainActivity (no behaviour change).

internal fun parseCollection(o: JSONObject): CollectionItem {
    return CollectionItem(
        o.getString("id"), o.getString("slug"), o.optString("category", "personal"),
        o.getString("title_en"), o.getString("title_ar"),
        o.optString("description_en", ""), o.optString("description_ar", ""),
        o.optString("medium_en", ""), o.optString("medium_ar", ""),
        o.optBoolean("is_published", true)
    )
}

internal fun parseWork(o: JSONObject): WorkItem {
    val imgs = o.optJSONObject("image_urls")
    val thumb = imgs?.optString("480")?.ifBlank { imgs.optString("1200", "") } ?: ""
    val full = imgs?.optString("1200")?.ifBlank { thumb } ?: thumb
    return WorkItem(
        o.getString("id"), o.getString("slug"),
        o.optString("title_en", ""), o.optString("title_ar", ""),
        o.getString("origin"), o.optString("chapter", ""),
        o.getString("collection_id"), thumb, full,
        o.optBoolean("is_published", true), o.optBoolean("is_featured", false),
        o.optBoolean("is_curated", true), o.optInt("quality_score", 85)
    )
}

internal fun parseCaseStudy(o: JSONObject): CaseStudyItem {
    return CaseStudyItem(
        o.getString("id"), o.getString("slug"),
        o.getString("title_ar"), o.getString("title_en"),
        o.optString("anon_title_ar", ""), o.optString("anon_title_en", ""),
        o.optBoolean("is_anonymized", false), o.optBoolean("is_illustrative", false),
        o.optBoolean("is_published", true),
        o.getString("sector_ar"), o.getString("sector_en"),
        o.getString("problem_ar"), o.getString("problem_en"),
        o.getString("solution_ar"), o.getString("solution_en"),
        o.getString("outcome_ar"), o.getString("outcome_en"),
        jsonArrayToStringList(o.optJSONArray("deliverables_ar")),
        jsonArrayToStringList(o.optJSONArray("deliverables_en")),
        o.optString("evidence_note_ar", ""), o.optString("evidence_note_en", ""),
        o.optString("collection_slug", ""), o.optString("external_url", ""), o.optString("cover_url", "")
    )
}

internal fun parseOffer(o: JSONObject): ServiceOfferItem {
    return ServiceOfferItem(
        o.getString("id"), o.getString("slug"),
        o.optString("badge_ar", ""), o.optString("badge_en", ""),
        o.getString("title_ar"), o.getString("title_en"),
        o.optString("subtitle_ar", ""), o.optString("subtitle_en", ""),
        o.optString("price_egp_label", ""), o.optString("price_usd_label", ""),
        jsonArrayToStringList(o.optJSONArray("deliverables_ar")),
        jsonArrayToStringList(o.optJSONArray("deliverables_en"))
    )
}

internal fun parseProduct(o: JSONObject): DigitalProductItem {
    return DigitalProductItem(
        o.getString("id"), o.getString("slug"),
        o.getString("title_ar"), o.getString("title_en"),
        o.getString("description_ar"), o.getString("description_en"),
        o.optString("stats_badge_ar", ""), o.optString("stats_badge_en", ""),
        o.optString("live_url", "")
    )
}

internal fun parseMindNote(o: JSONObject): MindNoteItem {
    return MindNoteItem(
        o.getString("id"), o.getString("slug"), o.getString("category"),
        o.getString("title_ar"), o.getString("title_en"),
        o.getString("body_ar"), o.getString("body_en")
    )
}

internal fun parseCrmDeal(o: JSONObject): CrmDealItem {
    return CrmDealItem(
        o.getString("id"), o.getString("company_name"),
        o.optString("decision_maker", ""), o.optString("sector", "factories"),
        o.optString("stage", "queued"), o.optString("next_action_ar", ""),
        o.optDouble("proposed_egp", 40000.0),
        o.optDouble("signed_amount_egp", 0.0),
        o.optDouble("signed_mrr_usd", 0.0),
        o.optBoolean("is_signed", false)
    )
}

internal fun parseTeardownReq(o: JSONObject): TeardownReqItem {
    return TeardownReqItem(
        o.getString("id"), o.getString("sender_name"),
        o.optString("company_name", ""), o.getString("account_or_site_url"),
        o.optString("sales_model", "b2b"), o.optString("primary_channel", "whatsapp"),
        o.getString("contact_info"), o.optString("status", "new")
    )
}

internal fun parseContentItem(o: JSONObject): ContentItem {
    return ContentItem(
        o.getString("id"), o.getString("title_ar"),
        o.optString("hook_ar", ""), o.optString("source_proof", ""),
        o.optInt("current_gate", 1), o.optString("status", "draft")
    )
}

internal fun parseComment(o: JSONObject): CommentItem {
    return CommentItem(
        o.getString("id"), o.getString("body"), o.getBoolean("is_hidden"),
        o.optJSONObject("profiles")?.optString("display_name") ?: "Visitor",
        o.optJSONObject("works")?.optString("title_en") ?: ""
    )
}

internal fun parseInquiry(o: JSONObject): InquiryItem {
    return InquiryItem(
        o.getString("id"), o.getString("sender_name"), o.getString("sender_contact"),
        o.getString("message"), o.optBoolean("is_resolved", false),
        o.optString("created_at", "").take(16).replace("T", " ")
    )
}

internal fun parseBrief(o: JSONObject): BriefItem {
    return BriefItem(
        o.getString("id"), o.optString("full_name", "-"), o.optString("company", "-"),
        o.optString("email", "-"), o.optString("phone", ""), o.optString("sector", "-"),
        o.optString("budget", "-"), o.optString("status", "new"), o.optString("notes", ""),
        o.optString("created_at", "").take(16).replace("T", " ")
    )
}

internal fun parseAuditLog(o: JSONObject): AuditLogItem {
    return AuditLogItem(
        o.getString("id"), o.getString("admin_name"), o.getString("action"),
        o.getString("target_type"), o.getString("target_id"),
        o.optString("created_at", "").take(16).replace("T", " ")
    )
}
