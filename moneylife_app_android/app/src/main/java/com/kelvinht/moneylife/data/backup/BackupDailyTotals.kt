package com.kelvinht.moneylife.data.backup

internal object BackupDailyTotals {
    fun validate(
        dateKey: String,
        limit: Long,
        recordedSpent: Long,
        recordedSavings: Long?,
        spending: Sequence<Long>,
        manualSavings: Sequence<Long>,
    ) {
        val actualSpent = spending.fold(0L) { total, amount -> checkedAdd(total, amount, dateKey) }
        require(recordedSpent == actualSpent) { "Total pengeluaran tidak sesuai untuk $dateKey" }
        // Blank savings represents a day without a settled savings record.
        if (recordedSavings == null) return

        val manualTotal = manualSavings.fold(0L) { total, amount -> checkedAdd(total, amount, dateKey) }
        val remaining = (limit - actualSpent).coerceAtLeast(0L)
        val expectedSavings = checkedAdd(remaining, manualTotal, dateKey)
        require(recordedSavings == expectedSavings) { "Tabungan tidak sesuai untuk $dateKey" }
    }

    private fun checkedAdd(
        total: Long,
        amount: Long,
        dateKey: String,
    ): Long {
        require(amount >= 0L && total <= Long.MAX_VALUE - amount) { "Total nominal tidak valid untuk $dateKey" }
        return total + amount
    }
}
