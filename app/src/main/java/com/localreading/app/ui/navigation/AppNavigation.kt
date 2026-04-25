package com.localreading.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.localreading.app.ui.course.CourseDetailScreen
import com.localreading.app.ui.course.CourseEditScreen
import com.localreading.app.ui.courseimport.CourseImportScreen
import com.localreading.app.ui.home.HomeScreen
import com.localreading.app.ui.lesson.LessonEditScreen
import com.localreading.app.ui.player.PlayerScreen
import com.localreading.app.ui.record.LearningRecordScreen

data class BottomNavItem(
    val label: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val bottomNavItems = listOf(
        BottomNavItem("首页", Screen.Home.route, Icons.Filled.Home, Icons.Outlined.Home),
        BottomNavItem("学习记录", Screen.LearningRecord.route, Icons.Filled.ListAlt, Icons.Outlined.ListAlt)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = bottomNavItems.any { it.route == currentDestination?.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (currentDestination?.hierarchy?.any { it.route == item.route } == true) {
                                        item.selectedIcon
                                    } else {
                                        item.unselectedIcon
                                    },
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onCourseClick = { courseId ->
                        navController.navigate(Screen.CourseDetail.createRoute(courseId))
                    },
                    onAddCourse = {
                        navController.navigate(Screen.CourseEdit.createRoute())
                    },
                    onImportCourse = {
                        navController.navigate(Screen.CourseImport.route)
                    }
                )
            }

            composable(Screen.CourseImport.route) {
                CourseImportScreen(
                    onBack = { navController.popBackStack() },
                    onImported = { courseId ->
                        navController.navigate(Screen.CourseDetail.createRoute(courseId)) {
                            popUpTo(Screen.CourseImport.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Screen.CourseDetail.route,
                arguments = listOf(navArgument("courseId") { type = NavType.StringType })
            ) { backStackEntry ->
                val courseId = backStackEntry.arguments?.getString("courseId") ?: return@composable
                CourseDetailScreen(
                    courseId = courseId,
                    onBack = { navController.popBackStack() },
                    onEditCourse = { id -> navController.navigate(Screen.CourseEdit.createRoute(id)) },
                    onAddLesson = { cId -> navController.navigate(Screen.LessonEdit.createRoute(cId)) },
                    onLessonClick = { cId, lId -> navController.navigate(Screen.Player.createRoute(cId, lId)) },
                    onEditLesson = { cId, lId -> navController.navigate(Screen.LessonEdit.createRoute(cId, lId)) }
                )
            }

            composable(
                route = Screen.CourseEdit.route,
                arguments = listOf(
                    navArgument("courseId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val courseId = backStackEntry.arguments?.getString("courseId")
                CourseEditScreen(
                    courseId = courseId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.LessonEdit.route,
                arguments = listOf(
                    navArgument("courseId") { type = NavType.StringType },
                    navArgument("lessonId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val courseId = backStackEntry.arguments?.getString("courseId") ?: return@composable
                val lessonId = backStackEntry.arguments?.getString("lessonId")
                LessonEditScreen(
                    courseId = courseId,
                    lessonId = lessonId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.Player.route,
                arguments = listOf(
                    navArgument("courseId") { type = NavType.StringType },
                    navArgument("lessonId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val courseId = backStackEntry.arguments?.getString("courseId") ?: return@composable
                val lessonId = backStackEntry.arguments?.getString("lessonId") ?: return@composable
                PlayerScreen(
                    courseId = courseId,
                    lessonId = lessonId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.LearningRecord.route) {
                LearningRecordScreen()
            }
        }
    }
}
