package com.kelvinht.moneylife.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kelvinht.moneylife.domain.model.Expense
import com.kelvinht.moneylife.domain.model.TransactionHistoryFilter
import com.kelvinht.moneylife.domain.usecase.ObserveTransactionHistoryUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

data class TransactionHistoryState(
    val expenses: List<Expense> = emptyList(),
    val loading: Boolean = false,
    val failed: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionHistoryViewModel(
    private val observeHistory: ObserveTransactionHistoryUseCase,
    initialFilter: TransactionHistoryFilter,
) : ViewModel() {
    private val selection = MutableStateFlow(initialFilter)
    val filter: TransactionHistoryFilter get() = selection.value

    val state =
        selection.flatMapLatest { selected ->
            observeHistory(selected)
                .map { expenses -> TransactionHistoryState(expenses = expenses) }
                .onStart { emit(TransactionHistoryState(loading = true)) }
                .catch { emit(TransactionHistoryState(failed = true)) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), TransactionHistoryState(loading = true))

    fun setFilter(filter: TransactionHistoryFilter) {
        selection.value = filter
    }
}

class TransactionHistoryViewModelFactory(
    private val observeHistory: ObserveTransactionHistoryUseCase,
    private val initialFilter: TransactionHistoryFilter,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(TransactionHistoryViewModel::class.java))
        @Suppress("UNCHECKED_CAST")
        return TransactionHistoryViewModel(observeHistory, initialFilter) as T
    }
}
