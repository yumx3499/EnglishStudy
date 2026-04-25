package com.localreading.app.data.local.repository

import com.localreading.app.data.local.database.dao.CourseDao
import com.localreading.app.data.local.database.dao.LearningProgressDao
import com.localreading.app.data.local.database.dao.LessonDao
import com.localreading.app.data.local.database.entity.CourseEntity
import com.localreading.app.data.model.Course
import com.localreading.app.util.FileUtils
import com.localreading.app.util.TimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CourseRepository @Inject constructor(
    private val courseDao: CourseDao,
    private val lessonDao: LessonDao,
    private val learningProgressDao: LearningProgressDao
) {
    fun getAllCourses(): Flow<List<Course>> {
        return courseDao.getAllCourses().map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun getCourseById(courseId: String): Course? {
        return courseDao.getCourseById(courseId)?.toModel()
    }

    suspend fun createCourse(
        title: String,
        description: String = "",
        coverPath: String? = null,
        level: Int = 1,
        courseId: String = FileUtils.generateId()
    ): String {
        val now = TimeUtils.currentTimeMillis()
        val course = CourseEntity(
            id = courseId,
            title = title,
            description = description,
            coverPath = coverPath,
            level = level,
            createdAt = now,
            updatedAt = now
        )
        courseDao.insertCourse(course)
        return courseId
    }

    suspend fun updateCourse(course: CourseEntity) {
        courseDao.updateCourse(course.copy(updatedAt = TimeUtils.currentTimeMillis()))
    }

    suspend fun deleteCourse(courseId: String) {
        courseDao.deleteCourseById(courseId)
    }

    private fun CourseEntity.toModel(): Course {
        return Course(
            id = id,
            title = title,
            description = description,
            coverPath = coverPath,
            level = level,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}
