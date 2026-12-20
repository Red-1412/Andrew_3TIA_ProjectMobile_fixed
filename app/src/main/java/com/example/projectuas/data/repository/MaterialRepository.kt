package com.example.projectuas.data.repository

import android.content.Context
import com.example.projectuas.data.model.BookmarkCreateRequest
import com.example.projectuas.data.model.BookmarkModel
import com.example.projectuas.data.model.CommentCreateRequest
import com.example.projectuas.data.model.CommentModel
import com.example.projectuas.data.model.MaterialCreateRequest
import com.example.projectuas.data.model.MaterialModel
import com.example.projectuas.data.model.MaterialUpdateRequest
import com.example.projectuas.data.remote.RetrofitClient
import okhttp3.RequestBody

class MaterialRepository(private val context: Context) {

    private val restApi = RetrofitClient.restApi(context)
    private val storageApi = RetrofitClient.storageApi(context)

    suspend fun getPublicMaterials(): Result<List<MaterialModel>> = safeCall {
        val resp = restApi.getPublicMaterials()
        if (resp.isSuccessful) resp.body().orEmpty()
        else throw Exception("Gagal memuat materi (${resp.code()})")
    }

    suspend fun getMaterialsByUser(userId: String): Result<List<MaterialModel>> = safeCall {
        val resp = restApi.getMaterialsByUser("eq.$userId")
        if (resp.isSuccessful) resp.body().orEmpty()
        else throw Exception("Gagal memuat unggahan (${resp.code()})")
    }

    suspend fun getMaterialById(materialId: String): Result<MaterialModel> = safeCall {
        val resp = restApi.getMaterialById("eq.$materialId")
        if (resp.isSuccessful) {
            resp.body()?.firstOrNull() ?: throw Exception("Materi tidak ditemukan.")
        } else {
            throw Exception("Gagal memuat detail materi (${resp.code()})")
        }
    }

    suspend fun searchMaterials(query: String): Result<List<MaterialModel>> = safeCall {
        val trimmed = query.trim()
        val resp = if (trimmed.isEmpty()) {
            restApi.getPublicMaterials()
        } else {
            val orFilter = "(title.ilike.*$trimmed*,course_name.ilike.*$trimmed*)"
            restApi.searchMaterials(orFilter = orFilter)
        }
        if (resp.isSuccessful) resp.body().orEmpty()
        else throw Exception("Pencarian gagal (${resp.code()})")
    }

    suspend fun uploadMaterial(
        userId: String,
        title: String,
        courseName: String,
        category: String,
        description: String,
        fileName: String,
        fileType: String,
        fileSize: Long,
        fileBody: RequestBody
    ): Result<MaterialModel> = safeCall {
        val uniqueName = "${userId}_${System.currentTimeMillis()}_$fileName"
        val uploadResp = storageApi.uploadMaterialFile(uniqueName, fileBody = fileBody)
        if (!uploadResp.isSuccessful) {
            throw Exception("Gagal mengunggah file (${uploadResp.code()})")
        }
        val publicUrl = "${RetrofitClient.getBaseUrl()}storage/v1/object/public/materials/$uniqueName"
        val createReq = MaterialCreateRequest(
            userId = userId,
            title = title,
            courseName = courseName,
            category = category,
            description = description,
            fileUrl = publicUrl,
            fileType = fileType,
            fileSize = fileSize
        )
        val createResp = restApi.createMaterial(createReq)
        if (createResp.isSuccessful) {
            createResp.body()?.firstOrNull() ?: MaterialModel(
                userId = userId,
                title = title,
                courseName = courseName,
                category = category,
                description = description,
                fileUrl = publicUrl,
                fileType = fileType,
                fileSize = fileSize
            )
        } else {
            throw Exception("Gagal menyimpan metadata materi (${createResp.code()})")
        }
    }

    suspend fun updateMaterial(
        materialId: String,
        title: String,
        courseName: String,
        category: String,
        description: String
    ): Result<MaterialModel> = safeCall {
        val resp = restApi.updateMaterial(
            idFilter = "eq.$materialId",
            request = MaterialUpdateRequest(title, courseName, category, description)
        )
        if (resp.isSuccessful) {
            resp.body()?.firstOrNull() ?: throw Exception("Materi gagal diperbarui.")
        } else {
            throw Exception("Gagal memperbarui materi (${resp.code()})")
        }
    }

    suspend fun deleteMaterial(materialId: String): Result<Unit> = safeCall {
        val resp = restApi.deleteMaterial("eq.$materialId")
        if (!resp.isSuccessful) throw Exception("Gagal menghapus materi (${resp.code()})")
    }

    suspend fun getBookmarks(userId: String): Result<List<BookmarkModel>> = safeCall {
        val resp = restApi.getBookmarks("eq.$userId")
        if (resp.isSuccessful) resp.body().orEmpty()
        else throw Exception("Gagal memuat bookmark (${resp.code()})")
    }

    suspend fun isBookmarked(userId: String, materialId: String): Result<Boolean> = safeCall {
        val resp = restApi.checkBookmark("eq.$userId", "eq.$materialId")
        if (resp.isSuccessful) !resp.body().isNullOrEmpty()
        else false
    }

    suspend fun addBookmark(userId: String, materialId: String): Result<Unit> = safeCall {
        val resp = restApi.addBookmark(BookmarkCreateRequest(userId, materialId))
        if (!resp.isSuccessful) throw Exception("Gagal menyimpan bookmark (${resp.code()})")
    }

    suspend fun removeBookmark(userId: String, materialId: String): Result<Unit> = safeCall {
        val resp = restApi.removeBookmark("eq.$userId", "eq.$materialId")
        if (!resp.isSuccessful) throw Exception("Gagal menghapus bookmark (${resp.code()})")
    }

    suspend fun getComments(materialId: String): Result<List<CommentModel>> = safeCall {
        val resp = restApi.getComments("eq.$materialId")
        if (resp.isSuccessful) resp.body().orEmpty()
        else throw Exception("Gagal memuat komentar (${resp.code()})")
    }

    suspend fun addComment(
        materialId: String,
        userId: String,
        content: String,
        rating: Int? = null
    ): Result<CommentModel> = safeCall {
        val resp = restApi.addComment(CommentCreateRequest(materialId, userId, content, rating))
        if (resp.isSuccessful) {
            resp.body()?.firstOrNull() ?: CommentModel(
                materialId = materialId,
                userId = userId,
                content = content,
                rating = rating
            )
        } else {
            throw Exception("Gagal mengirim komentar (${resp.code()})")
        }
    }

    suspend fun deleteComment(commentId: String): Result<Unit> = safeCall {
        val resp = restApi.deleteComment("eq.$commentId")
        if (!resp.isSuccessful) throw Exception("Gagal menghapus komentar (${resp.code()})")
    }

    private inline fun <T> safeCall(block: () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Terjadi kesalahan jaringan."))
        }
    }
}
