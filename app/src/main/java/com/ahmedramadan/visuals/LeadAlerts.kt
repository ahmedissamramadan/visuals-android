package com.ahmedramadan.visuals

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Background check for new leads. Uses the stored refresh token to read the
 * admin-only tables (they are RLS-protected, so the anon key sees nothing),
 * then posts a local notification when something new arrived.
 */
object LeadAlerts {
    const val CHANNEL_ID = "artelligence_leads"
    private const val WORK_NAME = "artelligence_lead_check"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "Artelligence leads",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "New teardown requests and inquiries" }
            )
        }
    }

    fun schedule(context: Context) {
        try {
            val request = PeriodicWorkRequestBuilder<LeadCheckWorker>(15, TimeUnit.MINUTES)
                .setConstraints(
                    Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
                )
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        } catch (_: Exception) {
        }
    }

    fun cancel(context: Context) {
        try {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.cancel(1001)
        } catch (_: Exception) {
        }
    }

    fun notify(context: Context, title: String, body: String) {
        if (!SettingsStore.notificationsEnabled(context)) return
        try {
            ensureChannel(context)
            val open = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val notification = Notification.Builder(context, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(body)
                .setSmallIcon(R.drawable.ic_artelligence_symbol)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(1001, notification)
        } catch (_: Exception) {
        }
    }
}

class LeadCheckWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        val refreshToken = SessionStore.readRefreshToken(context) ?: return Result.success()
        val token = accessToken(refreshToken) ?: return Result.success()

        val prefs = context.getSharedPreferences("artelligence_alerts", Context.MODE_PRIVATE)
        val newInquiries = countNew(token, "inquiries", prefs, "last_inquiry")
        val newTeardowns = countNew(token, "teardown_requests", prefs, "last_teardown")

        if (newInquiries + newTeardowns > 0) {
            LeadAlerts.notify(context, "Artelligence · new leads", LeadRules.summary(newTeardowns, newInquiries))
        }
        return Result.success()
    }

    private fun accessToken(refreshToken: String): String? = try {
        val payload = JSONObject().put("refresh_token", refreshToken).toString()
        val request = Request.Builder()
            .url("$SUPABASE_URL/auth/v1/token?grant_type=refresh_token")
            .post(payload.toRequestBody("application/json".toMediaType()))
            .addHeader("apikey", SUPABASE_ANON_KEY)
            .build()
        OkHttpClient().newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                null
            } else {
                JSONObject(response.body?.string() ?: "{}").optString("access_token", "").ifBlank { null }
            }
        }
    } catch (_: Exception) {
        null
    }

    private fun countNew(
        token: String,
        table: String,
        prefs: SharedPreferences,
        key: String
    ): Int {
        return try {
            val request = Request.Builder()
                .url("$SUPABASE_URL/rest/v1/$table?select=created_at&order=created_at.desc&limit=25")
                .addHeader("apikey", SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .build()
            OkHttpClient().newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    0
                } else {
                    val rows = JSONArray(response.body?.string() ?: "[]")
                    if (rows.length() == 0) {
                        0
                    } else {
                        val stamps = (0 until rows.length()).map { rows.getJSONObject(it).optString("created_at", "") }
                        val count = LeadRules.countNewerThan(stamps, prefs.getString(key, null))
                        val newest = LeadRules.newest(stamps)
                        if (newest != null) prefs.edit().putString(key, newest).apply()
                        count
                    }
                }
            }
        } catch (_: Exception) {
            0
        }
    }
}
