package com.ahmedramadan.visuals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
 * The honest mini-CRM: the signed totals, the teardown queue, a form for a new prospect
 * and the 21-day pipeline with its ready-made follow-up messages.
 *
 * The tab is pure UI. Every write, every reload and every shared message is a callback the
 * screen owns, so the network calls and the session stay in one place.
 */
@Composable
internal fun CrmTab(
    pal: ArtPalette,
    language: AppLanguage,
    adminName: String,
    deals: List<CrmDealItem>,
    teardownRequests: List<TeardownReqItem>,
    draftCompany: String,
    draftPerson: String,
    draftEgp: String,
    onDraftCompany: (String) -> Unit,
    onDraftPerson: (String) -> Unit,
    onDraftEgp: (String) -> Unit,
    onSignOut: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onShare: (String) -> Unit,
    onAdvanceTeardown: (TeardownReqItem) -> Unit,
    onAddDeal: () -> Unit,
    onToggleSigned: (CrmDealItem) -> Unit,
    onAdvanceStage: (CrmDealItem) -> Unit
) {
    fun tr(key: Str, vararg args: Any?) = key.text(language, *args)

    val totals = crmTotals(deals)
    val stages = listOf("queued", "teardown_sent", "followup_day3", "followup_day7", "call_15m_booked", "proposal_sent", "signed", "paused")

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(tr(Str.MINI_CRM_AND_TEARDOWNS, adminName), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                TextButton(onClick = onSignOut) { Text(tr(Str.SIGN_OUT), color = DangerRed) }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard(pal, tr(Str.SIGNED_EGP), "${totals.signedEgp} EGP", Modifier.weight(1f))
                StatCard(pal, tr(Str.SIGNED_MRR), "$${totals.signedUsd}", Modifier.weight(1f))
            }
        }
        if (teardownRequests.isNotEmpty()) {
            item { Text(tr(Str.INBOUND_TEARDOWN_REQUESTS, teardownRequests.size), fontWeight = FontWeight.Bold, fontSize = 14.sp) }
            items(teardownRequests) { td ->
                Column(
                    modifier = Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(10.dp)).border(1.dp, pal.border, RoundedCornerShape(10.dp)).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("${td.senderName} · ${td.companyName} [${td.status.uppercase()}]", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("${td.url} · ${td.contact}", color = pal.muted, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onOpenUrl(td.url) }) { Text(tr(Str.OPEN_URL), fontSize = 11.sp) }
                        Button(onClick = { onAdvanceTeardown(td) }) { Text(tr(Str.NEXT_STATUS), fontSize = 11.sp) }
                    }
                }
            }
        }
        item {
            Column(
                modifier = Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(12.dp)).border(1.dp, pal.border, RoundedCornerShape(12.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(tr(Str.ADD_PROSPECT_TO_21_DAY_PIPELINE), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                OutlinedTextField(value = draftCompany, onValueChange = onDraftCompany, label = { Text(tr(Str.COMPANY_NAME)) }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = draftPerson, onValueChange = onDraftPerson, label = { Text(tr(Str.DECISION_MAKER)) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = draftEgp, onValueChange = onDraftEgp, label = { Text("EGP") }, modifier = Modifier.weight(0.7f))
                }
                Button(onClick = onAddDeal, modifier = Modifier.fillMaxWidth()) { Text(tr(Str.ADD_TO_CRM)) }
            }
        }
        items(deals) { d ->
            Column(
                modifier = Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(10.dp)).border(1.dp, if (d.isSigned) GreenOk else pal.border, RoundedCornerShape(10.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(d.companyName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${d.decisionMaker} · [${d.stage}]", color = pal.muted, fontSize = 11.sp)
                    }
                    Button(onClick = { onToggleSigned(d) }) {
                        Text(if (d.isSigned) tr(Str.SIGNED) else tr(Str.SIGN), fontSize = 11.sp)
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { onAdvanceStage(d) }) { Text(tr(Str.NEXT_STAGE), fontSize = 11.sp) }
                    OutlinedButton(onClick = {
                        onShare("أهلاً ${d.decisionMaker.ifBlank { "بك" }}، عملت تشريح سريع (دقيقتين) لحساب ${d.companyName}، وطلّعت فيه 3 أماكن ممكن يكون بيضيع فيها عميل، وحاجة تقدروا تعدّلوها النهارده من غير أي حد. مش عرض بيع، لو لقيته مفيد يسعدني أوريك الباقي في 15 دقيقة. أحمد · Artelligence")
                    }) { Text(tr(Str.SHARE_MSG_1), fontSize = 11.sp) }
                    OutlinedButton(onClick = {
                        onShare("${d.decisionMaker.ifBlank { "أهلاً بك" }}، لحقت تشوف الفيديو؟ النقطة التالتة (وقت الرد) هي اللي غالباً بتفرق أكتر في التعاقدات.")
                    }) { Text(tr(Str.DAY_3), fontSize = 11.sp) }
                    OutlinedButton(onClick = {
                        onShare("مش هزنّ عليك تاني، لو الموضوع بقى أولوية بعدين الفيديو عندك، وأنا موجود على الواتساب +20 150 165 6010. أحمد · Artelligence")
                    }) { Text(tr(Str.DAY_7), fontSize = 11.sp) }
                }
            }
        }
    }
}
