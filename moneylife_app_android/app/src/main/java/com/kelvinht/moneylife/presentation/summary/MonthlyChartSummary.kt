package com.kelvinht.moneylife.presentation.summary

import java.time.YearMonth

internal data class MonthlyChartSummary(
    val activeDays: Int,
    val peakDay: Int?,
    val peakAmount: Long,
) {
    companion object {
        fun from(
            month: YearMonth,
            totals: Map<String, Long>,
        ): MonthlyChartSummary {
            val values = (1..month.lengthOfMonth()).map { day -> totals[month.atDay(day).toString()] ?: 0L }
            val peak = values.maxOrNull()?.coerceAtLeast(0L) ?: 0L
            return MonthlyChartSummary(
                activeDays = values.count { it > 0L },
                peakDay = if (peak > 0L) values.indexOf(peak) + 1 else null,
                peakAmount = peak,
            )
        }
    }
}
