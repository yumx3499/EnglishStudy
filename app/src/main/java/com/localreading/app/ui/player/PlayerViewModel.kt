package com.localreading.app.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.localreading.app.data.local.database.dao.LearningProgressDao
import com.localreading.app.data.local.database.entity.LearningProgressEntity
import com.localreading.app.data.local.repository.LessonRepository
import com.localreading.app.ui.lesson.AssetType
import com.localreading.app.util.Constants
import com.localreading.app.util.TimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val lessonRepository: LessonRepository,
    private val learningProgressDao: LearningProgressDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState

    fun loadLesson(courseId: String, lessonId: String) {
        viewModelScope.launch {
            val lesson = lessonRepository.getLessonById(lessonId) ?: return@launch
            val assets = lessonRepository.getAssetsByLesson(lessonId)
            val progress = learningProgressDao.getProgressByLesson(lessonId)

            _uiState.value = PlayerUiState(
                lessonId = lessonId,
                courseId = courseId,
                title = lesson.title,
                audioPath = assets.firstOrNull { it.assetType == AssetType.AUDIO }?.localPath,
                videoPath = assets.firstOrNull { it.assetType == AssetType.VIDEO }?.localPath,
                pdfPath = assets.firstOrNull { it.assetType == AssetType.PDF }?.localPath,
                duration = lesson.duration,
                images = assets.filter { it.assetType == AssetType.IMAGE }.map { it.localPath },
                lastPosition = progress?.lastPosition ?: 0,
                currentPage = progress?.currentPage ?: 0,
                progress = progress?.progress ?: 0,
                isCompleted = progress?.isCompleted ?: false
            )
        }
    }

    fun updateProgress(position: Long, duration: Long) {
        val progressPercent = if (duration > 0) ((position * 100) / duration).toInt() else 0
        val state = _uiState.value
        _uiState.value = state.copy(currentPosition = position, progress = progressPercent)
    }

    fun persistProgress(position: Long, duration: Long) {
        val progressPercent = if (duration > 0) ((position * 100) / duration).toInt() else 0
        val state = _uiState.value
        _uiState.value = state.copy(currentPosition = position, progress = progressPercent)
        saveProgress(
            position = position,
            progressPercent = progressPercent,
            currentPage = state.currentPage
        )
    }

    fun setCurrentPage(page: Int) {
        _uiState.value = _uiState.value.copy(currentPage = page)
        viewModelScope.launch {
            val state = _uiState.value
            learningProgressDao.insertOrUpdateProgress(
                LearningProgressEntity(
                    lessonId = state.lessonId,
                    progress = state.progress,
                    lastPosition = state.currentPosition,
                    currentPage = page,
                    isCompleted = state.isCompleted,
                    lastPlayAt = TimeUtils.currentTimeMillis()
                )
            )
        }
    }

    private fun saveProgress(position: Long, progressPercent: Int, currentPage: Int) {
        viewModelScope.launch {
            val state = _uiState.value
            val isCompleted = progressPercent >= Constants.COMPLETION_THRESHOLD
            learningProgressDao.insertOrUpdateProgress(
                LearningProgressEntity(
                    lessonId = state.lessonId,
                    progress = progressPercent,
                    lastPosition = position,
                    currentPage = currentPage,
                    isCompleted = isCompleted,
                    lastPlayAt = TimeUtils.currentTimeMillis()
                )
            )
            _uiState.value = state.copy(isCompleted = isCompleted)
        }
    }
}

data class PlayerUiState(
    val lessonId: String = "",
    val courseId: String = "",
    val title: String = "",
    val audioPath: String? = null,
    val videoPath: String? = null,
    val pdfPath: String? = null,
    val duration: Long = 0,
    val images: List<String> = emptyList(),
    val currentPosition: Long = 0,
    val progress: Int = 0,
    val lastPosition: Long = 0,
    val isCompleted: Boolean = false,
    val currentPage: Int = 0
)
