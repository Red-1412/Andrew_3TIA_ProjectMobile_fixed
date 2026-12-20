package com.example.projectuas.ui.auth

import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.example.projectuas.MainActivity
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.data.repository.AuthRepository
import com.example.projectuas.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : BaseActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets(binding.registerRoot)

        authRepository = AuthRepository(this)

        binding.btnBack.setOnClickListener { finish() }
        binding.tvLoginLink.setOnClickListener { finish() }
        binding.btnRegister.setOnClickListener { attemptRegister() }
    }

    private fun attemptRegister() {
        val fullName = binding.etFullName.text?.toString()?.trim().orEmpty()
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val major = binding.etMajor.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()
        val confirmPassword = binding.etConfirmPassword.text?.toString().orEmpty()

        binding.tilFullName.error = null
        binding.tilEmail.error = null
        binding.tilMajor.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null

        if (fullName.isEmpty()) {
            binding.tilFullName.error = "Nama lengkap wajib diisi"
            return
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Masukkan email yang valid"
            return
        }
        if (major.isEmpty()) {
            binding.tilMajor.error = "Jurusan / Program Studi wajib diisi"
            return
        }
        if (password.length < 6) {
            binding.tilPassword.error = "Password minimal 6 karakter"
            return
        }
        if (password != confirmPassword) {
            binding.tilConfirmPassword.error = "Konfirmasi password tidak cocok"
            return
        }
        if (!binding.cbTerms.isChecked) {
            showSnackbar(binding.root, "Harap setujui Syarat & Ketentuan EduShare", isError = true)
            return
        }

        setLoading(true)
        lifecycleScope.launch {
            val result = authRepository.register(fullName, email, major, password)
            setLoading(false)
            result.onSuccess { authResp ->
                if (!authResp.accessToken.isNullOrBlank()) {
                    navigateAndClearTask(MainActivity::class.java)
                } else {
                    showToast("Registrasi berhasil! Silakan masuk dengan akunmu.")
                    finish()
                }
            }.onFailure { err ->
                showSnackbar(binding.root, err.message ?: "Registrasi gagal", isError = true)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnRegister.isEnabled = !loading
        binding.progressRegister.visibility = if (loading) View.VISIBLE else View.GONE
    }
}
