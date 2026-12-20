package com.example.projectuas.data.remote

import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface SupabaseStorageApi {

    @POST("storage/v1/object/materials/{fileName}")
    suspend fun uploadMaterialFile(
        @Path("fileName") fileName: String,
        @Header("x-upsert") upsert: String = "true",
        @Body fileBody: RequestBody
    ): Response<Map<String, Any>>

    @POST("storage/v1/object/avatars/{fileName}")
    suspend fun uploadAvatarFile(
        @Path("fileName") fileName: String,
        @Header("x-upsert") upsert: String = "true",
        @Body fileBody: RequestBody
    ): Response<Map<String, Any>>
}
