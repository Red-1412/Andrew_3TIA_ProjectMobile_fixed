package com.example.projectuas.core.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.Locale

data class PickedFileInfo(
    val uri: Uri,
    val fileName: String,
    val mimeType: String,
    val fileSize: Long,
    val fileType: String
)

object FileUtils {

    fun getFileInfo(context: Context, uri: Uri): PickedFileInfo? {
        val resolver = context.contentResolver
        var name = "dokumen_${System.currentTimeMillis()}"
        var size = 0L

        resolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                if (sizeIdx >= 0) size = cursor.getLong(sizeIdx)
            }
        }

        val mime = resolver.getType(uri) ?: guessMimeFromName(name)
        val type = resolveFileType(mime, name)
        return PickedFileInfo(
            uri = uri,
            fileName = sanitizeFileName(name),
            mimeType = mime,
            fileSize = size,
            fileType = type
        )
    }

    fun readBytesAsRequestBody(context: Context, uri: Uri, mimeType: String): RequestBody? {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        return bytes.toRequestBody(mimeType.toMediaTypeOrNull())
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return if (mb >= 1.0) {
            String.format(Locale.US, "%.1f MB", mb)
        } else {
            String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
        }
    }

    fun resolveFileType(mimeType: String?, fileName: String?): String {
        val lowerName = fileName?.lowercase(Locale.ROOT).orEmpty()
        val lowerMime = mimeType?.lowercase(Locale.ROOT).orEmpty()
        return when {
            lowerMime.contains("pdf") || lowerName.endsWith(".pdf") -> "PDF"
            lowerMime.contains("presentation") || lowerMime.contains("powerpoint") ||
                lowerName.endsWith(".ppt") || lowerName.endsWith(".pptx") -> "PPT"
            lowerMime.contains("word") || lowerMime.contains("document") ||
                lowerName.endsWith(".doc") || lowerName.endsWith(".docx") -> "DOCX"
            lowerMime.startsWith("image/") || lowerName.endsWith(".jpg") ||
                lowerName.endsWith(".jpeg") || lowerName.endsWith(".png") -> "IMAGE"
            else -> "PDF"
        }
    }

    private fun guessMimeFromName(name: String): String {
        val lower = name.lowercase(Locale.ROOT)
        return when {
            lower.endsWith(".pdf") -> "application/pdf"
            lower.endsWith(".docx") -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            lower.endsWith(".doc") -> "application/msword"
            lower.endsWith(".pptx") -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            lower.endsWith(".ppt") -> "application/vnd.ms-powerpoint"
            lower.endsWith(".png") -> "image/png"
            else -> "image/jpeg"
        }
    }

    private fun sanitizeFileName(name: String): String {
        return name.replace(Regex("[^A-Za-z0-9._-]"), "_")
    }
}
