package com.kelvinht.moneylife.domain.model

import java.time.LocalDate

data class TransactionHistoryFilter(
    val from: LocalDate,
    val to: LocalDate,
    val category: ExpenseCategory? = null,
    val query: String = "",
) {
    init {
        require(!from.isAfter(to))
    }

    fun matches(expense: Expense): Boolean {
        val date = runCatching { LocalDate.parse(expense.dateKey) }.getOrNull() ?: return false
        return !date.isBefore(from) && !date.isAfter(to) &&
            (category == null || expense.category == category) &&
            expense.note.contains(query.trim(), ignoreCase = true)
    }

    fun withFrom(date: LocalDate): TransactionHistoryFilter = copy(from = date, to = maxOf(date, to))

    fun withTo(date: LocalDate): TransactionHistoryFilter = copy(from = minOf(from, date), to = date)

    companion object {
        fun recent(today: LocalDate): TransactionHistoryFilter = TransactionHistoryFilter(today.minusDays(29), today)
    }
}
