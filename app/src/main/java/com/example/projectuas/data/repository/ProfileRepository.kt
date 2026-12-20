package com.example.projectuas.data.repository

import android.content.Context
import com.example.projectuas.data.model.NotificationModel
import com.example.projectuas.data.model.ProfileModel
import com.example.projectuas.data.model.ProfileUpdateRequest
import com.example.projectuas.data.remote.RetrofitClient
import okhttp3.RequestBody

class ProfileRepository(private val context: Context) {

    private val restApi = RetrofitClient.restApi(context)
    private val storageApi = RetrofitClient.storageApi(context)

    suspend fun getProfile(userId: String): Result<ProfileModel> {
        return try {
            val resp = restApi.getProfile("eq.$userId")
            if (resp.isSuccessful) {
                val profile = resp.body()?.firstOrNull()
                if (profile != null) Result.success(profile)
                else Result.failure(Exception("Profil tidak ditemukan."))
            } else {
                Result.failure(Exception("Gagal memuat profil (${resp.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server."))
        }
    }

    suspend fun updateProfile(
        userId: String,
        fullName: String,
        major: String,
        bio: String,
        avatarUrl: String? = null
    ): Result<ProfileModel> {
        return try {
            val resp = restApi.updateProfile(
                idFilter = "eq.$userId",
                request = ProfileUpdateRequest(
                    fullName = fullName,
                    major = major,
                    bio = bio,
                    avatarUrl = avatarUrl
                )
            )
            if (resp.isSuccessful) {
                val updated = resp.body()?.firstOrNull()
                if (updated != null) Result.success(updated)
                else Result.success(ProfileModel(id = userId, fullName = fullName, major = major, bio = bio, avatarUrl = avatarUrl))
            } else {
                Result.failure(Exception("Gagal memperbarui profil (${resp.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server."))
        }
    }

    suspend fun uploadAvatar(userId: String, fileName: String, fileBody: RequestBody): Result<String> {
        return try {
            val uniqueName = "${userId}_${System.currentTimeMillis()}_$fileName"
            val resp = storageApi.uploadAvatarFile(uniqueName, fileBody = fileBody)
            if (resp.isSuccessful) {
                val url = "${RetrofitClient.getBaseUrl()}storage/v1/object/public/avatars/$uniqueName"
                Result.success(url)
            } else {
                Result.failure(Exception("Gagal mengunggah foto profil (${resp.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server."))
        }
    }

    suspend fun getNotifications(userId: String): Result<List<NotificationModel>> {
        return try {
            val resp = restApi.getNotifications("eq.$userId")
            if (resp.isSuccessful) {
                Result.success(resp.body().orEmpty())
            } else {
                Result.failure(Exception("Gagal memuat notifikasi (${resp.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server."))
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        return try {
            val resp = restApi.markNotificationRead("eq.$notificationId")
            if (resp.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Gagal memperbarui notifikasi."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server."))
        }
    }
}
