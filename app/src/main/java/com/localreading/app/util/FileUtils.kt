package com.localreading.app.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object FileUtils {

    fun copyUriToPrivateStorage(
        context: Context,
        uri: Uri,
        destDir: String,
        fileName: String? = null
    ): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val outputDir = File(context.filesDir, destDir)
            if (!outputDir.exists()) {
                outputDir.mkdirs()
            }

            val actualFileName = fileName ?: "${UUID.randomUUID()}_${getFileName(context, uri)}"
            val outputFile = File(outputDir, actualFileName)

            inputStream?.use { input ->
                FileOutputStream(outputFile).use { output ->
                    input.copyTo(output)
                }
            }

            outputFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getFileName(context: Context, uri: Uri): String {
        var name = "file"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }

    fun stripExtension(fileName: String): String {
        val lastDot = fileName.lastIndexOf('.')
        return if (lastDot > 0) fileName.substring(0, lastDot) else fileName
    }

    fun deleteFile(path: String): Boolean {
        return try {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            } else {
                true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun deleteDir(path: String): Boolean {
        return try {
            val dir = File(path)
            if (dir.exists() && dir.isDirectory) {
                dir.deleteRecursively()
            } else {
                true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun getFileSize(path: String): String {
        val file = File(path)
        if (!file.exists()) return "0 B"

        val size = file.length()
        return when {
            size < 1024 -> "$size B"
            size < 1024 * 1024 -> String.format("%.1f KB", size / 1024.0)
            size < 1024 * 1024 * 1024 -> String.format("%.1f MB", size / (1024.0 * 1024))
            else -> String.format("%.1f GB", size / (1024.0 * 1024 * 1024))
        }
    }

    fun generateId(): String = UUID.randomUUID().toString()

    fun getCourseDir(context: Context, courseId: String): File {
        return File(context.filesDir, "${Constants.COURSES_DIR}/$courseId")
    }

    fun getLessonDir(context: Context, courseId: String, lessonId: String): File {
        return File(context.filesDir, "${Constants.COURSES_DIR}/$courseId/$lessonId")
    }
}
