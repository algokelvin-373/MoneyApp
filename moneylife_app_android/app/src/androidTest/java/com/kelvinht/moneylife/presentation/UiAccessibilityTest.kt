package com.kelvinht.moneylife.presentation

import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kelvinht.moneylife.R
import com.kelvinht.moneylife.databinding.ItemExpenseBinding
import com.kelvinht.moneylife.presentation.addedit.AddExpenseActivity
import com.kelvinht.moneylife.presentation.summary.MonthlyDailySpendingChartView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.YearMonth

@RunWith(AndroidJUnit4::class)
class UiAccessibilityTest {
    @Test
    fun addFormControlsMeetMinimumTouchTargetAndSelectionIsExposed() {
        ActivityScenario.launch(AddExpenseActivity::class.java).use { scenario ->
            onView(withId(R.id.inputAmount)).perform(closeSoftKeyboard())
            onView(withId(R.id.categoryTransport)).perform(click())
            scenario.onActivity { activity ->
                val min = activity.resources.getDimensionPixelSize(R.dimen.min_touch_target)
                listOf(R.id.buttonBack, R.id.buttonReset, R.id.quick10, R.id.quick20, R.id.quick50, R.id.quick100).forEach { id ->
                    val view = activity.findViewById<View>(id)
                    assertTrue("Touch width for $id", view.width >= min)
                    assertTrue("Touch height for $id", view.height >= min)
                }
                val selected = activity.findViewById<View>(R.id.categoryTransport)
                assertTrue(selected.isSelected)
                assertEquals(activity.getString(R.string.a11y_selected), ViewCompat.getStateDescription(selected).toString())
                assertFalse(activity.findViewById<View>(R.id.categoryMakan).isSelected)
                assertEquals(activity.getString(R.string.category_transport), selected.contentDescription.toString())
            }
        }
    }

    @Test
    fun transactionActionsMeetMinimumTouchTargetAndTextColorsHaveContrast() {
        ActivityScenario.launch(AddExpenseActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val parent = LinearLayout(activity)
                val binding = ItemExpenseBinding.inflate(LayoutInflater.from(activity), parent, false)
                val min = activity.resources.getDimensionPixelSize(R.dimen.min_touch_target)
                listOf(binding.buttonEdit, binding.buttonDelete).forEach { button ->
                    assertTrue(button.layoutParams.width >= min)
                    assertTrue(button.layoutParams.height >= min)
                    assertFalse(button.contentDescription.isNullOrBlank())
                }
                val surface = ContextCompat.getColor(activity, R.color.surface)
                listOf(R.color.textSecondary, R.color.navMuted, R.color.budgetSafeText, R.color.budgetWarningText, R.color.budgetErrorText)
                    .forEach { color ->
                        assertTrue(ColorUtils.calculateContrast(ContextCompat.getColor(activity, color), surface) >= 4.5)
                    }
            }
        }
    }

    @Test
    fun chartAnnouncesPeakAndEmptyState() {
        ActivityScenario.launch(AddExpenseActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val chart = MonthlyDailySpendingChartView(activity)
                val month = YearMonth.of(2024, 2)
                chart.setMonthlyData(month, mapOf("2024-02-29" to 25_000L))
                assertTrue(chart.contentDescription.toString().contains("29"))
                assertTrue(chart.contentDescription.toString().contains("Rp 25.000"))
                chart.setMonthlyData(month, emptyMap())
                assertTrue(chart.contentDescription.toString().contains("Belum ada pengeluaran"))
            }
        }
    }
}
