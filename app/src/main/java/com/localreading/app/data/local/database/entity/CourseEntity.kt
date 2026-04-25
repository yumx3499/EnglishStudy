package com.localreading.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String = "",
    val coverPath: String? = null,
    val level: Int = 1,
    val createdAt: Long,
    val updatedAt: Long
)
