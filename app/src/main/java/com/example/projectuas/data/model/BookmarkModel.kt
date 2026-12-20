package com.example.projectuas.data.model

import com.google.gson.annotations.SerializedName

data class BookmarkModel(
    val id: String = "",
    @SerializedName("user_id")
    val userId: String = "",
    @SerializedName("material_id")
    val materialId: String = "",
    @SerializedName("created_at")
    val createdAt: String? = null,
    val materials: MaterialModel? = null
)

data class BookmarkCreateRequest(
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("material_id")
    val materialId: String
)
