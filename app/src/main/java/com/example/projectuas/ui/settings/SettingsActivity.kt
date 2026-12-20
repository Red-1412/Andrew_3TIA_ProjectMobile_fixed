package com.example.projectuas.ui.settings

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.projectuas.R
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.data.repository.AuthRepository
import com.example.projectuas.data.repository.ProfileRepository
import com.example.projectuas.databinding.ActivitySettingsBinding
import com.example.projectuas.ui.auth.LoginActivity
import com.example.projectuas.ui.common.TopNavbarHelper
import com.example.projectuas.ui.profile.EditProfileActivity
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class SettingsActivity : BaseActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var authRepository: AuthRepository
    private lateinit var profileRepository: ProfileRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets(binding.settingsRoot)

        authRepository = AuthRepository(this)
        profileRepository = ProfileRepository(this)

        val fullName = sessionManager.userFullName ?: "Mahasiswa EduShare"
        val email = sessionManager.userEmail ?: "-"

        binding.tvAccountName.text = fullName
        binding.tvAccountEmail.text = email
        binding.tvRegisteredEmailValue.text = email
        binding.switchNotifications.isChecked = sessionManager.isNotificationEnabled

        binding.topNavbar.btnNavBack.apply {
            visibility = android.view.View.VISIBLE
            setOnClickListener { finish() }
        }
        binding.topNavbar.tvNavTitle.text = "Pengaturan"
        binding.topNavbar.btnNavMore.apply {
            visibility = android.view.View.VISIBLE
            setOnClickListener {
                Snackbar.make(binding.root, "EduShare v1.0.0 (Build 2026.1)", Snackbar.LENGTH_SHORT).show()
            }
        }
        com.example.projectuas.ui.common.TopNavbarHelper.bindUserAvatar(this, this, binding.topNavbar)

        binding.rowEditProfile.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        binding.rowChangePassword.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Ubah Password")
                .setMessage("Permintaan pembaruan kata sandi akan dikirim ke email terdaftar ($email).")
                .setPositiveButton("Mengerti", null)
                .show()
        }

        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            sessionManager.isNotificationEnabled = isChecked
        }

        binding.rowLanguage.setOnClickListener {
            Snackbar.make(binding.root, "Bahasa Indonesia aktif sebagai bahasa utama.", Snackbar.LENGTH_SHORT).show()
        }

        binding.rowDisplayMode.setOnClickListener {
            Snackbar.make(binding.root, "Aplikasi menggunakan Light Mode konsisten.", Snackbar.LENGTH_SHORT).show()
        }

        binding.rowAbout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Tentang EduShare")
                .setMessage("EduShare v1.0.0 (Build 2026.1)\nPlatform Berbagi Materi Kolaboratif Mahasiswa untuk rangkuman kuliah, slide presentasi, dan latihan soal.")
                .setPositiveButton("Tutup", null)
                .show()
        }

        binding.rowFaq.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Bantuan & FAQ")
                .setMessage("• Cara mengunggah materi: Tekan tombol '+' biru di navigasi bawah.\n• Cara menyimpan materi: Tekan ikon bookmark pada kartu materi.")
                .setPositiveButton("Tutup", null)
                .show()
        }

        binding.rowPrivacy.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Kebijakan Privasi")
                .setMessage("Data profil dan materi yang kamu bagikan hanya digunakan untuk keperluan kolaborasi akademik di EduShare.")
                .setPositiveButton("Tutup", null)
                .show()
        }

        binding.rowTerms.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Syarat & Ketentuan")
                .setMessage("Pastikan materi yang diunggah bersifat edukatif, relevan dengan perkuliahan, dan tidak melanggar hak cipta.")
                .setPositiveButton("Tutup", null)
                .show()
        }

        binding.btnLogout.setOnClickListener { confirmLogout() }
    }

    override fun onResume() {
        super.onResume()
        loadAccountProfile()
    }

    private fun loadAccountProfile() {
        val fullName = sessionManager.userFullName ?: "Mahasiswa EduShare"
        val email = sessionManager.userEmail ?: "-"

        binding.tvAccountName.text = fullName
        binding.tvAccountEmail.text = email
        binding.tvRegisteredEmailValue.text = email

        TopNavbarHelper.bindUserAvatar(this, this, binding.topNavbar)

        val userId = sessionManager.userId ?: return
        lifecycleScope.launch {
            val res = profileRepository.getProfile(userId)
            if (isFinishing || isDestroyed) return@launch
            res.onSuccess { profile ->
                val latestName = profile.fullName.ifBlank { "Mahasiswa EduShare" }
                binding.tvAccountName.text = latestName
                sessionManager.userFullName = profile.fullName
                sessionManager.userMajor = profile.major

                val avatarUrl = profile.avatarUrl
                TopNavbarHelper.updateCachedAvatarUrl(avatarUrl)
                if (!avatarUrl.isNullOrBlank()) {
                    Glide.with(this@SettingsActivity)
                        .load(avatarUrl)
                        .placeholder(R.drawable.img_avatar_default)
                        .error(R.drawable.img_avatar_default)
                        .circleCrop()
                        .into(binding.ivAccountAvatar)

                    Glide.with(this@SettingsActivity)
                        .load(avatarUrl)
                        .placeholder(R.drawable.img_avatar_default)
                        .error(R.drawable.img_avatar_default)
                        .circleCrop()
                        .into(binding.topNavbar.ivNavAvatar)
                }
            }
        }
    }

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Keluar dari Akun")
            .setMessage("Apakah kamu yakin ingin keluar dari sesi EduShare saat ini?")
            .setPositiveButton("Keluar") { _, _ ->
                lifecycleScope.launch {
                    authRepository.logout()
                    TopNavbarHelper.clearCache()
                    navigateAndClearTask(LoginActivity::class.java)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
