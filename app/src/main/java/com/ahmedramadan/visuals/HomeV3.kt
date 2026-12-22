package com.ahmedramadan.visuals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

internal const val HOME_STATE_URL = "https://ahmedissamramadan.github.io/artelligence-portal/state/state.json"
internal const val HOME_BOARD_URL = "https://github.com/ahmedissamramadan/ahmed-os/blob/main/STATUS.md"

private val WaitingAmber = Color(0xFFF59E0B)

/**
 * Home v3: one door. A command box that hands the sentence to the agent layer, the real
 * state under it, and one door down to the portal and the rest of the app. The old home
 * blocks are still here, folded under "about the platform", so nothing was removed.
 */
@Composable
internal fun HomeV3(
    pal: ArtPalette,
    language: AppLanguage,
    showcaseMode: Boolean,
    calmMode: Boolean,
    briefDate: String,
    briefItems: List<Triple<String, String, String>>,
    showMorningBrief: Boolean,
    portalTabIndex: Int,
    debugState: String?,
    onOpenSettings: () -> Unit,
    onGoTab: (Int) -> Unit
) {
    val isAr = language == AppLanguage.AR
    fun s(key: Str) = key.text(language)

    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("artelligence_prefs", android.content.Context.MODE_PRIVATE) }
    var rawState by remember { mutableStateOf(prefs.getString("home_state_cache", null)) }
    var stateLoading by remember { mutableStateOf(true) }
    var stateFailed by remember { mutableStateOf(false) }
    var refreshTick by remember { mutableStateOf(0) }
    var showAbout by remember { mutableStateOf(false) }
    var command by rememberSaveable { mutableStateOf("") }
    var commandHint by remember { mutableStateOf("") }
    var hintIsProblem by remember { mutableStateOf(false) }

    val today = remember {
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
    }
    val state = remember(rawState, isAr, today) { parseHomeState(rawState, isAr, today) }

    LaunchedEffect(refreshTick, debugState) {
        when (debugState) {
            // CI photographs both ends of this block: nothing recorded, and a real load.
            "empty" -> {
                rawState = "{\"running\":[],\"waiting\":[],\"done_today\":[]}"
                stateFailed = false
                stateLoading = false
                return@LaunchedEffect
            }
            "error" -> {
                rawState = null
                stateFailed = true
                stateLoading = false
                return@LaunchedEffect
            }
        }
        stateLoading = true
        val fresh = withContext(Dispatchers.IO) { runCatching { fetchHomeState() }.getOrNull() }
        if (fresh != null) {
            rawState = fresh
            stateFailed = false
            prefs.edit().putString("home_state_cache", fresh).apply()
        } else {
            stateFailed = true
        }
        stateLoading = false
    }

    val gap = if (calmMode) 18.dp else 12.dp
    val cardPad = if (calmMode) 20.dp else 14.dp

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(gap),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = HEADSHOT_URL,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(44.dp).clip(CircleShape)
                    )
                    Column {
                        Text(s(Str.WELCOME_AHMED), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = pal.text)
                        Text("Artelligence", color = pal.muted, fontSize = 11.sp)
                    }
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_art_settings),
                        contentDescription = s(Str.SETTINGS_TITLE),
                        tint = pal.muted
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .background(pal.surface, RoundedCornerShape(20.dp))
                    .border(1.dp, pal.border, RoundedCornerShape(20.dp))
                    .padding(cardPad),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(s(Str.HOME_COMMAND_TITLE), fontSize = 13.sp, color = pal.muted)
                OutlinedTextField(
                    value = command,
                    onValueChange = { command = it; commandHint = "" },
                    placeholder = { Text(s(Str.HOME_COMMAND_PLACEHOLDER), fontSize = 14.sp) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 84.dp),
                    shape = RoundedCornerShape(14.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            val sentence = command.trim()
                            if (sentence.isEmpty()) {
                                commandHint = s(Str.HOME_COMMAND_EMPTY)
                                hintIsProblem = true
                            } else {
                                val opened = AgentDoor.open(context, sentence)
                                commandHint = if (opened) s(Str.HOME_COMMAND_OPENED) else s(Str.HOME_COMMAND_COPIED)
                                hintIsProblem = false
                                command = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(s(Str.HOME_COMMAND_SEND), fontSize = 14.sp) }
                    if (command.isNotEmpty()) {
                        TextButton(onClick = { command = ""; commandHint = "" }) {
                            Text(s(Str.HOME_COMMAND_CLEAR), fontSize = 13.sp, color = pal.muted)
                        }
                    }
                }
                if (commandHint.isNotEmpty()) {
                    Text(
                        commandHint,
                        fontSize = 11.sp,
                        color = if (hintIsProblem) WaitingAmber else pal.muted
                    )
                }
            }
        }

        item {
            StateCard(
                pal = pal,
                language = language,
                state = state,
                loading = stateLoading,
                failed = stateFailed,
                onRefresh = { refreshTick = refreshTick + 1 },
                onOpenBoard = { AppActions.openUrl(context, HOME_BOARD_URL) },
                cardPad = cardPad
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(s(Str.HOME_DOORS), fontSize = 12.sp, color = pal.muted)
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .background(pal.surface, RoundedCornerShape(18.dp))
                        .border(1.dp, pal.border, RoundedCornerShape(18.dp))
                        .clickable { onGoTab(portalTabIndex) }
                        .padding(cardPad),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(s(Str.PORTAL_SECTION), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = pal.text)
                        Text(s(Str.HOME_PORTAL_DOOR_SUB), fontSize = 12.sp, color = pal.muted)
                    }
                    Text("\u203A", fontSize = 22.sp, color = pal.muted)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val doors = if (showcaseMode) {
                        listOf(1 to Str.SOLUTIONS, 2 to Str.PROOF, 3 to Str.MIND, 4 to Str.LAB)
                    } else {
                        listOf(1 to Str.MY_OS, 2 to Str.MIND_2)
                    }
                    doors.forEach { (index, title) ->
                        Text(
                            title.text(language),
                            fontSize = 12.sp,
                            color = pal.text,
                            modifier = Modifier
                                .background(pal.surface, RoundedCornerShape(12.dp))
                                .border(1.dp, pal.border, RoundedCornerShape(12.dp))
                                .clickable { onGoTab(index) }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        if (showMorningBrief && briefItems.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .background(pal.surface, RoundedCornerShape(18.dp))
                        .border(1.dp, pal.border, RoundedCornerShape(18.dp))
                        .padding(cardPad),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(s(Str.MORNING_BRIEF), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = pal.text)
                        if (briefDate.isNotEmpty()) Text(briefDate, color = pal.muted, fontSize = 11.sp)
                    }
                    briefItems.take(3).forEach { (title, category, url) ->
                        Column(
                            modifier = Modifier.fillMaxWidth()
                                .clickable { AppActions.openUrl(context, url) }
                                .padding(vertical = 3.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = pal.text)
                            Text(category, color = pal.muted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { showAbout = !showAbout }.padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(s(Str.HOME_ABOUT_TOGGLE), fontSize = 13.sp, color = pal.muted)
                Text(
                    if (showAbout) s(Str.HOME_ABOUT_HIDE) else s(Str.HOME_ABOUT_SHOW),
                    fontSize = 12.sp,
                    color = pal.muted
                )
            }
        }

        if (showAbout) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .background(pal.surface, RoundedCornerShape(14.dp))
                        .border(1.dp, pal.border, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(s(Str.WHAT_WE_NEVER_DO), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = pal.text)
                    Text(s(Str.ZERO_FABRICATED_ROI_OR_UNVERIFIED_CLIENT_C), color = pal.muted, fontSize = 12.sp)
                    Text(s(Str.ZERO_BLOATED_AI_TOOL_STACKS_YOUR_TEAM_DOES), color = pal.muted, fontSize = 12.sp)
                    Text(s(Str.ZERO_LONG_RETAINERS_BEFORE_PROVING_30_DAY), color = pal.muted, fontSize = 12.sp)
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .background(pal.surface, RoundedCornerShape(14.dp))
                        .border(1.dp, pal.border, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(s(Str.WHO_BUILT_THIS_PLATFORM), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = pal.text)
                    Text(s(Str.LL_B_ZAGAZIG_UNIVERSITY_2022_NEVER_PRACTIC), color = pal.muted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun StateCard(
    pal: ArtPalette,
    language: AppLanguage,
    state: HomeState?,
    loading: Boolean,
    failed: Boolean,
    onRefresh: () -> Unit,
    onOpenBoard: () -> Unit,
    cardPad: androidx.compose.ui.unit.Dp
) {
    fun s(key: Str) = key.text(language)
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(pal.surface, RoundedCornerShape(20.dp))
            .border(1.dp, pal.border, RoundedCornerShape(20.dp))
            .padding(cardPad),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(s(Str.HOME_STATE_TITLE), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = pal.text)

        if (failed) {
            Text(s(Str.HOME_STATE_OFFLINE), fontSize = 11.sp, color = pal.muted)
        }

        val current = state
        when {
            current == null -> Text(
                if (loading) s(Str.HOME_STATE_LOADING) else s(Str.HOME_STATE_EMPTY),
                fontSize = 12.sp,
                color = pal.muted
            )
            current.isEmpty -> Text(s(Str.HOME_STATE_EMPTY), fontSize = 12.sp, color = pal.muted)
            else -> {
                StateGroup(pal, s(Str.HOME_STATE_RUNNING), current.running, pal.accent)
                StateGroup(pal, s(Str.HOME_STATE_WAITING), current.waiting, WaitingAmber)
                StateGroup(
                    pal,
                    if (current.doneIsToday) s(Str.HOME_STATE_DONE_TODAY) else s(Str.HOME_STATE_DONE_LAST),
                    current.done,
                    GreenOk
                )
                if (current.updatedLabel.isNotEmpty()) {
                    Text(Str.HOME_STATE_UPDATED.text(language, current.updatedLabel), fontSize = 11.sp, color = pal.muted)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onRefresh, contentPadding = PaddingValues(0.dp)) {
                Text(s(Str.RETRY), fontSize = 11.sp, color = pal.muted)
            }
            TextButton(onClick = onOpenBoard, contentPadding = PaddingValues(0.dp)) {
                Text(s(Str.HOME_OPEN_BOARD), fontSize = 11.sp, color = pal.muted)
            }
        }
    }
}

@Composable
private fun StateGroup(pal: ArtPalette, heading: String, lines: List<HomeStateLine>, dot: Color) {
    if (lines.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(heading, fontSize = 11.sp, color = pal.muted)
        lines.forEach { line ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                Text("\u25CF", fontSize = 7.sp, color = dot, modifier = Modifier.padding(top = 4.dp))
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    if (line.title.isNotEmpty()) {
                        Text(line.title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = pal.text)
                    }
                    if (line.detail.isNotEmpty()) {
                        Text(line.detail, fontSize = 11.sp, color = pal.muted)
                    }
                }
            }
        }
    }
}

/** One blocking HTTP read of the published state file. No key, no login, no cache header games. */
private fun fetchHomeState(): String? {
    val client = OkHttpClient()
    val request = Request.Builder().url(HOME_STATE_URL).build()
    return client.newCall(request).execute().use { response ->
        if (response.isSuccessful) response.body?.string() else null
    }
}
