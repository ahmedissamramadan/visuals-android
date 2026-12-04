package com.ahmedramadan.visuals

import android.content.Context
import okhttp3.Request
import org.json.JSONArray
import java.io.File

// File-backed cache so the app still shows the last data it had when offline.
internal object DiskCache {
    private fun file(context: Context, key: String) =
        File(File(context.filesDir, "artelligence_cache").apply { mkdirs() }, "$key.json")

    fun write(context: Context, key: String, json: String) {
        try { file(context, key).writeText(json) } catch (_: Exception) {}
    }

    fun read(context: Context, key: String): String? = try {
        val f = file(context, key)
        if (f.exists() && f.length() > 0) f.readText() else null
    } catch (_: Exception) {
        null
    }
}

// Reads the Supabase tables the app shows, falling back to the last cached copy.
// Blocking on purpose: call it from Dispatchers.IO, the way loadAllData does.
internal class DataRepository(private val context: Context, private val token: String?) {

    var usedCache = false
        private set

    fun getJson(path: String, cacheKey: String): JSONArray {
        try {
            val req = Request.Builder()
                .url("$SUPABASE_URL/rest/v1/$path")
                .addHeader("apikey", SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer ${token ?: SUPABASE_ANON_KEY}")
                .build()
            supabaseHttp.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string() ?: "[]"
                    DiskCache.write(context, cacheKey, body)
                    return JSONArray(body)
                }
                return JSONArray()
            }
        } catch (e: Exception) {
            val cached = DiskCache.read(context, cacheKey)
            if (cached != null) {
                usedCache = true
                return JSONArray(cached)
            }
            if (usedCache) return JSONArray()
            throw e
        }
    }
}
