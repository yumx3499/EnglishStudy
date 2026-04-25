package com.localreading.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.localreading.app.data.local.repository.CourseRepository
import com.localreading.app.data.local.repository.FileRepository
import com.localreading.app.data.model.Course
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val courseRepository: CourseRepository,
    private val fileRepository: FileRepository
) : ViewModel() {

    val courses: StateFlow<List<Course>> = courseRepository.getAllCourses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteCourse(courseId: String) {
        viewModelScope.launch {
            fileRepository.deleteCourseFiles(courseId)
            courseRepository.deleteCourse(courseId)
        }
    }
}
