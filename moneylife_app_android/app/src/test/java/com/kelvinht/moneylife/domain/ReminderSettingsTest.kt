package com.kelvinht.moneylife.domain

import com.kelvinht.moneylife.domain.model.ReminderSettings
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class ReminderSettingsTest {
    @Test
    fun midnightSummaryUsesPreviousDate() {
        val settings = ReminderSettings()
        val trigger = settings.nextTrigger(LocalDateTime.of(2026, 11, 30, 18, 0))
        assertEquals(LocalDateTime.of(2026, 12, 1, 0, 0), trigger)
        assertEquals(LocalDate.of(2026, 11, 30), settings.summaryDate(trigger))
    }

    @Test
    fun customTimeBeforeTriggerUsesToday() {
        val settings = ReminderSettings(time = LocalTime.of(20, 30))
        val trigger = settings.nextTrigger(LocalDateTime.of(2026, 11, 30, 19, 0))
        assertEquals(LocalDateTime.of(2026, 11, 30, 20, 30), trigger)
        assertEquals(LocalDate.of(2026, 11, 30), settings.summaryDate(trigger))
    }

    @Test
    fun customTimeAtOrAfterTriggerUsesTomorrow() {
        val settings = ReminderSettings(time = LocalTime.of(20, 30))
        assertEquals(
            LocalDateTime.of(2026, 12, 1, 20, 30),
            settings.nextTrigger(LocalDateTime.of(2026, 11, 30, 20, 30)),
        )
    }
}
