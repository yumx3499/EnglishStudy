package com.localreading.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.localreading.app.data.local.database.dao.AssetDao
import com.localreading.app.data.local.database.dao.CheckInDao
import com.localreading.app.data.local.database.dao.CourseDao
import com.localreading.app.data.local.database.dao.LearningProgressDao
import com.localreading.app.data.local.database.dao.LessonDao
import com.localreading.app.data.local.database.entity.AssetEntity
import com.localreading.app.data.local.database.entity.CheckInEntity
import com.localreading.app.data.local.database.entity.CourseEntity
import com.localreading.app.data.local.database.entity.LearningProgressEntity
import com.localreading.app.data.local.database.entity.LessonEntity
import com.localreading.app.util.Constants

@Database(
    entities = [
        CourseEntity::class,
        LessonEntity::class,
        AssetEntity::class,
        LearningProgressEntity::class,
        CheckInEntity::class
    ],
    version = Constants.DATABASE_VERSION,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun lessonDao(): LessonDao
    abstract fun assetDao(): AssetDao
    abstract fun learningProgressDao(): LearningProgressDao
    abstract fun checkInDao(): CheckInDao
}
