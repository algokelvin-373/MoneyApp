package com.kelvinht.moneylife.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kelvinht.moneylife.data.local.MoneyLifeDatabase
import com.kelvinht.moneylife.data.repository.ExpenseRepositoryImpl
import com.kelvinht.moneylife.data.repository.RoomTransactionRunner
import com.kelvinht.moneylife.data.repository.SavingsRepositoryImpl
import com.kelvinht.moneylife.domain.model.ExpenseCategory
import com.kelvinht.moneylife.domain.repository.DailyLimitProvider
import com.kelvinht.moneylife.domain.usecase.AddExpenseUseCase
import com.kelvinht.moneylife.domain.usecase.DeleteExpenseUseCase
import com.kelvinht.moneylife.domain.usecase.GetMonthlyExpenseSummaryUseCase
import com.kelvinht.moneylife.domain.usecase.ObserveSavingsBalanceUseCase
import com.kelvinht.moneylife.domain.usecase.RolloverDailySavingsUseCase
import com.kelvinht.moneylife.domain.usecase.UpdateExpenseUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SavingsAccumulationTest {
    @Test
    fun roomRolloverAndHistoricalEditsPreserveDayByDayAccumulation() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val database = Room.inMemoryDatabaseBuilder(context, MoneyLifeDatabase::class.java).build()
            try {
                val expenses = ExpenseRepositoryImpl(database.expenseDao())
                val savings = SavingsRepositoryImpl(database.savingsDao())
                val transactionRunner = RoomTransactionRunner(database)
                val add = AddExpenseUseCase(expenses, savings, transactionRunner, 100_000L)
                val update = UpdateExpenseUseCase(expenses, savings, transactionRunner, DailyLimitProvider { 100_000L })
                val delete = DeleteExpenseUseCase(expenses, savings, transactionRunner, 100_000L)
                val balance = ObserveSavingsBalanceUseCase(savings)
                val summary = GetMonthlyExpenseSummaryUseCase(expenses, savings)

                savings.setLastActiveDate("2020-01-29")
                add(ExpenseCategory.MAKAN, 60_000L, "", "2020-01-29").getOrThrow()
                add(ExpenseCategory.MAKAN, 90_000L, "", "2020-01-30").getOrThrow()
                val manual = add(ExpenseCategory.TABUNGAN, 10_000L, "", "2020-01-30").getOrThrow()
                add(ExpenseCategory.MAKAN, 70_000L, "", "2020-01-31").getOrThrow()
                RolloverDailySavingsUseCase(expenses, savings, transactionRunner)("2020-02-01", 100_000L)

                assertEquals(40_000L, balance("2020-01-29", "2020-02-01").first())
                assertEquals(60_000L, balance("2020-01-30", "2020-02-01").first())
                assertEquals(90_000L, balance("2020-01-31", "2020-02-01").first())
                assertEquals(90_000L, summary("2020-01").totalSavings)
                assertEquals(0L, balance("2020-02-01", "2020-02-01").first())

                update(manual, ExpenseCategory.TABUNGAN, 20_000L, "").getOrThrow()
                assertEquals(40_000L, balance("2020-01-29", "2020-02-01").first())
                assertEquals(70_000L, balance("2020-01-30", "2020-02-01").first())
                assertEquals(100_000L, summary("2020-01").totalSavings)

                delete(manual)
                assertEquals(50_000L, balance("2020-01-30", "2020-02-01").first())
                assertEquals(80_000L, balance("2020-01-31", "2020-02-01").first())
                assertEquals(80_000L, summary("2020-01").totalSavings)
            } finally {
                database.close()
            }
        }
}
