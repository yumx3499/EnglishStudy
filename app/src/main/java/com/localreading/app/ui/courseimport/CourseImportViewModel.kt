package com.localreading.app.ui.courseimport

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.localreading.app.data.local.database.entity.AssetEntity
import com.localreading.app.data.local.database.entity.CourseEntity
import com.localreading.app.data.local.repository.CourseRepository
import com.localreading.app.data.local.repository.FileRepository
import com.localreading.app.data.local.repository.LessonRepository
import com.localreading.app.ui.lesson.AssetType
import com.localreading.app.util.FileUtils
import com.localreading.app.util.MediaMetadataUtils
import com.localreading.app.util.TimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CourseImportViewModel @Inject constructor(
    private val courseRepository: CourseRepository,
    private val lessonRepository: LessonRepository,
    private val fileRepository: FileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CourseImportUiState())
    val uiState: StateFlow<CourseImportUiState> = _uiState

    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title) }
    }

    fun updateDescription(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun updateLevel(level: Int) {
        _uiState.update { it.copy(level = level) }
    }

    fun addFiles(assetType: String, uris: List<Uri>) {
        if (uris.isEmpty()) return

        val newFiles = uris.map { uri ->
            PendingImportFile(
                uri = uri,
                fileName = fileRepository.getDisplayName(uri),
                assetType = assetType
            )
        }

        _uiState.update { state ->
            val mergedFiles = (state.files + newFiles).distinctBy { it.assetType + it.fileName }
            val preview = buildPreview(mergedFiles)
            state.copy(
                title = state.title.ifBlank { suggestCourseTitle(preview) },
                files = mergedFiles,
                previewLessons = preview,
                errorMessage = null
            )
        }
    }

    fun removeFile(file: PendingImportFile) {
        _uiState.update { state ->
            val remaining = state.files.filterNot { it.assetType == file.assetType && it.fileName == file.fileName }
            state.copy(files = remaining, previewLessons = buildPreview(remaining))
        }
    }

    fun consumeError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun importCourse(onImported: (String) -> Unit) {
        val state = _uiState.value
        if (state.title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请先填写课程标题。") }
            return
        }
        if (state.previewLessons.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "请先选择要导入的资源文件。") }
            return
        }

        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isImporting = true, errorMessage = null) }

                val courseId = FileUtils.generateId()
                val importedLessons = mutableListOf<ImportedLessonSummary>()
                var firstImagePath: String? = null
                val now = TimeUtils.currentTimeMillis()

                courseRepository.createCourse(
                    title = state.title,
                    description = state.description,
                    level = state.level,
                    courseId = courseId
                )

                state.previewLessons.forEachIndexed { index, lessonPreview ->
                    val lessonId = FileUtils.generateId()
                    val copiedAssets = lessonPreview.files.mapIndexedNotNull { assetIndex, file ->
                        val copiedPath = fileRepository.copyFileToPrivateStorage(
                            uri = file.uri,
                            courseId = courseId,
                            lessonId = lessonId,
                            fileName = file.fileName
                        ) ?: return@mapIndexedNotNull null

                        if (firstImagePath == null && file.assetType == AssetType.IMAGE) {
                            firstImagePath = copiedPath
                        }

                        AssetEntity(
                            id = FileUtils.generateId(),
                            lessonId = lessonId,
                            assetType = file.assetType,
                            fileName = file.fileName,
                            localPath = copiedPath,
                            sortOrder = assetIndex,
                            role = if (file.assetType == AssetType.IMAGE) "page" else "main",
                            pageIndex = if (file.assetType == AssetType.IMAGE) assetIndex else null,
                            createdAt = now
                        )
                    }

                    val audioPath = copiedAssets.firstOrNull { it.assetType == AssetType.AUDIO }?.localPath
                    val videoPath = copiedAssets.firstOrNull { it.assetType == AssetType.VIDEO }?.localPath
                    val duration = MediaMetadataUtils.resolveDurationSeconds(audioPath, videoPath)

                    lessonRepository.createLesson(
                        courseId = courseId,
                        title = lessonPreview.title,
                        sortOrder = index,
                        lessonId = lessonId,
                        duration = duration
                    )
                    lessonRepository.replaceAssets(lessonId, copiedAssets)
                    importedLessons += ImportedLessonSummary(
                        prefix = lessonPreview.prefix,
                        title = lessonPreview.title,
                        assetCount = copiedAssets.size
                    )
                }

                if (firstImagePath != null) {
                    val course = courseRepository.getCourseById(courseId)
                    if (course != null) {
                        courseRepository.updateCourse(
                            CourseEntity(
                                id = course.id,
                                title = course.title,
                                description = course.description,
                                coverPath = firstImagePath,
                                level = course.level,
                                createdAt = course.createdAt,
                                updatedAt = course.updatedAt
                            )
                        )
                    }
                }

                _uiState.update {
                    it.copy(
                        isImporting = false,
                        importedLessons = importedLessons
                    )
                }
                onImported(courseId)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isImporting = false,
                        errorMessage = "导入失败：${e.message ?: "未知错误"}"
                    )
                }
            }
        }
    }

    private fun suggestCourseTitle(previewLessons: List<ImportLessonPreview>): String {
        return when {
            previewLessons.isEmpty() -> ""
            previewLessons.size == 1 -> previewLessons.first().title
            else -> "导入课程 ${TimeUtils.currentTimeMillis()}"
        }
    }

    private fun buildPreview(files: List<PendingImportFile>): List<ImportLessonPreview> {
        return files
            .groupBy { extractPrefix(it.fileName) }
            .toSortedMap()
            .map { (prefix, groupedFiles) ->
                ImportLessonPreview(
                    prefix = prefix,
                    title = deriveLessonTitle(prefix, groupedFiles),
                    files = groupedFiles.sortedWith(compareBy<PendingImportFile> { assetSortKey(it.assetType) }.thenBy { it.fileName })
                )
            }
    }

    private fun deriveLessonTitle(prefix: String, files: List<PendingImportFile>): String {
        val preferred = files.minByOrNull { assetSortKey(it.assetType) }?.fileName.orEmpty()
        val withoutExtension = FileUtils.stripExtension(preferred)
        val trimmed = withoutExtension
            .removePrefix(prefix)
            .trimStart('-', '_', ' ', '.')
            .ifBlank { "Lesson $prefix" }
        return trimmed.replace('_', ' ')
    }

    private fun assetSortKey(assetType: String): Int {
        return when (assetType) {
            AssetType.PDF -> 0
            AssetType.AUDIO -> 1
            AssetType.VIDEO -> 2
            AssetType.IMAGE -> 3
            else -> 4
        }
    }

    private fun extractPrefix(fileName: String): String {
        val baseName = FileUtils.stripExtension(fileName)
        val prefix = buildString {
            for (char in baseName) {
                if (char.isLetterOrDigit()) append(char) else break
            }
        }
        return prefix.ifBlank { baseName }
    }
}

data class CourseImportUiState(
    val title: String = "",
    val description: String = "",
    val level: Int = 1,
    val files: List<PendingImportFile> = emptyList(),
    val previewLessons: List<ImportLessonPreview> = emptyList(),
    val importedLessons: List<ImportedLessonSummary> = emptyList(),
    val isImporting: Boolean = false,
    val errorMessage: String? = null
)

data class PendingImportFile(
    val uri: Uri,
    val fileName: String,
    val assetType: String
)

data class ImportLessonPreview(
    val prefix: String,
    val title: String,
    val files: List<PendingImportFile>
)

data class ImportedLessonSummary(
    val prefix: String,
    val title: String,
    val assetCount: Int
)
