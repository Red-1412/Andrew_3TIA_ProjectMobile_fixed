package com.example.projectuas.ui.home

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.data.local.AppDatabase
import com.example.projectuas.data.local.NoteEntity
import com.example.projectuas.data.repository.NoteRepository
import com.example.projectuas.databinding.ActivityNoteFormBinding
import kotlinx.coroutines.launch

class NoteFormActivity : BaseActivity() {

    private lateinit var binding: ActivityNoteFormBinding
    private lateinit var noteRepository: NoteRepository
    private var editingNote: NoteEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets(binding.noteFormRoot)

        val dao = AppDatabase.getInstance(this).noteDao()
        noteRepository = NoteRepository(dao)

        binding.topNavbar.btnNavBack.apply {
            visibility = View.VISIBLE
            setOnClickListener { finish() }
        }
        binding.topNavbar.tvNavTitle.text = "Tambah Catatan Pribadi"

        val noteId = intent.getIntExtra(EXTRA_NOTE_ID, -1)
        if (noteId != -1) {
            binding.topNavbar.tvNavTitle.text = "Edit Catatan Pribadi"
            binding.topNavbar.btnNavAction1.apply {
                visibility = View.VISIBLE
                setImageResource(com.example.projectuas.R.drawable.ic_delete)
                setColorFilter(androidx.core.content.ContextCompat.getColor(this@NoteFormActivity, com.example.projectuas.R.color.red_600))
                contentDescription = "Hapus Catatan"
                setOnClickListener { confirmDelete() }
            }
            loadNote(noteId)
        }

        binding.btnSaveNote.setOnClickListener { saveNote() }
    }

    private fun loadNote(noteId: Int) {
        lifecycleScope.launch {
            val note = noteRepository.getNoteById(noteId)
            if (note != null) {
                editingNote = note
                binding.etNoteTitle.setText(note.title)
                binding.etCourseName.setText(note.courseName)
                binding.etNoteContent.setText(note.content)
            }
        }
    }

    private fun saveNote() {
        val title = binding.etNoteTitle.text?.toString()?.trim().orEmpty()
        val course = binding.etCourseName.text?.toString()?.trim().orEmpty()
        val content = binding.etNoteContent.text?.toString()?.trim().orEmpty()

        binding.tilNoteTitle.error = null
        binding.tilCourseName.error = null
        binding.tilNoteContent.error = null

        if (title.isEmpty()) {
            binding.tilNoteTitle.error = "Judul catatan wajib diisi"
            return
        }
        if (course.isEmpty()) {
            binding.tilCourseName.error = "Mata kuliah wajib diisi"
            return
        }
        if (content.isEmpty()) {
            binding.tilNoteContent.error = "Isi catatan tidak boleh kosong"
            return
        }

        lifecycleScope.launch {
            val existing = editingNote
            if (existing != null) {
                noteRepository.updateNote(
                    existing.copy(
                        title = title,
                        courseName = course,
                        content = content,
                        updatedAt = System.currentTimeMillis()
                    )
                )
                showToast("Catatan diperbarui")
            } else {
                noteRepository.insertNote(
                    NoteEntity(
                        title = title,
                        courseName = course,
                        content = content,
                        updatedAt = System.currentTimeMillis()
                    )
                )
                showToast("Catatan disimpan")
            }
            finish()
        }
    }

    private fun confirmDelete() {
        val note = editingNote ?: return
        AlertDialog.Builder(this)
            .setTitle("Hapus Catatan")
            .setMessage("Yakin ingin menghapus catatan ini?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    noteRepository.deleteNote(note)
                    showToast("Catatan dihapus")
                    finish()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    companion object {
        const val EXTRA_NOTE_ID = "extra_note_id"
    }
}
