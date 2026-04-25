package com.localreading.app.util

import android.media.MediaMetadataRetriever

object MediaMetadataUtils {

    fun resolveDurationSeconds(audioPath: String?, videoPath: String?): Long {
        return listOfNotNull(audioPath, videoPath)
            .mapNotNull(::extractDurationSeconds)
            .firstOrNull()
            ?: 0L
    }

    fun extractDurationSeconds(filePath: String): Long? {
        return runCatching {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(filePath)
                val durationMs = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION
                )?.toLongOrNull()
                durationMs?.let { (it / 1000L).coerceAtLeast(0L) }
            } finally {
                retriever.release()
            }
        }.getOrNull()
    }
}
