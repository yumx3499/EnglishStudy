package com.localreading.app.ui.course

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.localreading.app.data.local.database.entity.CourseEntity
import com.localreading.app.data.local.repository.CourseRepository
import com.localreading.app.data.local.repository.FileRepository
import com.localreading.app.data.local.repository.LessonRepository
import com.localreading.app.data.model.Course
import com.localreading.app.data.model.Lesson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CourseDetailViewModel @Inject constructor(
    private val courseRepository: CourseRepository,
    private val lessonRepository: LessonRepository,
    private val fileRepository: FileRepository
) : ViewModel() {

    private var _courseId: String = ""

    private val _lessons = MutableStateFlow<List<Lesson>>(emptyList())

    val uiState: StateFlow<CourseDetailUiState> = combine(
        courseRepository.getAllCourses(),
        _lessons
    ) { courses, lessons ->
        val course = courses.find { it.id == _courseId }
        if (course != null) {
            CourseDetailUiState.Success(course, lessons)
        } else {
            CourseDetailUiState.NotFound
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CourseDetailUiState.Loading)

    fun loadCourse(courseId: String) {
        _courseId = courseId
        viewModelScope.launch {
            lessonRepository.getLessonsByCourse(courseId).collect { lessons ->
                _lessons.value = lessons
            }
        }
    }

    fun deleteCourse(courseId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            fileRepository.deleteCourseFiles(courseId)
            courseRepository.deleteCourse(courseId)
            onDeleted()
        }
    }

    fun deleteLesson(courseId: String, lessonId: String) {
        viewModelScope.launch {
            fileRepository.deleteLessonFiles(courseId, lessonId)
            lessonRepository.deleteLesson(lessonId)
        }
    }
}

sealed class CourseDetailUiState {
    data object Loading : CourseDetailUiState()
    data object NotFound : CourseDetailUiState()
    data class Success(val course: Course, val lessons: List<Lesson>) : CourseDetailUiState()
}
