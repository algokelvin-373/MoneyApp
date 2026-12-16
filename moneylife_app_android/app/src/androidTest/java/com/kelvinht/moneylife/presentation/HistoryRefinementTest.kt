package com.kelvinht.moneylife.presentation

import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kelvinht.moneylife.R
import com.kelvinht.moneylife.databinding.ItemHistoryExpenseBinding
import com.kelvinht.moneylife.presentation.common.CategoryStyle
import com.kelvinht.moneylife.presentation.history.HistoryExpenseAdapter
import com.kelvinht.moneylife.presentation.history.TransactionHistoryActivity
import com.kelvinht.moneylife.presentation.home.ExpenseUiModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HistoryRefinementTest {
    @Test
    fun savingsColorAndRecycledExpenseColorAreCorrect() {
        ActivityScenario.launch(TransactionHistoryActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val adapter = HistoryExpenseAdapter({}, {})
                val holder = adapter.onCreateViewHolder(LinearLayout(activity), 0)
                val binding = ItemHistoryExpenseBinding.bind(holder.itemView)
                val expense =
                    ExpenseUiModel(
                        id = 1L,
                        style = CategoryStyle.TABUNGAN,
                        note = "",
                        amount = 10_000L,
                        createdAt = 0L,
                        dateKey = "2026-12-01",
                    )
                holder.bind(expense)
                assertEquals(ContextCompat.getColor(activity, R.color.ml012Primary), binding.textAmount.currentTextColor)
                holder.bind(expense.copy(style = CategoryStyle.MAKAN))
                assertEquals(ContextCompat.getColor(activity, R.color.onSurface), binding.textAmount.currentTextColor)
                val min = activity.resources.getDimensionPixelSize(R.dimen.min_touch_target)
                listOf(binding.buttonEdit, binding.buttonDelete).forEach { button ->
                    assertTrue(button.layoutParams.width >= min)
                    assertTrue(button.layoutParams.height >= min)
                    assertTrue(!button.contentDescription.isNullOrBlank())
                }
                val surface = ContextCompat.getColor(activity, R.color.surface)
                listOf(R.color.ml012Primary, R.color.ml012Hint, R.color.ml012Muted).forEach { color ->
                    assertTrue(ColorUtils.calculateContrast(ContextCompat.getColor(activity, color), surface) >= 4.5)
                }
            }
        }
    }
}
