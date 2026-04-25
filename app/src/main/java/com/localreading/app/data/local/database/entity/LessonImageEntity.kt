package com.localreading.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "lesson_images",
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class LessonImageEntity(
    @PrimaryKey
    val id: String,
    val lessonId: String,
    val imagePath: String,
    val sortOrder: Int = 0
)
