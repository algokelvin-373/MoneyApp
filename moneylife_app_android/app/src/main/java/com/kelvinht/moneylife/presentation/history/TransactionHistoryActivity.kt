package com.kelvinht.moneylife.presentation.history

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.kelvinht.moneylife.MoneyLifeApplication
import com.kelvinht.moneylife.R
import com.kelvinht.moneylife.core.util.DateUtils
import com.kelvinht.moneylife.databinding.ActivityTransactionHistoryBinding
import com.kelvinht.moneylife.domain.model.ExpenseCategory
import com.kelvinht.moneylife.domain.model.TransactionHistoryFilter
import com.kelvinht.moneylife.presentation.addedit.AddExpenseActivity
import com.kelvinht.moneylife.presentation.common.toStyle
import com.kelvinht.moneylife.presentation.home.ExpenseAdapter
import com.kelvinht.moneylife.presentation.home.ExpenseUiModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDate

class TransactionHistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTransactionHistoryBinding
    private lateinit var viewModel: TransactionHistoryViewModel
    private lateinit var adapter: ExpenseAdapter
    private val container get() = (application as MoneyLifeApplication).container

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTransactionHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val initialFilter = restoreFilter(savedInstanceState)
        viewModel =
            ViewModelProvider(
                this,
                TransactionHistoryViewModelFactory(container.observeTransactionHistory, initialFilter),
            )[TransactionHistoryViewModel::class.java]
        adapter =
            ExpenseAdapter(
                onEditClick = { item ->
                    startActivity(
                        Intent(this, AddExpenseActivity::class.java)
                            .putExtra(AddExpenseActivity.EXTRA_EXPENSE_ID, item.id),
                    )
                },
                onDeleteClick = { item -> confirmDelete(item.id) },
            )
        binding.listHistory.layoutManager = LinearLayoutManager(this)
        binding.listHistory.adapter = adapter
        binding.buttonHistoryBack.setOnClickListener { finish() }
        binding.inputHistorySearch.setText(viewModel.filter.query)
        binding.inputHistorySearch.doAfterTextChanged { text ->
            updateFilter(viewModel.filter.copy(query = text?.toString().orEmpty()))
        }
        binding.buttonHistoryCategory.setOnClickListener { chooseCategory() }
        binding.buttonHistoryFrom.setOnClickListener { chooseDate(from = true) }
        binding.buttonHistoryTo.setOnClickListener { chooseDate(from = false) }
        binding.buttonHistoryReset.setOnClickListener {
            updateFilter(TransactionHistoryFilter.recent(LocalDate.now()))
            binding.inputHistorySearch.setText("")
        }
        renderFilter()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect(::render)
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        val filter = viewModel.filter
        outState.putString(KEY_FROM, filter.from.toString())
        outState.putString(KEY_TO, filter.to.toString())
        outState.putString(KEY_QUERY, filter.query)
        outState.putString(KEY_CATEGORY, filter.category?.name)
        super.onSaveInstanceState(outState)
    }

    private fun restoreFilter(state: Bundle?): TransactionHistoryFilter =
        runCatching {
            val today = LocalDate.now()
            val from = LocalDate.parse(state?.getString(KEY_FROM)).coerceAtMost(today)
            val to = LocalDate.parse(state?.getString(KEY_TO)).coerceAtMost(today)
            val category = ExpenseCategory.entries.firstOrNull { it.name == state?.getString(KEY_CATEGORY) }
            TransactionHistoryFilter(from, to, category, state?.getString(KEY_QUERY).orEmpty())
        }.getOrElse { TransactionHistoryFilter.recent(LocalDate.now()) }

    private fun updateFilter(filter: TransactionHistoryFilter) {
        viewModel.setFilter(filter)
        renderFilter()
    }

    private fun renderFilter() {
        val filter = viewModel.filter
        val category = filter.category?.let { getString(it.toStyle().labelRes) } ?: getString(R.string.history_all_categories)
        binding.buttonHistoryCategory.text = getString(R.string.history_category_format, category)
        binding.buttonHistoryFrom.text = getString(R.string.history_from_format, DateUtils.shortDisplayDate(filter.from.toString()))
        binding.buttonHistoryTo.text = getString(R.string.history_to_format, DateUtils.shortDisplayDate(filter.to.toString()))
    }

    private fun chooseCategory() {
        val categories = ExpenseCategory.entries
        val labels =
            (listOf(getString(R.string.history_all_categories)) + categories.map { getString(it.toStyle().labelRes) }).toTypedArray()
        val selected = viewModel.filter.category?.ordinal?.plus(1) ?: 0
        AlertDialog.Builder(this)
            .setTitle(R.string.category_label)
            .setSingleChoiceItems(labels, selected) { dialog, index ->
                updateFilter(viewModel.filter.copy(category = categories.getOrNull(index - 1)))
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun chooseDate(from: Boolean) {
        val filter = viewModel.filter
        val selected = if (from) filter.from else filter.to
        DatePickerDialog(
            this,
            { _, year, month, day ->
                val date = LocalDate.of(year, month + 1, day).coerceAtMost(LocalDate.now())
                val current = viewModel.filter
                updateFilter(if (from) current.withFrom(date) else current.withTo(date))
            },
            selected.year,
            selected.monthValue - 1,
            selected.dayOfMonth,
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }.show()
    }

    private fun render(state: TransactionHistoryState) {
        binding.progressHistory.isVisible = state.loading
        binding.textHistoryError.isVisible = state.failed
        binding.textHistoryEmpty.isVisible = !state.loading && !state.failed && state.expenses.isEmpty()
        binding.textHistoryCount.isVisible = !state.loading && !state.failed
        binding.textHistoryCount.text = getString(R.string.history_count_format, state.expenses.size)
        adapter.submitList(
            state.expenses.map { expense ->
                ExpenseUiModel(
                    id = expense.id,
                    style = expense.category.toStyle(),
                    note = expense.note,
                    amount = expense.amount,
                    createdAt = expense.createdAt,
                    dateKey = expense.dateKey,
                )
            },
        )
    }

    private fun confirmDelete(id: Long) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_confirm_title)
            .setMessage(R.string.delete_confirm_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                lifecycleScope.launch {
                    try {
                        container.deleteExpense(id)
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (exception: Exception) {
                        Toast.makeText(this@TransactionHistoryActivity, R.string.settings_operation_failed, Toast.LENGTH_LONG).show()
                    }
                }
            }
            .show()
    }

    private companion object {
        const val KEY_FROM = "history_from"
        const val KEY_TO = "history_to"
        const val KEY_QUERY = "history_query"
        const val KEY_CATEGORY = "history_category"
    }
}
