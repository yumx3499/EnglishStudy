package com.localreading.app.data.local.repository

import com.localreading.app.data.local.database.dao.AssetDao
import com.localreading.app.data.local.database.dao.LearningProgressDao
import com.localreading.app.data.local.database.dao.LessonDao
import com.localreading.app.data.local.database.entity.AssetEntity
import com.localreading.app.data.local.database.entity.LessonEntity
import com.localreading.app.data.model.Asset
import com.localreading.app.data.model.Lesson
import com.localreading.app.util.FileUtils
import com.localreading.app.util.TimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LessonRepository @Inject constructor(
    private val lessonDao: LessonDao,
    private val assetDao: AssetDao,
    private val learningProgressDao: LearningProgressDao
) {
    fun getLessonsByCourse(courseId: String): Flow<List<Lesson>> {
        return lessonDao.getLessonsByCourse(courseId).map { entities ->
            entities.map { entity ->
                val progress = learningProgressDao.getProgressByLesson(entity.id)
                entity.toModel(
                    progress = progress?.progress ?: 0,
                    isCompleted = progress?.isCompleted ?: false,
                    lastPosition = progress?.lastPosition ?: 0
                )
            }
        }
    }

    suspend fun getLessonById(lessonId: String): Lesson? {
        val entity = lessonDao.getLessonById(lessonId) ?: return null
        val progress = learningProgressDao.getProgressByLesson(lessonId)
        return entity.toModel(
            progress = progress?.progress ?: 0,
            isCompleted = progress?.isCompleted ?: false,
            lastPosition = progress?.lastPosition ?: 0
        )
    }

    suspend fun createLesson(
        courseId: String,
        title: String,
        sortOrder: Int = 0,
        lessonId: String = FileUtils.generateId(),
        duration: Long = 0
    ): String {
        lessonDao.insertLesson(
            LessonEntity(
                id = lessonId,
                courseId = courseId,
                title = title,
                sortOrder = sortOrder,
                duration = duration,
                createdAt = TimeUtils.currentTimeMillis()
            )
        )
        return lessonId
    }

    suspend fun updateLesson(lesson: LessonEntity) {
        lessonDao.updateLesson(lesson)
    }

    suspend fun deleteLesson(lessonId: String) {
        lessonDao.getLessonById(lessonId)?.let {
            lessonDao.deleteLesson(it)
        }
    }

    suspend fun deleteLessonsByCourse(courseId: String) {
        lessonDao.deleteLessonsByCourse(courseId)
    }

    suspend fun getAssetsByLesson(lessonId: String): List<Asset> {
        return assetDao.getAssetsByLesson(lessonId).map { it.toModel() }
    }

    suspend fun replaceAssets(lessonId: String, assets: List<AssetEntity>) {
        assetDao.deleteAssetsByLesson(lessonId)
        if (assets.isNotEmpty()) {
            assetDao.insertAssets(assets)
        }
    }

    suspend fun getPrimaryAssetPath(lessonId: String, assetType: String): String? {
        return assetDao.getAssetsByType(lessonId, assetType).firstOrNull()?.localPath
    }

    private fun LessonEntity.toModel(
        progress: Int = 0,
        isCompleted: Boolean = false,
        lastPosition: Long = 0
    ): Lesson {
        return Lesson(
            id = id,
            courseId = courseId,
            title = title,
            sortOrder = sortOrder,
            duration = duration,
            createdAt = createdAt,
            progress = progress,
            isCompleted = isCompleted,
            lastPosition = lastPosition
        )
    }

    private fun AssetEntity.toModel(): Asset {
        return Asset(
            id = id,
            lessonId = lessonId,
            assetType = assetType,
            fileName = fileName,
            mimeType = mimeType,
            localPath = localPath,
            sortOrder = sortOrder,
            role = role,
            pageIndex = pageIndex
        )
    }
}
