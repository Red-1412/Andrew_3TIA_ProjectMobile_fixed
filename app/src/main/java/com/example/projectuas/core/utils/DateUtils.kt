package com.example.projectuas.core.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {

    private val indonesianLocale = Locale("id", "ID")

    fun formatMillis(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", indonesianLocale)
        return sdf.format(Date(millis))
    }

    fun formatIsoDate(isoString: String?): String {
        if (isoString.isNullOrBlank()) return "-"
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd"
        )
        for (pattern in patterns) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = parser.parse(isoString)
                if (date != null) {
                    val out = SimpleDateFormat("dd MMM yyyy", indonesianLocale)
                    return out.format(date)
                }
            } catch (_: Exception) {
            }
        }
        return isoString.take(10)
    }
}
