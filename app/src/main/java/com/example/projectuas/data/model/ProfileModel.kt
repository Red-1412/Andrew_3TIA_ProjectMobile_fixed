package com.example.projectuas.data.model

import com.google.gson.annotations.SerializedName

data class ProfileModel(
    val id: String = "",
    @SerializedName("full_name")
    val fullName: String = "",
    val email: String? = null,
    val major: String? = null,
    val bio: String? = null,
    @SerializedName("avatar_url")
    val avatarUrl: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class ProfileUpdateRequest(
    @SerializedName("full_name")
    val fullName: String,
    val major: String,
    val bio: String,
    @SerializedName("avatar_url")
    val avatarUrl: String? = null
)
