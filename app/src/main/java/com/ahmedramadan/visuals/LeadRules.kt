package com.ahmedramadan.visuals

/**
 * Pure helpers behind the lead alert logic. Kept free of Android APIs so the
 * rules can be unit tested on the JVM.
 */
object LeadRules {

    /** How many timestamps are strictly newer than the last one we already reported. */
    fun countNewerThan(timestamps: List<String>, lastSeen: String?): Int {
        if (lastSeen.isNullOrBlank()) return 0
        return timestamps.count { it.isNotBlank() && it > lastSeen }
    }

    /** The newest timestamp in the list, or null when the list has nothing usable. */
    fun newest(timestamps: List<String>): String? =
        timestamps.filter { it.isNotBlank() }.maxOrNull()

    /** Notification body, e.g. "2 teardown request(s) · 1 message(s)". */
    fun summary(teardowns: Int, inquiries: Int): String {
        val parts = mutableListOf<String>()
        if (teardowns > 0) parts.add("$teardowns teardown request(s)")
        if (inquiries > 0) parts.add("$inquiries message(s)")
        return parts.joinToString(" · ")
    }
}
