package com.example.projectuas.core.session

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isOnboardingDone: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_DONE, value).apply()

    var accessToken: String?
        get() = prefs.getString(KEY_ACCESS_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_ACCESS_TOKEN, value).apply()

    var refreshToken: String?
        get() = prefs.getString(KEY_REFRESH_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_REFRESH_TOKEN, value).apply()

    var userId: String?
        get() = prefs.getString(KEY_USER_ID, null)
        set(value) = prefs.edit().putString(KEY_USER_ID, value).apply()

    var userEmail: String?
        get() = prefs.getString(KEY_USER_EMAIL, null)
        set(value) = prefs.edit().putString(KEY_USER_EMAIL, value).apply()

    var userFullName: String?
        get() = prefs.getString(KEY_USER_FULL_NAME, null)
        set(value) = prefs.edit().putString(KEY_USER_FULL_NAME, value).apply()

    var userMajor: String?
        get() = prefs.getString(KEY_USER_MAJOR, null)
        set(value) = prefs.edit().putString(KEY_USER_MAJOR, value).apply()

    var isNotificationEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIF_ENABLED, value).apply()

    fun saveSession(
        accessToken: String,
        refreshToken: String?,
        userId: String,
        email: String?,
        fullName: String? = null,
        major: String? = null
    ) {
        prefs.edit().apply {
            putString(KEY_ACCESS_TOKEN, accessToken)
            putString(KEY_REFRESH_TOKEN, refreshToken)
            putString(KEY_USER_ID, userId)
            if (email != null) putString(KEY_USER_EMAIL, email)
            if (fullName != null) putString(KEY_USER_FULL_NAME, fullName)
            if (major != null) putString(KEY_USER_MAJOR, major)
            apply()
        }
    }

    fun isLoggedIn(): Boolean {
        return !accessToken.isNullOrBlank() && !userId.isNullOrBlank()
    }

    fun clearSession() {
        val onboardingDone = isOnboardingDone
        prefs.edit().clear().putBoolean(KEY_ONBOARDING_DONE, onboardingDone).apply()
    }

    companion object {
        private const val PREFS_NAME = "edushare_prefs"
        private const val KEY_ONBOARDING_DONE = "is_onboarding_done"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_FULL_NAME = "user_full_name"
        private const val KEY_USER_MAJOR = "user_major"
        private const val KEY_NOTIF_ENABLED = "notif_enabled"
    }
}
