package com.ahmedramadan.visuals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Mind notes, the strategic briefs, the direct inquiries and the audit trail.
 * Pure UI: publishing, status changes and resolving are callbacks the screen owns.
 */
@Composable
internal fun AdminInboxTab(
    pal: ArtPalette,
    language: AppLanguage,
    noteTitleAr: String,
    noteTitleEn: String,
    noteBodyAr: String,
    noteBodyEn: String,
    onNoteTitleAr: (String) -> Unit,
    onNoteTitleEn: (String) -> Unit,
    onNoteBodyAr: (String) -> Unit,
    onNoteBodyEn: (String) -> Unit,
    briefs: List<BriefItem>,
    inquiries: List<InquiryItem>,
    auditLogs: List<AuditLogItem>,
    onPublishNote: () -> Unit,
    onOpenBriefsDashboard: () -> Unit,
    onAdvanceBrief: (BriefItem) -> Unit,
    onToggleInquiry: (InquiryItem) -> Unit
) {
    fun tr(key: Str, vararg args: Any?) = key.text(language, *args)

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(12.dp)).border(1.dp, pal.border, RoundedCornerShape(12.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(tr(Str.PUBLISH_LIVE_MIND_NOTE), fontWeight = FontWeight.Bold)
                OutlinedTextField(value = noteTitleAr, onValueChange = onNoteTitleAr, label = { Text(tr(Str.ARABIC_TITLE)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = noteTitleEn, onValueChange = onNoteTitleEn, label = { Text(tr(Str.ENGLISH_TITLE)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = noteBodyAr, onValueChange = onNoteBodyAr, label = { Text(tr(Str.ARABIC_BODY)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = noteBodyEn, onValueChange = onNoteBodyEn, label = { Text(tr(Str.ENGLISH_BODY)) }, modifier = Modifier.fillMaxWidth())
                Button(onClick = onPublishNote, modifier = Modifier.fillMaxWidth()) { Text(tr(Str.PUBLISH_NOTE)) }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(tr(Str.STRATEGIC_BRIEFS, briefs.size), fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = onOpenBriefsDashboard) { Text(tr(Str.BRIEFS_WEB), fontSize = 11.sp) }
            }
        }
        items(briefs) { br ->
            Row(
                modifier = Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(10.dp)).border(1.dp, pal.border, RoundedCornerShape(10.dp)).padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${br.company} - ${br.fullName}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("${br.email}${if (br.phone.isNotBlank()) " | ${br.phone}" else ""}", color = pal.muted, fontSize = 11.sp)
                    Text("${br.sector} | ${br.budget} | ${br.createdAt}", color = pal.muted, fontSize = 11.sp)
                    if (br.notes.isNotBlank()) Text(br.notes, fontSize = 12.sp)
                }
                TextButton(onClick = { onAdvanceBrief(br) }) { Text(br.status.uppercase(), fontSize = 11.sp) }
            }
        }
        item { Text(tr(Str.DIRECT_INQUIRIES, inquiries.size), fontWeight = FontWeight.Bold) }
        items(inquiries) { inq ->
            Row(
                modifier = Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(10.dp)).border(1.dp, pal.border, RoundedCornerShape(10.dp)).padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${inq.senderName} (${inq.senderContact})", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(inq.message, color = pal.muted, fontSize = 12.sp)
                }
                TextButton(onClick = { onToggleInquiry(inq) }) { Text(if (inq.isResolved) tr(Str.DONE) else tr(Str.RESOLVE)) }
            }
        }
        item { Text(tr(Str.ADMIN_AUDIT_TRAIL, auditLogs.size), fontWeight = FontWeight.Bold) }
        items(auditLogs) { log ->
            Row(
                modifier = Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(8.dp)).border(1.dp, pal.border, RoundedCornerShape(8.dp)).padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${log.adminName} -> ${log.action}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("${log.targetType}: ${log.targetId}", color = pal.muted, fontSize = 11.sp)
                }
                Text(log.createdAt, color = pal.muted, fontSize = 10.sp)
            }
        }
    }
}
