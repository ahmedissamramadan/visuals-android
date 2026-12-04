package com.ahmedramadan.visuals

import androidx.compose.ui.graphics.Color
import org.json.JSONArray

data class ArtPalette(
    val bg: Color,
    val surface: Color,
    val card: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val onAccent: Color
)

internal val ObsidianPalette = ArtPalette(
    bg = Color(0xFF0B0B0B),
    surface = Color(0xFF141416),
    card = Color(0xFF1C1C20),
    border = Color(0xFF27272A),
    text = Color(0xFFFFFFFF),
    muted = Color(0xFFA1A1AA),
    accent = Color(0xFFFFFFFF),
    onAccent = Color(0xFF0B0B0B)
)

internal val AcidPalette = ArtPalette(
    bg = Color(0xFF181C19),
    surface = Color(0xFF242C25),
    card = Color(0xFF2D372E),
    border = Color(0xFF39463B),
    text = Color(0xFFEFF3E7),
    muted = Color(0xFFB6C2B7),
    accent = Color(0xFFD5FF5F),
    onAccent = Color(0xFF181C19)
)

internal val PaperPalette = ArtPalette(
    bg = Color(0xFFF6F5F1),
    surface = Color(0xFFFFFFFF),
    card = Color(0xFFF2E8DA),
    border = Color(0xFFE2D9CB),
    text = Color(0xFF0B0B0B),
    muted = Color(0xFF52525B),
    accent = Color(0xFF0B0B0B),
    onAccent = Color(0xFFFFFFFF)
)

internal val CobaltPalette = ArtPalette(
    bg = Color(0xFFEEF1FF),
    surface = Color(0xFFFFFFFF),
    card = Color(0xFFE2E8FF),
    border = Color(0xFFC7D2FE),
    text = Color(0xFF0B0B0B),
    muted = Color(0xFF434B69),
    accent = Color(0xFF244BEE),
    onAccent = Color(0xFFFFFFFF)
)

data class CollectionItem(
    val id: String,
    val slug: String,
    val category: String,
    val titleEn: String,
    val titleAr: String,
    val descEn: String,
    val descAr: String,
    val mediumEn: String,
    val mediumAr: String,
    val isPublished: Boolean
)

data class WorkItem(
    val id: String,
    val slug: String,
    val titleEn: String,
    val titleAr: String,
    val origin: String,
    val chapter: String,
    val collectionId: String,
    val thumbUrl: String,
    val fullUrl: String,
    val isPublished: Boolean,
    val isFeatured: Boolean,
    val isCurated: Boolean,
    val qualityScore: Int
)

data class CaseStudyItem(
    val id: String,
    val slug: String,
    val titleAr: String,
    val titleEn: String,
    val anonTitleAr: String,
    val anonTitleEn: String,
    val isAnonymized: Boolean,
    val isIllustrative: Boolean,
    val isPublished: Boolean,
    val sectorAr: String,
    val sectorEn: String,
    val problemAr: String,
    val problemEn: String,
    val solutionAr: String,
    val solutionEn: String,
    val outcomeAr: String,
    val outcomeEn: String,
    val deliverablesAr: List<String>,
    val deliverablesEn: List<String>,
    val evidenceNoteAr: String,
    val evidenceNoteEn: String,
    val collectionSlug: String,
    val externalUrl: String,
    val coverUrl: String
)

data class ServiceOfferItem(
    val id: String,
    val slug: String,
    val badgeAr: String,
    val badgeEn: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val priceEgp: String,
    val priceUsd: String,
    val deliverablesAr: List<String>,
    val deliverablesEn: List<String>
)

data class DigitalProductItem(
    val id: String,
    val slug: String,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val badgeAr: String,
    val badgeEn: String,
    val liveUrl: String
)

data class CrmDealItem(
    val id: String,
    val companyName: String,
    val decisionMaker: String,
    val sector: String,
    val stage: String,
    val nextActionAr: String,
    val proposedEgp: Double,
    val signedAmountEgp: Double,
    val signedMrrUsd: Double,
    val isSigned: Boolean
)

data class TeardownReqItem(
    val id: String,
    val senderName: String,
    val companyName: String,
    val url: String,
    val salesModel: String,
    val channel: String,
    val contact: String,
    val status: String
)

data class ContentItem(
    val id: String,
    val titleAr: String,
    val hookAr: String,
    val sourceProof: String,
    val currentGate: Int,
    val status: String
)

data class MindNoteItem(
    val id: String,
    val slug: String,
    val category: String,
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String
)

data class CommentItem(val id: String, val body: String, val isHidden: Boolean, val author: String, val workTitle: String)
data class InquiryItem(val id: String, val senderName: String, val senderContact: String, val message: String, val isResolved: Boolean, val createdAt: String)
data class BriefItem(val id: String, val fullName: String, val company: String, val email: String, val phone: String, val sector: String, val budget: String, val status: String, val notes: String, val createdAt: String)
data class AuditLogItem(val id: String, val adminName: String, val action: String, val targetType: String, val targetId: String, val createdAt: String)

internal fun jsonArrayToStringList(arr: JSONArray?): List<String> {
    if (arr == null) return emptyList()
    val out = mutableListOf<String>()
    for (i in 0 until arr.length()) out.add(arr.optString(i, ""))
    return out.filter { it.isNotBlank() }
}
