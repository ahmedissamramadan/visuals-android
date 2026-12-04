package com.ahmedramadan.visuals

/**
 * Every label the settings screen shows, in both languages. Kept as plain data so
 * the screen never mixes languages and so the wording can be unit tested.
 */
internal data class SettingsText(
    val title: String,
    val languageSection: String,
    val arabic: String,
    val english: String,
    val themeSection: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val themeAcid: String,
    val themeCobalt: String,
    val notificationsSection: String,
    val notificationsSwitch: String,
    val notificationsHint: String,
    val allowNotifications: String,
    val accountSection: String,
    val displayName: String,
    val guest: String,
    val signOut: String,
    val moreOptions: String,
    val close: String
)

internal object SettingsStrings {

    private val ar = SettingsText(
        title = "الإعدادات",
        languageSection = "اللغة",
        arabic = "العربية",
        english = "الإنجليزية",
        themeSection = "المظهر",
        themeSystem = "حسب النظام",
        themeLight = "فاتح",
        themeDark = "غامق",
        themeAcid = "حمضي",
        themeCobalt = "كوبالت",
        notificationsSection = "الإشعارات",
        notificationsSwitch = "تنبيهات العملاء الجدد",
        notificationsHint = "توصل حتى لو التطبيق مقفول.",
        allowNotifications = "السماح بالإشعارات من النظام",
        accountSection = "الحساب",
        displayName = "اسم العرض",
        guest = "غير مسجل",
        signOut = "تسجيل الخروج",
        moreOptions = "خيارات إضافية",
        close = "إغلاق"
    )

    private val en = SettingsText(
        title = "Settings",
        languageSection = "Language",
        arabic = "Arabic",
        english = "English",
        themeSection = "Appearance",
        themeSystem = "System",
        themeLight = "Light",
        themeDark = "Dark",
        themeAcid = "Acid",
        themeCobalt = "Cobalt",
        notificationsSection = "Notifications",
        notificationsSwitch = "New client alerts",
        notificationsHint = "Arrives even when the app is closed.",
        allowNotifications = "Allow notifications in system settings",
        accountSection = "Account",
        displayName = "Display name",
        guest = "Signed out",
        signOut = "Sign out",
        moreOptions = "More options",
        close = "Close"
    )

    fun of(language: AppLanguage): SettingsText = if (language == AppLanguage.AR) ar else en
}
