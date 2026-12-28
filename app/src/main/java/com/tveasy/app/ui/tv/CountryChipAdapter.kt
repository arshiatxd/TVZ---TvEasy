package com.tveasy.app.ui.tv

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tveasy.app.databinding.ItemCountryChipBinding

data class CountryChipItem(
    val code: String,
    val label: String,
    val flagRes: Int,
    val isAction: Boolean = false
)

class CountryChipAdapter(
    private val onSelect: (CountryChipItem) -> Unit
) : RecyclerView.Adapter<CountryChipAdapter.ViewHolder>() {

    private var items: List<CountryChipItem> = emptyList()
    private var selectedCode: String = "IR"

    fun submit(newItems: List<CountryChipItem>, activeCode: String) {
        items = newItems
        selectedCode = activeCode
        notifyDataSetChanged()
    }

    fun setSelected(code: String) {
        selectedCode = code
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCountryChipBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    inner class ViewHolder(private val binding: ItemCountryChipBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CountryChipItem) {
            binding.chipLabel.text = item.label
            if (item.flagRes != 0) {
                binding.chipFlag.visibility = View.VISIBLE
                binding.chipFlag.setImageResource(item.flagRes)
            } else {
                binding.chipFlag.visibility = View.GONE
            }
            binding.root.isSelected = !item.isAction && item.code.equals(selectedCode, ignoreCase = true)
            binding.root.setOnClickListener { onSelect(item) }
        }
    }
}
