package com.example.projectuas.data.repository

import android.content.Context
import com.example.projectuas.core.session.SessionManager
import com.example.projectuas.data.model.AuthResponse
import com.example.projectuas.data.model.LoginRequest
import com.example.projectuas.data.model.SignUpMetadata
import com.example.projectuas.data.model.SignUpRequest
import com.example.projectuas.data.remote.RetrofitClient
import org.json.JSONObject

class AuthRepository(private val context: Context) {

    private val authApi = RetrofitClient.authApi(context)
    private val sessionManager = SessionManager(context)

    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = authApi.login(request = LoginRequest(email = email, password = password))
            if (response.isSuccessful) {
                val body = response.body()
                val token = body?.accessToken
                val userId = body?.user?.id
                if (!token.isNullOrBlank() && !userId.isNullOrBlank()) {
                    val meta = body.user.userMetadata
                    val fullName = meta?.get("full_name")?.toString()
                    val major = meta?.get("major")?.toString()
                    sessionManager.saveSession(
                        accessToken = token,
                        refreshToken = body.refreshToken,
                        userId = userId,
                        email = body.user.email ?: email,
                        fullName = fullName,
                        major = major
                    )
                    Result.success(body)
                } else {
                    Result.failure(Exception("Respons login tidak valid dari server."))
                }
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Login gagal.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server."))
        }
    }

    suspend fun register(
        fullName: String,
        email: String,
        major: String,
        password: String
    ): Result<AuthResponse> {
        return try {
            val request = SignUpRequest(
                email = email,
                password = password,
                data = SignUpMetadata(fullName = fullName, major = major)
            )
            val response = authApi.signUp(request)
            if (response.isSuccessful) {
                val body = response.body()
                val token = body?.accessToken
                val userId = body?.user?.id
                if (!token.isNullOrBlank() && !userId.isNullOrBlank()) {
                    sessionManager.saveSession(
                        accessToken = token,
                        refreshToken = body.refreshToken,
                        userId = userId,
                        email = email,
                        fullName = fullName,
                        major = major
                    )
                }
                Result.success(body ?: AuthResponse())
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Registrasi gagal.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server."))
        }
    }

    suspend fun logout(): Result<Unit> {
        return try {
            authApi.logout()
            sessionManager.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            sessionManager.clearSession()
            Result.success(Unit)
        }
    }

    private fun parseError(raw: String?, fallback: String): String {
        if (raw.isNullOrBlank()) return fallback
        return try {
            val json = JSONObject(raw)
            json.optString("error_description")
                .ifBlank { json.optString("msg") }
                .ifBlank { json.optString("message") }
                .ifBlank { fallback }
        } catch (_: Exception) {
            fallback
        }
    }
}
