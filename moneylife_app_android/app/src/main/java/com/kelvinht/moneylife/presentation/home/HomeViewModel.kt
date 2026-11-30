package com.kelvinht.moneylife.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelvinht.moneylife.core.util.DateUtils
import com.kelvinht.moneylife.domain.model.DailyBudget
import com.kelvinht.moneylife.domain.model.Expense
import com.kelvinht.moneylife.domain.model.ExpenseCategory
import com.kelvinht.moneylife.domain.usecase.CalculateDailyBudgetUseCase
import com.kelvinht.moneylife.domain.usecase.DeleteExpenseUseCase
import com.kelvinht.moneylife.domain.usecase.GetDailyExpensesUseCase
import com.kelvinht.moneylife.domain.usecase.GetDailyLimitUseCase
import com.kelvinht.moneylife.domain.usecase.ObserveDailyLimitUseCase
import com.kelvinht.moneylife.domain.usecase.ObserveSavingsBalanceUseCase
import com.kelvinht.moneylife.domain.usecase.RolloverDailySavingsUseCase
import com.kelvinht.moneylife.domain.usecase.SetDailyLimitUseCase
import com.kelvinht.moneylife.domain.usecase.SnapshotDailyLimitUseCase
import com.kelvinht.moneylife.presentation.common.toStyle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val getDailyExpenses: GetDailyExpensesUseCase,
    private val calculateDailyBudget: CalculateDailyBudgetUseCase,
    private val deleteExpense: DeleteExpenseUseCase,
    private val observeSavingsBalance: ObserveSavingsBalanceUseCase,
    private val rolloverDailySavings: RolloverDailySavingsUseCase,
    private val getDailyLimit: GetDailyLimitUseCase,
    private val observeDailyLimit: ObserveDailyLimitUseCase,
    private val setDailyLimit: SetDailyLimitUseCase,
    private val snapshotDailyLimit: SnapshotDailyLimitUseCase,
    private val exportCsvBackup: suspend (String) -> Unit = {},
) : ViewModel() {
    private val dateKey = MutableStateFlow(DateUtils.todayKey())
    private var lastTodayKey = dateKey.value
    private val refreshMutex = Mutex()
    val selectedDateKey: String get() = dateKey.value

    val uiState: StateFlow<HomeUiState> =
        dateKey
            .flatMapLatest { key ->
                combine(
                    getDailyExpenses(key),
                    observeSavingsBalance(DateUtils.monthKeyOf(key)),
                    observeDailyLimit(key),
                ) { expenses, savingsBalance, dailyLimit ->
                    toUiState(
                        budget = calculateDailyBudget(key, expenses, dailyLimit),
                        savingsBalance = savingsBalance,
                    )
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = HomeUiState(dateKey = dateKey.value),
            )

    /** Advance the selected day only when the user was viewing today. */
    fun refresh() {
        viewModelScope.launch {
            // Serialize refreshes so two quick onResume/save flows cannot race
            // on lastTodayKey and roll over the same day twice.
            refreshMutex.withLock {
                val today = DateUtils.todayKey()
                rolloverDailySavings(
                    today,
                    limitForDate = { dateKey -> getDailyLimit(dateKey) },
                    snapshotDailyLimit = { dateKey -> snapshotDailyLimit(dateKey) },
                )
                snapshotDailyLimit(today)
                runCatching { exportCsvBackup(today) }
                // Keep the selected day in sync with the device clock. If the
                // clock was corrected backwards (or forwards) the user must not
                // stay on a day that is no longer reachable today.
                if (dateKey.value == lastTodayKey || DateUtils.isFuture(dateKey.value)) {
                    dateKey.value = today
                }
                lastTodayKey = today
            }
        }
    }

    fun selectDate(key: String) {
        if (DateUtils.isTodayOrPast(key)) dateKey.value = key
    }

    fun previousDay() {
        dateKey.value = DateUtils.dateKey(DateUtils.parseDate(dateKey.value).minusDays(1))
    }

    fun nextDay() {
        val next = DateUtils.dateKey(DateUtils.parseDate(dateKey.value).plusDays(1))
        selectDate(next)
    }

    fun showToday() {
        dateKey.value = DateUtils.todayKey()
    }

    fun selectDailyLimit(limit: Long) {
        val key = dateKey.value
        val state = uiState.value
        if (key != DateUtils.todayKey() || state.dateKey != key) return
        viewModelScope.launch { setDailyLimit(key, limit) }
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch { deleteExpense.invoke(id) }
    }

    private fun toUiState(
        budget: DailyBudget,
        savingsBalance: Long,
    ): HomeUiState {
        val status =
            when {
                budget.isOverLimit -> BudgetStatus.OVER
                budget.usagePercent >= WARNING_THRESHOLD -> BudgetStatus.WARNING
                else -> BudgetStatus.SAFE
            }

        return HomeUiState(
            dateKey = budget.dateKey,
            spent = budget.spent,
            limit = budget.limit,
            remaining = budget.remaining,
            overSpent = budget.overSpent,
            usagePercent = budget.usagePercent,
            savingsBalance =
                savingsBalance + if (budget.dateKey == DateUtils.todayKey()) budget.saved else 0L,
            budgetStatus = status,
            spentByCategory = ExpenseCategory.entries.associateWith { budget.spentByCategory(it) },
            expenses = budget.expenses.map { it.toUiModel() },
            isEmpty = budget.expenses.isEmpty(),
        )
    }

    private fun Expense.toUiModel(): ExpenseUiModel =
        ExpenseUiModel(
            id = id,
            style = category.toStyle(),
            note = note,
            amount = amount,
            createdAt = createdAt,
        )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val WARNING_THRESHOLD = 80
    }
}
