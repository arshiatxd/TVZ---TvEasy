package com.tveasy.app.ui.tv

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.tveasy.app.R
import com.tveasy.app.databinding.ItemChannelBinding
import com.tveasy.app.model.Channel
import com.tveasy.app.model.CountryCatalog

class ChannelAdapter(
    private val onClick: (Channel, Int) -> Unit,
    private val onLongClick: (Channel) -> Unit
) : ListAdapter<Channel, ChannelAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemChannelBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemChannelBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(channel: Channel) {
            val ctx = binding.root.context
            binding.channelName.text = channel.name
            binding.channelCategory.text = ctx.getString(channel.category.labelRes)
            binding.favStar.visibility = if (channel.isFavorite) View.VISIBLE else View.GONE
            binding.countryBadgeFlag.setImageResource(CountryCatalog.flagResFor(channel.countryCode))

            val serverCount = channel.servers.size
            binding.serverCountBadge.text = if (serverCount > 1) {
                ctx.getString(R.string.servers_count, serverCount)
            } else {
                ctx.getString(R.string.single_server)
            }

            // Crisp monogram fallback (uses zero network/RAM)
            val initials = channel.name
                .split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercase() }
                .ifBlank { "TV" }
            binding.channelMonogram.text = initials
            binding.channelMonogram.visibility = View.VISIBLE

            if (channel.logoUrl.isNotBlank()) {
                binding.channelLogo.visibility = View.VISIBLE
                binding.channelLogo.load(channel.logoUrl) {
                    size(180, 120)
                    listener(
                        onSuccess = { _, _ -> binding.channelMonogram.visibility = View.INVISIBLE },
                        onError = { _, _ ->
                            binding.channelLogo.visibility = View.INVISIBLE
                            binding.channelMonogram.visibility = View.VISIBLE
                        }
                    )
                }
            } else {
                binding.channelLogo.setImageDrawable(null)
                binding.channelLogo.visibility = View.INVISIBLE
            }

            binding.root.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onClick(channel, pos)
                }
            }

            binding.root.setOnLongClickListener {
                onLongClick(channel)
                true
            }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Channel>() {
            override fun areItemsTheSame(oldItem: Channel, newItem: Channel): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Channel, newItem: Channel): Boolean =
                oldItem.name == newItem.name &&
                    oldItem.isFavorite == newItem.isFavorite &&
                    oldItem.servers.size == newItem.servers.size &&
                    oldItem.logoUrl == newItem.logoUrl
        }
    }
}
