package com.kelvinht.moneylife.domain.usecase

import com.kelvinht.moneylife.core.util.DateUtils
import com.kelvinht.moneylife.domain.model.ExpenseCategory
import com.kelvinht.moneylife.domain.model.MonthlyExpenseSummary
import com.kelvinht.moneylife.domain.repository.ExpenseRepository
import com.kelvinht.moneylife.domain.repository.SavingsRepository
import kotlinx.coroutines.flow.first

class GetMonthlyExpenseSummaryUseCase(
    private val expenseRepository: ExpenseRepository,
    private val savingsRepository: SavingsRepository,
) {
    suspend operator fun invoke(monthKey: String): MonthlyExpenseSummary {
        val expenses = expenseRepository.getExpensesByMonth(monthKey)
        val todayKey = DateUtils.todayKey()
        val categoryTotals = ExpenseCategory.entries.associateWith { 0L }.toMutableMap()
        expenses.forEach { expense ->
            categoryTotals[expense.category] = categoryTotals.getValue(expense.category) + expense.amount
        }
        val spending = expenses.filter { it.category != ExpenseCategory.TABUNGAN }
        val dailyTotals =
            spending.groupingBy { it.dateKey }
                .fold(0L) { total, expense -> total + expense.amount }
                .toSortedMap()
        val currentDaySavings =
            if (todayKey.substringBeforeLast('-') == monthKey) {
                expenses.asSequence()
                    .filter { it.dateKey == todayKey && it.category == ExpenseCategory.TABUNGAN }
                    .sumOf { it.amount }
            } else {
                0L
            }

        val settledSavings =
            if (DateUtils.monthKeyOf(todayKey) == monthKey) {
                ObserveSavingsBalanceUseCase(savingsRepository)(todayKey, todayKey).first()
            } else {
                savingsRepository.getMonthlySavings(monthKey)
            }

        return MonthlyExpenseSummary(
            totalExpenses = spending.sumOf { it.amount },
            categoryTotals = categoryTotals,
            dailyTotals = dailyTotals,
            totalSavings = settledSavings + currentDaySavings,
        )
    }
}
