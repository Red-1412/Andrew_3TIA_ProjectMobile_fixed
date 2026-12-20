package com.example.projectuas.ui.common

import android.content.Context
import android.view.View
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.projectuas.R
import com.example.projectuas.core.session.SessionManager
import com.example.projectuas.data.repository.ProfileRepository
import com.example.projectuas.databinding.LayoutTopNavbarBinding
import kotlinx.coroutines.launch

object TopNavbarHelper {

    @Volatile
    private var cachedAvatarUrl: String? = null

    fun updateCachedAvatarUrl(url: String?) {
        cachedAvatarUrl = url?.takeIf { it.isNotBlank() }
    }

    fun clearCache() {
        cachedAvatarUrl = null
    }

    fun bindUserAvatar(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        navbar: LayoutTopNavbarBinding,
        onClick: (() -> Unit)? = null
    ) {
        navbar.ivNavAvatar.visibility = View.VISIBLE
        if (onClick != null) {
            navbar.ivNavAvatar.setOnClickListener { onClick() }
        }

        val cached = cachedAvatarUrl
        if (!cached.isNullOrBlank()) {
            Glide.with(context)
                .load(cached)
                .placeholder(R.drawable.img_avatar_default)
                .error(R.drawable.img_avatar_default)
                .circleCrop()
                .into(navbar.ivNavAvatar)
            return
        }

        val userId = SessionManager(context).userId ?: return
        lifecycleOwner.lifecycleScope.launch {
            val res = ProfileRepository(context).getProfile(userId)
            res.onSuccess { profile ->
                val url = profile.avatarUrl
                if (!url.isNullOrBlank()) {
                    cachedAvatarUrl = url
                    Glide.with(context)
                        .load(url)
                        .placeholder(R.drawable.img_avatar_default)
                        .error(R.drawable.img_avatar_default)
                        .circleCrop()
                        .into(navbar.ivNavAvatar)
                }
            }
        }
    }
}
