package com.ahmedramadan.visuals

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StringsTest {

    // Brand names and technical formats the Arabic copy keeps on purpose.
    private val allowedLatinNames = listOf("Artelligence", "WASL", "WebP")

    // %s is a placeholder, not a word: drop it before checking which letters a label uses.
    private fun wordsOnly(value: String) = value.replace(Regex("%[sd]"), "")
    private fun hasArabic(value: String) = wordsOnly(value).any { it.code in 0x0600..0x06FF }
    private fun hasLatin(value: String) = wordsOnly(value).any { it in 'a'..'z' || it in 'A'..'Z' }
    private fun placeholders(value: String) = Regex("%[sd]").findAll(value).count()

    @Test
    fun everyEntryExistsInBothLanguages() {
        for (key in Str.entries) {
            assertTrue("${key.name} has no Arabic text", key.ar.isNotBlank())
            assertTrue("${key.name} has no English text", key.en.isNotBlank())
            assertNotEquals("${key.name} is identical in both languages", key.ar, key.en)
        }
    }

    @Test
    fun arabicTextCarriesNoLatinLetters() {
        for (key in Str.entries) {
            val withoutBrands = allowedLatinNames.fold(wordsOnly(key.ar)) { acc, brand -> acc.replace(brand, "") }
            assertFalse("latin letters in ${key.name}: ${key.ar}", hasLatin(withoutBrands))
        }
    }

    @Test
    fun onlyTheAllowedNamesKeepLatinLetters() {
        for (key in Str.entries) {
            val latinWords = Regex("[A-Za-z][A-Za-z0-9]*").findAll(wordsOnly(key.ar)).map { it.value }.toList()
            assertTrue("unexpected latin word in ${key.name}: $latinWords", latinWords.all { it in allowedLatinNames })
        }
    }

    @Test
    fun englishTextCarriesNoArabicLetters() {
        for (key in Str.entries) {
            assertFalse("arabic letters in ${key.name}: ${key.en}", hasArabic(key.en))
        }
    }

    @Test
    fun bothLanguagesDeclareTheSamePlaceholders() {
        for (key in Str.entries) {
            assertEquals("placeholder mismatch in ${key.name}", placeholders(key.ar), placeholders(key.en))
        }
    }

    @Test
    fun textPicksTheLanguageAndFillsValues() {
        assertEquals("Settings", Str.SETTINGS_TITLE.text(AppLanguage.EN))
        assertEquals("الإعدادات", Str.SETTINGS_TITLE.text(AppLanguage.AR))
    }
}
