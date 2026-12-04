package com.ahmedramadan.visuals

import android.content.Context

enum class AppLanguage { AR, EN }

enum class ThemeMode { SYSTEM, LIGHT, DARK, ACID, COBALT }

/** User choices that must survive a restart: language, theme and the notification switch. */
object SettingsStore {
    private const val PREFS = "artelligence_settings"
    private const val KEY_LANG = "language"
    private const val KEY_THEME = "theme_mode"
    private const val KEY_NOTIF = "notifications_enabled"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun language(context: Context): AppLanguage =
        if (prefs(context).getString(KEY_LANG, "ar") == "en") AppLanguage.EN else AppLanguage.AR

    fun setLanguage(context: Context, value: AppLanguage) {
        prefs(context).edit().putString(KEY_LANG, if (value == AppLanguage.EN) "en" else "ar").apply()
    }

    fun themeMode(context: Context): ThemeMode = when (prefs(context).getString(KEY_THEME, "system")) {
        "light" -> ThemeMode.LIGHT
        "dark" -> ThemeMode.DARK
        "acid" -> ThemeMode.ACID
        "cobalt" -> ThemeMode.COBALT
        else -> ThemeMode.SYSTEM
    }

    fun setThemeMode(context: Context, value: ThemeMode) {
        val raw = when (value) {
            ThemeMode.LIGHT -> "light"
            ThemeMode.DARK -> "dark"
            ThemeMode.SYSTEM -> "system"
            ThemeMode.ACID -> "acid"
            ThemeMode.COBALT -> "cobalt"
        }
        prefs(context).edit().putString(KEY_THEME, raw).apply()
    }

    fun notificationsEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_NOTIF, true)

    fun setNotificationsEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_NOTIF, value).apply()
    }
}
