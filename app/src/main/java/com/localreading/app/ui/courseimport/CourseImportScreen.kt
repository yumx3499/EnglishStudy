package com.localreading.app.ui.courseimport

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.localreading.app.ui.lesson.AssetType
import com.localreading.app.ui.theme.Level1
import com.localreading.app.ui.theme.Level2
import com.localreading.app.ui.theme.Level3
import com.localreading.app.ui.theme.Level4

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseImportScreen(
    onBack: () -> Unit,
    onImported: (String) -> Unit,
    viewModel: CourseImportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeError()
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> -> viewModel.addFiles(AssetType.PDF, uris) }

    val audioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> -> viewModel.addFiles(AssetType.AUDIO, uris) }

    val videoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> -> viewModel.addFiles(AssetType.VIDEO, uris) }

    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> -> viewModel.addFiles(AssetType.IMAGE, uris) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("导入整套资源") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.importCourse(onImported) },
                        enabled = !uiState.isImporting && uiState.previewLessons.isNotEmpty()
                    ) {
                        Text(if (uiState.isImporting) "导入中" else "开始导入")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = uiState.title,
                        onValueChange = viewModel::updateTitle,
                        label = { Text("课程标题") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.description,
                        onValueChange = viewModel::updateDescription,
                        label = { Text("课程说明（可选）") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("难度级别", style = MaterialTheme.typography.titleSmall)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf(1 to Level1, 2 to Level2, 3 to Level3, 4 to Level4).forEach { (level, color) ->
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = uiState.level == level,
                                    onClick = { viewModel.updateLevel(level) }
                                )
                                Text("L$level", color = color)
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("第 1 步：分别选择资源文件", style = MaterialTheme.typography.titleMedium)
                    ImportPickerButton("选择 PDF 文件", Icons.Filled.Description) { pdfLauncher.launch("application/pdf") }
                    ImportPickerButton("选择音频文件", Icons.Filled.Audiotrack) { audioLauncher.launch("audio/*") }
                    ImportPickerButton("选择视频文件", Icons.Filled.VideoFile) { videoLauncher.launch("video/*") }
                    ImportPickerButton("选择图片文件", Icons.Filled.Image) { imageLauncher.launch("image/*") }
                }
            }

            if (uiState.files.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("第 2 步：已选文件", style = MaterialTheme.typography.titleMedium)
                        uiState.files.forEach { file ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(assetIcon(file.assetType), contentDescription = null)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = file.fileName,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    IconButton(onClick = { viewModel.removeFile(file) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "删除")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (uiState.previewLessons.isNotEmpty()) {
                item {
                    Text("第 3 步：按编号自动分组结果", style = MaterialTheme.typography.titleMedium)
                }
                items(uiState.previewLessons) { lesson ->
                    Card {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("${lesson.prefix} · ${lesson.title}", style = MaterialTheme.typography.titleMedium)
                            lesson.files.forEach { file ->
                                Text(
                                    text = "• ${file.fileName} (${assetTypeLabel(file.assetType)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                if (uiState.isImporting) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportPickerButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(icon, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(label)
    }
}

private fun assetIcon(assetType: String): ImageVector {
    return when (assetType) {
        AssetType.PDF -> Icons.Filled.Description
        AssetType.AUDIO -> Icons.Filled.Audiotrack
        AssetType.VIDEO -> Icons.Filled.VideoFile
        AssetType.IMAGE -> Icons.Filled.Image
        else -> Icons.Filled.Description
    }
}

private fun assetTypeLabel(assetType: String): String {
    return when (assetType) {
        AssetType.PDF -> "PDF"
        AssetType.AUDIO -> "音频"
        AssetType.VIDEO -> "视频"
        AssetType.IMAGE -> "图片"
        else -> "资源"
    }
}
