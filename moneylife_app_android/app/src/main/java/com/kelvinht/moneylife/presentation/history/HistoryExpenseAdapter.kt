package com.kelvinht.moneylife.presentation.history

import android.content.res.ColorStateList
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kelvinht.moneylife.R
import com.kelvinht.moneylife.core.format.RupiahFormatter
import com.kelvinht.moneylife.core.util.DateUtils
import com.kelvinht.moneylife.databinding.ItemHistoryExpenseBinding
import com.kelvinht.moneylife.presentation.common.CategoryStyle
import com.kelvinht.moneylife.presentation.home.ExpenseUiModel

class HistoryExpenseAdapter(
    private val onEditClick: (ExpenseUiModel) -> Unit,
    private val onDeleteClick: (ExpenseUiModel) -> Unit,
) : ListAdapter<ExpenseUiModel, HistoryExpenseAdapter.ExpenseViewHolder>(DIFF_CALLBACK) {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ExpenseViewHolder {
        val binding =
            ItemHistoryExpenseBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false,
            )
        return ExpenseViewHolder(binding, onEditClick, onDeleteClick)
    }

    override fun onBindViewHolder(
        holder: ExpenseViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position))
    }

    class ExpenseViewHolder(
        private val binding: ItemHistoryExpenseBinding,
        private val onEditClick: (ExpenseUiModel) -> Unit,
        private val onDeleteClick: (ExpenseUiModel) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {
        init {
            val configuration = binding.root.resources.configuration
            if (configuration.fontScale >= 1.5f || configuration.screenWidthDp < 340) {
                binding.rowContent.orientation = LinearLayout.VERTICAL
                binding.rowDetails.layoutParams =
                    LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                    )
                binding.rowActions.layoutParams =
                    LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                    ).apply { gravity = Gravity.END }
            }
        }

        fun bind(item: ExpenseUiModel) {
            val context = binding.root.context

            val icon = historyIcon(item.style)
            binding.imageCategory.setImageResource(icon.drawable)
            binding.imageCategory.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, icon.background))
            binding.imageCategory.imageTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, icon.foreground))
            binding.textCategory.text = context.getString(item.style.labelRes)
            binding.textAmount.text = RupiahFormatter.format(item.amount)
            val amountColor = if (item.style == CategoryStyle.TABUNGAN) R.color.ml012Primary else R.color.onSurface
            binding.textAmount.setTextColor(ContextCompat.getColor(context, amountColor))
            val time = DateUtils.formatTime(item.createdAt)
            binding.textTime.text =
                item.dateKey?.let { date ->
                    context.getString(R.string.history_row_date, DateUtils.shortDisplayDate(date), time)
                } ?: time

            if (item.note.isBlank()) {
                binding.textNote.visibility = View.GONE
            } else {
                binding.textNote.visibility = View.VISIBLE
                binding.textNote.text = item.note
            }

            binding.buttonEdit.contentDescription =
                context.getString(
                    R.string.a11y_edit_transaction,
                    binding.textCategory.text,
                    binding.textAmount.text,
                    binding.textTime.text,
                )
            binding.buttonDelete.contentDescription =
                context.getString(
                    R.string.a11y_delete_transaction,
                    binding.textCategory.text,
                    binding.textAmount.text,
                    binding.textTime.text,
                )
            binding.buttonEdit.setOnClickListener { onEditClick(item) }
            binding.buttonDelete.setOnClickListener { onDeleteClick(item) }
        }
    }

    private data class HistoryIcon(
        @DrawableRes val drawable: Int,
        @ColorRes val background: Int,
        @ColorRes val foreground: Int,
    )

    private companion object {
        fun historyIcon(style: CategoryStyle): HistoryIcon =
            when (style) {
                CategoryStyle.MAKAN -> HistoryIcon(R.drawable.ml012_ic_food, R.color.ml012Mint, R.color.ml012Primary)
                CategoryStyle.TRANSPORT -> HistoryIcon(R.drawable.ml012_ic_bus, R.color.ml012Blue, R.color.ml012DarkBlue)
                CategoryStyle.JAJAN -> HistoryIcon(R.drawable.ml012_ic_snack, R.color.ml012Gold, R.color.ml012Brown)
                CategoryStyle.KEBUTUHAN_LAIN ->
                    HistoryIcon(R.drawable.ml012_ic_receipt, R.color.ml012Lavender, R.color.ml012Primary)
                CategoryStyle.KEBUTUHAN_ORANG_TUA ->
                    HistoryIcon(R.drawable.ml012_ic_heart, R.color.ml012Pink, R.color.ml012Rose)
                CategoryStyle.TOP_UP_COINS_TIKTOK ->
                    HistoryIcon(R.drawable.ml012_ic_coin, R.color.ml012Lavender, R.color.ml012DarkBlue)
                CategoryStyle.UANG_AMAL ->
                    HistoryIcon(R.drawable.ml012_ic_charity, R.color.ml012DeepMint, R.color.ml012Primary)
                CategoryStyle.TABUNGAN ->
                    HistoryIcon(R.drawable.ml012_ic_pig, R.color.ml012Primary, R.color.surface)
            }

        val DIFF_CALLBACK =
            object : DiffUtil.ItemCallback<ExpenseUiModel>() {
                override fun areItemsTheSame(
                    oldItem: ExpenseUiModel,
                    newItem: ExpenseUiModel,
                ): Boolean = oldItem.id == newItem.id

                override fun areContentsTheSame(
                    oldItem: ExpenseUiModel,
                    newItem: ExpenseUiModel,
                ): Boolean = oldItem == newItem
            }
    }
}
