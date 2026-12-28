package com.tveasy.app.ui.tv

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.tveasy.app.R
import com.tveasy.app.databinding.ItemCategoryChipBinding
import com.tveasy.app.model.ChannelCategory

class CategoryChipAdapter(
    private val categories: List<ChannelCategory>,
    private val onSelect: (ChannelCategory) -> Unit
) : RecyclerView.Adapter<CategoryChipAdapter.ViewHolder>() {

    private var selected: ChannelCategory = ChannelCategory.ALL

    fun setSelected(category: ChannelCategory) {
        selected = category
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCategoryChipBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = categories.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(categories[position])
    }

    inner class ViewHolder(private val binding: ItemCategoryChipBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(category: ChannelCategory) {
            val isSelected = category == selected
            binding.categoryChipText.setText(category.labelRes)
            binding.categoryChipText.isSelected = isSelected
            val color = if (isSelected) R.color.accent_primary else R.color.text_secondary
            binding.categoryChipText.setTextColor(ContextCompat.getColor(binding.root.context, color))
            binding.categoryChipText.setOnClickListener {
                setSelected(category)
                onSelect(category)
            }
        }
    }
}
