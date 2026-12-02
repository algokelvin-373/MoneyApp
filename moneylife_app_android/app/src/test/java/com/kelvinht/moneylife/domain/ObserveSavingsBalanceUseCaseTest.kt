package com.kelvinht.moneylife.domain

import com.kelvinht.moneylife.domain.usecase.ObserveSavingsBalanceUseCase
import com.kelvinht.moneylife.testing.FakeSavingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveSavingsBalanceUseCaseTest {
    @Test
    fun balanceAccumulatesOnlyThroughSelectedDay() =
        runBlocking {
            val repository = FakeSavingsRepository()
            repository.saveDailySavings(
                mapOf(
                    "2026-09-30" to 20_000L,
                    "2026-10-01" to 40_000L,
                    "2026-10-02" to 20_000L,
                    "2026-10-03" to 30_000L,
                ),
            )
            val useCase = ObserveSavingsBalanceUseCase(repository)

            assertEquals(40_000L, useCase("2026-10-01", "2026-10-04").first())
            assertEquals(60_000L, useCase("2026-10-02", "2026-10-04").first())
            assertEquals(90_000L, useCase("2026-10-03", "2026-10-04").first())
        }

    @Test
    fun newMonthStartsAtZeroAndPreviousMonthRemainsAccessible() =
        runBlocking {
            val repository = FakeSavingsRepository()
            repository.saveDailySavings(mapOf("2026-09-29" to 10_000L, "2026-09-30" to 20_000L))
            val useCase = ObserveSavingsBalanceUseCase(repository)

            assertEquals(0L, useCase("2026-10-01", "2026-10-01").first())
            assertEquals(30_000L, useCase("2026-09-30", "2026-10-01").first())
            assertEquals(0L, useCase("2026-08-31", "2026-10-01").first())
        }

    @Test
    fun currentDayDoesNotCountStaleSettledRows() =
        runBlocking {
            val repository = FakeSavingsRepository()
            repository.saveDailySavings(mapOf("2026-10-01" to 40_000L, "2026-10-02" to 99_000L, "2026-10-03" to 100_000L))

            assertEquals(40_000L, ObserveSavingsBalanceUseCase(repository)("2026-10-02", "2026-10-02").first())
        }

    @Test
    fun recalculatedDayChangesOnlyThatDayAndLaterBalances() =
        runBlocking {
            val repository = FakeSavingsRepository()
            repository.saveDailySavings(mapOf("2026-10-01" to 40_000L, "2026-10-02" to 20_000L, "2026-10-03" to 30_000L))
            val useCase = ObserveSavingsBalanceUseCase(repository)
            repository.saveDailySaving("2026-10-02", 5_000L)

            assertEquals(40_000L, useCase("2026-10-01", "2026-10-04").first())
            assertEquals(45_000L, useCase("2026-10-02", "2026-10-04").first())
            assertEquals(75_000L, useCase("2026-10-03", "2026-10-04").first())
        }
}
