package com.localreading.app.data.model

data class Course(
    val id: String,
    val title: String,
    val description: String = "",
    val coverPath: String? = null,
    val level: Int = 1,
    val createdAt: Long,
    val updatedAt: Long,
    val lessonCount: Int = 0,
    val completedCount: Int = 0,
    val progress: Int = 0
)
