package com.kelvinht.moneylife.di

import android.content.Context
import com.kelvinht.moneylife.core.util.DateUtils
import com.kelvinht.moneylife.data.backup.CsvBackupManager
import com.kelvinht.moneylife.data.local.MoneyLifeDatabase
import com.kelvinht.moneylife.data.preferences.AppPreferences
import com.kelvinht.moneylife.data.repository.DailyLimitRepositoryImpl
import com.kelvinht.moneylife.data.repository.ExpenseRepositoryImpl
import com.kelvinht.moneylife.data.repository.RoomTransactionRunner
import com.kelvinht.moneylife.data.repository.SavingsRepositoryImpl
import com.kelvinht.moneylife.domain.repository.DailyLimitProvider
import com.kelvinht.moneylife.domain.repository.DailyLimitRepository
import com.kelvinht.moneylife.domain.repository.SavingsRepository
import com.kelvinht.moneylife.domain.repository.TransactionRunner
import com.kelvinht.moneylife.domain.usecase.AddExpenseUseCase
import com.kelvinht.moneylife.domain.usecase.CalculateDailyBudgetUseCase
import com.kelvinht.moneylife.domain.usecase.DeleteExpenseUseCase
import com.kelvinht.moneylife.domain.usecase.GetDailyExpensesUseCase
import com.kelvinht.moneylife.domain.usecase.GetDailyLimitUseCase
import com.kelvinht.moneylife.domain.usecase.GetExpenseByIdUseCase
import com.kelvinht.moneylife.domain.usecase.GetMonthlyExpenseSummaryUseCase
import com.kelvinht.moneylife.domain.usecase.ObserveDailyLimitUseCase
import com.kelvinht.moneylife.domain.usecase.ObserveSavingsBalanceUseCase
import com.kelvinht.moneylife.domain.usecase.ObserveTransactionHistoryUseCase
import com.kelvinht.moneylife.domain.usecase.RolloverDailySavingsUseCase
import com.kelvinht.moneylife.domain.usecase.SetDailyLimitUseCase
import com.kelvinht.moneylife.domain.usecase.SnapshotDailyLimitUseCase
import com.kelvinht.moneylife.domain.usecase.UpdateExpenseUseCase

/**
 * Simple manual dependency container. Keeps construction of the data layer and
 * use cases in one place without pulling in a DI framework.
 */
class AppContainer(context: Context) {
    private val database: MoneyLifeDatabase = MoneyLifeDatabase.getInstance(context)

    val preferences = AppPreferences(context)

    val csvBackupManager =
        CsvBackupManager(
            context = context.applicationContext,
            database = database,
            expenseDao = database.expenseDao(),
            savingsDao = database.savingsDao(),
        )

    private val expenseRepository = ExpenseRepositoryImpl(database.expenseDao())
    private val savingsRepository: SavingsRepository = SavingsRepositoryImpl(database.savingsDao())
    private val transactionRunner: TransactionRunner = RoomTransactionRunner(database)
    private val dailyLimitRepository: DailyLimitRepository =
        DailyLimitRepositoryImpl(database.savingsDao())

    val getDailyLimit: GetDailyLimitUseCase = GetDailyLimitUseCase(dailyLimitRepository)
    val observeDailyLimit: ObserveDailyLimitUseCase =
        ObserveDailyLimitUseCase(dailyLimitRepository)
    val setDailyLimit: SetDailyLimitUseCase = SetDailyLimitUseCase(dailyLimitRepository)
    val snapshotDailyLimit: SnapshotDailyLimitUseCase =
        SnapshotDailyLimitUseCase(dailyLimitRepository)

    private val dailyLimitProvider =
        DailyLimitProvider { dateKey -> getDailyLimit(dateKey) }

    val observeTransactionHistory = ObserveTransactionHistoryUseCase(expenseRepository)
    val getDailyExpenses: GetDailyExpensesUseCase = GetDailyExpensesUseCase(expenseRepository)
    val calculateDailyBudget: CalculateDailyBudgetUseCase = CalculateDailyBudgetUseCase()
    val addExpense: AddExpenseUseCase =
        AddExpenseUseCase(expenseRepository, savingsRepository, transactionRunner, dailyLimitProvider)
    val deleteExpense: DeleteExpenseUseCase =
        DeleteExpenseUseCase(
            expenseRepository,
            savingsRepository,
            transactionRunner,
            dailyLimitProvider,
        )
    val getExpenseById = GetExpenseByIdUseCase(expenseRepository)
    val getMonthlyExpenseSummary: GetMonthlyExpenseSummaryUseCase =
        GetMonthlyExpenseSummaryUseCase(expenseRepository, savingsRepository)
    val updateExpense =
        UpdateExpenseUseCase(
            expenseRepository,
            savingsRepository,
            transactionRunner,
            dailyLimitProvider,
        )
    val observeSavingsBalance = ObserveSavingsBalanceUseCase(savingsRepository)
    val rolloverDailySavings =
        RolloverDailySavingsUseCase(expenseRepository, savingsRepository, transactionRunner)

    /** Settle past days using their previous limit before changing today's default. */
    suspend fun changeCurrentLimit(limit: Long): Boolean {
        val today = DateUtils.todayKey()
        rolloverDailySavings(
            today,
            limitForDate = { dateKey -> getDailyLimit(dateKey) },
            snapshotDailyLimit = { dateKey -> snapshotDailyLimit(dateKey) },
        )
        return setDailyLimit(today, limit)
    }
}
