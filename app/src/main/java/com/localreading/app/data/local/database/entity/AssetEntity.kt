package com.localreading.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "assets",
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("lessonId"), Index("assetType")]
)
data class AssetEntity(
    @PrimaryKey
    val id: String,
    val lessonId: String,
    val assetType: String,
    val fileName: String,
    val mimeType: String? = null,
    val localPath: String,
    val sortOrder: Int = 0,
    val role: String = "main",
    val pageIndex: Int? = null,
    val metadataJson: String? = null,
    val createdAt: Long
)
