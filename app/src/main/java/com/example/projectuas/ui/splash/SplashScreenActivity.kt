package com.example.projectuas.ui.splash

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.lifecycleScope
import com.example.projectuas.MainActivity
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.databinding.ActivitySplashScreenBinding
import com.example.projectuas.ui.auth.LoginActivity
import com.example.projectuas.ui.onboarding.OnboardingActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashScreenActivity : BaseActivity() {

    private lateinit var binding: ActivitySplashScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets(binding.splashRoot)

        lifecycleScope.launch {
            delay(1500L)
            Log.d(
                "SplashScreen",
                "isOnboardingDone=${sessionManager.isOnboardingDone}, isLoggedIn=${sessionManager.isLoggedIn()}"
            )
            when {
                !sessionManager.isOnboardingDone -> {
                    navigateAndClearTask(OnboardingActivity::class.java)
                }
                !sessionManager.isLoggedIn() -> {
                    navigateAndClearTask(LoginActivity::class.java)
                }
                else -> {
                    navigateAndClearTask(MainActivity::class.java)
                }
            }
        }
    }
}
