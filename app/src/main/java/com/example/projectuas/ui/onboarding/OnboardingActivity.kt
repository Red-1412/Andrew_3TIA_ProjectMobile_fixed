package com.example.projectuas.ui.onboarding

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.viewpager2.widget.ViewPager2
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.databinding.ActivityOnboardingBinding
import com.example.projectuas.ui.auth.LoginActivity
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingActivity : BaseActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets(binding.onboardingRoot)

        val adapter = OnboardingAdapter(this)
        binding.viewPagerOnboarding.adapter = adapter

        TabLayoutMediator(binding.tabIndicator, binding.viewPagerOnboarding) { _, _ -> }.attach()

        binding.viewPagerOnboarding.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                if (position == 2) {
                    binding.btnNext.text = "Mulai Sekarang"
                    binding.tvLoginPrompt.visibility = View.VISIBLE
                } else {
                    binding.btnNext.text = "Selanjutnya"
                    binding.tvLoginPrompt.visibility = View.GONE
                }
            }
        })

        binding.btnSkip.setOnClickListener { finishOnboarding() }
        binding.tvLoginPrompt.setOnClickListener { finishOnboarding() }

        binding.btnNext.setOnClickListener {
            val current = binding.viewPagerOnboarding.currentItem
            if (current < 2) {
                binding.viewPagerOnboarding.currentItem = current + 1
            } else {
                finishOnboarding()
            }
        }
    }

    private fun finishOnboarding() {
        sessionManager.isOnboardingDone = true
        Log.d("Onboarding", "Onboarding finished: is_onboarding_done=true")
        navigateAndClearTask(LoginActivity::class.java)
    }
}
