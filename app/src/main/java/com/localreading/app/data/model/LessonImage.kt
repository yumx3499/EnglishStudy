package com.localreading.app.data.model

data class LessonImage(
    val id: String,
    val lessonId: String,
    val imagePath: String,
    val sortOrder: Int = 0
)
