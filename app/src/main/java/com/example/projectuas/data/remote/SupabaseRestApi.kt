package com.example.projectuas.data.remote

import com.example.projectuas.data.model.BookmarkCreateRequest
import com.example.projectuas.data.model.BookmarkModel
import com.example.projectuas.data.model.CommentCreateRequest
import com.example.projectuas.data.model.CommentModel
import com.example.projectuas.data.model.MaterialCreateRequest
import com.example.projectuas.data.model.MaterialModel
import com.example.projectuas.data.model.MaterialUpdateRequest
import com.example.projectuas.data.model.NotificationModel
import com.example.projectuas.data.model.NotificationReadRequest
import com.example.projectuas.data.model.ProfileModel
import com.example.projectuas.data.model.ProfileUpdateRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseRestApi {

    // Profiles
    @GET("rest/v1/profiles")
    suspend fun getProfile(
        @Query("id") idFilter: String,
        @Query("select") select: String = "*"
    ): Response<List<ProfileModel>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/profiles")
    suspend fun updateProfile(
        @Query("id") idFilter: String,
        @Body request: ProfileUpdateRequest
    ): Response<List<ProfileModel>>

    // Materials
    @GET("rest/v1/materials")
    suspend fun getPublicMaterials(
        @Query("select") select: String = "*,profiles(full_name,avatar_url)",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<MaterialModel>>

    @GET("rest/v1/materials")
    suspend fun getMaterialsByUser(
        @Query("user_id") userIdFilter: String,
        @Query("select") select: String = "*,profiles(full_name,avatar_url)",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<MaterialModel>>

    @GET("rest/v1/materials")
    suspend fun getMaterialById(
        @Query("id") idFilter: String,
        @Query("select") select: String = "*,profiles(full_name,avatar_url)"
    ): Response<List<MaterialModel>>

    @GET("rest/v1/materials")
    suspend fun searchMaterials(
        @Query("or") orFilter: String,
        @Query("select") select: String = "*,profiles(full_name,avatar_url)",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<MaterialModel>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/materials")
    suspend fun createMaterial(
        @Body request: MaterialCreateRequest
    ): Response<List<MaterialModel>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/materials")
    suspend fun updateMaterial(
        @Query("id") idFilter: String,
        @Body request: MaterialUpdateRequest
    ): Response<List<MaterialModel>>

    @DELETE("rest/v1/materials")
    suspend fun deleteMaterial(
        @Query("id") idFilter: String
    ): Response<Unit>

    // Bookmarks
    @GET("rest/v1/bookmarks")
    suspend fun getBookmarks(
        @Query("user_id") userIdFilter: String,
        @Query("select") select: String = "*,materials(*,profiles(full_name,avatar_url))",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<BookmarkModel>>

    @GET("rest/v1/bookmarks")
    suspend fun checkBookmark(
        @Query("user_id") userIdFilter: String,
        @Query("material_id") materialIdFilter: String,
        @Query("select") select: String = "id"
    ): Response<List<BookmarkModel>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/bookmarks")
    suspend fun addBookmark(
        @Body request: BookmarkCreateRequest
    ): Response<List<BookmarkModel>>

    @DELETE("rest/v1/bookmarks")
    suspend fun removeBookmark(
        @Query("user_id") userIdFilter: String,
        @Query("material_id") materialIdFilter: String
    ): Response<Unit>

    // Comments & Rating
    @GET("rest/v1/comments")
    suspend fun getComments(
        @Query("material_id") materialIdFilter: String,
        @Query("select") select: String = "*,profiles(full_name,avatar_url)",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<CommentModel>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/comments")
    suspend fun addComment(
        @Body request: CommentCreateRequest
    ): Response<List<CommentModel>>

    @DELETE("rest/v1/comments")
    suspend fun deleteComment(
        @Query("id") idFilter: String
    ): Response<Unit>

    // Notifications
    @GET("rest/v1/notifications")
    suspend fun getNotifications(
        @Query("user_id") userIdFilter: String,
        @Query("order") order: String = "created_at.desc"
    ): Response<List<NotificationModel>>

    @PATCH("rest/v1/notifications")
    suspend fun markNotificationRead(
        @Query("id") idFilter: String,
        @Body request: NotificationReadRequest = NotificationReadRequest(true)
    ): Response<Unit>
}
