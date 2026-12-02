package com.kelvinht.moneylife.presentation.onboarding

enum class OnboardingStep {
    WELCOME,
    BUDGET,
    SAVINGS,
    ;

    fun next(): OnboardingStep = entries[(ordinal + 1).coerceAtMost(entries.lastIndex)]

    fun previous(): OnboardingStep = entries[(ordinal - 1).coerceAtLeast(0)]

    companion object {
        fun fromName(name: String?): OnboardingStep = entries.firstOrNull { it.name == name } ?: WELCOME
    }
}

data class OnboardingBudget(val input: String) {
    val limit: Long? get() = input.trim().toLongOrNull()?.takeIf { it > 0L }
    val isValid: Boolean get() = input.isBlank() || limit != null
}
