package com.kelvinht.moneylife.domain.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class ReminderSettings(
    val enabled: Boolean = true,
    val time: LocalTime = LocalTime.MIDNIGHT,
) {
    fun nextTrigger(now: LocalDateTime): LocalDateTime {
        val candidate = now.toLocalDate().atTime(time)
        return if (candidate.isAfter(now)) candidate else candidate.plusDays(1)
    }

    fun summaryDate(trigger: LocalDateTime): LocalDate =
        if (time == LocalTime.MIDNIGHT) trigger.toLocalDate().minusDays(1) else trigger.toLocalDate()
}
