package com.ahmedramadan.visuals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

// Small list cards used by the visual archive and the mind notes.

@Composable
internal fun CollectionCard(
    c: CollectionItem,
    worksCount: Int,
    pal: ArtPalette,
    isArabic: Boolean,
    onOpen: () -> Unit
) {
    fun tr(key: Str, vararg args: Any?) = key.text(if (isArabic) AppLanguage.AR else AppLanguage.EN, *args)

    Column(
        modifier = Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(12.dp)).border(1.dp, pal.border, RoundedCornerShape(12.dp)).clickable { onOpen() }.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(if (isArabic) c.titleAr else c.titleEn, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text("${if (isArabic) c.mediumAr else c.mediumEn} · $worksCount ${tr(Str.WORKS)}", color = pal.muted, fontSize = 11.sp)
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

@Composable
internal fun WorkRow(w: WorkItem, pal: ArtPalette, isArabic: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(10.dp)).border(1.dp, pal.border, RoundedCornerShape(10.dp)).clickable { onClick() }.padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(model = w.thumbUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)).background(pal.card))
        Column(modifier = Modifier.weight(1f)) {
            Text(if (isArabic) w.titleAr.ifBlank { w.titleEn } else w.titleEn.ifBlank { w.titleAr }, color = if (w.isPublished) pal.text else pal.muted, fontWeight = FontWeight.Medium)
            Text("${w.origin.uppercase()} · ${w.qualityScore}%", color = pal.muted, fontSize = 11.sp)
        }
        if (w.isFeatured) Text("★", color = pal.accent)
    }
}

@Composable
fun StatCard(pal: ArtPalette, label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.background(pal.surface, RoundedCornerShape(12.dp)).border(1.dp, pal.border, RoundedCornerShape(12.dp)).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = pal.text)
        Text(label, fontSize = 11.sp, color = pal.muted)
    }
}
