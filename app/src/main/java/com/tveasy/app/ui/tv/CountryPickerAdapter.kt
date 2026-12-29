package com.tveasy.app.ui.tv

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tveasy.app.databinding.ItemCountryGridCardBinding
import com.tveasy.app.model.CountrySource
import com.tveasy.app.util.ViewUtils

class CountryPickerAdapter(
    private val countries: List<CountrySource>,
    private val enabledSet: MutableSet<String>,
    private val onToggle: (CountrySource, Boolean) -> Unit
) : RecyclerView.Adapter<CountryPickerAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCountryGridCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = countries.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(countries[position])
    }

    inner class ViewHolder(private val binding: ItemCountryGridCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(country: CountrySource) {
            binding.countryFlag.setImageResource(country.flagRes)
            ViewUtils.applyCircleClip(binding.countryFlag)
            binding.countryName.setText(country.nameRes)
            val checked = enabledSet.contains(country.code)
            binding.root.isSelected = checked
            binding.countryCheckBadge.visibility = if (checked) View.VISIBLE else View.GONE
            binding.root.setOnClickListener {
                val nowChecked = !enabledSet.contains(country.code)
                if (nowChecked) enabledSet.add(country.code) else enabledSet.remove(country.code)
                binding.root.isSelected = nowChecked
                binding.countryCheckBadge.visibility = if (nowChecked) View.VISIBLE else View.GONE
                onToggle(country, nowChecked)
            }
        }
    }
}
