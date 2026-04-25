package com.localreading.app.ui.course

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayLesson
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.localreading.app.data.model.Lesson
import com.localreading.app.ui.components.ConfirmDialog
import com.localreading.app.ui.components.LoadingIndicator
import com.localreading.app.ui.theme.Level1
import com.localreading.app.ui.theme.Level2
import com.localreading.app.ui.theme.Level3
import com.localreading.app.ui.theme.Level4
import com.localreading.app.util.TimeUtils
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailScreen(
    courseId: String,
    onBack: () -> Unit,
    onEditCourse: (String) -> Unit,
    onAddLesson: (String) -> Unit,
    onLessonClick: (String, String) -> Unit,
    onEditLesson: (String, String) -> Unit,
    viewModel: CourseDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(courseId) {
        viewModel.loadCourse(courseId)
    }

    val uiState by viewModel.uiState.collectAsState()
    var showDeleteCourseDialog by remember { mutableStateOf(false) }
    var showDeleteLessonDialog by remember { mutableStateOf<String?>(null) }

    when (val state = uiState) {
        is CourseDetailUiState.Loading -> LoadingIndicator()
        is CourseDetailUiState.NotFound -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("课程不存在", style = MaterialTheme.typography.bodyLarge)
            }
        }

        is CourseDetailUiState.Success -> {
            val course = state.course
            val lessons = state.lessons

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(course.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                            }
                        },
                        actions = {
                            IconButton(onClick = { onEditCourse(course.id) }) {
                                Icon(Icons.Filled.Edit, contentDescription = "编辑课程")
                            }
                            IconButton(onClick = { showDeleteCourseDialog = true }) {
                                Icon(Icons.Filled.Delete, contentDescription = "删除课程")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            ) { paddingValues ->
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = paddingValues.calculateTopPadding(),
                        bottom = paddingValues.calculateBottomPadding() + 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column {
                                if (course.coverPath != null && File(course.coverPath).exists()) {
                                    AsyncImage(
                                        model = File(course.coverPath),
                                        contentDescription = course.title,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = course.title,
                                        style = MaterialTheme.typography.headlineMedium
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val levelColor = when (course.level) {
                                        1 -> Level1
                                        2 -> Level2
                                        3 -> Level3
                                        else -> Level4
                                    }
                                    Text(
                                        text = "难度：Level ${course.level}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = levelColor
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "共 ${lessons.size} 课时",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                    if (course.description.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = course.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = { onAddLesson(courseId) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Text("添加课时", modifier = Modifier.padding(start = 8.dp))
                        }
                    }

                    items(lessons, key = { it.id }) { lesson ->
                        LessonItem(
                            lesson = lesson,
                            onClick = { onLessonClick(courseId, lesson.id) },
                            onLongClick = { showDeleteLessonDialog = lesson.id }
                        )
                    }
                }
            }

            if (showDeleteCourseDialog) {
                ConfirmDialog(
                    title = "删除课程",
                    message = "确定要删除《${course.title}》吗？课程下的课时和资源也会一起删除。",
                    onConfirm = {
                        viewModel.deleteCourse(courseId, onBack)
                        showDeleteCourseDialog = false
                    },
                    onDismiss = { showDeleteCourseDialog = false }
                )
            }

            showDeleteLessonDialog?.let { lessonId ->
                val lesson = lessons.find { it.id == lessonId }
                ConfirmDialog(
                    title = "删除课时",
                    message = "确定要删除《${lesson?.title ?: ""}》吗？",
                    onConfirm = {
                        viewModel.deleteLesson(courseId, lessonId)
                        showDeleteLessonDialog = null
                    },
                    onDismiss = { showDeleteLessonDialog = null }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LessonItem(
    lesson: Lesson,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (lesson.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.PlayLesson,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = if (lesson.isCompleted) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (lesson.duration > 0) {
                        Text(
                            text = TimeUtils.formatDuration(lesson.duration),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    val statusText = when {
                        lesson.isCompleted -> "已完成"
                        lesson.progress > 0 -> "进度 ${lesson.progress}%"
                        else -> "未开始"
                    }
                    val statusColor = when {
                        lesson.isCompleted -> MaterialTheme.colorScheme.primary
                        lesson.progress > 0 -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                if (lesson.progress > 0 && !lesson.isCompleted) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = lesson.progress / 100f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    )
                }
            }
        }
    }
}
