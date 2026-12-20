package com.example.projectuas.data.model

import com.google.gson.annotations.SerializedName

data class CommentModel(
    val id: String = "",
    @SerializedName("material_id")
    val materialId: String = "",
    @SerializedName("user_id")
    val userId: String = "",
    val content: String = "",
    val rating: Int? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    val profiles: ProfileSummary? = null
)

data class CommentCreateRequest(
    @SerializedName("material_id")
    val materialId: String,
    @SerializedName("user_id")
    val userId: String,
    val content: String,
    val rating: Int? = null
)
