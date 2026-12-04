package com.ahmedramadan.visuals

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

// Direct Supabase calls that the app makes outside the shared data load.
// One client, one place to change headers or timeouts.

internal val supabaseHttp: OkHttpClient = OkHttpClient()

internal suspend fun notifyLead(kind: String, payload: JSONObject) {
    withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().put("kind", kind).put("payload", payload).toString()
            val req = Request.Builder()
                .url("$SUPABASE_URL/functions/v1/notify-lead")
                .post(body.toRequestBody("application/json".toMediaType()))
                .addHeader("apikey", SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $SUPABASE_ANON_KEY")
                .build()
            supabaseHttp.newCall(req).execute().close()
        } catch (_: Exception) {}
    }
}

internal suspend fun postAuditLog(
    token: String,
    adminId: String,
    adminName: String,
    action: String,
    targetType: String,
    targetId: String,
    details: JSONObject
) {
    withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().apply {
                put("admin_id", adminId)
                put("admin_name", adminName)
                put("action", action)
                put("target_type", targetType)
                put("target_id", targetId)
                put("details", details)
            }
            val req = Request.Builder()
                .url("$SUPABASE_URL/rest/v1/admin_audit_logs")
                .post(body.toString().toRequestBody("application/json".toMediaType()))
                .addHeader("apikey", SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .build()
            supabaseHttp.newCall(req).execute().close()
        } catch (_: Exception) {}
    }
}

private val JSON_MEDIA = "application/json".toMediaType()

// The write calls the admin screens make: same headers, same bodies, one place.
internal suspend fun restPost(path: String, token: String?, body: String) = restWrite("POST", path, token, body)

internal suspend fun restPatch(path: String, token: String?, body: String) = restWrite("PATCH", path, token, body)

internal suspend fun restDelete(path: String, token: String?) = restWrite("DELETE", path, token, null)

internal suspend fun restWrite(method: String, path: String, token: String?, body: String?) {
    withContext(Dispatchers.IO) {
        val builder = Request.Builder()
            .url("$SUPABASE_URL/rest/v1/$path")
            .addHeader("apikey", SUPABASE_ANON_KEY)
            .addHeader("Authorization", "Bearer ${token ?: SUPABASE_ANON_KEY}")
        when (method) {
            "POST" -> builder.post((body ?: "").toRequestBody(JSON_MEDIA))
            "PATCH" -> builder.patch((body ?: "").toRequestBody(JSON_MEDIA))
            "DELETE" -> builder.delete()
        }
        supabaseHttp.newCall(builder.build()).execute().close()
    }
}
