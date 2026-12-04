package com.ahmedramadan.visuals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Small list cards used by the visual archive and the mind notes.

@Composable
internal fun CollectionCard(
    c: CollectionItem,
    worksCount: Int,
    pal: ArtPalette,
    isArabic: Boolean,
    onOpen: () -> Unit
) {
    fun tr(ar: String, en: String) = if (isArabic) ar else en

    Column(
        modifier = Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(12.dp)).border(1.dp, pal.border, RoundedCornerShape(12.dp)).clickable { onOpen() }.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(if (isArabic) c.titleAr else c.titleEn, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text("${if (isArabic) c.mediumAr else c.mediumEn} · $worksCount ${tr("عمل", "works")}", color = pal.muted, fontSize = 11.sp)
        Text(if (isArabic) c.descAr else c.descEn, color = pal.muted, fontSize = 12.sp, maxLines = 2)
    }
}

@Composable
internal fun MindNoteCard(n: MindNoteItem, pal: ArtPalette, isArabic: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(12.dp)).border(1.dp, pal.border, RoundedCornerShape(12.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(n.category.uppercase(), color = pal.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(if (isArabic) n.titleAr else n.titleEn, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(if (isArabic) n.bodyAr else n.bodyEn, color = pal.muted, fontSize = 13.sp)
    }
}
