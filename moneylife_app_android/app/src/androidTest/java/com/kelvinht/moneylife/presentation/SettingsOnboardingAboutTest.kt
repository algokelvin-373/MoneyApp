package com.kelvinht.moneylife.presentation

import android.content.Context
import android.graphics.Color
import android.widget.EditText
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.hasErrorText
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isEnabled
import androidx.test.espresso.matcher.ViewMatchers.isSelected
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kelvinht.moneylife.BuildConfig
import com.kelvinht.moneylife.R
import com.kelvinht.moneylife.data.preferences.AppPreferences
import com.kelvinht.moneylife.domain.model.ReminderSettings
import com.kelvinht.moneylife.presentation.onboarding.OnboardingActivity
import com.kelvinht.moneylife.presentation.settings.AboutActivity
import com.kelvinht.moneylife.presentation.settings.SettingsActivity
import org.hamcrest.Matchers.not
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalTime

@RunWith(AndroidJUnit4::class)
class SettingsOnboardingAboutTest {
    private val context: Context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val preferences get() = AppPreferences(context)

    @Before
    fun resetPreferences() {
        preferences.onboardingComplete = false
        preferences.saveReminder(ReminderSettings(enabled = false))
    }

    @After
    fun restorePreferences() {
        preferences.onboardingComplete = false
        preferences.saveReminder(ReminderSettings())
    }

    @Test
    fun onboardingRejectsZeroBudgetAndDoesNotMarkComplete() {
        ActivityScenario.launch(OnboardingActivity::class.java).use {
            onView(withId(R.id.buttonStart)).perform(scrollTo(), click())
            onView(withId(R.id.inputInitialLimit)).perform(scrollTo(), replaceText("0"), closeSoftKeyboard())
            onView(withId(R.id.buttonStart)).perform(scrollTo(), click())
            onView(withId(R.id.inputInitialLimit)).check(matches(hasErrorText(context.getString(R.string.custom_limit_invalid))))
            assertFalse(preferences.onboardingComplete)
        }
    }

    @Test
    fun onboardingNavigatesAndRestoresBudgetAfterRecreation() {
        ActivityScenario.launch(OnboardingActivity::class.java).use { scenario ->
            onView(withId(R.id.buttonRestore)).perform(scrollTo()).check(matches(isEnabled()))
            onView(withId(R.id.buttonStart)).perform(scrollTo(), click())
            onView(withId(R.id.inputInitialLimit)).perform(scrollTo(), replaceText("125000"), closeSoftKeyboard())
            scenario.onActivity { activity ->
                assertEquals(Color.BLACK, activity.findViewById<EditText>(R.id.inputInitialLimit).currentTextColor)
            }
            scenario.recreate()
            onView(withId(R.id.inputInitialLimit)).check(matches(withText("125000")))
            onView(withId(R.id.buttonStart)).perform(scrollTo(), click())
            onView(withId(R.id.textSavingsTitle)).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withId(R.id.buttonBack)).perform(scrollTo(), click())
            onView(withId(R.id.inputInitialLimit)).check(matches(withText("125000")))
            assertFalse(preferences.onboardingComplete)
        }
    }

    @Test
    fun finishingOnboardingPersistsCompletion() {
        ActivityScenario.launch(OnboardingActivity::class.java).use {
            onView(withId(R.id.buttonStart)).perform(scrollTo(), click())
            onView(withId(R.id.buttonStart)).perform(scrollTo(), click())
            onView(withId(R.id.buttonStart)).perform(scrollTo(), click())
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            assertTrue(preferences.onboardingComplete)
        }
    }

    @Test
    fun skippingOnboardingPersistsCompletion() {
        ActivityScenario.launch(OnboardingActivity::class.java).use {
            onView(withId(R.id.buttonSkip)).perform(scrollTo(), click())
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            assertTrue(preferences.onboardingComplete)
        }
    }

    @Test
    fun reminderTimeAndSwitchAreRestoredFromPreferences() {
        preferences.saveReminder(ReminderSettings(enabled = true, time = LocalTime.of(19, 15)))
        ActivityScenario.launch(SettingsActivity::class.java).use { scenario ->
            onView(withId(R.id.buttonReminderTime)).perform(scrollTo())
                .check(matches(withText(context.getString(R.string.settings_reminder_time_format, "19:15"))))
            onView(withId(R.id.buttonAbout)).perform(scrollTo())
            onView(withId(R.id.switchReminder)).perform(scrollTo(), click())
            assertFalse(preferences.reminderSettings().enabled)
            scenario.recreate()
            assertEquals(LocalTime.of(19, 15), preferences.reminderSettings().time)
        }
    }

    @Test
    fun settingsPresetFillsBudgetWithoutSaving() {
        ActivityScenario.launch(SettingsActivity::class.java).use { scenario ->
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            onView(withId(R.id.buttonBudget150)).perform(scrollTo(), click())
            onView(withId(R.id.buttonBudget150)).check(matches(isSelected()))
            onView(withId(R.id.buttonBudget100)).check(matches(not(isSelected())))
            onView(withId(R.id.inputDailyLimit)).check(matches(withText("150000")))
            onView(withId(R.id.inputDailyLimit)).perform(scrollTo(), replaceText("125000"), closeSoftKeyboard())
            scenario.onActivity { activity ->
                assertEquals(Color.BLACK, activity.findViewById<EditText>(R.id.inputDailyLimit).currentTextColor)
            }
            onView(withId(R.id.buttonBudget150)).check(matches(not(isSelected())))
            onView(withId(R.id.buttonBudget200)).perform(scrollTo(), click())
            onView(withId(R.id.inputDailyLimit)).check(matches(withText("200000")))
            onView(withId(R.id.buttonBudget200)).check(matches(isSelected()))
        }
    }

    @Test
    fun settingsShowsDisabledNotificationStatus() {
        ActivityScenario.launch(SettingsActivity::class.java).use {
            onView(withId(R.id.textNotificationStatus)).perform(scrollTo())
                .check(matches(withText(R.string.settings_notification_disabled)))
            onView(withId(R.id.buttonNotificationSettings)).perform(scrollTo()).check(matches(isDisplayed()))
        }
    }

    @Test
    fun settingsDisplaysLastBackupStatus() {
        ActivityScenario.launch(SettingsActivity::class.java).use {
            onView(withId(R.id.textBackupStatus)).perform(scrollTo()).check(matches(isDisplayed()))
        }
    }

    @Test
    fun settingsOpensAboutAndDisplaysBuildVersion() {
        ActivityScenario.launch(SettingsActivity::class.java).use {
            onView(withId(R.id.buttonAbout)).perform(scrollTo(), click())
            onView(withId(R.id.textVersion)).check(
                matches(withText(context.getString(R.string.about_version_format, BuildConfig.VERSION_NAME))),
            )
        }
    }

    @Test
    fun aboutDisplaysProjectAndFeedbackActions() {
        ActivityScenario.launch(AboutActivity::class.java).use {
            onView(withId(R.id.buttonProject)).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withId(R.id.buttonFeedback)).perform(scrollTo()).check(matches(isDisplayed()))
        }
    }
}
