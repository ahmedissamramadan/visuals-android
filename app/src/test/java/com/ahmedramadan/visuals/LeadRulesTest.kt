package com.ahmedramadan.visuals

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LeadRulesTest {

    @Test
    fun countsOnlyTimestampsNewerThanLastSeen() {
        val rows = listOf(
            "2026-12-04T10:00:00+00:00",
            "2026-12-04T09:00:00+00:00",
            "2026-12-04T08:00:00+00:00"
        )
        assertEquals(2, LeadRules.countNewerThan(rows, "2026-12-04T08:00:00+00:00"))
    }

    @Test
    fun firstRunReportsNothing() {
        val rows = listOf("2026-12-04T10:00:00+00:00")
        assertEquals(0, LeadRules.countNewerThan(rows, null))
        assertEquals(0, LeadRules.countNewerThan(rows, ""))
    }

    @Test
    fun blankTimestampsAreIgnored() {
        val rows = listOf("", "2026-12-04T10:00:00+00:00")
        assertEquals(1, LeadRules.countNewerThan(rows, "2026-12-01T00:00:00+00:00"))
        assertEquals("2026-12-04T10:00:00+00:00", LeadRules.newest(rows))
    }

    @Test
    fun newestIsNullWhenNothingUsable() {
        assertNull(LeadRules.newest(listOf("", " ")))
    }

    @Test
    fun summaryReadsNaturally() {
        assertEquals("2 teardown request(s) · 1 message(s)", LeadRules.summary(2, 1))
        assertEquals("1 message(s)", LeadRules.summary(0, 1))
        assertEquals("", LeadRules.summary(0, 0))
    }
}
