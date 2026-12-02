package com.kelvinht.moneylife.presentation.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsPolicyTest {
    @Test
    fun acceptsPresetAndCustomLimits() {
        assertEquals(50_000L, SettingsPolicy.parseLimit("50000"))
        assertEquals(100_000L, SettingsPolicy.parseLimit("100000"))
        assertEquals(150_000L, SettingsPolicy.parseLimit("150000"))
        assertEquals(200_000L, SettingsPolicy.parseLimit("200000"))
        assertEquals(125_000L, SettingsPolicy.parseLimit(" 125000 "))
    }

    @Test
    fun rejectsBlankInvalidAndOverflowLimits() {
        listOf("", "0", "-1", "abc", "9223372036854775808").forEach { input ->
            assertNull(SettingsPolicy.parseLimit(input))
        }
    }

    @Test
    fun disabledReminderTakesPrecedenceOverSystemPermission() {
        assertEquals(ReminderStatus.DISABLED, SettingsPolicy.reminderStatus(false, false))
        assertEquals(ReminderStatus.DISABLED, SettingsPolicy.reminderStatus(false, true))
    }

    @Test
    fun enabledReminderWithoutPermissionIsBlocked() {
        assertEquals(ReminderStatus.BLOCKED, SettingsPolicy.reminderStatus(true, false))
    }

    @Test
    fun enabledReminderWithPermissionIsActive() {
        assertEquals(ReminderStatus.ACTIVE, SettingsPolicy.reminderStatus(true, true))
    }
}
