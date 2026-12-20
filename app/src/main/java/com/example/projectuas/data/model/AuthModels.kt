package com.example.projectuas.data.model

import com.google.gson.annotations.SerializedName

data class SignUpRequest(
    val email: String,
    val password: String,
    val data: SignUpMetadata
)

data class SignUpMetadata(
    @SerializedName("full_name")
    val fullName: String,
    val major: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    @SerializedName("access_token")
    val accessToken: String? = null,
    @SerializedName("refresh_token")
    val refreshToken: String? = null,
    @SerializedName("token_type")
    val tokenType: String? = null,
    @SerializedName("expires_in")
    val expiresIn: Long? = null,
    val user: AuthUser? = null,
    val error: String? = null,
    @SerializedName("error_description")
    val errorDescription: String? = null,
    val msg: String? = null
)

data class AuthUser(
    val id: String,
    val email: String? = null,
    @SerializedName("user_metadata")
    val userMetadata: Map<String, Any>? = null
)
