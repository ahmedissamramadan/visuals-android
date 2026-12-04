package com.ahmedramadan.visuals

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StringsTest {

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
            if (key.latinOk) continue // a product name the Arabic copy keeps on purpose
            assertFalse("latin letters in ${key.name}: ${key.ar}", hasLatin(key.ar))
        }
    }

    @Test
    fun latinExceptionsAreOnlyWhereDeclared() {
        for (key in Str.entries) {
            if (!key.latinOk) continue
            assertTrue("${key.name} is marked latinOk but has no latin letters", hasLatin(key.ar))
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
