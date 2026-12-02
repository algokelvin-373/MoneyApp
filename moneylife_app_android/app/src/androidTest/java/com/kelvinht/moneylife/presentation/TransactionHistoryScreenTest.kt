package com.kelvinht.moneylife.presentation

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kelvinht.moneylife.R
import com.kelvinht.moneylife.data.local.MoneyLifeDatabase
import com.kelvinht.moneylife.data.local.entity.ExpenseEntity
import com.kelvinht.moneylife.presentation.history.TransactionHistoryActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class TransactionHistoryScreenTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val dao get() = MoneyLifeDatabase.getInstance(context).expenseDao()

    @Test
    fun rangeQueryIncludesBothEndpointsAndOrdersNewestFirst() =
        runBlocking {
            val today = LocalDate.now()
            val older = insert(today.minusDays(2), "MAKAN", "ml006-range")
            val newer = insert(today, "MAKAN", "ml006-range")
            val outside = insert(today.minusDays(3), "MAKAN", "ml006-range")
            try {
                val rows = dao.observeHistory(today.minusDays(2).toString(), today.toString()).first()
                assertEquals(listOf(newer, older), rows.filter { it.id in listOf(older, newer, outside) }.map { it.id })
            } finally {
                listOf(older, newer, outside).forEach { dao.deleteById(it) }
            }
        }

    @Test
    fun searchAndCategoryFilterAreCombinedAndSurviveRecreation() {
        val today = LocalDate.now()
        val ids =
            runBlocking {
                listOf(
                    insert(today, "MAKAN", "ml006-ui-kopi"),
                    insert(today, "TRANSPORT", "ml006-ui-kopi"),
                    insert(today.minusDays(45), "MAKAN", "ml006-ui-kopi"),
                )
            }
        try {
            ActivityScenario.launch(TransactionHistoryActivity::class.java).use { scenario ->
                onView(withId(R.id.inputHistorySearch)).perform(replaceText("ML006-UI-KOPI"), closeSoftKeyboard())
                awaitCount(2)
                onView(withId(R.id.buttonHistoryCategory)).perform(click())
                onView(withText(R.string.category_makan)).inRoot(isDialog()).perform(click())
                awaitCount(1)
                scenario.recreate()
                awaitCount(1)
                onView(withId(R.id.inputHistorySearch)).check(matches(withText("ML006-UI-KOPI")))
                onView(withId(R.id.inputHistorySearch)).perform(replaceText("ml006-no-such-note"), closeSoftKeyboard())
                awaitCount(0)
                onView(withId(R.id.textHistoryEmpty)).check(matches(isDisplayed()))
            }
        } finally {
            runBlocking { ids.forEach { dao.deleteById(it) } }
        }
    }

    private suspend fun insert(
        date: LocalDate,
        category: String,
        note: String,
    ): Long =
        dao.insert(
            ExpenseEntity(
                category = category,
                amount = 10_000L,
                note = note,
                dateKey = date.toString(),
                createdAt = System.currentTimeMillis(),
            ),
        )

    private fun awaitCount(count: Int) {
        val deadline = System.currentTimeMillis() + 10_000L
        var failure: Throwable? = null
        while (System.currentTimeMillis() < deadline) {
            try {
                onView(withId(R.id.textHistoryCount))
                    .check(matches(isDisplayed()))
                    .check(matches(withText(context.getString(R.string.history_count_format, count))))
                return
            } catch (error: Throwable) {
                failure = error
                Thread.sleep(100L)
            }
        }
        throw AssertionError("History count did not reach $count", failure)
    }
}
