package com.localreading.app.data.model

data class LearningProgress(
    val id: String,
    val lessonId: String,
    val progress: Int = 0,
    val lastPosition: Long = 0,
    val isCompleted: Boolean = false,
    val lastPlayAt: Long? = null
)
