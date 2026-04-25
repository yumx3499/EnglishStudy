package com.localreading.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "learning_progress",
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class LearningProgressEntity(
    @PrimaryKey
    val lessonId: String,
    val progress: Int = 0,
    val lastPosition: Long = 0,
    val currentPage: Int = 0,
    val isCompleted: Boolean = false,
    val lastPlayAt: Long? = null
)
