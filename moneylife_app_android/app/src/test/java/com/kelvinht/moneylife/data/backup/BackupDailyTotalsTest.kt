package com.kelvinht.moneylife.data.backup

import org.junit.Assert.assertTrue
import org.junit.Test

class BackupDailyTotalsTest {
    @Test
    fun acceptsCorrectSavingsIncludingManualSavings() {
        validate(100_000L, 60_000L, 60_000L, listOf(60_000L), listOf(20_000L))
    }

    @Test
    fun rejectsPositiveOrZeroSavingsThatDoNotMatch() {
        listOf(999_999L, 40_000L, 0L).forEach { incorrect ->
            assertRejected {
                validate(100_000L, 60_000L, incorrect, listOf(60_000L), listOf(20_000L))
            }
        }
    }

    @Test
    fun acceptsOverLimitAndZeroSavings() {
        validate(100_000L, 110_000L, 20_000L, listOf(110_000L), listOf(20_000L))
        validate(100_000L, 110_000L, 0L, listOf(110_000L))
        validate(100_000L, 0L, 100_000L, emptyList())
    }

    @Test
    fun blankSavingsRemainsUnsettledButSpendingMustStillMatch() {
        validate(100_000L, 60_000L, null, listOf(60_000L), listOf(20_000L))
        assertRejected { validate(100_000L, 60_000L, null, listOf(50_000L)) }
    }

    @Test
    fun rejectsOverflowInSpendingManualSavingsAndSettledTotal() {
        assertRejected { validate(100_000L, 0L, 0L, listOf(Long.MAX_VALUE, 1L)) }
        assertRejected {
            validate(100_000L, 100_000L, 0L, listOf(100_000L), listOf(Long.MAX_VALUE, 1L))
        }
        assertRejected { validate(100_000L, 0L, 0L, emptyList(), listOf(Long.MAX_VALUE)) }
    }

    @Test
    fun acceptsRepresentableLongBoundary() {
        validate(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, listOf(Long.MAX_VALUE), listOf(Long.MAX_VALUE))
    }

    private fun validate(
        limit: Long,
        recordedSpent: Long,
        recordedSavings: Long?,
        spending: List<Long>,
        manualSavings: List<Long> = emptyList(),
    ) {
        BackupDailyTotals.validate(
            "2026-12-15",
            limit,
            recordedSpent,
            recordedSavings,
            spending.asSequence(),
            manualSavings.asSequence(),
        )
    }

    private fun assertRejected(block: () -> Unit) {
        assertTrue(runCatching(block).exceptionOrNull() is IllegalArgumentException)
    }
}
