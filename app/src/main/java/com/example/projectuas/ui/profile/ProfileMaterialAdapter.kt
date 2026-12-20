package com.example.projectuas.ui.profile

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.R
import com.example.projectuas.core.utils.FileUtils
import com.example.projectuas.data.model.MaterialModel
import com.example.projectuas.databinding.ItemMaterialProfileBinding
import java.util.Locale

class ProfileMaterialAdapter(
    private val onItemClick: (MaterialModel) -> Unit,
    private val onEditClick: (MaterialModel) -> Unit,
    private val onDeleteClick: (MaterialModel) -> Unit
) : ListAdapter<MaterialModel, ProfileMaterialAdapter.ProfileViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProfileViewHolder {
        val binding = ItemMaterialProfileBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProfileViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProfileViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProfileViewHolder(
        private val binding: ItemMaterialProfileBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MaterialModel) {
            val ctx = binding.root.context
            val typeUpper = item.fileType.uppercase(Locale.ROOT)

            binding.tvCategory.text = item.category.ifBlank { "Umum" }
            binding.tvTitle.text = item.title
            binding.tvFileType.text = typeUpper
            binding.tvFileSize.text = FileUtils.formatFileSize(item.fileSize)
            binding.tvRating.text = String.format(Locale.US, "%.1f", item.ratingAvg)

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
            binding.btnMoreMenu.setOnClickListener { anchor ->
                showPopupMenu(anchor, item)
            }
        }

        private fun showPopupMenu(anchor: View, item: MaterialModel) {
            val popup = PopupMenu(anchor.context, anchor)
            popup.menu.add(0, 1, 0, "Edit")
            popup.menu.add(0, 2, 1, "Hapus")
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    1 -> {
                        onEditClick(item)
                        true
                    }
                    2 -> {
                        onDeleteClick(item)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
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
