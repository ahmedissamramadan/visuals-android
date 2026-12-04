package com.ahmedramadan.visuals

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsStringsTest {

    private fun fields(text: SettingsText): List<String> = listOf(
        text.title, text.languageSection, text.arabic, text.english,
        text.themeSection, text.themeSystem, text.themeLight, text.themeDark, text.themeAcid, text.themeCobalt,
        text.notificationsSection, text.notificationsSwitch, text.notificationsHint,
        text.allowNotifications, text.accountSection, text.displayName, text.guest,
        text.signOut, text.moreOptions, text.close
    )

    private fun hasArabic(value: String) = value.any { it.code in 0x0600..0x06FF }
    private fun hasLatin(value: String) = value.any { it in 'a'..'z' || it in 'A'..'Z' }

    @Test
    fun arabicLabelsCarryNoLatinLetters() {
        for (value in fields(SettingsStrings.of(AppLanguage.AR))) {
            assertTrue("empty label", value.isNotBlank())
            assertFalse("latin letters in: $value", hasLatin(value))
        }
    }

    @Test
    fun englishLabelsCarryNoArabicLetters() {
        for (value in fields(SettingsStrings.of(AppLanguage.EN))) {
            assertTrue("empty label", value.isNotBlank())
            assertFalse("arabic letters in: $value", hasArabic(value))
        }
    }

    @Test
    fun everyLabelExistsInBothLanguages() {
        val ar = fields(SettingsStrings.of(AppLanguage.AR))
        val en = fields(SettingsStrings.of(AppLanguage.EN))
        assertTrue(ar.size == en.size)
        assertTrue(ar.zip(en).none { (a, e) -> a == e })
    }
}
