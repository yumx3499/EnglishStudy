package com.localreading.app.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.localreading.app.data.local.database.entity.LessonImageEntity

@Dao
interface LessonImageDao {
    @Query("SELECT * FROM lesson_images WHERE lessonId = :lessonId ORDER BY sortOrder ASC")
    suspend fun getImagesByLesson(lessonId: String): List<LessonImageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImage(image: LessonImageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImages(images: List<LessonImageEntity>)

    @Delete
    suspend fun deleteImage(image: LessonImageEntity)

    @Query("DELETE FROM lesson_images WHERE lessonId = :lessonId")
    suspend fun deleteImagesByLesson(lessonId: String)
}
