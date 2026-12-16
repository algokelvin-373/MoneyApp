package com.kelvinht.moneylife.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kelvinht.moneylife.core.export.MonthlySummaryCsvExporter
import com.kelvinht.moneylife.data.local.MoneyLifeDatabase
import com.kelvinht.moneylife.data.local.entity.AppStateEntity
import com.kelvinht.moneylife.data.repository.DailyLimitRepositoryImpl
import com.kelvinht.moneylife.data.repository.ExpenseRepositoryImpl
import com.kelvinht.moneylife.data.repository.RoomTransactionRunner
import com.kelvinht.moneylife.data.repository.SavingsRepositoryImpl
import com.kelvinht.moneylife.domain.model.ExpenseCategory
import com.kelvinht.moneylife.domain.model.TransactionHistoryFilter
import com.kelvinht.moneylife.domain.repository.DailyLimitProvider
import com.kelvinht.moneylife.domain.usecase.DeleteExpenseUseCase
import com.kelvinht.moneylife.domain.usecase.GetMonthlyExpenseSummaryUseCase
import com.kelvinht.moneylife.domain.usecase.ObserveSavingsBalanceUseCase
import com.kelvinht.moneylife.domain.usecase.ObserveTransactionHistoryUseCase
import com.kelvinht.moneylife.domain.usecase.UpdateExpenseUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class BackupRegressionTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun restoredTransactionsAndSavingsRemainConsistentAcrossFeatures() =
        runBlocking {
            withDatabase { database, manager ->
                assertFalse(manager.hasLocalData())
                assertEquals(4, restore(manager, fixture()))
                assertTrue(manager.hasLocalData())

                val expenses = ExpenseRepositoryImpl(database.expenseDao())
                val savings = SavingsRepositoryImpl(database.savingsDao())
                val limits = DailyLimitRepositoryImpl(database.savingsDao())
                val runner = RoomTransactionRunner(database)
                val limitProvider = DailyLimitProvider { limits.getDailyLimit(it) }
                val summary = GetMonthlyExpenseSummaryUseCase(expenses, savings)
                val balance = ObserveSavingsBalanceUseCase(savings)
                val history = ObserveTransactionHistoryUseCase(expenses)
                val january =
                    TransactionHistoryFilter(
                        from = LocalDate.of(2020, 1, 30),
                        to = LocalDate.of(2020, 1, 31),
                    )

                assertEquals(100_000L, limits.getDailyLimit("2020-01-30"))
                assertEquals(150_000L, limits.getDailyLimit("2020-01-31"))
                assertEquals("2020-02-02", savings.getLastActiveDate())
                assertEquals(listOf(3L, 2L, 1L), history(january).first().map { it.id })
                assertEquals("Kopi, \"susu\"\nBaris kedua", expenses.getExpenseById(1L)?.note)
                assertEquals(50_000L, balance("2020-01-30").first())
                assertEquals(125_000L, balance("2020-01-31").first())
                assertEquals(50_000L, balance("2020-02-01").first())

                val restoredSummary = summary("2020-01")
                assertEquals(135_000L, restoredSummary.totalExpenses)
                assertEquals(125_000L, restoredSummary.totalSavings)
                assertEquals(10_000L, restoredSummary.categoryTotals[ExpenseCategory.TABUNGAN])
                val report = MonthlySummaryCsvExporter.toCsv("2020-01", restoredSummary)
                assertTrue(report.contains("\"TOTAL_PENGELUARAN\",\"\",\"135000\""))
                assertTrue(report.contains("\"TOTAL_TABUNGAN\",\"\",\"125000\""))

                val manualSavings = january.copy(category = ExpenseCategory.TABUNGAN, query = "tabungan")
                assertEquals(listOf(2L), history(manualSavings).first().map { it.id })
                UpdateExpenseUseCase(expenses, savings, runner, limitProvider)(
                    2L,
                    ExpenseCategory.TABUNGAN,
                    20_000L,
                    "Tabungan revisi",
                ).getOrThrow()

                assertEquals(60_000L, balance("2020-01-30").first())
                assertEquals(135_000L, summary("2020-01").totalSavings)
                assertEquals(135_000L, summary("2020-01").totalExpenses)
                assertEquals(20_000L, history(manualSavings).first().single().amount)

                DeleteExpenseUseCase(expenses, savings, runner, limitProvider)(1L)
                assertEquals(listOf(3L, 2L), history(january).first().map { it.id })
                assertEquals(120_000L, balance("2020-01-30").first())
                assertEquals(195_000L, summary("2020-01").totalSavings)
                assertEquals(75_000L, summary("2020-01").totalExpenses)
                assertEquals(50_000L, summary("2020-02").totalSavings)
            }
        }

    @Test
    fun malformedBackupIsRejectedWithoutPartialWrites() =
        runBlocking {
            withDatabase { database, manager ->
                val rows = fixture()
                val invalidCategory = corruptExpense(rows, 3, "UNKNOWN")
                val invalidAmount = corruptExpense(rows, 4, "-1")
                val duplicateExpense = rows + listOf(rows[1])
                val duplicateDaily = rows + listOf(rows[5])
                val duplicateState = rows + listOf(rows.last())

                listOf(invalidCategory, invalidAmount, duplicateExpense, duplicateDaily, duplicateState, listOf(rows.first()))
                    .forEach { invalid ->
                        assertTrue(runCatching { restore(manager, invalid) }.exceptionOrNull() is IllegalArgumentException)
                        assertTrue(database.expenseDao().getAll().isEmpty())
                        assertTrue(database.savingsDao().getAllDailySavings().isEmpty())
                        assertTrue(database.savingsDao().getAllStates().isEmpty())
                    }
            }
        }

    @Test
    fun inconsistentSettledSavingsAreRejectedBeforeAnyDatabaseWrite() =
        runBlocking {
            withDatabase { database, manager ->
                val original = AppStateEntity("daily_limit", "100000")
                database.savingsDao().saveState(original)
                listOf("999999", "40000", "0").forEach { invalidSavings ->
                    val rows =
                        fixture().map { row ->
                            if (row[0] == "DAILY" && row[1] == "2020-01-30") {
                                row.toMutableList().apply { this[10] = invalidSavings }
                            } else {
                                row
                            }
                        }
                    val failure = runCatching { restore(manager, rows) }.exceptionOrNull()
                    assertTrue(failure is IllegalArgumentException)
                    assertTrue(failure?.message.orEmpty().contains("Tabungan tidak sesuai"))
                    assertTrue(database.expenseDao().getAll().isEmpty())
                    assertTrue(database.savingsDao().getAllDailySavings().isEmpty())
                    assertEquals(listOf(original), database.savingsDao().getAllStates())
                }
            }
        }

    @Test
    fun blankSavingsRemainUnsettledAndValidSettledZeroIsRestored() =
        runBlocking {
            withDatabase { database, manager ->
                val rows =
                    listOf(
                        fixture().first(),
                        expense("2020-01-30", "1", "MAKAN", "110000", "Over limit"),
                        expense("2020-01-31", "2", "TABUNGAN", "20000", "Manual"),
                        daily("2020-01-30", "100000", "110000", "0", "0"),
                        daily("2020-01-31", "100000", "0", "100000", ""),
                        state("daily_limit", "100000"),
                        state("last_active_date", "2020-01-31"),
                    )
                assertEquals(2, restore(manager, rows))
                val savings = database.savingsDao().getAllDailySavings()
                assertEquals(1, savings.size)
                assertEquals("2020-01-30", savings.single().dateKey)
                assertEquals(0L, savings.single().amount)
                assertEquals(2, database.expenseDao().getAll().size)
            }
        }

    @Test
    fun initializedMetadataIsNotUserDataButCustomBudgetIs() =
        runBlocking {
            withDatabase { database, manager ->
                val dao = database.savingsDao()
                assertFalse(manager.hasLocalData())
                dao.saveState(AppStateEntity("daily_limit", "100000"))
                dao.saveState(AppStateEntity("daily_limit_2020-01-30", "100000"))
                dao.saveState(AppStateEntity("last_active_date", "2020-01-30"))
                assertFalse(manager.hasLocalData())

                dao.saveState(AppStateEntity("daily_limit", "125000"))
                assertTrue(manager.hasLocalData())
            }
        }

    private fun corruptExpense(
        rows: List<List<String>>,
        column: Int,
        value: String,
    ): List<List<String>> =
        rows.map { row ->
            if (row[0] == "EXPENSE") row.toMutableList().apply { this[column] = value } else row
        }

    private suspend fun withDatabase(block: suspend (MoneyLifeDatabase, CsvBackupManager) -> Unit) {
        val database = Room.inMemoryDatabaseBuilder(context, MoneyLifeDatabase::class.java).build()
        try {
            val manager = CsvBackupManager(context, database, database.expenseDao(), database.savingsDao())
            block(database, manager)
        } finally {
            database.close()
        }
    }

    private suspend fun restore(
        manager: CsvBackupManager,
        rows: List<List<String>>,
    ): Int {
        val file = File.createTempFile("ml010-", ".csv", context.cacheDir)
        try {
            file.writeText(
                rows.joinToString("\r\n") { row ->
                    row.joinToString(",") { field -> "\"" + field.replace("\"", "\"\"") + "\"" }
                } + "\r\n",
            )
            return manager.restore(Uri.fromFile(file))
        } finally {
            file.delete()
        }
    }

    private fun fixture(): List<List<String>> =
        listOf(
            listOf(
                "record_type",
                "date_key",
                "expense_id",
                "category",
                "amount",
                "note",
                "created_at",
                "daily_limit",
                "total_spent",
                "remaining",
                "savings",
                "state_key",
                "state_value",
            ),
            expense("2020-01-30", "1", "MAKAN", "60000", "Kopi, \"susu\"\nBaris kedua"),
            expense("2020-01-30", "2", "TABUNGAN", "10000", "Tabungan"),
            expense("2020-01-31", "3", "TRANSPORT", "75000", "Transport"),
            expense("2020-02-01", "4", "TRANSPORT", "50000", "Transport"),
            daily("2020-01-30", "100000", "60000", "40000", "50000"),
            daily("2020-01-31", "150000", "75000", "75000", "75000"),
            daily("2020-02-01", "100000", "50000", "50000", "50000"),
            state("daily_limit", "100000"),
            state("last_active_date", "2020-02-02"),
        )

    private fun expense(
        date: String,
        id: String,
        category: String,
        amount: String,
        note: String,
    ): List<String> = listOf("EXPENSE", date, id, category, amount, note, "0", "", "", "", "", "", "")

    private fun daily(
        date: String,
        limit: String,
        spent: String,
        remaining: String,
        savings: String,
    ): List<String> = listOf("DAILY", date, "", "", "", "", "", limit, spent, remaining, savings, "", "")

    private fun state(
        key: String,
        value: String,
    ): List<String> = listOf("STATE", "", "", "", "", "", "", "", "", "", "", key, value)
}
