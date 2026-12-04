package com.ahmedramadan.visuals

/**
 * The labels the settings screen shows, picked from the shared [Str] catalogue so
 * the screen never mixes languages and the wording stays unit tested.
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

    fun of(language: AppLanguage): SettingsText = SettingsText(
        title = Str.SETTINGS_TITLE.text(language),
        languageSection = Str.SETTINGS_LANGUAGE.text(language),
        arabic = Str.SETTINGS_ARABIC.text(language),
        english = Str.SETTINGS_ENGLISH.text(language),
        themeSection = Str.SETTINGS_APPEARANCE.text(language),
        themeSystem = Str.SETTINGS_THEME_SYSTEM.text(language),
        themeLight = Str.SETTINGS_THEME_LIGHT.text(language),
        themeDark = Str.SETTINGS_THEME_DARK.text(language),
        themeAcid = Str.SETTINGS_THEME_ACID.text(language),
        themeCobalt = Str.SETTINGS_THEME_COBALT.text(language),
        notificationsSection = Str.SETTINGS_NOTIFICATIONS.text(language),
        notificationsSwitch = Str.SETTINGS_ALERTS_SWITCH.text(language),
        notificationsHint = Str.SETTINGS_ALERTS_HINT.text(language),
        allowNotifications = Str.SETTINGS_ALLOW_NOTIFICATIONS.text(language),
        accountSection = Str.SETTINGS_ACCOUNT.text(language),
        displayName = Str.SETTINGS_DISPLAY_NAME.text(language),
        guest = Str.SETTINGS_GUEST.text(language),
        signOut = Str.SETTINGS_SIGN_OUT.text(language),
        moreOptions = Str.SETTINGS_MORE_OPTIONS.text(language),
        close = Str.SETTINGS_CLOSE.text(language)
    )
}
