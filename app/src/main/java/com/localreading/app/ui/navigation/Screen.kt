package com.localreading.app.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object CourseImport : Screen("course_import")
    data object CourseDetail : Screen("course_detail/{courseId}") {
        fun createRoute(courseId: String) = "course_detail/$courseId"
    }
    data object CourseEdit : Screen("course_edit?courseId={courseId}") {
        fun createRoute(courseId: String? = null) =
            if (courseId != null) "course_edit?courseId=$courseId" else "course_edit"
    }
    data object LessonEdit : Screen("lesson_edit/{courseId}?lessonId={lessonId}") {
        fun createRoute(courseId: String, lessonId: String? = null) =
            if (lessonId != null) "lesson_edit/$courseId?lessonId=$lessonId"
            else "lesson_edit/$courseId"
    }
    data object Player : Screen("player/{courseId}/{lessonId}") {
        fun createRoute(courseId: String, lessonId: String) = "player/$courseId/$lessonId"
    }
    data object LearningRecord : Screen("learning_record")
}
