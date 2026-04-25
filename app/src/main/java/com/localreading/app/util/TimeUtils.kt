package com.localreading.app.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TimeUtils {

    fun formatDuration(seconds: Long): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60

        return if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, secs)
        } else {
            String.format("%02d:%02d", minutes, secs)
        }
    }

    fun formatMillis(millis: Long): String {
        val seconds = millis / 1000
        return formatDuration(seconds)
    }

    fun currentTimeMillis(): Long = System.currentTimeMillis()

    fun formatDate(timestamp: Long, pattern: String = "yyyy-MM-dd"): String {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatDateTime(timestamp: Long): String {
        return formatDate(timestamp, "yyyy-MM-dd HH:mm")
    }

    fun todayDateString(): String {
        return formatDate(currentTimeMillis(), "yyyy-MM-dd")
    }
}
