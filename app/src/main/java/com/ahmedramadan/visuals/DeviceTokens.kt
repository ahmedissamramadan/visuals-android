package com.ahmedramadan.visuals

import android.content.Context
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

/**
 * Keeps this device's FCM token on the server side (register-device function).
 * The token is also stored locally, so a token that arrives before sign-in is
 * sent as soon as a session exists.
 */
object DeviceTokens {
    private const val PREFS = "artelligence_push"
    private const val KEY = "fcm_token"
    private const val ENDPOINT = "$SUPABASE_URL/functions/v1/register-device"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun savePending(context: Context, token: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, token).apply()
    }

    fun pending(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY).apply()
    }

    /** Asks Firebase for the current token and registers it with the admin session. */
    fun registerCurrent(context: Context, accessToken: String) {
        val appContext = context.applicationContext
        try {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                val token = if (task.isSuccessful) task.result else null
                if (!token.isNullOrBlank()) {
                    savePending(appContext, token)
                    send(appContext, accessToken, token, register = true)
                }
            }
        } catch (_: Exception) {
        }
    }

    /** Removes the device from the server before the session is cleared. */
    fun unregister(context: Context, accessToken: String) {
        val token = pending(context) ?: return
        send(context, accessToken, token, register = false)
        clear(context)
    }

    private fun send(context: Context, accessToken: String, token: String, register: Boolean) {
        scope.launch {
            try {
                val body = JSONObject().put("token", token).toString()
                    .toRequestBody("application/json".toMediaType())
                val builder = Request.Builder()
                    .url(ENDPOINT)
                    .addHeader("apikey", SUPABASE_ANON_KEY)
                    .addHeader("Authorization", "Bearer $accessToken")
                if (register) builder.post(body) else builder.delete(body)
                supabaseHttp.newCall(builder.build()).execute().close()
            } catch (_: Exception) {
            }
        }
    }
}
