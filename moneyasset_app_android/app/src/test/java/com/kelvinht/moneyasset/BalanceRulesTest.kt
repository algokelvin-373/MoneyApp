package com.kelvinht.moneyasset

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BalanceRulesTest {
    @Test
    fun acceptsWholeRupiah() {
        assertEquals(125_000L, BalanceRules.parseAmount("125000"))
        assertEquals(0L, BalanceRules.parseAmount("0", allowZero = true))
    }

    @Test
    fun rejectsInvalidAmounts() {
        listOf("", "0", "-1", "1.000", "1,5", "9223372036854775808").forEach {
            assertEquals(
                Violation.AMOUNT,
                assertThrows(LedgerException::class.java) { BalanceRules.parseAmount(it) }.violation,
            )
        }
    }

    @Test
    fun rejectsExcessiveTotalWithoutOverflow() {
        assertEquals(
            Violation.LIMIT,
            assertThrows(LedgerException::class.java) {
                BalanceRules.increase(BalanceRules.MAX_TOTAL, 1)
            }.violation,
        )
    }

    @Test
    fun withdrawalCannotOverdraw() {
        assertEquals(0L, BalanceRules.decrease(50, 50))
        assertEquals(
            Violation.INSUFFICIENT,
            assertThrows(LedgerException::class.java) { BalanceRules.decrease(50, 51) }.violation,
        )
    }

    @Test
    fun namesAreTrimmedAndValidated() {
        assertEquals("BCA", BalanceRules.name(" BCA "))
        assertThrows(LedgerException::class.java) { BalanceRules.name(" ") }
        assertThrows(LedgerException::class.java) { BalanceRules.name("a".repeat(61)) }
    }
}
