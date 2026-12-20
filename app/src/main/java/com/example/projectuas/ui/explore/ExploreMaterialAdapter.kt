package com.example.projectuas.ui.explore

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
import com.example.projectuas.databinding.ItemMaterialSearchBinding
import java.util.Locale

class ExploreMaterialAdapter(
    private val onItemClick: (MaterialModel) -> Unit,
    private val onActionClick: (MaterialModel) -> Unit
) : ListAdapter<MaterialModel, ExploreMaterialAdapter.SearchViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchViewHolder {
        val binding = ItemMaterialSearchBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SearchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SearchViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class SearchViewHolder(
        private val binding: ItemMaterialSearchBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MaterialModel) {
            val ctx = binding.root.context
            val typeUpper = item.fileType.uppercase(Locale.ROOT)
            val sizeText = FileUtils.formatFileSize(item.fileSize)
            val authorName = item.profiles?.fullName?.takeIf { it.isNotBlank() } ?: "Mahasiswa"

            binding.tvCategory.text = item.category.ifBlank { "Umum" }
            binding.tvFileType.text = typeUpper
            binding.tvBadgeSize.text = sizeText
            binding.tvTitle.text = item.title
            binding.tvDescription.text = item.description?.takeIf { it.isNotBlank() }
                ?: "Catatan ${item.courseName} yang dibagikan di EduShare."

            val initials = authorName.split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }
                .ifBlank { "ES" }
            binding.tvAuthorInitial.text = initials
            binding.tvAuthor.text = authorName
            binding.tvCourse.text = item.courseName
            binding.tvRating.text = String.format(Locale.US, "%.1f", item.ratingAvg)
            binding.tvFileSize.text = "• $sizeText"

            when {
                typeUpper == "PDF" -> {
                    binding.tvFileType.setBackgroundResource(R.drawable.bg_badge_pdf)
                    binding.tvFileType.setTextColor(Color.parseColor("#EF4444"))
                }
                typeUpper.startsWith("PPT") -> {
                    binding.tvFileType.setBackgroundResource(R.drawable.bg_badge_ppt)
                    binding.tvFileType.setTextColor(Color.parseColor("#6366F1"))
                }
                typeUpper.startsWith("DOC") -> {
                    binding.tvFileType.setBackgroundResource(R.drawable.bg_badge_docx)
                    binding.tvFileType.setTextColor(Color.parseColor("#2563EB"))
                }
                else -> {
                    binding.tvFileType.setBackgroundResource(R.drawable.bg_badge_image)
                    binding.tvFileType.setTextColor(ContextCompat.getColor(ctx, R.color.amber_700))
                }
            }

            binding.root.setOnClickListener { onItemClick(item) }
            binding.btnAction.setOnClickListener { onActionClick(item) }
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
