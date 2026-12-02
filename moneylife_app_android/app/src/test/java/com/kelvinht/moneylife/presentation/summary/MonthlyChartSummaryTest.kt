package com.kelvinht.moneylife.presentation.summary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.YearMonth

class MonthlyChartSummaryTest {
    private val month = YearMonth.of(2024, 2)

    @Test
    fun emptyMonthHasNoPeak() {
        val summary = MonthlyChartSummary.from(month, emptyMap())
        assertEquals(0, summary.activeDays)
        assertNull(summary.peakDay)
        assertEquals(0L, summary.peakAmount)
    }

    @Test
    fun positiveDaysAndPeakIncludeLeapDayButNotOtherMonths() {
        val summary =
            MonthlyChartSummary.from(
                month,
                mapOf("2024-02-01" to 10L, "2024-02-29" to 200L, "2024-03-01" to 999L, "2024-02-30" to 999L),
            )
        assertEquals(2, summary.activeDays)
        assertEquals(29, summary.peakDay)
        assertEquals(200L, summary.peakAmount)
    }

    @Test
    fun tiesChooseEarliestDay() {
        val summary = MonthlyChartSummary.from(month, mapOf("2024-02-03" to 100L, "2024-02-04" to 100L))
        assertEquals(2, summary.activeDays)
        assertEquals(3, summary.peakDay)
        assertEquals(100L, summary.peakAmount)
    }
}
