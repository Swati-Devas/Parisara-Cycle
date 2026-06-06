package com.mindmatrix.parisara_cycle.ui.historyfeed

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.mindmatrix.parisara_cycle.data.db.entities.VideoHistory
import com.mindmatrix.parisara_cycle.data.repository.VideoRepository

// ── History Feed Screen ───────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryFeedScreen(repository: VideoRepository) {
    val videos by repository.getAllVideos().collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("History Feed", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        if (videos.isEmpty()) {
            Box(
                modifier         = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Loading stories…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier            = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding),
                contentPadding      = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(videos) { video ->
                    VideoHistoryCard(video = video)
                }
            }
        }
    }
}

// ── Single Video Card ─────────────────────────────────────────────────────────
@OptIn(UnstableApi::class)
@Composable
fun VideoHistoryCard(video: VideoHistory) {
    val context        = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Create ExoPlayer and set media
    val exoPlayer = remember(video.videoResId) {
        ExoPlayer.Builder(context).build().apply {
            if (video.videoResId != 0) {
                // Build a content URI from the raw resource ID
                val rawUri = android.net.Uri.parse(
                    "android.resource://${context.packageName}/${video.videoResId}"
                )
                setMediaItem(MediaItem.fromUri(rawUri))
                prepare()
                // Do NOT auto-play — user taps play manually
                playWhenReady = false
            }
        }
    }

    // Release player when the composable leaves the composition
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> exoPlayer.pause()
                Lifecycle.Event.ON_RESUME -> { /* keep paused until user taps */ }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            exoPlayer.release()
        }
    }

    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(6.dp),
        shape     = MaterialTheme.shapes.large
    ) {
        Column {
            // ── ExoPlayer view ───────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                if (video.videoResId != 0) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player             = exoPlayer
                                useController      = true
                                layoutParams       = FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Placeholder when no video file is in res/raw yet
                    Column(
                        modifier            = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🎬", style = MaterialTheme.typography.displayMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text  = "Add video to res/raw/\n${videoFileName(video.id)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // ── Text content ─────────────────────────────────────────────────
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text  = video.titleEn,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text     = video.titleKn,
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Divider(
                    modifier  = Modifier.padding(vertical = 10.dp),
                    color     = MaterialTheme.colorScheme.outline,
                    thickness = 0.5.dp
                )

                Text(
                    text  = video.descriptionEn,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text  = video.descriptionKn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text  = "📌 Tap the video player to play full screen",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Returns the expected raw resource file name for a video history entry. */
private fun videoFileName(id: Int): String = when (id) {
    1    -> "video_leather_selection.mp4"
    2    -> "video_perforation.mp4"
    3    -> "video_natural_dyes.mp4"
    else -> "video_$id.mp4"
}
