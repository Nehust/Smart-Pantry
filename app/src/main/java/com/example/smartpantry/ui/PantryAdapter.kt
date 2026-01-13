package com.example.smartpantry.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smartpantry.data.local.PantryItem
import com.example.smartpantry.databinding.RowPantryItemBinding
import com.example.smartpantry.utils.Formatters

class PantryAdapter(private val onItemClick: (PantryItem) -> Unit) :
    ListAdapter<PantryItem, PantryAdapter.PantryViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PantryViewHolder {
        val binding = RowPantryItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PantryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PantryViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    inner class PantryViewHolder(private val binding: RowPantryItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(getItem(position))
                }
            }
        }

        fun bind(item: PantryItem) {
            binding.item = item

            binding.chipQuantity.text = "Qty: ${item.quantity}"

            binding.chipExpiryStatus.text = Formatters.formatDaysLeft(item.expiryDate)
            val statusColor = Formatters.getExpiryStatusColor(item.expiryDate)
            binding.chipExpiryStatus.setChipBackgroundColor(ColorStateList.valueOf(statusColor))
            
            if(statusColor == Color.parseColor("#D32F2F")){
                 binding.chipExpiryStatus.setTextColor(Color.WHITE)
            } else {
                 binding.chipExpiryStatus.setTextColor(Color.BLACK)
            }

            binding.tvExpiryDate.text = "HSD: ${Formatters.formatDateSimple(item.expiryDate)}"

            binding.executePendingBindings()
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<PantryItem>() {
        override fun areItemsTheSame(oldItem: PantryItem, newItem: PantryItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: PantryItem, newItem: PantryItem): Boolean {
            return oldItem == newItem
        }
    }
}