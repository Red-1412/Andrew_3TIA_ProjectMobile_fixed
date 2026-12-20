package com.example.projectuas.ui.home

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.projectuas.MainActivity
import com.example.projectuas.R
import com.example.projectuas.core.session.SessionManager
import com.example.projectuas.databinding.FragmentHomeBinding
import com.example.projectuas.ui.common.TopNavbarHelper
import com.example.projectuas.ui.notification.NotificationActivity
import com.example.projectuas.ui.webview.WebViewActivity
import com.google.android.material.tabs.TabLayoutMediator

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val session = SessionManager(requireContext())
        val firstName = session.userFullName?.trim()?.split(" ")?.firstOrNull()
            ?.takeIf { it.isNotBlank() } ?: "Mahasiswa"
        binding.tvGreeting.text = "Halo, $firstName 👋"

        // Transparent Top Navbar with safe white contrast over Wave Header
        binding.topNavbar.topNavbarRoot.setBackgroundColor(Color.TRANSPARENT)
        binding.topNavbar.topNavbarDivider.visibility = View.GONE
        binding.topNavbar.tvNavTitle.text = "EduShare"
        binding.topNavbar.tvNavTitle.setTextColor(Color.WHITE)

        binding.topNavbar.logoBadgeContainer.apply {
            setBackgroundResource(R.drawable.bg_logo_badge_white)
            elevation = 2f * resources.displayMetrics.density
        }

        binding.topNavbar.btnNavAction1.apply {
            visibility = View.VISIBLE
            setImageResource(R.drawable.ic_globe)
            setColorFilter(Color.WHITE)
            setBackgroundResource(R.drawable.bg_glass_circle_white)
            contentDescription = "Referensi Wikipedia"
            setOnClickListener {
                startActivity(Intent(requireContext(), WebViewActivity::class.java))
            }
        }

        binding.topNavbar.btnNavNotification.apply {
            visibility = View.VISIBLE
            setBackgroundResource(R.drawable.bg_glass_circle_white)
            setOnClickListener {
                startActivity(Intent(requireContext(), NotificationActivity::class.java))
            }
        }
        binding.topNavbar.ivNavBell.setColorFilter(Color.WHITE)
        binding.topNavbar.dotNavUnread.apply {
            visibility = View.VISIBLE
            setBackgroundResource(R.drawable.bg_dot_unread_wave)
        }

        binding.topNavbar.ivNavAvatar.apply {
            strokeColor = ColorStateList.valueOf(Color.WHITE)
            strokeWidth = 2f * resources.displayMetrics.density
        }
        TopNavbarHelper.bindUserAvatar(requireContext(), viewLifecycleOwner, binding.topNavbar) {
            (activity as? MainActivity)?.switchToTab(R.id.nav_profile)
        }

        binding.viewPagerHome.adapter = HomeTabsAdapter(this)
        TabLayoutMediator(binding.tabLayoutHome, binding.viewPagerHome) { tab, position ->
            tab.text = if (position == 0) "Materi Publik" else "Catatan Pribadi"
        }.attach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
