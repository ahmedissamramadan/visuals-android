package com.ahmedramadan.visuals

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import org.json.JSONObject

/**
 * The state block on home: three short lists read from one public JSON file that a
 * GitHub Action keeps on Pages. Nothing here talks to Supabase, and nothing here
 * needs a login: the file is a plain static address that cannot be paused.
 *
 * Every line carries both languages, so the block never mixes Arabic into the
 * English screen or the other way round.
 */
internal data class HomeStateLine(val title: String, val detail: String)

internal data class HomeState(
    val updatedLabel: String = "",
    val running: List<HomeStateLine> = emptyList(),
    val waiting: List<HomeStateLine> = emptyList(),
    val done: List<HomeStateLine> = emptyList(),
    val doneIsToday: Boolean = true
) {
    val isEmpty: Boolean get() = running.isEmpty() && waiting.isEmpty() && done.isEmpty()
}

/** Reads one of the bilingual fields, falling back to the other language if it is empty. */
private fun pickLine(source: JSONObject, field: String, isArabic: Boolean): String {
    val arabic = source.optString(field + "_ar", "").trim()
    val english = source.optString(field + "_en", "").trim()
    return if (isArabic) arabic.ifEmpty { english } else english.ifEmpty { arabic }
}

/**
 * Turns the published JSON into the block's content. Returns null when the text is
 * not JSON at all, so the screen can tell "nothing recorded" apart from "did not load".
 * [today] is yyyy-MM-dd in the phone's own day; when the file is from an earlier day
 * the done list is labelled as the last update instead of today.
 */
internal fun parseHomeState(raw: String?, isArabic: Boolean, today: String = ""): HomeState? {
    if (raw.isNullOrBlank()) return null
    return try {
        val root = JSONObject(raw)
        fun lines(key: String): List<HomeStateLine> {
            val array = root.optJSONArray(key) ?: return emptyList()
            val out = mutableListOf<HomeStateLine>()
            for (index in 0 until array.length()) {
                val row = array.optJSONObject(index) ?: continue
                val title = pickLine(row, "title", isArabic)
                val detail = pickLine(row, "detail", isArabic)
                if (title.isNotEmpty() || detail.isNotEmpty()) out.add(HomeStateLine(title, detail))
            }
            return out
        }
        val date = root.optString("date", "")
        HomeState(
            updatedLabel = pickLine(root, "updated_label", isArabic),
            running = lines("running"),
            waiting = lines("waiting"),
            done = lines("done_today"),
            doneIsToday = today.isEmpty() || date.isEmpty() || date == today
        )
    } catch (_: Exception) {
        null
    }
}

/**
 * The command box does not run anything itself: it hands the sentence to the agent
 * layer, which already exists, in the Telegram chat that is already his. The draft is
 * prefilled, so nothing is sent from inside the app and no key lives in the app.
 */
internal object AgentDoor {

    const val HANDLE = "instinct_telegram_bot"

    /** Percent-encodes a value for a URL query. Kept pure so a unit test can pin it down. */
    internal fun encode(value: String): String {
        val out = StringBuilder()
        for (byte in value.toByteArray(Charsets.UTF_8)) {
            val code = byte.toInt() and 0xFF
            val char = code.toChar()
            val safe = (char in 'A'..'Z') || (char in 'a'..'z') || (char in '0'..'9') ||
                char == '-' || char == '_' || char == '.' || char == '~'
            if (safe) out.append(char) else out.append('%').append(String.format("%02X", code))
        }
        return out.toString()
    }

    fun draftUrl(text: String): String = "https://t.me/$HANDLE?text=" + encode(text)

    fun copy(context: Context, text: String) {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Artelligence", text))
        } catch (_: Exception) {}
    }

    /**
     * Opens Telegram with the sentence ready to send. Returns true when a Telegram app
     * or browser took the link, false when nothing could open it and the text was only
     * copied, so the screen can say which of the two actually happened.
     */
    fun open(context: Context, text: String): Boolean {
        val opened = try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(draftUrl(text))))
            true
        } catch (_: Exception) {
            false
        }
        if (!opened) {
            copy(context, text)
            AppActions.openUrl(context, "https://t.me/$HANDLE")
        }
        return opened
    }
}
