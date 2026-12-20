package com.example.projectuas.ui.detail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.core.utils.DateUtils
import com.example.projectuas.data.model.CommentModel
import com.example.projectuas.databinding.ItemCommentBinding

class CommentAdapter(
    private val currentUserId: String?,
    private val onDeleteClick: (CommentModel) -> Unit
) : ListAdapter<CommentModel, CommentAdapter.CommentViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val binding = ItemCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CommentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CommentViewHolder(
        private val binding: ItemCommentBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CommentModel) {
            binding.tvCommentAuthor.text = item.profiles?.fullName ?: "Mahasiswa EduShare"
            binding.tvCommentContent.text = item.content
            binding.tvCommentDate.text = DateUtils.formatIsoDate(item.createdAt)

            if (item.rating != null && item.rating > 0) {
                binding.tvCommentRating.visibility = View.VISIBLE
                binding.tvCommentRating.text = "★ ${item.rating}"
            } else {
                binding.tvCommentRating.visibility = View.GONE
            }

            if (!currentUserId.isNullOrBlank() && item.userId == currentUserId) {
                binding.btnDeleteComment.visibility = View.VISIBLE
                binding.btnDeleteComment.setOnClickListener { onDeleteClick(item) }
            } else {
                binding.btnDeleteComment.visibility = View.GONE
            }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<CommentModel>() {
            override fun areItemsTheSame(oldItem: CommentModel, newItem: CommentModel): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: CommentModel, newItem: CommentModel): Boolean =
                oldItem == newItem
        }
    }
}
