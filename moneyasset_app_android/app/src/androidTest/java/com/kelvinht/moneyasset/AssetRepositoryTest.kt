package com.kelvinht.moneyasset

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AssetRepositoryTest {
    private lateinit var database: AssetDatabase
    private lateinit var repository: AssetRepository

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AssetDatabase::class.java).build()
        repository = AssetRepository(database)
    }

    @After
    fun cleanup() {
        database.close()
    }

    @Test
    fun transferKeepsTotalAndRecordsOneEntry() =
        runBlocking {
            val bank = repository.add("Bank", AssetCategory.BANK, 100_000L)
            val cash = repository.add("Tunai", AssetCategory.CASH, 20_000L)
            repository.deposit(bank, 30_000L)
            repository.withdraw(cash, 5_000L)
            val before = repository.snapshot()
            repository.transfer(bank, cash, 25_000L)
            val after = repository.snapshot()

            assertEquals(145_000L, after.total)
            assertEquals(before.total, after.total)
            assertEquals(105_000L, after.assets.first { it.id == bank }.balance)
            assertEquals(40_000L, after.assets.first { it.id == cash }.balance)
            assertEquals(before.entries.size + 1, after.entries.size)
            assertEquals(EntryType.TRANSFER.name, after.entries.first().type)
            assertEquals(cash, requireNotNull(after.entries.first().targetId))
        }

    @Test
    fun rejectedOperationsDoNotChangeBalancesOrHistory() =
        runBlocking {
            val bank = repository.add("Bank", AssetCategory.BANK, 10_000L)
            val cash = repository.add("Tunai", AssetCategory.CASH, 0L)
            val before = repository.snapshot()
            expectFailure(Violation.INSUFFICIENT) { repository.transfer(bank, cash, 10_001L) }
            expectFailure(Violation.INSUFFICIENT) { repository.withdraw(cash, 1L) }
            expectFailure(Violation.SAME_ASSET) { repository.transfer(bank, bank, 1L) }
            expectFailure(Violation.MISSING) { repository.transfer(bank, Long.MAX_VALUE, 1L) }
            expectFailure(Violation.AMOUNT) { repository.deposit(bank, 0L) }
            assertEquals(before, repository.snapshot())
        }

    @Test
    fun totalCapAndZeroOpeningAreEnforced() =
        runBlocking {
            val bank = repository.add("Bank", AssetCategory.BANK, BalanceRules.MAX_TOTAL)
            val cash = repository.add("Tunai", AssetCategory.CASH, 0L)
            val before = repository.snapshot()
            expectFailure(Violation.LIMIT) { repository.deposit(bank, 1L) }
            expectFailure(Violation.LIMIT) { repository.add("Other", AssetCategory.OTHER, 1L) }
            assertEquals(before, repository.snapshot())
            repository.transfer(bank, cash, 1L)
            assertEquals(BalanceRules.MAX_TOTAL, repository.snapshot().total)
        }

    private suspend fun expectFailure(
        violation: Violation,
        action: suspend () -> Unit,
    ) {
        try {
            action()
            fail("Expected ledger rejection: $violation")
        } catch (exception: LedgerException) {
            assertEquals(violation, exception.violation)
        }
    }
}
