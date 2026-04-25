package com.localreading.app.util

object Constants {
    const val DATABASE_NAME = "local_reading_db"
    const val DATABASE_VERSION = 2

    const val COURSES_DIR = "courses"

    val AUDIO_MIME_TYPES = arrayOf("audio/mpeg", "audio/mp3", "audio/mp4", "audio/x-m4a", "audio/wav")
    val VIDEO_MIME_TYPES = arrayOf("video/mp4", "video/3gp", "video/webm")
    val IMAGE_MIME_TYPES = arrayOf("image/jpeg", "image/png", "image/jpg", "image/webp")

    const val COMPLETION_THRESHOLD = 90

    const val PAGE_SIZE = 20
}
