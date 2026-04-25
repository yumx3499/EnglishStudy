package com.localreading.app.data.model

data class Lesson(
    val id: String,
    val courseId: String,
    val title: String,
    val sortOrder: Int = 0,
    val audioPath: String? = null,
    val videoPath: String? = null,
    val duration: Long = 0,
    val createdAt: Long,
    val progress: Int = 0,
    val isCompleted: Boolean = false,
    val lastPosition: Long = 0
)
