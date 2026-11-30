package com.kelvinht.moneylife.data.preferences

import android.content.Context
import com.kelvinht.moneylife.domain.model.ReminderSettings
import java.time.LocalTime

class AppPreferences(context: Context) {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var onboardingComplete: Boolean
        get() = preferences.getBoolean(KEY_ONBOARDING, false)
        set(value) {
            preferences.edit().putBoolean(KEY_ONBOARDING, value).apply()
        }

    fun reminderSettings(): ReminderSettings =
        ReminderSettings(
            enabled = preferences.getBoolean(KEY_REMINDER_ENABLED, true),
            time =
                LocalTime.of(
                    preferences.getInt(KEY_REMINDER_HOUR, 0).coerceIn(0, 23),
                    preferences.getInt(KEY_REMINDER_MINUTE, 0).coerceIn(0, 59),
                ),
        )

    fun saveReminder(settings: ReminderSettings) {
        preferences.edit()
            .putBoolean(KEY_REMINDER_ENABLED, settings.enabled)
            .putInt(KEY_REMINDER_HOUR, settings.time.hour)
            .putInt(KEY_REMINDER_MINUTE, settings.time.minute)
            .apply()
    }

    private companion object {
        const val FILE_NAME = "moneylife_preferences"
        const val KEY_ONBOARDING = "onboarding_complete"
        const val KEY_REMINDER_ENABLED = "reminder_enabled"
        const val KEY_REMINDER_HOUR = "reminder_hour"
        const val KEY_REMINDER_MINUTE = "reminder_minute"
    }
}
