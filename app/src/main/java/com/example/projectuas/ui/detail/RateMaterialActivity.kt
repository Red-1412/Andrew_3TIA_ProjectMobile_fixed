package com.example.projectuas.ui.detail

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.data.repository.MaterialRepository
import com.example.projectuas.databinding.ActivityRateMaterialBinding
import kotlinx.coroutines.launch

class RateMaterialActivity : BaseActivity() {

    private lateinit var binding: ActivityRateMaterialBinding
    private lateinit var materialRepository: MaterialRepository
    private var materialId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRateMaterialBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets(binding.rateRoot)

        materialRepository = MaterialRepository(this)
        materialId = intent.getStringExtra(EXTRA_MATERIAL_ID).orEmpty()
        binding.tvMaterialTitle.text = intent.getStringExtra(EXTRA_MATERIAL_TITLE) ?: "Materi EduShare"

        binding.topNavbar.btnNavBack.apply {
            visibility = View.VISIBLE
            setOnClickListener { finish() }
        }
        binding.topNavbar.tvNavTitle.text = "Beri Rating Materi"

        binding.ratingBar.setOnRatingBarChangeListener { _, rating, _ ->
            val intRating = rating.toInt().coerceIn(1, 5)
            binding.tvRatingLabel.text = when (intRating) {
                1 -> "Kurang Membantu (1.0)"
                2 -> "Cukup Membantu (2.0)"
                3 -> "Cukup Bermanfaat (3.0)"
                4 -> "Sangat Bagus (4.0)"
                else -> "Sangat Bermanfaat! (5.0)"
            }
        }

        val chips = listOf(binding.chipRuntut, binding.chipMudah, binding.chipLengkap, binding.chipUts)
        chips.forEach { chip ->
            chip.setOnClickListener {
                val tag = chip.text.toString()
                val current = binding.etReview.text?.toString().orEmpty()
                if (!current.contains(tag)) {
                    val updated = if (current.isBlank()) tag else "$current • $tag"
                    binding.etReview.setText(updated)
                }
            }
        }

        binding.btnSubmitRating.setOnClickListener { submitRating() }
    }

    private fun submitRating() {
        val userId = sessionManager.userId
        if (userId.isNullOrBlank() || materialId.isBlank()) {
            showSnackbar(binding.root, "Data tidak valid", isError = true)
            return
        }

        val rating = binding.ratingBar.rating.toInt().coerceIn(1, 5)
        val review = binding.etReview.text?.toString()?.trim()
            ?.ifBlank { "Memberi rating $rating bintang" }
            ?: "Memberi rating $rating bintang"

        binding.btnSubmitRating.isEnabled = false
        binding.progressRate.visibility = View.VISIBLE

        lifecycleScope.launch {
            val result = materialRepository.addComment(materialId, userId, review, rating)
            binding.btnSubmitRating.isEnabled = true
            binding.progressRate.visibility = View.GONE
            result.onSuccess {
                showToast("Terima kasih atas penilaianmu!")
                finish()
            }.onFailure { err ->
                showSnackbar(binding.root, err.message ?: "Gagal mengirim rating", isError = true)
            }
        }
    }

    companion object {
        const val EXTRA_MATERIAL_ID = "extra_material_id"
        const val EXTRA_MATERIAL_TITLE = "extra_material_title"
    }
}
