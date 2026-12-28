package com.tveasy.app.ui.tv

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.tveasy.app.R
import com.tveasy.app.databinding.ItemChannelRowBinding
import com.tveasy.app.model.Channel

class ChannelRowAdapter(
    private val onClick: (Channel) -> Unit,
    private val onLongClick: (Channel) -> Unit,
    private val onFocused: (Channel) -> Unit = {}
) : ListAdapter<Channel, ChannelRowAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemChannelRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemChannelRowBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(channel: Channel) {
            val ctx = binding.root.context
            binding.channelName.text = channel.name
            binding.channelCategory.text = ctx.getString(channel.category.labelRes)
            binding.favStar.visibility = if (channel.isFavorite) View.VISIBLE else View.GONE

            val q = channel.servers.firstOrNull()?.qualityHint.orEmpty()
            if (q.isNotBlank()) {
                binding.qualityPill.visibility = View.VISIBLE
                binding.qualityPill.text = q
            } else {
                binding.qualityPill.visibility = View.GONE
            }

            val srvCount = channel.servers.size
            binding.serverCountBadge.text = if (srvCount > 1) {
                ctx.getString(R.string.servers_count, srvCount)
            } else {
                ctx.getString(R.string.single_server)
            }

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

            binding.focusBar.visibility = if (binding.root.isFocused) View.VISIBLE else View.INVISIBLE

            binding.root.setOnFocusChangeListener { v, hasFocus ->
                binding.focusBar.visibility = if (hasFocus) View.VISIBLE else View.INVISIBLE
                v.scaleX = if (hasFocus) 1.02f else 1.0f
                v.scaleY = if (hasFocus) 1.02f else 1.0f
                if (hasFocus) {
                    onFocused(channel)
                }
            }

            binding.root.setOnClickListener { onClick(channel) }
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
                    oldItem.category == newItem.category &&
                    oldItem.servers.size == newItem.servers.size &&
                    oldItem.logoUrl == newItem.logoUrl
        }
    }
}
