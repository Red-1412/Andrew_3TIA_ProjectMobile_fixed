package com.example.projectuas.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectuas.data.local.AppDatabase
import com.example.projectuas.data.local.NoteEntity
import com.example.projectuas.data.repository.NoteRepository
import com.example.projectuas.databinding.FragmentTabPersonalNotesBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PersonalNotesTabFragment : Fragment() {

    private var _binding: FragmentTabPersonalNotesBinding? = null
    private val binding get() = _binding!!

    private lateinit var noteRepository: NoteRepository
    private lateinit var adapter: NoteAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabPersonalNotesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val dao = AppDatabase.getInstance(requireContext()).noteDao()
        noteRepository = NoteRepository(dao)

        adapter = NoteAdapter(
            onNoteClick = { note ->
                val intent = Intent(requireContext(), NoteFormActivity::class.java).apply {
                    putExtra(NoteFormActivity.EXTRA_NOTE_ID, note.id)
                }
                startActivity(intent)
            },
            onDeleteClick = { note ->
                confirmDelete(note)
            }
        )

        binding.rvPersonalNotes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPersonalNotes.adapter = adapter

        binding.stateEmpty.tvEmptyTitle.text = "Belum Ada Catatan Pribadi"
        binding.stateEmpty.tvEmptyDescription.text =
            "Tekan tombol + di kanan bawah untuk membuat catatan kuliah offline."

        binding.fabAddNote.setOnClickListener {
            startActivity(Intent(requireContext(), NoteFormActivity::class.java))
        }

        viewLifecycleOwner.lifecycleScope.launch {
            noteRepository.getAllNotes().collectLatest { notes ->
                if (_binding == null) return@collectLatest
                adapter.submitList(notes)
                binding.stateEmpty.stateEmptyRoot.visibility =
                    if (notes.isEmpty()) View.VISIBLE else View.GONE
                binding.rvPersonalNotes.visibility =
                    if (notes.isEmpty()) View.GONE else View.VISIBLE
            }
        }
    }

    private fun confirmDelete(note: NoteEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Catatan")
            .setMessage("Yakin ingin menghapus catatan \"${note.title}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    noteRepository.deleteNote(note)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
