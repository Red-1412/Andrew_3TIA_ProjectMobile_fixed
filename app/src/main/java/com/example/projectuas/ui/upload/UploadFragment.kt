package com.example.projectuas.ui.upload

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.projectuas.core.session.SessionManager
import com.example.projectuas.core.utils.FileUtils
import com.example.projectuas.core.utils.PickedFileInfo
import com.example.projectuas.data.repository.MaterialRepository
import com.example.projectuas.databinding.FragmentUploadBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class UploadFragment : Fragment() {

    private var _binding: FragmentUploadBinding? = null
    private val binding get() = _binding!!

    private lateinit var materialRepository: MaterialRepository
    private lateinit var sessionManager: SessionManager
    private var selectedFile: PickedFileInfo? = null

    private val categories = listOf(
        "Rangkuman",
        "Catatan Kuliah",
        "Latihan Soal",
        "Modul Praktikum",
        "Slide Presentasi",
        "Referensi"
    )

    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        val info = FileUtils.getFileInfo(requireContext(), uri)
        if (info == null) {
            Snackbar.make(binding.root, "Gagal membaca file terpilih", Snackbar.LENGTH_SHORT).show()
            return@registerForActivityResult
        }
        if (info.fileSize > 20L * 1024L * 1024L) {
            Snackbar.make(binding.root, "Ukuran file maksimal 20 MB", Snackbar.LENGTH_SHORT).show()
            return@registerForActivityResult
        }
        selectedFile = info
        binding.tvPickFileTitle.text = info.fileName
        binding.tvPickFileInfo.text =
            "${info.fileType} • ${FileUtils.formatFileSize(info.fileSize)} • Siap diunggah"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUploadBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        materialRepository = MaterialRepository(requireContext())
        sessionManager = SessionManager(requireContext())

        binding.topNavbar.tvNavTitle.text = "Unggah Materi"
        com.example.projectuas.ui.common.TopNavbarHelper.bindUserAvatar(
            requireContext(),
            viewLifecycleOwner,
            binding.topNavbar
        ) {
            (activity as? com.example.projectuas.MainActivity)?.switchToTab(com.example.projectuas.R.id.nav_profile)
        }

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, categories)
        binding.actvCategory.setAdapter(adapter)
        binding.actvCategory.setText(categories.first(), false)

        binding.cardFilePicker.setOnClickListener {
            filePickerLauncher.launch(
                arrayOf(
                    "application/pdf",
                    "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "application/vnd.ms-powerpoint",
                    "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                    "image/*"
                )
            )
        }

        binding.btnPublish.setOnClickListener {
            attemptPublish()
        }
    }

    private fun attemptPublish() {
        val file = selectedFile
        val title = binding.etTitle.text?.toString()?.trim().orEmpty()
        val course = binding.etCourse.text?.toString()?.trim().orEmpty()
        val category = binding.actvCategory.text?.toString()?.trim().orEmpty()
        val description = binding.etDescription.text?.toString()?.trim().orEmpty()

        binding.tilTitle.error = null
        binding.tilCourse.error = null
        binding.tilDescription.error = null

        if (file == null) {
            Snackbar.make(binding.root, "Pilih file materi terlebih dahulu", Snackbar.LENGTH_SHORT).show()
            return
        }
        if (title.isEmpty()) {
            binding.tilTitle.error = "Judul materi wajib diisi"
            return
        }
        if (course.isEmpty()) {
            binding.tilCourse.error = "Mata kuliah wajib diisi"
            return
        }
        if (description.isEmpty()) {
            binding.tilDescription.error = "Deskripsi materi wajib diisi"
            return
        }
        if (!binding.cbCopyright.isChecked) {
            Snackbar.make(binding.root, "Centang pernyataan hak cipta terlebih dahulu", Snackbar.LENGTH_SHORT).show()
            return
        }

        val userId = sessionManager.userId
        if (userId.isNullOrBlank()) {
            Snackbar.make(binding.root, "Sesi login tidak ditemukan", Snackbar.LENGTH_SHORT).show()
            return
        }

        val requestBody = FileUtils.readBytesAsRequestBody(requireContext(), file.uri, file.mimeType)
        if (requestBody == null) {
            Snackbar.make(binding.root, "Gagal membaca isi file", Snackbar.LENGTH_SHORT).show()
            return
        }

        setLoading(true)
        viewLifecycleOwner.lifecycleScope.launch {
            val result = materialRepository.uploadMaterial(
                userId = userId,
                title = title,
                courseName = course,
                category = category.ifBlank { "Rangkuman" },
                description = description,
                fileName = file.fileName,
                fileType = file.fileType,
                fileSize = file.fileSize,
                fileBody = requestBody
            )
            if (_binding == null) return@launch
            setLoading(false)
            result.onSuccess { created ->
                resetForm()
                val intent = Intent(requireContext(), UploadSuccessActivity::class.java).apply {
                    putExtra(UploadSuccessActivity.EXTRA_MATERIAL_ID, created.id)
                    putExtra(UploadSuccessActivity.EXTRA_TITLE, created.title)
                    putExtra(UploadSuccessActivity.EXTRA_COURSE, created.courseName)
                    putExtra(UploadSuccessActivity.EXTRA_FILE_TYPE, created.fileType)
                    putExtra(UploadSuccessActivity.EXTRA_FILE_SIZE, created.fileSize)
                }
                startActivity(intent)
            }.onFailure { err ->
                Snackbar.make(binding.root, err.message ?: "Gagal mengunggah materi", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun resetForm() {
        selectedFile = null
        binding.tvPickFileTitle.text = "Pilih File Materi"
        binding.tvPickFileInfo.text = "Format PDF, DOCX, PPT, atau Foto Catatan (Maks. 20 MB)"
        binding.etTitle.setText("")
        binding.etCourse.setText("")
        binding.etDescription.setText("")
        binding.cbCopyright.isChecked = false
    }

    private fun setLoading(loading: Boolean) {
        binding.btnPublish.isEnabled = !loading
        binding.progressUpload.visibility = if (loading) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
