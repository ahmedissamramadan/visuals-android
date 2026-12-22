package com.ahmedramadan.visuals

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

/** One live property the portal can open inside the app. */
internal data class PortalProperty(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val url: String,
    val group: PortalGroup
)

internal enum class PortalGroup { MUSEUM, HUB, BOARD }

internal const val PORTAL_BOARD_ID = "board"
internal const val PORTAL_BOARD_LIVE_URL = "https://github.com/ahmedissamramadan/ahmed-os/blob/main/STATUS.md"

/**
 * The properties themselves: their names and the addresses checked live before this
 * shipped. Only the active language is ever shown, so the Arabic list carries no English
 * and the English list carries no Arabic.
 */
internal val portalProperties: List<PortalProperty> = listOf(
    PortalProperty(
        "museum",
        "المتحف البصري",
        "Visual museum",
        "الأرشيف الكامل والأيقونات",
        "The full archive and the icons",
        "https://ahmedissamramadan.github.io/archive/",
        PortalGroup.MUSEUM
    ),
    PortalProperty(
        "nafees",
        "نفيس",
        "NAFIS",
        "لوك بوك العلامة",
        "The brand lookbook",
        "https://ahmedissamramadan.github.io/collection/nafees",
        PortalGroup.MUSEUM
    ),
    PortalProperty(
        "identities",
        "أرشيف الهويات",
        "Brand and product archive",
        "هويات ومنتجات",
        "Identities and products",
        "https://ahmedissamramadan.github.io/collection/brand-identities",
        PortalGroup.MUSEUM
    ),
    PortalProperty(
        "artelligence",
        "آرتيليجنس",
        "Artelligence",
        "مجموعة العلامة",
        "The brand collection",
        "https://ahmedissamramadan.github.io/collection/artelligence",
        PortalGroup.MUSEUM
    ),
    PortalProperty(
        "human-machine",
        "الإنسان والآلة",
        "Human and machine",
        "أعمال مشتركة",
        "Works made together",
        "https://ahmedissamramadan.github.io/collection/human-machine",
        PortalGroup.MUSEUM
    ),
    PortalProperty(
        "photography",
        "فوتوغرافيا",
        "Photography",
        "الصور المختارة",
        "The selected frames",
        "https://ahmedissamramadan.github.io/collection/photography",
        PortalGroup.MUSEUM
    ),
    PortalProperty(
        "khem",
        "خِم",
        "KHEM",
        "المجموعة الكاملة",
        "The full collection",
        "https://ahmedissamramadan.github.io/collection/khem",
        PortalGroup.MUSEUM
    ),
    PortalProperty(
        "hub",
        "هَب آرتيليجنس",
        "Artelligence hub",
        "كل حاجة في مكان واحد",
        "Everything in one place",
        "https://ahmedissamramadan.github.io/artelligence/hub/",
        PortalGroup.HUB
    ),
    PortalProperty(
        "deck",
        "العرض التفاعلي",
        "The interactive deck",
        "منظومة الشغل الذكي",
        "The smart-work system",
        "https://ahmedissamramadan.github.io/artelligence/hub/deck/",
        PortalGroup.HUB
    ),
    PortalProperty(
        PORTAL_BOARD_ID,
        "لوحة الحالة",
        "Status board",
        "المشاريع والقرارات وآخر لمسة",
        "Projects, decisions and the last touch",
        "",
        PortalGroup.BOARD
    )
)

/**
 * The portal: the live properties as cards in the app's own language, and an in-app
 * reader for each one. The reader keeps a back button, a loading state and an error
 * state that names what went wrong instead of showing a blank page.
 */
@Composable
internal fun PortalTab(
    pal: ArtPalette,
    language: AppLanguage,
    initialPropertyId: String? = null,
    onOpenExternal: (String) -> Unit
) {
    var openId by rememberSaveable { mutableStateOf(initialPropertyId) }
    val open = portalProperties.firstOrNull { it.id == openId }
    if (open == null) {
        PortalList(pal = pal, language = language, onOpen = { openId = it.id })
    } else if (open.id == PORTAL_BOARD_ID) {
        PortalBoard(pal = pal, language = language, onClose = { openId = null }, onOpenExternal = onOpenExternal)
    } else {
        PortalPage(property = open, pal = pal, language = language, onClose = { openId = null }, onOpenExternal = onOpenExternal)
    }
}

@Composable
private fun PortalList(
    pal: ArtPalette,
    language: AppLanguage,
    onOpen: (PortalProperty) -> Unit
) {
    fun tr(key: Str, vararg args: Any?) = key.text(language, *args)
    val isArabic = language == AppLanguage.AR

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tr(Str.PORTAL_SECTION), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(tr(Str.PORTAL_INTRO), color = pal.muted, fontSize = 12.sp)
            }
        }
        PortalGroup.entries.forEach { group ->
            item {
                Text(
                    when (group) {
                        PortalGroup.MUSEUM -> tr(Str.PORTAL_GROUP_MUSEUM)
                        PortalGroup.HUB -> tr(Str.PORTAL_GROUP_HUB)
                        PortalGroup.BOARD -> tr(Str.PORTAL_GROUP_BOARD)
                    },
                    color = pal.muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(portalProperties.count { it.group == group }) { index ->
                val property = portalProperties.filter { it.group == group }[index]
                PortalCard(property = property, pal = pal, isArabic = isArabic, onClick = { onOpen(property) })
            }
        }
    }
}

@Composable
private fun PortalCard(
    property: PortalProperty,
    pal: ArtPalette,
    isArabic: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(pal.surface, RoundedCornerShape(16.dp))
            .border(1.dp, pal.border, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
            Text(
                if (isArabic) property.titleAr else property.titleEn,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Text(
                if (isArabic) property.subtitleAr else property.subtitleEn,
                color = pal.muted,
                fontSize = 12.sp
            )
        }
        Text(if (isArabic) "‹" else "›", color = pal.accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PortalViewerHeader(
    title: String,
    pal: ArtPalette,
    language: AppLanguage,
    onBack: () -> Unit,
    onReload: (() -> Unit)?
) {
    fun tr(key: Str, vararg args: Any?) = key.text(language, *args)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onBack) { Text(tr(Str.PORTAL_BACK), color = pal.text, fontSize = 13.sp) }
        Text(title, color = pal.text, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
        if (onReload != null) {
            TextButton(onClick = onReload) { Text(tr(Str.PORTAL_RELOAD), color = pal.muted, fontSize = 12.sp) }
        }
    }
}

/** The in-app reader for one live page: loading, the page itself, or a named failure. */
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PortalPage(
    property: PortalProperty,
    pal: ArtPalette,
    language: AppLanguage,
    onClose: () -> Unit,
    onOpenExternal: (String) -> Unit
) {
    fun tr(key: Str, vararg args: Any?) = key.text(language, *args)
    val holder = remember { arrayOfNulls<WebView>(1) }
    var loading by remember { mutableStateOf(true) }
    var failure by remember { mutableStateOf<String?>(null) }

    fun retry() {
        failure = null
        loading = true
        val view = holder[0]
        if (view == null) return
        view.reload()
    }

    BackHandler {
        val view = holder[0]
        if (view != null && view.canGoBack()) view.goBack() else onClose()
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        PortalViewerHeader(
            title = if (language == AppLanguage.AR) property.titleAr else property.titleEn,
            pal = pal,
            language = language,
            onBack = onClose,
            onReload = { retry() }
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(pal.surface)
                .border(1.dp, pal.border, RoundedCornerShape(14.dp))
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        setBackgroundColor(pal.bg.toArgb())
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                loading = true
                                failure = null
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                loading = false
                            }

                            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                                if (request == null || !request.isForMainFrame) return
                                failure = portalErrorText(error?.errorCode ?: -1, language)
                                loading = false
                            }

                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                val uri = request?.url ?: return false
                                val scheme = uri.scheme ?: return false
                                if (scheme == "http" || scheme == "https") return false
                                onOpenExternal(uri.toString())
                                return true
                            }
                        }
                        holder[0] = this
                        loadUrl(property.url)
                    }
                }
            )
            if (loading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = pal.accent, modifier = Modifier.size(28.dp))
                    Text(tr(Str.PORTAL_OPENING), color = pal.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
                }
            }
            val reason = failure
            if (reason != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(pal.bg)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(reason, color = pal.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        tr(Str.PORTAL_HINT_OFFLINE),
                        color = pal.muted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 8.dp, bottom = 14.dp)
                    )
                    Button(onClick = { retry() }, modifier = Modifier.fillMaxWidth()) { Text(tr(Str.PORTAL_RETRY)) }
                    OutlinedButton(
                        onClick = { onOpenExternal(property.url) },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) { Text(tr(Str.PORTAL_OPEN_IN_BROWSER)) }
                }
            }
        }
    }
}

/** The status board: a snapshot bundled with the app, read in place, with the live file one tap away. */
@Composable
private fun PortalBoard(
    pal: ArtPalette,
    language: AppLanguage,
    onClose: () -> Unit,
    onOpenExternal: (String) -> Unit
) {
    fun tr(key: Str, vararg args: Any?) = key.text(language, *args)
    val context = LocalContext.current
    val html = remember(pal, language) {
        try {
            val markdown = context.assets.open("status_board.md").bufferedReader().use { it.readText() }
            portalBoardHtml(markdown, pal, rtl = true)
        } catch (_: Exception) {
            null
        }
    }

    BackHandler { onClose() }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        PortalViewerHeader(
            title = tr(Str.PORTAL_BOARD_TITLE),
            pal = pal,
            language = language,
            onBack = onClose,
            onReload = null
        )
        OutlinedButton(
            onClick = { onOpenExternal(PORTAL_BOARD_LIVE_URL) },
            modifier = Modifier.fillMaxWidth()
        ) { Text(tr(Str.PORTAL_BOARD_LIVE), fontSize = 12.sp) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(pal.bg)
                .border(1.dp, pal.border, RoundedCornerShape(14.dp))
        ) {
            if (html == null) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(tr(Str.PORTAL_ERR_MISSING), color = pal.text, fontSize = 14.sp)
                    Button(
                        onClick = { onOpenExternal(PORTAL_BOARD_LIVE_URL) },
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                    ) { Text(tr(Str.PORTAL_BOARD_LIVE)) }
                }
            } else {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            setBackgroundColor(pal.bg.toArgb())
                            settings.javaScriptEnabled = false
                            loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
                        }
                    }
                )
            }
        }
    }
}

/** Names what actually went wrong, so the reader is never just a blank frame. */
internal fun portalErrorText(code: Int, language: AppLanguage): String = when (code) {
    WebViewClient.ERROR_HOST_LOOKUP, WebViewClient.ERROR_CONNECT -> Str.PORTAL_ERR_OFFLINE.text(language)
    WebViewClient.ERROR_TIMEOUT, WebViewClient.ERROR_IO -> Str.PORTAL_ERR_TIMEOUT.text(language)
    else -> Str.PORTAL_ERR_GENERIC.text(language, code)
}

/** Wraps the board's markdown in the app's own colours so it reads like the rest of the app. */
internal fun portalBoardHtml(markdown: String, pal: ArtPalette, rtl: Boolean): String {
    fun hex(color: Color) = String.format("#%06X", 0xFFFFFF and color.toArgb())
    val dir = if (rtl) "rtl" else "ltr"
    val align = if (rtl) "right" else "left"
    val bg = hex(pal.bg)
    val surface = hex(pal.surface)
    val card = hex(pal.card)
    val border = hex(pal.border)
    val text = hex(pal.text)
    val muted = hex(pal.muted)
    val accent = hex(pal.accent)
    val body = PortalMarkdown.toHtml(markdown)
    return "<!doctype html><html dir=\"$dir\"><head><meta charset=\"utf-8\">" +
        "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">" +
        "<style>" +
        "body{margin:0;padding:14px;background:$bg;color:$text;font-family:sans-serif;font-size:15px;line-height:1.75;direction:$dir;text-align:$align}" +
        "h1{font-size:20px;margin:0 0 10px}" +
        "h2{font-size:17px;margin:20px 0 8px;padding-bottom:6px;border-bottom:1px solid $border}" +
        "h3{font-size:15px;margin:14px 0 6px}" +
        "table{border-collapse:collapse;width:100%;margin:8px 0;font-size:13px}" +
        "th,td{border:1px solid $border;padding:7px;text-align:$align;vertical-align:top}" +
        "th{background:$card}" +
        "blockquote{margin:0 0 14px;padding:10px 12px;background:$card;border:1px solid $border;border-radius:10px;color:$muted;font-size:13px}" +
        "ul{margin:6px 0;padding-inline-start:20px}" +
        "li{margin:6px 0}" +
        "code{background:$surface;padding:1px 4px;border-radius:4px;font-size:12px}" +
        "hr{border:0;border-top:1px solid $border;margin:16px 0}" +
        "a{color:$accent}" +
        "</style></head><body>$body</body></html>"
}
