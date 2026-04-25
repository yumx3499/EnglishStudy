package com.localreading.app.ui.course

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.localreading.app.data.local.database.entity.CourseEntity
import com.localreading.app.data.local.repository.CourseRepository
import com.localreading.app.data.local.repository.FileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CourseEditViewModel @Inject constructor(
    private val courseRepository: CourseRepository,
    private val fileRepository: FileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CourseEditUiState())
    val uiState: StateFlow<CourseEditUiState> = _uiState

    fun loadCourse(courseId: String) {
        viewModelScope.launch {
            val course = courseRepository.getCourseById(courseId)
            if (course != null) {
                _uiState.value = CourseEditUiState(
                    courseId = course.id,
                    title = course.title,
                    description = course.description,
                    coverPath = course.coverPath,
                    level = course.level,
                    isEditing = true
                )
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(description = description)
    }

    fun updateLevel(level: Int) {
        _uiState.value = _uiState.value.copy(level = level)
    }

    fun updateCover(uri: Uri?) {
        viewModelScope.launch {
            if (uri != null) {
                val id = _uiState.value.courseId ?: com.localreading.app.util.FileUtils.generateId()
                val path = fileRepository.copyCoverToPrivateStorage(uri, id)
                _uiState.value = _uiState.value.copy(coverPath = path)
            }
        }
    }

    fun saveCourse(onSaved: () -> Unit) {
        val state = _uiState.value
        if (state.title.isBlank()) return

        viewModelScope.launch {
            if (state.isEditing && state.courseId != null) {
                val existing = courseRepository.getCourseById(state.courseId)
                if (existing != null) {
                    courseRepository.updateCourse(
                        CourseEntity(
                            id = state.courseId,
                            title = state.title,
                            description = state.description,
                            coverPath = state.coverPath,
                            level = state.level,
                            createdAt = existing.createdAt,
                            updatedAt = com.localreading.app.util.TimeUtils.currentTimeMillis()
                        )
                    )
                }
            } else {
                courseRepository.createCourse(
                    title = state.title,
                    description = state.description,
                    coverPath = state.coverPath,
                    level = state.level
                )
            }
            onSaved()
        }
    }
}

data class CourseEditUiState(
    val courseId: String? = null,
    val title: String = "",
    val description: String = "",
    val coverPath: String? = null,
    val level: Int = 1,
    val isEditing: Boolean = false
)
