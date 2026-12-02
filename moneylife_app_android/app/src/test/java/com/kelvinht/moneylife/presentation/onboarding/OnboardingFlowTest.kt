package com.kelvinht.moneylife.presentation.onboarding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingFlowTest {
    @Test
    fun stepsAdvanceAndReturnWithoutLeavingBounds() {
        assertEquals(OnboardingStep.BUDGET, OnboardingStep.WELCOME.next())
        assertEquals(OnboardingStep.SAVINGS, OnboardingStep.BUDGET.next())
        assertEquals(OnboardingStep.SAVINGS, OnboardingStep.SAVINGS.next())
        assertEquals(OnboardingStep.BUDGET, OnboardingStep.SAVINGS.previous())
        assertEquals(OnboardingStep.WELCOME, OnboardingStep.BUDGET.previous())
        assertEquals(OnboardingStep.WELCOME, OnboardingStep.WELCOME.previous())
    }

    @Test
    fun unknownOrMissingSavedStepFallsBackToWelcome() {
        assertEquals(OnboardingStep.WELCOME, OnboardingStep.fromName(null))
        assertEquals(OnboardingStep.WELCOME, OnboardingStep.fromName("unknown"))
        assertEquals(OnboardingStep.BUDGET, OnboardingStep.fromName("BUDGET"))
    }

    @Test
    fun blankBudgetPreservesExistingLimit() {
        val budget = OnboardingBudget("  ")
        assertTrue(budget.isValid)
        assertNull(budget.limit)
    }

    @Test
    fun positiveBudgetIsAccepted() {
        val budget = OnboardingBudget(" 125000 ")
        assertTrue(budget.isValid)
        assertEquals(125_000L, budget.limit)
    }

    @Test
    fun invalidAndOverflowBudgetsAreRejected() {
        listOf("0", "-1", "abc", "9223372036854775808").forEach { input ->
            val budget = OnboardingBudget(input)
            assertFalse(budget.isValid)
            assertNull(budget.limit)
        }
    }
}
