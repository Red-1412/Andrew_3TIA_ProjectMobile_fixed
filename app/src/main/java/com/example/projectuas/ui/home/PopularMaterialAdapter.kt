package com.example.projectuas.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.core.utils.FileUtils
import com.example.projectuas.data.model.MaterialModel
import com.example.projectuas.databinding.ItemMaterialPopularBinding
import java.util.Locale

class PopularMaterialAdapter(
    private val onItemClick: (MaterialModel) -> Unit,
    private val onBookmarkClick: (MaterialModel) -> Unit
) : ListAdapter<MaterialModel, PopularMaterialAdapter.PopularViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PopularViewHolder {
        val binding = ItemMaterialPopularBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PopularViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PopularViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PopularViewHolder(
        private val binding: ItemMaterialPopularBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MaterialModel) {
            binding.tvPopCategory.text = item.category.ifBlank { item.courseName }
            binding.tvPopFileMeta.text =
                "${item.fileType.uppercase(Locale.ROOT)} • ${FileUtils.formatFileSize(item.fileSize)}"
            binding.tvPopTitle.text = item.title
            binding.tvPopAuthor.text = item.profiles?.fullName ?: "Mahasiswa EduShare"
            binding.tvPopRating.text = String.format(
                Locale.US,
                "%.1f (%d)",
                item.ratingAvg,
                item.ratingCount
            )

            binding.root.setOnClickListener { onItemClick(item) }
            binding.btnPopOpen.setOnClickListener { onItemClick(item) }
            binding.btnPopBookmark.setOnClickListener { onBookmarkClick(item) }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<MaterialModel>() {
            override fun areItemsTheSame(oldItem: MaterialModel, newItem: MaterialModel): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: MaterialModel, newItem: MaterialModel): Boolean =
                oldItem == newItem
        }
    }
}
