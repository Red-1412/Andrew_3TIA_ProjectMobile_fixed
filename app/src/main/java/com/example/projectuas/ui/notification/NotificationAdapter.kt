package com.example.projectuas.ui.notification

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.R
import com.example.projectuas.core.utils.DateUtils
import com.example.projectuas.data.model.NotificationModel
import com.example.projectuas.databinding.ItemNotificationBinding

class NotificationAdapter(
    private val onItemClick: (NotificationModel) -> Unit
) : ListAdapter<NotificationModel, NotificationAdapter.NotifViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotifViewHolder {
        val binding = ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NotifViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotifViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NotifViewHolder(
        private val binding: ItemNotificationBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: NotificationModel) {
            val ctx = binding.root.context
            binding.tvNotifTitle.text = item.title
            binding.tvNotifMessage.text = item.message
            binding.tvNotifDate.text = DateUtils.formatIsoDate(item.createdAt)
            binding.viewUnreadDot.visibility = if (item.isRead) View.INVISIBLE else View.VISIBLE
            binding.cardNotification.setCardBackgroundColor(
                ContextCompat.getColor(
                    ctx,
                    if (item.isRead) R.color.white else R.color.brand_50
                )
            )
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<NotificationModel>() {
            override fun areItemsTheSame(oldItem: NotificationModel, newItem: NotificationModel): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: NotificationModel, newItem: NotificationModel): Boolean =
                oldItem == newItem
        }
    }
}
