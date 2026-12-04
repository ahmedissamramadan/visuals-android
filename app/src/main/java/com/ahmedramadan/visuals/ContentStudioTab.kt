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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The 4-gate content studio: write a draft, then move each item through the gates.
 * The tab is pure UI - the screen keeps the network calls and the draft state.
 */
@Composable
internal fun ContentStudioTab(
    pal: ArtPalette,
    language: AppLanguage,
    items: List<ContentItem>,
    draftTitle: String,
    draftHook: String,
    draftProof: String,
    statusMessage: String,
    onDraftTitle: (String) -> Unit,
    onDraftHook: (String) -> Unit,
    onDraftProof: (String) -> Unit,
    onCreateDraft: () -> Unit,
    onNextGate: (ContentItem) -> Unit,
    onToggleStatus: (ContentItem) -> Unit
) {
    fun tr(key: Str, vararg args: Any?) = key.text(language, *args)

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(12.dp)).border(1.dp, pal.border, RoundedCornerShape(12.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(tr(Str.K_4_GATE_CONTENT_MISSION_STUDIO), fontWeight = FontWeight.Bold)
                OutlinedTextField(value = draftTitle, onValueChange = onDraftTitle, label = { Text(tr(Str.CAROUSEL_STORY_TITLE)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draftHook, onValueChange = onDraftHook, label = { Text(tr(Str.SLIDE_1_HOOK)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draftProof, onValueChange = onDraftProof, label = { Text(tr(Str.VERIFIED_EVIDENCE_SOURCE)) }, modifier = Modifier.fillMaxWidth())
                if (statusMessage.isNotBlank()) Text(statusMessage, color = DangerRed, fontSize = 12.sp)
                Button(onClick = onCreateDraft, modifier = Modifier.fillMaxWidth()) {
                    Text(tr(Str.VALIDATE_DNA_SAVE_GATE_1))
                }
            }
        }
        items(items) { cp ->
            Column(
                modifier = Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(10.dp)).border(1.dp, pal.border, RoundedCornerShape(10.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Gate ${cp.currentGate}/4 · ${cp.titleAr} [${cp.status}]", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("${cp.hookAr} · (${cp.sourceProof})", color = pal.muted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onNextGate(cp) }) { Text(tr(Str.NEXT_GATE), fontSize = 11.sp) }
                    Button(onClick = { onToggleStatus(cp) }) {
                        Text(if (cp.status == "approved") tr(Str.APPROVED) else tr(Str.APPROVE), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
