package com.example.projectuas.core.session

import android.content.Context
import android.content.SharedPreferences

data class ReadingProgress(
    val materialId: String,
    val title: String,
    val fileType: String,
    val fileUrl: String,
    val currentPage: Int,
    val totalPages: Int,
    val progressPercent: Int,
    val updatedAt: Long
)

class ReadingProgressManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val sessionManager = SessionManager(context)

    private fun userScope(): String {
        return sessionManager.userId?.takeIf { it.isNotBlank() } ?: "guest"
    }

    private fun materialPrefix(materialId: String, fileUrl: String): String {
        val idPart = materialId.ifBlank { fileUrl.hashCode().toString() }
        return "${userScope()}_$idPart"
    }

    fun saveProgress(
        materialId: String,
        title: String,
        fileType: String,
        fileUrl: String,
        currentPage: Int,
        totalPages: Int,
        progressPercent: Int
    ) {
        if (materialId.isBlank() && fileUrl.isBlank()) return
        val scope = userScope()
        val keyPrefix = materialPrefix(materialId, fileUrl)
        val clampedProgress = progressPercent.coerceIn(0, 100)
        val safeTotal = totalPages.coerceAtLeast(1)
        val safePage = currentPage.coerceIn(1, safeTotal)
        val now = System.currentTimeMillis()

        prefs.edit().apply {
            // Per-user, per-material progress
            putInt("${keyPrefix}_page", safePage)
            putInt("${keyPrefix}_total", safeTotal)
            putInt("${keyPrefix}_percent", clampedProgress)
            putLong("${keyPrefix}_updated", now)

            // Per-user last read material metadata
            putString("${scope}_$KEY_LAST_ID", materialId)
            putString("${scope}_$KEY_LAST_TITLE", title)
            putString("${scope}_$KEY_LAST_TYPE", fileType)
            putString("${scope}_$KEY_LAST_URL", fileUrl)
            putInt("${scope}_$KEY_LAST_PAGE", safePage)
            putInt("${scope}_$KEY_LAST_TOTAL", safeTotal)
            putInt("${scope}_$KEY_LAST_PERCENT", clampedProgress)
            putLong("${scope}_$KEY_LAST_UPDATED", now)
            apply()
        }
    }

    fun getLastProgress(): ReadingProgress? {
        val scope = userScope()
        val url = prefs.getString("${scope}_$KEY_LAST_URL", null) ?: return null
        val title = prefs.getString("${scope}_$KEY_LAST_TITLE", null) ?: return null
        return ReadingProgress(
            materialId = prefs.getString("${scope}_$KEY_LAST_ID", "") ?: "",
            title = title,
            fileType = prefs.getString("${scope}_$KEY_LAST_TYPE", "PDF") ?: "PDF",
            fileUrl = url,
            currentPage = prefs.getInt("${scope}_$KEY_LAST_PAGE", 1).coerceAtLeast(1),
            totalPages = prefs.getInt("${scope}_$KEY_LAST_TOTAL", 1).coerceAtLeast(1),
            progressPercent = prefs.getInt("${scope}_$KEY_LAST_PERCENT", 0).coerceIn(0, 100),
            updatedAt = prefs.getLong("${scope}_$KEY_LAST_UPDATED", 0L)
        )
    }

    fun getLastPageForMaterial(materialId: String, fileUrl: String): Int {
        val keyPrefix = materialPrefix(materialId, fileUrl)
        return prefs.getInt("${keyPrefix}_page", 1).coerceAtLeast(1)
    }

    fun getProgressPercentForMaterial(materialId: String, fileUrl: String): Int {
        val keyPrefix = materialPrefix(materialId, fileUrl)
        return prefs.getInt("${keyPrefix}_percent", 0).coerceIn(0, 100)
    }

    companion object {
        private const val PREFS_NAME = "edushare_reading_progress"
        private const val KEY_LAST_ID = "last_material_id"
        private const val KEY_LAST_TITLE = "last_title"
        private const val KEY_LAST_TYPE = "last_file_type"
        private const val KEY_LAST_URL = "last_file_url"
        private const val KEY_LAST_PAGE = "last_current_page"
        private const val KEY_LAST_TOTAL = "last_total_pages"
        private const val KEY_LAST_PERCENT = "last_progress_percent"
        private const val KEY_LAST_UPDATED = "last_updated_at"
    }
}
