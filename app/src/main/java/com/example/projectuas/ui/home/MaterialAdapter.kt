package com.example.projectuas.ui.home

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.R
import com.example.projectuas.core.utils.DateUtils
import com.example.projectuas.core.utils.FileUtils
import com.example.projectuas.data.model.MaterialModel
import com.example.projectuas.databinding.ItemMaterialBinding
import java.util.Locale

class MaterialAdapter(
    private val actionIconRes: Int = R.drawable.ic_bookmark,
    private val showActionButton: Boolean = true,
    private val onItemClick: (MaterialModel) -> Unit,
    private val onActionClick: ((MaterialModel) -> Unit)? = null
) : ListAdapter<MaterialModel, MaterialAdapter.MaterialViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MaterialViewHolder {
        val binding = ItemMaterialBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MaterialViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MaterialViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MaterialViewHolder(
        private val binding: ItemMaterialBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MaterialModel) {
            val ctx = binding.root.context
            val typeUpper = item.fileType.uppercase(Locale.ROOT)
            binding.tvFileType.text = typeUpper
            binding.tvCategory.text = item.category.ifBlank { "Umum" }
            binding.tvTitle.text = item.title
            binding.tvCourse.text = item.courseName
            binding.tvDescription.text = item.description?.takeIf { it.isNotBlank() }
                ?: "Tidak ada deskripsi tambahan."
            binding.tvAuthor.text = item.profiles?.fullName ?: "Mahasiswa EduShare"
            binding.tvRating.text = String.format(Locale.US, "%.1f", item.ratingAvg)
            binding.tvFileSize.text = FileUtils.formatFileSize(item.fileSize)
            binding.tvDate.text = DateUtils.formatIsoDate(item.createdAt)

            // Per-type semantic colors matching Stitch home_edushare
            val (bgColor, fgColor) = when (typeUpper) {
                "PDF" -> Pair(
                    ContextCompat.getColor(ctx, R.color.red_100),
                    ContextCompat.getColor(ctx, R.color.red_500)
                )
                "PPT", "PPTX" -> Pair(
                    Color.parseColor("#EDE9FE"),
                    Color.parseColor("#6366F1")
                )
                "DOC", "DOCX" -> Pair(
                    ContextCompat.getColor(ctx, R.color.brand_100),
                    ContextCompat.getColor(ctx, R.color.brand_600)
                )
                else -> Pair(
                    ContextCompat.getColor(ctx, R.color.amber_100),
                    ContextCompat.getColor(ctx, R.color.amber_700)
                )
            }
            binding.cardFileType.setCardBackgroundColor(bgColor)
            binding.tvFileType.setTextColor(fgColor)
            binding.ivFileTypeIcon.setColorFilter(fgColor)

            if (showActionButton && onActionClick != null) {
                binding.btnAction.visibility = View.VISIBLE
                binding.btnAction.setImageResource(actionIconRes)
                binding.btnAction.setOnClickListener { onActionClick.invoke(item) }
            } else {
                binding.btnAction.visibility = View.GONE
            }

            binding.root.setOnClickListener { onItemClick(item) }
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
