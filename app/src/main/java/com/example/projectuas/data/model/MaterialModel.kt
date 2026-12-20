package com.example.projectuas.data.model

import com.google.gson.annotations.SerializedName

data class MaterialModel(
    val id: String = "",
    @SerializedName("user_id")
    val userId: String = "",
    val title: String = "",
    @SerializedName("course_name")
    val courseName: String = "",
    val category: String = "",
    val description: String? = null,
    @SerializedName("file_url")
    val fileUrl: String = "",
    @SerializedName("file_type")
    val fileType: String = "PDF",
    @SerializedName("file_size")
    val fileSize: Long = 0L,
    @SerializedName("rating_avg")
    val ratingAvg: Double = 0.0,
    @SerializedName("rating_count")
    val ratingCount: Int = 0,
    @SerializedName("created_at")
    val createdAt: String? = null,
    val profiles: ProfileSummary? = null
)

data class ProfileSummary(
    @SerializedName("full_name")
    val fullName: String? = null,
    @SerializedName("avatar_url")
    val avatarUrl: String? = null
)

data class MaterialCreateRequest(
    @SerializedName("user_id")
    val userId: String,
    val title: String,
    @SerializedName("course_name")
    val courseName: String,
    val category: String,
    val description: String,
    @SerializedName("file_url")
    val fileUrl: String,
    @SerializedName("file_type")
    val fileType: String,
    @SerializedName("file_size")
    val fileSize: Long
)

data class MaterialUpdateRequest(
    val title: String,
    @SerializedName("course_name")
    val courseName: String,
    val category: String,
    val description: String
)
