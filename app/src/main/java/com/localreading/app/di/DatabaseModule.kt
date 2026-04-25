package com.localreading.app.di

import android.content.Context
import androidx.room.Room
import com.localreading.app.data.local.database.AppDatabase
import com.localreading.app.data.local.database.dao.AssetDao
import com.localreading.app.data.local.database.dao.CheckInDao
import com.localreading.app.data.local.database.dao.CourseDao
import com.localreading.app.data.local.database.dao.LearningProgressDao
import com.localreading.app.data.local.database.dao.LessonDao
import com.localreading.app.util.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            Constants.DATABASE_NAME
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideCourseDao(database: AppDatabase): CourseDao = database.courseDao()

    @Provides
    fun provideLessonDao(database: AppDatabase): LessonDao = database.lessonDao()

    @Provides
    fun provideAssetDao(database: AppDatabase): AssetDao = database.assetDao()

    @Provides
    fun provideLearningProgressDao(database: AppDatabase): LearningProgressDao = database.learningProgressDao()

    @Provides
    fun provideCheckInDao(database: AppDatabase): CheckInDao = database.checkInDao()
}
