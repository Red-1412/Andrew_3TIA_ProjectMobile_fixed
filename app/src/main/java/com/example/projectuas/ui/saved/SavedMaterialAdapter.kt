package com.example.projectuas.ui.saved

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.R
import com.example.projectuas.core.utils.FileUtils
import com.example.projectuas.data.model.MaterialModel
import com.example.projectuas.databinding.ItemMaterialSavedBinding
import java.util.Locale

class SavedMaterialAdapter(
    private val onItemClick: (MaterialModel) -> Unit,
    private val onRemoveClick: (MaterialModel) -> Unit
) : ListAdapter<MaterialModel, SavedMaterialAdapter.SavedViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedViewHolder {
        val binding = ItemMaterialSavedBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SavedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SavedViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class SavedViewHolder(
        private val binding: ItemMaterialSavedBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MaterialModel) {
            val ctx = binding.root.context
            val typeUpper = item.fileType.uppercase(Locale.ROOT)
            val authorName = item.profiles?.fullName?.takeIf { it.isNotBlank() } ?: "Mahasiswa"

            binding.tvCategory.text = item.category.ifBlank { "Umum" }
            binding.tvFileType.text = typeUpper
            binding.tvTitle.text = item.title
            binding.tvAuthor.text = authorName
            binding.tvRating.text = String.format(Locale.US, "%.1f", item.ratingAvg)
            binding.tvFileSize.text = "• ${FileUtils.formatFileSize(item.fileSize)}"

            when {
                typeUpper == "PDF" -> {
                    binding.docPreviewBox.setBackgroundResource(R.drawable.bg_doc_preview_pdf)
                    binding.ivDocIcon.setColorFilter(Color.parseColor("#EF4444"))
                    binding.tvFileType.setTextColor(Color.parseColor("#DC2626"))
                }
                typeUpper.startsWith("PPT") -> {
                    binding.docPreviewBox.setBackgroundResource(R.drawable.bg_doc_preview_ppt)
                    binding.ivDocIcon.setColorFilter(Color.parseColor("#6366F1"))
                    binding.tvFileType.setTextColor(Color.parseColor("#4F46E5"))
                }
                typeUpper.startsWith("DOC") -> {
                    binding.docPreviewBox.setBackgroundResource(R.drawable.bg_doc_preview_doc)
                    binding.ivDocIcon.setColorFilter(Color.parseColor("#2563EB"))
                    binding.tvFileType.setTextColor(Color.parseColor("#1D4ED8"))
                }
                else -> {
                    binding.docPreviewBox.setBackgroundResource(R.drawable.bg_doc_preview_default)
                    binding.ivDocIcon.setColorFilter(ContextCompat.getColor(ctx, R.color.amber_700))
                    binding.tvFileType.setTextColor(ContextCompat.getColor(ctx, R.color.amber_700))
                }
            }

            binding.root.setOnClickListener { onItemClick(item) }
            binding.btnAction.setOnClickListener { onRemoveClick(item) }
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
