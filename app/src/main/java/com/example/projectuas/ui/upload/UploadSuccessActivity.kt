package com.example.projectuas.ui.upload

import android.content.Intent
import android.os.Bundle
import android.view.View
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.core.utils.FileUtils
import com.example.projectuas.databinding.ActivityUploadSuccessBinding
import com.example.projectuas.ui.detail.MaterialDetailActivity

class UploadSuccessActivity : BaseActivity() {

    private lateinit var binding: ActivityUploadSuccessBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUploadSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets(binding.uploadSuccessRoot)

        binding.topNavbar.btnNavBack.apply {
            visibility = View.VISIBLE
            setOnClickListener { finish() }
        }
        binding.topNavbar.tvNavTitle.text = "Unggah Berhasil"

        val materialId = intent.getStringExtra(EXTRA_MATERIAL_ID).orEmpty()
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val course = intent.getStringExtra(EXTRA_COURSE).orEmpty()
        val fileType = intent.getStringExtra(EXTRA_FILE_TYPE) ?: "PDF"
        val fileSize = intent.getLongExtra(EXTRA_FILE_SIZE, 0L)

        binding.tvUploadedTitle.text = title.ifBlank { "Materi Baru" }
        binding.tvUploadedMeta.text = "$course • $fileType • ${FileUtils.formatFileSize(fileSize)}"

        if (materialId.isBlank()) {
            binding.btnViewMaterial.visibility = View.GONE
        } else {
            binding.btnViewMaterial.setOnClickListener {
                val detailIntent = Intent(this, MaterialDetailActivity::class.java).apply {
                    putExtra(MaterialDetailActivity.EXTRA_MATERIAL_ID, materialId)
                }
                startActivity(detailIntent)
                finish()
            }
        }

        binding.btnBackHome.setOnClickListener {
            finish()
        }
    }

    companion object {
        const val EXTRA_MATERIAL_ID = "extra_material_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_COURSE = "extra_course"
        const val EXTRA_FILE_TYPE = "extra_file_type"
        const val EXTRA_FILE_SIZE = "extra_file_size"
    }
}
