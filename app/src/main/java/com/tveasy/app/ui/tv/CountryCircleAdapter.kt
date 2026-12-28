package com.tveasy.app.ui.tv

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.tveasy.app.R
import com.tveasy.app.databinding.ItemCountryCircleBinding
import com.tveasy.app.databinding.ItemCountryRailBinding
import com.tveasy.app.util.ViewUtils

data class CountryCircleItem(
    val code: String,
    val label: String,
    val flagRes: Int,
    val countText: String = "",
    val isAction: Boolean = false
)

class CountryCircleAdapter(
    private val isVerticalRail: Boolean,
    private val onSelect: (CountryCircleItem) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items: List<CountryCircleItem> = emptyList()
    private var selectedCode: String = "IR"

    fun submit(newItems: List<CountryCircleItem>, activeCode: String) {
        items = newItems
        selectedCode = activeCode
        notifyDataSetChanged()
    }

    fun setSelected(code: String) {
        selectedCode = code
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inf = LayoutInflater.from(parent.context)
        return if (isVerticalRail) {
            RailVH(ItemCountryRailBinding.inflate(inf, parent, false))
        } else {
            CircleVH(ItemCountryCircleBinding.inflate(inf, parent, false))
        }
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        val isActive = !item.isAction && item.code.equals(selectedCode, ignoreCase = true)
        when (holder) {
            is RailVH -> holder.bind(item, isActive)
            is CircleVH -> holder.bind(item, isActive)
        }
    }

    inner class RailVH(private val b: ItemCountryRailBinding) : RecyclerView.ViewHolder(b.root) {
        init {
            ViewUtils.applyCircleClip(b.chipFlag)
        }

        fun bind(item: CountryCircleItem, isActive: Boolean) {
            b.chipLabel.text = item.label
            b.chipLabel.setTextColor(
                ContextCompat.getColor(
                    b.root.context,
                    if (isActive) R.color.white else R.color.text_secondary
                )
            )
            b.chipFlag.setImageResource(item.flagRes)
            b.flagRing.setBackgroundResource(
                if (isActive) R.drawable.bg_flag_circle_selected else R.drawable.bg_flag_circle
            )
            if (isActive && item.countText.isNotBlank()) {
                b.chipCount.visibility = View.VISIBLE
                b.chipCount.text = item.countText
            } else {
                b.chipCount.visibility = View.GONE
            }
            b.root.isSelected = isActive
            b.root.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    b.flagRing.setBackgroundResource(R.drawable.bg_flag_circle_selected)
                    b.chipLabel.setTextColor(ContextCompat.getColor(b.root.context, R.color.accent_primary))
                } else {
                    b.flagRing.setBackgroundResource(
                        if (isActive) R.drawable.bg_flag_circle_selected else R.drawable.bg_flag_circle
                    )
                    b.chipLabel.setTextColor(
                        ContextCompat.getColor(
                            b.root.context,
                            if (isActive) R.color.white else R.color.text_secondary
                        )
                    )
                }
            }
            b.root.setOnClickListener { onSelect(item) }
        }
    }

    inner class CircleVH(private val b: ItemCountryCircleBinding) : RecyclerView.ViewHolder(b.root) {
        init {
            ViewUtils.applyCircleClip(b.chipFlag)
        }

        fun bind(item: CountryCircleItem, isActive: Boolean) {
            b.chipLabel.text = item.label
            b.chipLabel.setTextColor(
                ContextCompat.getColor(
                    b.root.context,
                    if (isActive) R.color.white else R.color.text_secondary
                )
            )
            b.chipFlag.setImageResource(item.flagRes)
            b.flagRing.setBackgroundResource(
                if (isActive) R.drawable.bg_flag_circle_selected else R.drawable.bg_flag_circle
            )
            b.root.setOnFocusChangeListener { _, hasFocus ->
                b.flagRing.setBackgroundResource(
                    if (hasFocus || isActive) R.drawable.bg_flag_circle_selected else R.drawable.bg_flag_circle
                )
                b.chipLabel.setTextColor(
                    ContextCompat.getColor(
                        b.root.context,
                        when {
                            hasFocus -> R.color.accent_primary
                            isActive -> R.color.white
                            else -> R.color.text_secondary
                        }
                    )
                )
            }
            b.root.setOnClickListener { onSelect(item) }
        }
    }
}
