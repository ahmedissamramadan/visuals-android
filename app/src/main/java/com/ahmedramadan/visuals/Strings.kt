package com.ahmedramadan.visuals

/**
 * Every user-facing string, in one place and in both languages.
 *
 * Screens never hold literal Arabic or English text: they ask for a key and a
 * language. Entries that take values use %s, and both languages of an entry must
 * declare the same number of placeholders - StringsTest enforces that, along with
 * "no Latin letters in the Arabic form" and "no Arabic letters in the English one".
 */
internal enum class Str(val ar: String, val en: String) {

    // Settings
    SETTINGS_TITLE("الإعدادات", "Settings"),
    SETTINGS_LANGUAGE("اللغة", "Language"),
    SETTINGS_ARABIC("العربية", "Arabic"),
    SETTINGS_ENGLISH("الإنجليزية", "English"),
    SETTINGS_APPEARANCE("المظهر", "Appearance"),
    SETTINGS_THEME_SYSTEM("حسب النظام", "System"),
    SETTINGS_THEME_LIGHT("فاتح", "Light"),
    SETTINGS_THEME_DARK("غامق", "Dark"),
    SETTINGS_THEME_ACID("حمضي", "Acid"),
    SETTINGS_THEME_COBALT("كوبالت", "Cobalt"),
    SETTINGS_NOTIFICATIONS("الإشعارات", "Notifications"),
    SETTINGS_ALERTS_SWITCH("تنبيهات العملاء الجدد", "New client alerts"),
    SETTINGS_ALERTS_HINT("توصل حتى لو التطبيق مقفول.", "Arrives even when the app is closed."),
    SETTINGS_ALLOW_NOTIFICATIONS("السماح بالإشعارات من النظام", "Allow notifications in system settings"),
    SETTINGS_ACCOUNT("الحساب", "Account"),
    SETTINGS_DISPLAY_NAME("اسم العرض", "Display name"),
    SETTINGS_GUEST("غير مسجل", "Signed out"),
    SETTINGS_SIGN_OUT("تسجيل الخروج", "Sign out"),
    SETTINGS_MORE_OPTIONS("خيارات إضافية", "More options"),
    SETTINGS_CLOSE("إغلاق", "Close");

    /** The text of this entry in [language], with [args] filling its %s placeholders. */
    fun text(language: AppLanguage, vararg args: Any?): String {
        val template = if (language == AppLanguage.AR) ar else en
        return if (args.isEmpty()) template else String.format(template, *args)
    }
}
