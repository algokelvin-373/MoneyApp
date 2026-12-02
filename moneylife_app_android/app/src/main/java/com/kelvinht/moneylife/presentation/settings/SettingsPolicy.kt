package com.kelvinht.moneylife.presentation.settings

internal enum class ReminderStatus {
    DISABLED,
    BLOCKED,
    ACTIVE,
}

internal object SettingsPolicy {
    fun parseLimit(input: String): Long? = input.trim().toLongOrNull()?.takeIf { it > 0L }

    fun reminderStatus(
        enabled: Boolean,
        notificationsAllowed: Boolean,
    ): ReminderStatus =
        when {
            !enabled -> ReminderStatus.DISABLED
            !notificationsAllowed -> ReminderStatus.BLOCKED
            else -> ReminderStatus.ACTIVE
        }
}
