package com.localreading.app.data.local.repository

import android.content.Context
import android.net.Uri
import com.localreading.app.util.FileUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun copyFileToPrivateStorage(uri: Uri, courseId: String, lessonId: String): String? {
        val destDir = "${FileUtils.getCourseDir(context, courseId).path}/${lessonId}"
        return FileUtils.copyUriToPrivateStorage(context, uri, destDir)
    }

    fun copyFileToPrivateStorage(
        uri: Uri,
        courseId: String,
        lessonId: String,
        fileName: String
    ): String? {
        val destDir = "${FileUtils.getCourseDir(context, courseId).path}/${lessonId}"
        return FileUtils.copyUriToPrivateStorage(context, uri, destDir, fileName)
    }

    fun copyCoverToPrivateStorage(uri: Uri, courseId: String): String? {
        val destDir = "${FileUtils.getCourseDir(context, courseId).path}/cover"
        return FileUtils.copyUriToPrivateStorage(context, uri, destDir)
    }

    fun deleteCourseFiles(courseId: String): Boolean {
        val courseDir = FileUtils.getCourseDir(context, courseId)
        return FileUtils.deleteDir(courseDir.path)
    }

    fun deleteLessonFiles(courseId: String, lessonId: String): Boolean {
        val lessonDir = FileUtils.getLessonDir(context, courseId, lessonId)
        return FileUtils.deleteDir(lessonDir.path)
    }

    fun deleteFile(path: String): Boolean {
        return FileUtils.deleteFile(path)
    }

    fun getFileSize(path: String): String {
        return FileUtils.getFileSize(path)
    }

    fun getDisplayName(uri: Uri): String {
        return FileUtils.getFileName(context, uri)
    }
}
