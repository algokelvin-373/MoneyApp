package com.kelvinht.moneylife.domain.model

/**
 * Aggregated spending and explicit savings for one day with derived budget values.
 */
data class DailyBudget(
    val dateKey: String,
    val limit: Long,
    val expenses: List<Expense>,
) {
    /** Amount recorded as savings is not daily spending and does not consume budget. */
    val saved: Long =
        expenses.filter { it.category == ExpenseCategory.TABUNGAN }
            .sumOf { it.amount }

    val spent: Long =
        expenses.asSequence()
            .filter { it.category != ExpenseCategory.TABUNGAN }
            .sumOf { it.amount }

    val remaining: Long = (limit - spent).coerceAtLeast(0L)

    /** Savings settled for this day: unspent budget plus explicit savings entries. */
    val settledSavings: Long = remaining + saved

    val overSpent: Long = (spent - limit).coerceAtLeast(0L)

    val isOverLimit: Boolean get() = spent > limit

    /** 0..100, capped so the progress bar never overflows. */
    val usagePercent: Int
        get() = if (limit <= 0L) 0 else ((spent * 100) / limit).toInt().coerceIn(0, 100)

    fun spentByCategory(category: ExpenseCategory): Long = expenses.filter { it.category == category }.sumOf { it.amount }

    companion object {
        const val DAILY_LIMIT_50K: Long = 50_000L
        const val DAILY_LIMIT_100K: Long = 100_000L
        const val DAILY_LIMIT_150K: Long = 150_000L
        const val DAILY_LIMIT_200K: Long = 200_000L
        const val DEFAULT_DAILY_LIMIT: Long = DAILY_LIMIT_100K

        /** The preset daily limits; users may also enter any positive custom limit. */
        val DAILY_LIMIT_OPTIONS: List<Long> =
            listOf(DAILY_LIMIT_50K, DAILY_LIMIT_100K, DAILY_LIMIT_150K, DAILY_LIMIT_200K)

        fun isSupportedLimit(value: Long): Boolean = value > 0L
    }
}
