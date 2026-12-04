package com.ahmedramadan.visuals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

// One case-study card. The caller decides what opening a collection or a link does.
@Composable
internal fun CaseStudyCard(
    cs: CaseStudyItem,
    pal: ArtPalette,
    isArabic: Boolean,
    onOpenCollection: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    fun tr(ar: String, en: String) = if (isArabic) ar else en
    fun tr(key: Str, vararg args: Any?) = key.text(if (isArabic) AppLanguage.AR else AppLanguage.EN, *args)

    val title = if (cs.isAnonymized) {
        if (isArabic) cs.anonTitleAr.ifBlank { cs.titleAr } else cs.anonTitleEn.ifBlank { cs.titleEn }
    } else {
        if (isArabic) cs.titleAr else cs.titleEn
    }
    val isWasl = cs.slug == "wasl-network"
    val badgeLabel = caseStudyBadge(cs, isArabic)
    val cardBorder = if (isWasl) Color(0xFF6C4EF8) else pal.border
    Column(modifier = Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(14.dp)).border(1.5.dp, cardBorder, RoundedCornerShape(14.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (cs.coverUrl.isNotBlank() && !isWasl) {
            AsyncImage(model = cs.coverUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(145.dp).clip(RoundedCornerShape(10.dp)))
        }
        Text(
            "${if (isArabic) cs.sectorAr else cs.sectorEn} · $badgeLabel",
            color = if (isWasl) Color(0xFF6C4EF8) else pal.muted, fontSize = 12.sp, fontWeight = FontWeight.Bold
        )
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("${tr(Str.PROBLEM)} ${if (isArabic) cs.problemAr else cs.problemEn}", fontSize = 14.sp, color = pal.muted, lineHeight = 22.sp)
        Text("${tr(Str.WHAT_WE_BUILT)} ${if (isArabic) cs.solutionAr else cs.solutionEn}", fontSize = 14.sp, color = pal.muted, lineHeight = 22.sp)
        Text(
            caseStudyOutcomeLine(cs, isArabic),
            fontSize = 14.sp, color = pal.text, lineHeight = 22.sp
        )
        if (isWasl) {
            Text(tr(Str.BRAND_IDENTITY_BY_TASNEEM_IBRAHIM), fontSize = 12.sp, color = pal.muted)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (cs.collectionSlug.isNotBlank() && !cs.isAnonymized) {
                Button(onClick = { onOpenCollection() }) {
                    Text(tr(Str.VIEW_ASSETS), fontSize = 13.sp)
                }
            }
            if (cs.externalUrl.isNotBlank()) {
                if (isWasl) {
                    Button(
                        onClick = { onOpenUrl(cs.externalUrl) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC8F05A), contentColor = Color(0xFF202020))
                    ) { Text(tr(Str.OPEN_LIVE), fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                } else {
                    OutlinedButton(onClick = { onOpenUrl(cs.externalUrl) }) { Text(tr(Str.OPEN_LIVE_2), fontSize = 13.sp) }
                }
            }
        }
    }
}
