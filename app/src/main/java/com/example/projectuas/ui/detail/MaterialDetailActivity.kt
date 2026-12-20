package com.example.projectuas.ui.detail

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.projectuas.R
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.core.utils.DateUtils
import com.example.projectuas.core.utils.FileUtils
import com.example.projectuas.data.model.MaterialModel
import com.example.projectuas.data.repository.MaterialRepository
import com.example.projectuas.databinding.ActivityMaterialDetailBinding
import com.example.projectuas.ui.profile.UserProfileActivity
import com.example.projectuas.ui.webview.WebViewActivity
import kotlinx.coroutines.launch
import java.util.Locale

class MaterialDetailActivity : BaseActivity() {

    private lateinit var binding: ActivityMaterialDetailBinding
    private lateinit var materialRepository: MaterialRepository
    private lateinit var commentAdapter: CommentAdapter

    private var materialId: String = ""
    private var currentMaterial: MaterialModel? = null
    private var isBookmarked: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMaterialDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets(binding.detailRoot)

        materialRepository = MaterialRepository(this)
        materialId = intent.getStringExtra(EXTRA_MATERIAL_ID).orEmpty()

        commentAdapter = CommentAdapter(
            currentUserId = sessionManager.userId,
            onDeleteClick = { comment ->
                lifecycleScope.launch {
                    val res = materialRepository.deleteComment(comment.id)
                    res.onSuccess {
                        showSnackbar(binding.root, "Komentar dihapus")
                        loadComments()
                    }.onFailure { err ->
                        showSnackbar(binding.root, err.message ?: "Gagal menghapus komentar", isError = true)
                    }
                }
            }
        )

        binding.rvComments.layoutManager = LinearLayoutManager(this)
        binding.rvComments.adapter = commentAdapter

        binding.topNavbar.btnNavBack.apply {
            visibility = View.VISIBLE
            setOnClickListener { finish() }
        }
        binding.topNavbar.tvNavTitle.text = "Detail Materi"
        binding.stateError.btnRetry.setOnClickListener { loadDetail() }

        binding.topNavbar.btnNavAction1.apply {
            visibility = View.VISIBLE
            setImageResource(R.drawable.ic_share)
            contentDescription = "Bagikan"
            setOnClickListener {
                val mat = currentMaterial ?: return@setOnClickListener
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, mat.title)
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Pelajari materi \"${mat.title}\" (${mat.courseName}) di EduShare!\n${mat.fileUrl}"
                    )
                }
                startActivity(Intent.createChooser(shareIntent, "Bagikan Materi"))
            }
        }

        binding.topNavbar.btnNavAction2.apply {
            visibility = View.VISIBLE
            setImageResource(R.drawable.ic_bookmark)
            contentDescription = "Bookmark"
            setOnClickListener { toggleBookmark() }
        }

        binding.btnSendComment.setOnClickListener { submitComment() }

        binding.btnReadDocument.setOnClickListener {
            val mat = currentMaterial ?: return@setOnClickListener
            val startPage = com.example.projectuas.core.session.ReadingProgressManager(this)
                .getLastPageForMaterial(mat.id, mat.fileUrl)
            val readerIntent = Intent(this, DocumentReaderActivity::class.java).apply {
                putExtra(DocumentReaderActivity.EXTRA_MATERIAL_ID, mat.id)
                putExtra(DocumentReaderActivity.EXTRA_TITLE, mat.title)
                putExtra(DocumentReaderActivity.EXTRA_FILE_URL, mat.fileUrl)
                putExtra(DocumentReaderActivity.EXTRA_FILE_TYPE, mat.fileType)
                putExtra(DocumentReaderActivity.EXTRA_START_PAGE, startPage)
            }
            startActivity(readerIntent)
        }

        binding.btnRateMaterial.setOnClickListener {
            val mat = currentMaterial ?: return@setOnClickListener
            val rateIntent = Intent(this, RateMaterialActivity::class.java).apply {
                putExtra(RateMaterialActivity.EXTRA_MATERIAL_ID, mat.id)
                putExtra(RateMaterialActivity.EXTRA_MATERIAL_TITLE, mat.title)
            }
            startActivity(rateIntent)
        }

        binding.btnWikipedia.setOnClickListener {
            val query = currentMaterial?.courseName?.ifBlank { currentMaterial?.title } ?: ""
            val webIntent = Intent(this, WebViewActivity::class.java).apply {
                putExtra(WebViewActivity.EXTRA_QUERY, query)
            }
            startActivity(webIntent)
        }

        if (materialId.isBlank()) {
            binding.stateError.tvErrorMessage.text = "ID materi tidak valid."
            showState(error = true)
        } else {
            loadDetail()
        }
    }

    override fun onResume() {
        super.onResume()
        if (materialId.isNotBlank() && currentMaterial != null) {
            loadComments()
        }
    }

    private fun loadDetail() {
        showState(loading = true)
        lifecycleScope.launch {
            val result = materialRepository.getMaterialById(materialId)
            result.onSuccess { mat ->
                currentMaterial = mat
                bindMaterial(mat)
                showState()
                checkBookmarkStatus()
                loadComments()
            }.onFailure { err ->
                binding.stateError.tvErrorMessage.text = err.message ?: "Gagal memuat detail materi."
                showState(error = true)
            }
        }
    }

    private fun bindMaterial(mat: MaterialModel) {
        binding.tvFileType.text = mat.fileType.uppercase(Locale.ROOT)
        binding.tvCategory.text = mat.category.ifBlank { "Umum" }
        binding.tvTitle.text = mat.title
        binding.tvCourse.text = mat.courseName
        binding.tvDescription.text = mat.description?.takeIf { it.isNotBlank() }
            ?: "Tidak ada deskripsi tambahan untuk materi ini."
        binding.tvUploaderName.text = mat.profiles?.fullName ?: "Mahasiswa EduShare"
        binding.tvRatingSummary.text = String.format(
            Locale.US,
            "★ %.1f (%d Ulasan)",
            mat.ratingAvg,
            mat.ratingCount
        )
        binding.tvFileMetaDetail.text =
            "Format: ${mat.fileType} • Ukuran: ${FileUtils.formatFileSize(mat.fileSize)} • Diterbitkan: ${DateUtils.formatIsoDate(mat.createdAt)}"

        val avatarUrl = mat.profiles?.avatarUrl
        if (!avatarUrl.isNullOrBlank()) {
            Glide.with(this)
                .load(avatarUrl)
                .placeholder(R.drawable.img_avatar_default)
                .circleCrop()
                .into(binding.ivUploaderAvatar)
        }

        binding.cardUploader.setOnClickListener {
            if (mat.userId.isNotBlank()) {
                val profileIntent = Intent(this, UserProfileActivity::class.java).apply {
                    putExtra(UserProfileActivity.EXTRA_USER_ID, mat.userId)
                }
                startActivity(profileIntent)
            }
        }
    }

    private fun checkBookmarkStatus() {
        val userId = sessionManager.userId ?: return
        lifecycleScope.launch {
            val res = materialRepository.isBookmarked(userId, materialId)
            res.onSuccess { saved ->
                isBookmarked = saved
                updateBookmarkIcon()
            }
        }
    }

    private fun toggleBookmark() {
        val userId = sessionManager.userId ?: return
        lifecycleScope.launch {
            val res = if (isBookmarked) {
                materialRepository.removeBookmark(userId, materialId)
            } else {
                materialRepository.addBookmark(userId, materialId)
            }
            res.onSuccess {
                isBookmarked = !isBookmarked
                updateBookmarkIcon()
                val msg = if (isBookmarked) "Materi disimpan ke Tersimpan" else "Dihapus dari Tersimpan"
                showSnackbar(binding.root, msg)
            }.onFailure { err ->
                showSnackbar(binding.root, err.message ?: "Gagal memperbarui bookmark", isError = true)
            }
        }
    }

    private fun updateBookmarkIcon() {
        val tint = if (isBookmarked) R.color.brand_600 else R.color.slate_500
        binding.topNavbar.btnNavAction2.setColorFilter(ContextCompat.getColor(this, tint))
    }

    private fun loadComments() {
        lifecycleScope.launch {
            val res = materialRepository.getComments(materialId)
            res.onSuccess { list ->
                commentAdapter.submitList(list)
                binding.tvNoComments.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun submitComment() {
        val userId = sessionManager.userId ?: return
        val content = binding.etComment.text?.toString()?.trim().orEmpty()
        if (content.isEmpty()) {
            binding.tilComment.error = "Komentar tidak boleh kosong"
            return
        }
        binding.tilComment.error = null
        binding.btnSendComment.isEnabled = false
        lifecycleScope.launch {
            val res = materialRepository.addComment(materialId, userId, content, rating = null)
            binding.btnSendComment.isEnabled = true
            res.onSuccess {
                binding.etComment.setText("")
                loadComments()
                showSnackbar(binding.root, "Komentar terkirim")
            }.onFailure { err ->
                showSnackbar(binding.root, err.message ?: "Gagal mengirim komentar", isError = true)
            }
        }
    }

    private fun showState(loading: Boolean = false, error: Boolean = false) {
        binding.stateLoading.stateLoadingRoot.visibility = if (loading) View.VISIBLE else View.GONE
        binding.stateError.stateErrorRoot.visibility = if (error) View.VISIBLE else View.GONE
        binding.scrollContent.visibility = if (!loading && !error) View.VISIBLE else View.GONE
        binding.bottomActionBar.visibility = if (!loading && !error) View.VISIBLE else View.GONE
    }

    companion object {
        const val EXTRA_MATERIAL_ID = "extra_material_id"
    }
}
