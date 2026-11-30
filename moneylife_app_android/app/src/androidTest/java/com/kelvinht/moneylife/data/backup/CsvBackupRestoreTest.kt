package com.kelvinht.moneylife.data.backup

import android.content.Context
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kelvinht.moneylife.data.local.MoneyLifeDatabase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class CsvBackupRestoreTest {
    private val context: Context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val database = MoneyLifeDatabase.getInstance(context)
    private val manager by lazy {
        CsvBackupManager(context, database, database.expenseDao(), database.savingsDao())
    }
    private val inputFile = File(context.cacheDir, "restore-test.csv")

    @Before
    fun clearDatabase() {
        clearData()
    }

    @After
    fun cleanUp() {
        inputFile.delete()
        clearData()
    }

    @Test
    fun restore_validBackup_restoresExpensesAndBudgetState() =
        runBlocking {
            inputFile.writeText(validBackup())

            val restoredCount = manager.restore(Uri.fromFile(inputFile))

            assertEquals(1, restoredCount)
            assertEquals(1, database.expenseDao().getAll().size)
            assertEquals("100000", database.savingsDao().getState("daily_limit"))
            assertEquals("100000", database.savingsDao().getState("daily_limit_2026-11-30"))
        }

    @Test
    fun restore_inconsistentDailySummary_rejectsWholeFile() =
        runBlocking {
            inputFile.writeText(validBackup().replace(",5000,95000,", ",5000,90000,"))

            val failure = runCatching { manager.restore(Uri.fromFile(inputFile)) }.exceptionOrNull()

            assertTrue(failure is IllegalArgumentException)
            assertTrue(database.expenseDao().getAll().isEmpty())
            assertTrue(database.savingsDao().getAllStates().isEmpty())
        }

    @Test
    fun restore_dailyTotalThatDoesNotMatchExpenses_rejectsWholeFile() =
        runBlocking {
            inputFile.writeText(validBackup().replace("MAKAN,5000", "MAKAN,6000"))

            val failure = runCatching { manager.restore(Uri.fromFile(inputFile)) }.exceptionOrNull()

            assertTrue(failure is IllegalArgumentException)
            assertTrue(database.expenseDao().getAll().isEmpty())
            assertTrue(database.savingsDao().getAllStates().isEmpty())
        }

    private fun clearData() {
        val sqlite = database.openHelper.writableDatabase
        sqlite.execSQL("DELETE FROM expenses")
        sqlite.execSQL("DELETE FROM daily_savings")
        sqlite.execSQL("DELETE FROM app_state")
    }

    private fun validBackup(): String =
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
            ).joinToString(","),
            listOf("EXPENSE", "2026-11-30", "1", "MAKAN", "5000", "Kopi", "1796025600000", "", "", "", "", "", "")
                .joinToString(","),
            listOf("DAILY", "2026-11-30", "", "", "", "", "", "100000", "5000", "95000", "", "", "")
                .joinToString(","),
            listOf("STATE", "", "", "", "", "", "", "", "", "", "", "daily_limit", "100000")
                .joinToString(","),
            listOf("STATE", "", "", "", "", "", "", "", "", "", "", "daily_limit_2026-11-30", "100000")
                .joinToString(","),
        ).joinToString("\n")
}
