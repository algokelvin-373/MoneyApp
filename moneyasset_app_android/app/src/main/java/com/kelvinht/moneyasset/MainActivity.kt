package com.kelvinht.moneyasset

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kelvinht.moneyasset.databinding.ActivityMainBinding
import com.kelvinht.moneyasset.databinding.DialogAssetBinding
import com.kelvinht.moneyasset.databinding.ItemCardBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var repository: AssetRepository
    private var assets = emptyList<Asset>()
    private var loading = false
    private val currency = NumberFormat.getIntegerInstance(Locale("id", "ID"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
        repository = AssetRepository(AssetDatabase.get(this))
        binding.addAsset.setOnClickListener { showAdd() }
        binding.retry.setOnClickListener { refresh() }
        refresh()
    }

    private fun refresh() {
        if (loading) return
        loading = true
        binding.addAsset.isEnabled = false
        binding.retry.visibility = View.GONE
        lifecycleScope.launch {
            try {
                render(repository.snapshot())
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                binding.total.setText(R.string.generic_error)
                binding.assets.removeAllViews()
                binding.history.removeAllViews()
                binding.retry.visibility = View.VISIBLE
            } finally {
                loading = false
            }
        }
    }

    private fun render(snapshot: AssetSnapshot) {
        assets = snapshot.assets
        binding.total.text = rupiah(snapshot.total)
        binding.assets.removeAllViews()
        binding.history.removeAllViews()
        binding.addAsset.isEnabled = true
        if (assets.isEmpty()) showEmpty(binding.assets, R.string.empty_assets)
        assets.forEach { asset ->
            val card = ItemCardBinding.inflate(layoutInflater, binding.assets, false)
            card.title.text = asset.name
            card.detail.text = categoryLabel(AssetCategory.valueOf(asset.category))
            card.value.text = rupiah(asset.balance)
            card.action.visibility = View.VISIBLE
            card.action.text = getString(R.string.manage_asset, asset.name)
            card.action.setOnClickListener { if (!loading) showActions(asset) }
            binding.assets.addView(card.root)
        }
        if (snapshot.entries.isEmpty()) showEmpty(binding.history, R.string.empty_history)
        val names = assets.associate { it.id to it.name }
        snapshot.entries.forEach { entry ->
            val card = ItemCardBinding.inflate(layoutInflater, binding.history, false)
            val type = EntryType.valueOf(entry.type)
            val source = names[entry.assetId].orEmpty()
            val label = getString(entryLabel(type))
            val description =
                if (entry.targetId != null) {
                    getString(R.string.transfer_line, source, names[entry.targetId].orEmpty())
                } else {
                    source
                }
            card.title.text = getString(R.string.history_line, label, description)
            card.detail.text = DateFormat.getDateTimeInstance().format(Date(entry.createdAt))
            card.value.text = rupiah(entry.amount)
            binding.history.addView(card.root)
        }
    }

    private fun showEmpty(
        parent: LinearLayout,
        message: Int,
    ) {
        parent.addView(
            TextView(this).apply {
                setText(message)
                setTextColor(getColor(R.color.text_secondary))
                textSize = 16f
            },
        )
    }

    private fun showAdd() {
        val form = DialogAssetBinding.inflate(layoutInflater)
        form.amountLayout.hint = getString(R.string.initial_balance)
        setOptions(form, AssetCategory.entries.map(::categoryLabel))
        showForm(R.string.add_asset, form) {
            val opening = BalanceRules.parseAmount(form.amount.text.toString().ifBlank { "0" }, allowZero = true)
            repository.add(
                form.name.text.toString(),
                AssetCategory.entries[form.selection.selectedItemPosition],
                opening,
            )
        }
    }

    private fun showActions(asset: Asset) {
        val operations = listOf(EntryType.DEPOSIT, EntryType.WITHDRAW, EntryType.TRANSFER)
        MaterialAlertDialogBuilder(this)
            .setTitle(asset.name)
            .setItems(operations.map { getString(entryLabel(it)) }.toTypedArray()) { _, index ->
                showOperation(asset, operations[index])
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showOperation(
        asset: Asset,
        type: EntryType,
    ) {
        val targets = assets.filter { it.id != asset.id }
        if (type == EntryType.TRANSFER && targets.isEmpty()) {
            Toast.makeText(this, R.string.transfer_unavailable, Toast.LENGTH_LONG).show()
            return
        }
        val form = DialogAssetBinding.inflate(layoutInflater)
        form.nameLayout.visibility = View.GONE
        if (type == EntryType.TRANSFER) {
            form.selectionLabel.setText(R.string.target_asset)
            setOptions(
                form,
                targets.map {
                    getString(R.string.history_line, it.name, categoryLabel(AssetCategory.valueOf(it.category)))
                },
            )
        } else {
            form.selectionLabel.visibility = View.GONE
            form.selection.visibility = View.GONE
        }
        showForm(entryLabel(type), form) {
            val amount = BalanceRules.parseAmount(form.amount.text.toString())
            when (type) {
                EntryType.DEPOSIT -> repository.deposit(asset.id, amount)
                EntryType.WITHDRAW -> repository.withdraw(asset.id, amount)
                EntryType.TRANSFER ->
                    repository.transfer(
                        asset.id,
                        targets[form.selection.selectedItemPosition].id,
                        amount,
                    )
                EntryType.OPENING -> error("Unexpected operation")
            }
        }
    }

    private fun setOptions(
        form: DialogAssetBinding,
        options: List<String>,
    ) {
        form.selection.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_item, options).apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
    }

    private fun showForm(
        title: Int,
        form: DialogAssetBinding,
        action: suspend () -> Unit,
    ) {
        val dialog =
            MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setView(form.root)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create()
        dialog.setOnShowListener {
            val save = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val cancel = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
            save.setOnClickListener {
                form.nameLayout.error = null
                form.amountLayout.error = null
                save.isEnabled = false
                cancel.isEnabled = false
                dialog.setCancelable(false)
                dialog.setCanceledOnTouchOutside(false)
                lifecycleScope.launch {
                    try {
                        action()
                        dialog.dismiss()
                        Toast.makeText(this@MainActivity, R.string.saved, Toast.LENGTH_SHORT).show()
                        refresh()
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (exception: LedgerException) {
                        val message = getString(errorLabel(exception.violation))
                        if (exception.violation == Violation.NAME) {
                            form.nameLayout.error = message
                        } else {
                            form.amountLayout.error = message
                        }
                    } catch (_: Exception) {
                        form.amountLayout.error = getString(R.string.generic_error)
                    } finally {
                        save.isEnabled = true
                        cancel.isEnabled = true
                        dialog.setCancelable(true)
                        dialog.setCanceledOnTouchOutside(true)
                    }
                }
            }
        }
        dialog.show()
    }

    private fun rupiah(value: Long): String = getString(R.string.rupiah_format, currency.format(value))

    private fun categoryLabel(category: AssetCategory): String =
        getString(
            when (category) {
                AssetCategory.BANK -> R.string.category_bank
                AssetCategory.CASH -> R.string.category_cash
                AssetCategory.WALLET -> R.string.category_wallet
                AssetCategory.DEPOSIT -> R.string.category_deposit
                AssetCategory.GOLD -> R.string.category_gold
                AssetCategory.INVESTMENT -> R.string.category_investment
                AssetCategory.OTHER -> R.string.category_other
            },
        )

    private fun entryLabel(type: EntryType): Int =
        when (type) {
            EntryType.OPENING -> R.string.initial_entry
            EntryType.DEPOSIT -> R.string.deposit
            EntryType.WITHDRAW -> R.string.withdraw
            EntryType.TRANSFER -> R.string.transfer
        }

    private fun errorLabel(violation: Violation): Int =
        when (violation) {
            Violation.NAME -> R.string.invalid_name
            Violation.AMOUNT -> R.string.invalid_amount
            Violation.INSUFFICIENT -> R.string.balance_low
            Violation.LIMIT -> R.string.balance_limit
            Violation.MISSING -> R.string.asset_missing
            Violation.SAME_ASSET -> R.string.same_asset
        }
}
