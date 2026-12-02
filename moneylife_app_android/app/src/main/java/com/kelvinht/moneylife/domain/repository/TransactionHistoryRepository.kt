package com.kelvinht.moneylife.domain.repository

import com.kelvinht.moneylife.domain.model.Expense
import kotlinx.coroutines.flow.Flow

interface TransactionHistoryRepository {
    fun observeHistory(
        from: String,
        to: String,
    ): Flow<List<Expense>>
}
