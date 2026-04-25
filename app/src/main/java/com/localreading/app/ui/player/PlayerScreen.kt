package com.localreading.app.ui.player

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.localreading.app.util.TimeUtils
import kotlinx.coroutines.delay
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun PlayerScreen(
    courseId: String,
    lessonId: String,
    onBack: () -> Unit,
    viewModel: PlayerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val mediaPath = uiState.videoPath?.takeIf { File(it).exists() }
        ?: uiState.audioPath?.takeIf { File(it).exists() }
    val pdfPath = uiState.pdfPath?.takeIf { File(it).exists() }
    val player = remember(mediaPath) {
        mediaPath?.let { resolvedMediaPath ->
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(File(resolvedMediaPath).toUri()))
                prepare()
            }
        }
    }

    var isPlaying by remember { mutableStateOf(false) }
    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var currentPosition by remember { mutableLongStateOf(0L) }

    LaunchedEffect(courseId, lessonId) {
        viewModel.loadLesson(courseId, lessonId)
    }

    DisposableEffect(player) {
        if (player == null) {
            onDispose { }
        } else {
            val listener = object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }
            }
            player.addListener(listener)
            val resumePosition = uiState.lastPosition
            if (resumePosition > 0L) {
                player.seekTo(resumePosition)
                currentPosition = resumePosition
                sliderPosition = resumePosition.toFloat()
            }
            onDispose {
                viewModel.persistProgress(player.currentPosition, player.duration.coerceAtLeast(0L))
                player.removeListener(listener)
                player.release()
            }
        }
    }

    LaunchedEffect(player, uiState.lastPosition) {
        if (player != null && uiState.lastPosition > 0L) {
            player.seekTo(uiState.lastPosition)
            currentPosition = uiState.lastPosition
            sliderPosition = uiState.lastPosition.toFloat()
        }
    }

    LaunchedEffect(player) {
        while (player != null) {
            val position = player.currentPosition.coerceAtLeast(0L)
            currentPosition = position
            sliderPosition = position.toFloat()
            if (player.duration > 0L) {
                viewModel.updateProgress(position, player.duration)
            }
            delay(500)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.images.isNotEmpty() -> {
                    val pagerState = rememberPagerState(
                        initialPage = uiState.currentPage.coerceAtLeast(0).coerceAtMost((uiState.images.size - 1).coerceAtLeast(0)),
                        pageCount = { uiState.images.size }
                    )

                    LaunchedEffect(pagerState.currentPage) {
                        viewModel.setCurrentPage(pagerState.currentPage)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            AsyncImage(
                                model = File(uiState.images[page]),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }

                        Text(
                            text = "${pagerState.currentPage + 1} / ${uiState.images.size}",
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                pdfPath != null -> {
                    PdfViewer(
                        pdfPath = pdfPath,
                        initialPage = uiState.currentPage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        onPageChanged = viewModel::setCurrentPage
                    )
                }

                uiState.videoPath != null && player != null -> {
                    AndroidView(
                        factory = { viewContext ->
                            PlayerView(viewContext).apply {
                                useController = false
                                this.player = player
                            }
                        },
                        update = { it.player = player },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }

                uiState.videoPath != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Video playback is not wired in yet for this lesson.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No book content available for this lesson.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }
                }
            }

            if (player != null) {
                val totalDuration = player.duration.takeIf { it > 0L } ?: (uiState.duration * 1000)
                AudioControls(
                    isPlaying = isPlaying,
                    sliderPosition = sliderPosition,
                    currentPosition = currentPosition,
                    totalDuration = totalDuration.coerceAtLeast(1L),
                    progress = uiState.progress,
                    onSeekChanged = { sliderPosition = it },
                    onSeekFinished = {
                        player.seekTo(sliderPosition.toLong())
                        viewModel.persistProgress(sliderPosition.toLong(), totalDuration)
                    },
                    onTogglePlayback = {
                        if (player.isPlaying) player.pause() else player.play()
                    },
                    onSeekBackward = {
                        val target = (player.currentPosition - 10_000L).coerceAtLeast(0L)
                        player.seekTo(target)
                        viewModel.persistProgress(target, totalDuration)
                    },
                    onSeekForward = {
                        val target = (player.currentPosition + 10_000L).coerceAtMost(totalDuration)
                        player.seekTo(target)
                        viewModel.persistProgress(target, totalDuration)
                    }
                )
            } else if (uiState.audioPath != null || uiState.videoPath != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Media file is missing from local storage.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun AudioControls(
    isPlaying: Boolean,
    sliderPosition: Float,
    currentPosition: Long,
    totalDuration: Long,
    progress: Int,
    onSeekChanged: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    onTogglePlayback: () -> Unit,
    onSeekBackward: () -> Unit,
    onSeekForward: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Slider(
            value = sliderPosition.coerceIn(0f, totalDuration.toFloat()),
            onValueChange = onSeekChanged,
            onValueChangeFinished = onSeekFinished,
            valueRange = 0f..totalDuration.toFloat(),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = TimeUtils.formatMillis(currentPosition),
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = TimeUtils.formatMillis(totalDuration),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            IconButton(onClick = onSeekBackward) {
                Icon(
                    Icons.Filled.SkipPrevious,
                    contentDescription = "Back 10 seconds",
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.width(24.dp))
            IconButton(onClick = onTogglePlayback) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    modifier = Modifier.size(48.dp)
                )
            }
            Spacer(modifier = Modifier.width(24.dp))
            IconButton(onClick = onSeekForward) {
                Icon(
                    Icons.Filled.SkipNext,
                    contentDescription = "Forward 10 seconds",
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        if (progress > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    progress = progress / 100f,
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$progress%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun PdfViewer(
    pdfPath: String,
    initialPage: Int,
    modifier: Modifier = Modifier,
    onPageChanged: (Int) -> Unit
) {
    val renderer = rememberPdfRenderer(pdfPath)
    val pageCount = renderer?.pageCount ?: 0
    var currentPage by remember(pdfPath) { mutableIntStateOf(0) }

    LaunchedEffect(pageCount, initialPage) {
        if (pageCount > 0) {
            currentPage = initialPage.coerceIn(0, pageCount - 1)
            onPageChanged(currentPage)
        }
    }

    val bitmap by produceState<Bitmap?>(initialValue = null, renderer, currentPage) {
        value = renderer?.renderPage(currentPage)
    }

    Column(modifier = modifier.padding(16.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            when {
                bitmap != null -> Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = "PDF page ${currentPage + 1}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )

                pageCount > 0 -> Text("Rendering page...")

                else -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Description,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Unable to open this PDF.")
                    }
                }
            }
        }

        if (pageCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        currentPage = (currentPage - 1).coerceAtLeast(0)
                        onPageChanged(currentPage)
                    },
                    enabled = currentPage > 0
                ) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous page")
                }
                Text(
                    text = "Page ${currentPage + 1} / $pageCount",
                    style = MaterialTheme.typography.bodyMedium
                )
                IconButton(
                    onClick = {
                        currentPage = (currentPage + 1).coerceAtMost(pageCount - 1)
                        onPageChanged(currentPage)
                    },
                    enabled = currentPage < pageCount - 1
                ) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Next page")
                }
            }
        }
    }
}

@Composable
private fun rememberPdfRenderer(pdfPath: String): PdfRenderer? {
    val renderer = remember(pdfPath) {
        runCatching {
            val descriptor = ParcelFileDescriptor.open(File(pdfPath), ParcelFileDescriptor.MODE_READ_ONLY)
            PdfRenderer(descriptor)
        }.getOrNull()
    }

    DisposableEffect(renderer) {
        onDispose {
            renderer?.close()
        }
    }

    return renderer
}

private fun PdfRenderer.renderPage(pageIndex: Int): Bitmap {
    openPage(pageIndex).use { page ->
        val bitmap = Bitmap.createBitmap(
            (page.width * 2).coerceAtLeast(1),
            (page.height * 2).coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        bitmap.eraseColor(android.graphics.Color.WHITE)
        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        return bitmap
    }
}
