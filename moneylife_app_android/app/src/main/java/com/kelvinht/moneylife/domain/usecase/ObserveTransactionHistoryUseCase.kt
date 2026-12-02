package com.kelvinht.moneylife.domain.usecase

import com.kelvinht.moneylife.domain.model.Expense
import com.kelvinht.moneylife.domain.model.TransactionHistoryFilter
import com.kelvinht.moneylife.domain.repository.TransactionHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveTransactionHistoryUseCase(
    private val repository: TransactionHistoryRepository,
) {
    operator fun invoke(filter: TransactionHistoryFilter): Flow<List<Expense>> =
        repository.observeHistory(filter.from.toString(), filter.to.toString())
            .map { expenses -> expenses.filter(filter::matches) }
}
