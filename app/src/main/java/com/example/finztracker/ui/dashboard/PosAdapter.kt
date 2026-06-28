package com.example.finztracker.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.finztracker.R
import com.example.finztracker.data.local.model.PosWithBalance
import com.example.finztracker.databinding.ItemPosBinding
import com.example.finztracker.util.CurrencyFormatter

class PosAdapter(
    private val onItemClick: (PosWithBalance) -> Unit,
    private val onEditClick: (PosWithBalance) -> Unit,
    private val onDeleteClick: (PosWithBalance) -> Unit
) : ListAdapter<PosWithBalance, PosAdapter.PosViewHolder>(DIFF) {

    var openedItemId: Long = -1L
        private set
    var openedPosition: Int = RecyclerView.NO_POSITION
        private set

    fun isOpen(itemId: Long) = openedItemId == itemId

    fun openItem(itemId: Long, position: Int) {
        openedItemId = itemId
        openedPosition = position
    }

    fun closeItem() {
        openedItemId = -1L
        openedPosition = RecyclerView.NO_POSITION
    }

    fun closeItemAndNotify() {
        val prev = openedPosition
        closeItem()
        if (prev != RecyclerView.NO_POSITION) notifyItemChanged(prev)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PosViewHolder {
        val binding = ItemPosBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PosViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PosViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PosViewHolder(
        val binding: ItemPosBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: PosWithBalance) {
            val density = binding.root.context.resources.displayMetrics.density

            binding.textNamaPos.text = item.namaPos
            binding.textBudget.text = binding.root.context.getString(
                R.string.budget_prefix, CurrencyFormatter.format(item.budgetAwal)
            )
            binding.textSisaSaldo.text = CurrencyFormatter.format(item.sisaSaldo)
            binding.textSisaSaldo.setTextColor(
                ContextCompat.getColor(
                    binding.root.context,
                    if (item.sisaSaldo < 0) R.color.saldo_negative else R.color.saldo_normal
                )
            )

            // Restore card position from open state (no animation — handles recycling)
            binding.cardFront.translationX =
                if (isOpen(item.idPos)) -(144 * density) else 0f

            // Tap front card: navigate if closed, close if open
            binding.cardFront.setOnClickListener {
                if (isOpen(item.idPos)) {
                    closeItem()
                    binding.cardFront.animate().translationX(0f).setDuration(150).start()
                } else {
                    onItemClick(item)
                }
            }

            // Edit button: close card then invoke callback
            binding.btnSwipeEdit.setOnClickListener {
                closeItem()
                binding.cardFront.animate().translationX(0f).setDuration(150).start()
                onEditClick(item)
            }

            // Delete button: close card then invoke callback
            binding.btnSwipeDelete.setOnClickListener {
                closeItem()
                binding.cardFront.animate().translationX(0f).setDuration(150).start()
                onDeleteClick(item)
            }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<PosWithBalance>() {
            override fun areItemsTheSame(old: PosWithBalance, new: PosWithBalance) =
                old.idPos == new.idPos

            override fun areContentsTheSame(old: PosWithBalance, new: PosWithBalance) =
                old == new
        }
    }
}
