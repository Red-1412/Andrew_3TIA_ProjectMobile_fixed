package com.example.projectuas.ui.profile

import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.projectuas.R
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.core.utils.FileUtils
import com.example.projectuas.data.repository.ProfileRepository
import com.example.projectuas.databinding.ActivityEditProfileBinding
import kotlinx.coroutines.launch

class EditProfileActivity : BaseActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var profileRepository: ProfileRepository
    private var selectedAvatarUri: Uri? = null
    private var currentAvatarUrl: String? = null

    private val imagePicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedAvatarUri = uri
            Glide.with(this)
                .load(uri)
                .circleCrop()
                .into(binding.ivAvatarPreview)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets(binding.editProfileRoot)

        profileRepository = ProfileRepository(this)

        binding.topNavbar.btnNavBack.apply {
            visibility = View.VISIBLE
            setOnClickListener { finish() }
        }
        binding.topNavbar.tvNavTitle.text = "Edit Profil"
        binding.ivAvatarPreview.setOnClickListener { imagePicker.launch("image/*") }
        binding.tvChangeAvatar.setOnClickListener { imagePicker.launch("image/*") }
        binding.btnSaveProfile.setOnClickListener { saveProfile() }

        loadExistingProfile()
    }

    private fun loadExistingProfile() {
        val userId = sessionManager.userId ?: return
        binding.etFullName.setText(sessionManager.userFullName.orEmpty())
        binding.etMajor.setText(sessionManager.userMajor.orEmpty())

        lifecycleScope.launch {
            val res = profileRepository.getProfile(userId)
            res.onSuccess { p ->
                binding.etFullName.setText(p.fullName)
                binding.etMajor.setText(p.major.orEmpty())
                binding.etBio.setText(p.bio.orEmpty())
                currentAvatarUrl = p.avatarUrl
                if (!p.avatarUrl.isNullOrBlank()) {
                    Glide.with(this@EditProfileActivity)
                        .load(p.avatarUrl)
                        .placeholder(R.drawable.img_avatar_default)
                        .circleCrop()
                        .into(binding.ivAvatarPreview)
                }
            }
        }
    }

    private fun saveProfile() {
        val userId = sessionManager.userId ?: return
        val fullName = binding.etFullName.text?.toString()?.trim().orEmpty()
        val major = binding.etMajor.text?.toString()?.trim().orEmpty()
        val bio = binding.etBio.text?.toString()?.trim().orEmpty()

        binding.tilFullName.error = null
        binding.tilMajor.error = null

        if (fullName.isEmpty()) {
            binding.tilFullName.error = "Nama lengkap wajib diisi"
            return
        }
        if (major.isEmpty()) {
            binding.tilMajor.error = "Program studi wajib diisi"
            return
        }

        setLoading(true)
        lifecycleScope.launch {
            var avatarUrlToSave = currentAvatarUrl
            val uri = selectedAvatarUri
            if (uri != null) {
                val info = FileUtils.getFileInfo(this@EditProfileActivity, uri)
                val body = info?.let {
                    FileUtils.readBytesAsRequestBody(this@EditProfileActivity, uri, it.mimeType)
                }
                if (info != null && body != null) {
                    val uploadRes = profileRepository.uploadAvatar(userId, info.fileName, body)
                    uploadRes.onSuccess { url -> avatarUrlToSave = url }
                }
            }

            val res = profileRepository.updateProfile(
                userId = userId,
                fullName = fullName,
                major = major,
                bio = bio,
                avatarUrl = avatarUrlToSave
            )
            setLoading(false)
            res.onSuccess {
                sessionManager.userFullName = fullName
                sessionManager.userMajor = major
                com.example.projectuas.ui.common.TopNavbarHelper.updateCachedAvatarUrl(avatarUrlToSave)
                showToast("Profil berhasil diperbarui")
                finish()
            }.onFailure { err ->
                showSnackbar(binding.root, err.message ?: "Gagal memperbarui profil", isError = true)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnSaveProfile.isEnabled = !loading
        binding.progressSave.visibility = if (loading) View.VISIBLE else View.GONE
    }
}
