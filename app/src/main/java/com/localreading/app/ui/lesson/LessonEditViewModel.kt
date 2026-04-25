package com.localreading.app.ui.lesson

import android.net.Uri
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.localreading.app.data.local.database.entity.AssetEntity
import com.localreading.app.data.local.database.entity.LessonEntity
import com.localreading.app.data.local.repository.FileRepository
import com.localreading.app.data.local.repository.LessonRepository
import com.localreading.app.util.FileUtils
import com.localreading.app.util.MediaMetadataUtils
import com.localreading.app.util.TimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LessonEditViewModel @Inject constructor(
    private val lessonRepository: LessonRepository,
    private val fileRepository: FileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LessonEditUiState())
    val uiState: StateFlow<LessonEditUiState> = _uiState

    fun initialize(courseId: String, lessonId: String?) {
        val currentState = _uiState.value
        if (currentState.courseId == courseId && currentState.lessonId == lessonId) return

        if (lessonId == null) {
            _uiState.value = LessonEditUiState(
                lessonId = FileUtils.generateId(),
                courseId = courseId
            )
            return
        }

        viewModelScope.launch {
            val lesson = lessonRepository.getLessonById(lessonId) ?: return@launch
            val assets = lessonRepository.getAssetsByLesson(lessonId)
            _uiState.value = LessonEditUiState(
                lessonId = lessonId,
                courseId = courseId,
                title = lesson.title,
                audioPath = assets.firstOrNull { it.assetType == AssetType.AUDIO }?.localPath,
                videoPath = assets.firstOrNull { it.assetType == AssetType.VIDEO }?.localPath,
                pdfPath = assets.firstOrNull { it.assetType == AssetType.PDF }?.localPath,
                images = assets.filter { it.assetType == AssetType.IMAGE }.map { it.localPath },
                sortOrder = lesson.sortOrder,
                isEditing = true
            )
        }
    }

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun setAudio(uri: Uri) = copySingleAsset(uri) { path, lessonId ->
        _uiState.value = _uiState.value.copy(audioPath = path, lessonId = lessonId, errorMessage = null)
    }

    fun setVideo(uri: Uri) = copySingleAsset(uri) { path, lessonId ->
        _uiState.value = _uiState.value.copy(videoPath = path, lessonId = lessonId, errorMessage = null)
    }

    fun setPdf(uri: Uri) = copySingleAsset(uri) { path, lessonId ->
        _uiState.value = _uiState.value.copy(pdfPath = path, lessonId = lessonId, errorMessage = null)
    }

    private fun copySingleAsset(uri: Uri, onCopied: (String?, String) -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value
            val lessonId = state.lessonId ?: FileUtils.generateId()
            val path = fileRepository.copyFileToPrivateStorage(uri, state.courseId, lessonId)
            onCopied(path, lessonId)
        }
    }

    fun addImages(uris: List<Uri>) {
        viewModelScope.launch {
            val state = _uiState.value
            val lessonId = state.lessonId ?: FileUtils.generateId()
            val newPaths = uris.mapNotNull { uri ->
                fileRepository.copyFileToPrivateStorage(uri, state.courseId, lessonId)
            }
            _uiState.value = state.copy(
                lessonId = lessonId,
                images = state.images + newPaths,
                errorMessage = null
            )
        }
    }

    fun removeImage(index: Int) {
        val currentImages = _uiState.value.images.toMutableList()
        if (index !in currentImages.indices) return

        val removedPath = currentImages.removeAt(index)
        viewModelScope.launch {
            fileRepository.deleteFile(removedPath)
        }
        _uiState.value = _uiState.value.copy(images = currentImages)
    }

    fun removeAudio() = removeFile(_uiState.value.audioPath) {
        _uiState.value = _uiState.value.copy(audioPath = null)
    }

    fun removeVideo() = removeFile(_uiState.value.videoPath) {
        _uiState.value = _uiState.value.copy(videoPath = null)
    }

    fun removePdf() = removeFile(_uiState.value.pdfPath) {
        _uiState.value = _uiState.value.copy(pdfPath = null)
    }

    private fun removeFile(path: String?, updateState: () -> Unit) {
        updateState()
        if (path != null) {
            viewModelScope.launch {
                fileRepository.deleteFile(path)
            }
        }
    }

    fun consumeError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun saveLesson(onSaved: () -> Unit) {
        val state = _uiState.value
        if (state.title.isBlank()) return
        if (state.courseId.isBlank()) {
            _uiState.value = state.copy(errorMessage = "课程信息未初始化，无法保存课时。")
            return
        }

        viewModelScope.launch {
            try {
                val lessonId = state.lessonId ?: FileUtils.generateId()
                val duration = MediaMetadataUtils.resolveDurationSeconds(
                    audioPath = state.audioPath,
                    videoPath = state.videoPath
                )
                if (state.isEditing) {
                    val existing = lessonRepository.getLessonById(lessonId)
                    if (existing != null) {
                        lessonRepository.updateLesson(
                            LessonEntity(
                                id = existing.id,
                                courseId = state.courseId,
                                title = state.title,
                                sortOrder = state.sortOrder,
                                duration = duration,
                                createdAt = existing.createdAt
                            )
                        )
                    }
                } else {
                    lessonRepository.createLesson(
                        courseId = state.courseId,
                        title = state.title,
                        sortOrder = state.sortOrder,
                        lessonId = lessonId,
                        duration = duration
                    )
                }

                lessonRepository.replaceAssets(
                    lessonId = lessonId,
                    assets = buildAssets(
                        lessonId = lessonId,
                        audioPath = state.audioPath,
                        videoPath = state.videoPath,
                        pdfPath = state.pdfPath,
                        images = state.images
                    )
                )

                onSaved()
            } catch (e: Exception) {
                Log.e("LessonEditVM", "保存课时失败", e)
                _uiState.value = state.copy(errorMessage = "保存失败：${e.message ?: "未知错误"}")
            }
        }
    }

    private fun buildAssets(
        lessonId: String,
        audioPath: String?,
        videoPath: String?,
        pdfPath: String?,
        images: List<String>
    ): List<AssetEntity> {
        val now = TimeUtils.currentTimeMillis()
        val assets = mutableListOf<AssetEntity>()
        var order = 0

        fun addAsset(path: String, type: String, role: String = "main", pageIndex: Int? = null) {
            assets += AssetEntity(
                id = FileUtils.generateId(),
                lessonId = lessonId,
                assetType = type,
                fileName = path.substringAfterLast("/"),
                mimeType = MimeTypeMap.getSingleton()
                    .getMimeTypeFromExtension(path.substringAfterLast('.', "").lowercase()),
                localPath = path,
                sortOrder = order++,
                role = role,
                pageIndex = pageIndex,
                createdAt = now
            )
        }

        audioPath?.let { addAsset(it, AssetType.AUDIO) }
        videoPath?.let { addAsset(it, AssetType.VIDEO) }
        pdfPath?.let { addAsset(it, AssetType.PDF) }
        images.forEachIndexed { index, path -> addAsset(path, AssetType.IMAGE, role = "page", pageIndex = index) }
        return assets
    }
}

data class LessonEditUiState(
    val lessonId: String? = null,
    val courseId: String = "",
    val title: String = "",
    val audioPath: String? = null,
    val videoPath: String? = null,
    val pdfPath: String? = null,
    val images: List<String> = emptyList(),
    val sortOrder: Int = 0,
    val isEditing: Boolean = false,
    val errorMessage: String? = null
)

object AssetType {
    const val AUDIO = "audio"
    const val VIDEO = "video"
    const val PDF = "pdf"
    const val IMAGE = "image"
}
