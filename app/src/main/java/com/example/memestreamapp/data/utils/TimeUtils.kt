// TimeUtils.kt (create it anywhere in your data/util package)
package com.example.memestreamapp.data.util

import java.text.SimpleDateFormat
import java.util.*

fun isoOrMillisToEpochMs(value: String?): Long {
    if (value.isNullOrBlank()) return System.currentTimeMillis()

    // Try millis in string first
    value.toLongOrNull()?.let { return it }

    // Try common ISO formats
    val patterns = arrayOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX"
    )
    for (p in patterns) {
        try {
            val sdf = SimpleDateFormat(p, Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
            return sdf.parse(value)?.time ?: continue
        } catch (_: Exception) { /* try next */ }
    }
    return System.currentTimeMillis()
}
