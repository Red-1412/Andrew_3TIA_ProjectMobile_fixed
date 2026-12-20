package com.example.projectuas.data.model

import com.google.gson.annotations.SerializedName

data class NotificationModel(
    val id: String = "",
    @SerializedName("user_id")
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    @SerializedName("is_read")
    val isRead: Boolean = false,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class NotificationReadRequest(
    @SerializedName("is_read")
    val isRead: Boolean = true
)
