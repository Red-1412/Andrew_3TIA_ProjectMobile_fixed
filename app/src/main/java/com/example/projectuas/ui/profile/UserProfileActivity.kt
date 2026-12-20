package com.example.projectuas.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.projectuas.R
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.data.repository.MaterialRepository
import com.example.projectuas.data.repository.ProfileRepository
import com.example.projectuas.databinding.ActivityUserProfileBinding
import com.example.projectuas.ui.detail.MaterialDetailActivity
import com.example.projectuas.ui.home.MaterialAdapter
import kotlinx.coroutines.launch

class UserProfileActivity : BaseActivity() {

    private lateinit var binding: ActivityUserProfileBinding
    private lateinit var profileRepository: ProfileRepository
    private lateinit var materialRepository: MaterialRepository
    private lateinit var adapter: MaterialAdapter
    private var userId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets(binding.userProfileRoot)

        profileRepository = ProfileRepository(this)
        materialRepository = MaterialRepository(this)
        userId = intent.getStringExtra(EXTRA_USER_ID).orEmpty()

        adapter = MaterialAdapter(
            showActionButton = false,
            onItemClick = { material ->
                val intent = Intent(this, MaterialDetailActivity::class.java).apply {
                    putExtra(MaterialDetailActivity.EXTRA_MATERIAL_ID, material.id)
                }
                startActivity(intent)
            }
        )

        binding.rvUserMaterials.layoutManager = LinearLayoutManager(this)
        binding.rvUserMaterials.adapter = adapter

        binding.topNavbar.btnNavBack.apply {
            visibility = View.VISIBLE
            setOnClickListener { finish() }
        }
        binding.topNavbar.tvNavTitle.text = "Profil Pengguna"
        binding.topNavbar.btnNavMore.apply {
            visibility = View.VISIBLE
            setOnClickListener {
                com.google.android.material.snackbar.Snackbar.make(
                    binding.root,
                    "Profil kontributor EduShare",
                    com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
                ).show()
            }
        }
        com.example.projectuas.ui.common.TopNavbarHelper.bindUserAvatar(this, this, binding.topNavbar)
        binding.stateError.btnRetry.setOnClickListener { loadUserProfile() }

        if (userId.isBlank()) {
            binding.stateError.tvErrorMessage.text = "ID pengguna tidak valid."
            showState(error = true)
        } else {
            loadUserProfile()
        }
    }

    private fun loadUserProfile() {
        showState(loading = true)
        lifecycleScope.launch {
            val profileRes = profileRepository.getProfile(userId)
            val materialsRes = materialRepository.getMaterialsByUser(userId)

            profileRes.onSuccess { p ->
                val name = p.fullName.ifBlank { "Mahasiswa EduShare" }
                binding.tvFullName.text = name
                binding.topNavbar.tvNavTitle.text = "Profil Pengguna $name"
                binding.tvMajor.text = p.major?.ifBlank { "Program Studi" } ?: "Program Studi"
                binding.tvBio.text = p.bio?.ifBlank { "Kontributor aktif EduShare." }
                    ?: "Kontributor aktif EduShare."
                if (!p.avatarUrl.isNullOrBlank()) {
                    Glide.with(this@UserProfileActivity)
                        .load(p.avatarUrl)
                        .placeholder(R.drawable.img_avatar_default)
                        .circleCrop()
                        .into(binding.ivAvatar)
                }
                materialsRes.onSuccess { list ->
                    adapter.submitList(list)
                }
                showState()
            }.onFailure { err ->
                binding.stateError.tvErrorMessage.text = err.message ?: "Gagal memuat profil."
                showState(error = true)
            }
        }
    }

    private fun showState(loading: Boolean = false, error: Boolean = false) {
        binding.stateLoading.stateLoadingRoot.visibility = if (loading) View.VISIBLE else View.GONE
        binding.stateError.stateErrorRoot.visibility = if (error) View.VISIBLE else View.GONE
        binding.scrollUserProfile.visibility = if (!loading && !error) View.VISIBLE else View.GONE
    }

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
    }
}
