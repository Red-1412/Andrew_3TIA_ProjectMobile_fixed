package com.example.projectuas.ui.notification

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectuas.core.base.BaseActivity
import com.example.projectuas.data.model.NotificationModel
import com.example.projectuas.data.repository.ProfileRepository
import com.example.projectuas.databinding.ActivityNotificationBinding
import kotlinx.coroutines.launch

class NotificationActivity : BaseActivity() {

    private lateinit var binding: ActivityNotificationBinding
    private lateinit var profileRepository: ProfileRepository
    private lateinit var adapter: NotificationAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets(binding.notificationRoot)

        profileRepository = ProfileRepository(this)

        adapter = NotificationAdapter { notif ->
            markAsRead(notif)
        }

        binding.rvNotifications.layoutManager = LinearLayoutManager(this)
        binding.rvNotifications.adapter = adapter

        binding.topNavbar.btnNavBack.apply {
            visibility = View.VISIBLE
            setOnClickListener { finish() }
        }
        binding.topNavbar.tvNavTitle.text = "Notifikasi"
        com.example.projectuas.ui.common.TopNavbarHelper.bindUserAvatar(this, this, binding.topNavbar)
        binding.swipeRefresh.setOnRefreshListener { loadNotifications() }
        binding.stateError.btnRetry.setOnClickListener { loadNotifications() }

        loadNotifications()
    }

    private fun loadNotifications() {
        val userId = sessionManager.userId ?: return
        showState(loading = true)
        lifecycleScope.launch {
            val res = profileRepository.getNotifications(userId)
            binding.swipeRefresh.isRefreshing = false
            res.onSuccess { list ->
                if (list.isEmpty()) {
                    binding.stateEmpty.tvEmptyTitle.text = "Belum Ada Notifikasi"
                    binding.stateEmpty.tvEmptyDescription.text =
                        "Semua pembaruan tentang materi dan ulasan akan muncul di sini."
                    showState(empty = true)
                } else {
                    adapter.submitList(list)
                    showState()
                }
            }.onFailure { err ->
                binding.stateError.tvErrorMessage.text = err.message ?: "Gagal memuat notifikasi."
                showState(error = true)
            }
        }
    }

    private fun markAsRead(notif: NotificationModel) {
        if (notif.isRead) return
        lifecycleScope.launch {
            profileRepository.markNotificationRead(notif.id)
            loadNotifications()
        }
    }

    private fun showState(loading: Boolean = false, empty: Boolean = false, error: Boolean = false) {
        binding.stateLoading.stateLoadingRoot.visibility = if (loading) View.VISIBLE else View.GONE
        binding.stateEmpty.stateEmptyRoot.visibility = if (empty) View.VISIBLE else View.GONE
        binding.stateError.stateErrorRoot.visibility = if (error) View.VISIBLE else View.GONE
        binding.swipeRefresh.visibility = if (!loading && !empty && !error) View.VISIBLE else View.GONE
    }
}
