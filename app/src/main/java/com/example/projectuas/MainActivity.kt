package com.example.projectuas

import android.graphics.Color
import android.os.Bundle
import androidx.core.view.WindowCompat
import androidx.fragment.app.Fragment
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.databinding.ActivityMainBinding
import com.example.projectuas.ui.auth.LoginActivity
import com.example.projectuas.ui.explore.ExploreFragment
import com.example.projectuas.ui.home.HomeFragment
import com.example.projectuas.ui.profile.ProfileFragment
import com.example.projectuas.ui.saved.SavedFragment
import com.example.projectuas.ui.upload.UploadFragment

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!sessionManager.isLoggedIn()) {
            navigateAndClearTask(LoginActivity::class.java)
            return
        }
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyTopWindowInsets(binding.mainRoot)

        if (savedInstanceState == null) {
            updateStatusBarForTab(isHome = true)
            replaceFragment(HomeFragment())
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val isHome = item.itemId == R.id.nav_home
            updateStatusBarForTab(isHome)
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_home -> HomeFragment()
                R.id.nav_explore -> ExploreFragment()
                R.id.nav_saved -> SavedFragment()
                R.id.nav_profile -> ProfileFragment()
                else -> HomeFragment()
            }
            replaceFragment(fragment)
            true
        }

        binding.fabCenterUpload.setOnClickListener {
            openUploadTab()
        }
    }

    fun switchToTab(itemId: Int) {
        if (itemId == R.id.nav_upload) {
            openUploadTab()
        } else {
            binding.bottomNavigation.selectedItemId = itemId
        }
    }

    private fun openUploadTab() {
        updateStatusBarForTab(isHome = false)
        binding.bottomNavigation.menu.findItem(R.id.nav_upload)?.isChecked = true
        replaceFragment(UploadFragment())
    }

    private fun updateStatusBarForTab(isHome: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (isHome) {
            binding.mainRoot.setBackgroundColor(Color.parseColor("#1E3A8A"))
            controller.isAppearanceLightStatusBars = false
        } else {
            binding.mainRoot.setBackgroundColor(Color.WHITE)
            controller.isAppearanceLightStatusBars = true
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
