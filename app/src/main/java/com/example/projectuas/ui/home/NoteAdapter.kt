package com.example.projectuas.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.core.utils.DateUtils
import com.example.projectuas.data.local.NoteEntity
import com.example.projectuas.databinding.ItemNoteBinding

class NoteAdapter(
    private val onNoteClick: (NoteEntity) -> Unit,
    private val onDeleteClick: (NoteEntity) -> Unit
) : ListAdapter<NoteEntity, NoteAdapter.NoteViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NoteViewHolder(
        private val binding: ItemNoteBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(note: NoteEntity) {
            binding.tvCourseBadge.text = note.courseName.ifBlank { "Catatan Umum" }
            binding.tvNoteTitle.text = note.title
            binding.tvNoteContent.text = note.content
            binding.tvUpdatedAt.text = "Diperbarui ${DateUtils.formatMillis(note.updatedAt)}"

            binding.root.setOnClickListener { onNoteClick(note) }
            binding.btnDeleteNote.setOnClickListener { onDeleteClick(note) }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<NoteEntity>() {
            override fun areItemsTheSame(oldItem: NoteEntity, newItem: NoteEntity): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: NoteEntity, newItem: NoteEntity): Boolean =
                oldItem == newItem
        }
    }
}
