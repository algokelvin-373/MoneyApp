package com.kelvinht.moneylife.domain

import com.kelvinht.moneylife.domain.model.Expense
import com.kelvinht.moneylife.domain.model.ExpenseCategory
import com.kelvinht.moneylife.domain.model.TransactionHistoryFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TransactionHistoryFilterTest {
    private val today = LocalDate.of(2026, 12, 2)
    private val filter = TransactionHistoryFilter.recent(today)

    @Test
    fun dateRangeIsInclusiveAndDefaultsToThirtyDays() {
        assertEquals(today.minusDays(29), filter.from)
        assertTrue(filter.matches(expense(today)))
        assertTrue(filter.matches(expense(filter.from)))
        assertFalse(filter.matches(expense(filter.from.minusDays(1))))
        assertFalse(filter.matches(expense(today.plusDays(1))))
    }

    @Test
    fun searchIsCaseInsensitiveTrimmedAndLiteral() {
        assertTrue(filter.copy(query = " kOPI ").matches(expense(today)))
        assertTrue(filter.copy(query = "%").matches(expense(today)))
        assertFalse(filter.copy(query = "teh").matches(expense(today)))
    }

    @Test
    fun categoryAndSearchAreCombinedIncludingSavings() {
        val selected = filter.copy(category = ExpenseCategory.TABUNGAN, query = "kopi")
        assertTrue(selected.matches(expense(today, ExpenseCategory.TABUNGAN)))
        assertFalse(selected.matches(expense(today)))
        assertFalse(selected.matches(expense(today, ExpenseCategory.TABUNGAN).copy(note = "teh")))
    }

    @Test
    fun movingDateBoundsKeepsRangeValid() {
        val later = filter.withFrom(today.plusDays(1))
        val earlier = filter.withTo(filter.from.minusDays(1))
        assertEquals(later.from, later.to)
        assertEquals(earlier.from, earlier.to)
    }

    @Test
    fun malformedDateDoesNotMatch() {
        assertFalse(filter.matches(expense(today).copy(dateKey = "invalid")))
    }

    private fun expense(
        date: LocalDate,
        category: ExpenseCategory = ExpenseCategory.MAKAN,
    ): Expense = Expense(category = category, amount = 20_000L, note = "Kopi 100%", dateKey = date.toString(), createdAt = 0L)
}
