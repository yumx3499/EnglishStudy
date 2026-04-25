package com.localreading.app.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.localreading.app.data.local.database.entity.LearningProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningProgressDao {
    @Query("SELECT * FROM learning_progress WHERE lessonId = :lessonId")
    suspend fun getProgressByLesson(lessonId: String): LearningProgressEntity?

    @Query("SELECT * FROM learning_progress")
    fun getAllProgress(): Flow<List<LearningProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProgress(progress: LearningProgressEntity)

    @Query("UPDATE learning_progress SET currentPage = :page, lastPlayAt = :updatedAt WHERE lessonId = :lessonId")
    suspend fun updateCurrentPage(lessonId: String, page: Int, updatedAt: Long)

    @Query("UPDATE learning_progress SET isCompleted = 1 WHERE lessonId = :lessonId")
    suspend fun markAsCompleted(lessonId: String)
}
