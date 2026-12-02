package com.kelvinht.moneylife.domain.usecase

import com.kelvinht.moneylife.core.util.DateUtils
import com.kelvinht.moneylife.domain.repository.SavingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveSavingsBalanceUseCase(
    private val repository: SavingsRepository,
) {
    /** Settled savings from the selected month's first day through the selected day. */
    operator fun invoke(
        dateKey: String,
        todayKey: String = DateUtils.todayKey(),
    ): Flow<Long> {
        val lastSettledDate = DateUtils.dateKey(DateUtils.parseDate(todayKey).minusDays(1))
        return repository.observeBalance(DateUtils.monthKeyOf(dateKey), minOf(dateKey, lastSettledDate))
    }
}
