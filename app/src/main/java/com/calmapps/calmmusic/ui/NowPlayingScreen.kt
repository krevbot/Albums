package com.calmapps.calmmusic.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.LibraryAdd
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.progress_indicator.CircularProgressIndicatorMMD
import com.mudita.mmd.components.slider.SliderMMD

enum class RepeatMode {
    OFF,
    QUEUE,
    ONE,
}

data class QueueAlbumUiModel(
    val key: String,
    val title: String,
    val artist: String,
    val trackCount: Int,
    val isCurrentlyPlaying: Boolean,
)

@Composable
fun NowPlayingScreen(
    title: String,
    artist: String,
    album: String? = null,
    albumYear: Int? = null,
    isPlaying: Boolean,
    isLoading: Boolean,
    currentPosition: Long,
    duration: Long,
    repeatMode: RepeatMode,
    isShuffleOn: Boolean,
    onPlayPauseClick: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekBackwardClick: () -> Unit,
    onSeekForwardClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    onAddToPlaylistClick: () -> Unit,
    onBackClick: () -> Unit = {},
    isVideo: Boolean = false,
    player: Player? = null,
    canDownload: Boolean = false,
    isDownloadInProgress: Boolean = false,
    onDownloadClick: () -> Unit = {},
    onCancelDownloadClick: () -> Unit = {},
    canAddToLibrary: Boolean = false,
    onAddToLibraryClick: () -> Unit = {},
    isInLibrary: Boolean = false,
    sourceType: String? = null,
    streamResolverLabel: String? = null,
    canSkipToPreviousAlbum: Boolean = false,
    canSkipToNextAlbum: Boolean = false,
    onPreviousAlbumClick: () -> Unit = {},
    onNextAlbumClick: () -> Unit = {},
    hasLyrics: Boolean = false,
    onLyricsClick: () -> Unit = {},
    queueAlbums: List<QueueAlbumUiModel> = emptyList(),
    onRemoveAlbumFromQueue: (String) -> Unit = {},
) {
    var showQueueDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onBackClick)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            Spacer(Modifier.width(12.dp))
            Text("Now Playing", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 18.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start,
        ) {
            if (isVideo && player != null) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                    factory = { context ->
                        PlayerView(context).apply {
                            useController = false
                            this.player = player
                        }
                    },
                    update = { it.player = player },
                )
                Spacer(Modifier.height(18.dp))
            }

            Text(
                text = title,
                fontSize = if (isVideo) 24.sp else 34.sp,
                fontWeight = FontWeight.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = artist.ifBlank { " " },
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!album.isNullOrBlank() && !isVideo) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = buildString {
                        append(album)
                        albumYear?.takeIf { it > 0 }?.let { append(" ($it)") }
                    },
                    fontSize = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (!isVideo) {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TrackLoveButton(
                        artist = artist,
                        track = title,
                        modifier = Modifier.size(42.dp),
                    )
                    if (hasLyrics) {
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(onClick = onLyricsClick) {
                            Text("Lyrics", fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        if (queueAlbums.isNotEmpty()) {
            Text(
                text = "${queueAlbums.size} albums in queue · View queue",
                modifier = Modifier
                    .align(Alignment.Start)
                    .clickable { showQueueDialog = true }
                    .padding(vertical = 5.dp, horizontal = 2.dp),
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            SliderMMD(
                modifier = Modifier.fillMaxWidth(),
                value = if (duration > 0) currentPosition.toFloat() / duration else 0f,
                onValueChange = { value ->
                    if (duration > 0) {
                        onSeek((value * duration).toLong().coerceIn(0L, duration))
                    }
                },
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(formatDurationMillisNonNull(currentPosition), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(formatDurationMillisNonNull(duration), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ButtonMMD(
                onClick = onSeekBackwardClick,
                modifier = Modifier.size(64.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            ) {
                Icon(
                    Icons.Outlined.SkipPrevious,
                    contentDescription = "Previous song",
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.onSecondary,
                )
            }

            if (isLoading) {
                CircularProgressIndicatorMMD(
                    modifier = Modifier.size(54.dp),
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                IconButton(onClick = onPlayPauseClick, modifier = Modifier.size(68.dp)) {
                    Icon(
                        if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(48.dp),
                    )
                }
            }

            ButtonMMD(
                onClick = onSeekForwardClick,
                modifier = Modifier.size(64.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            ) {
                Icon(
                    Icons.Outlined.SkipNext,
                    contentDescription = "Next song",
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.onSecondary,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onPreviousAlbumClick,
                enabled = canSkipToPreviousAlbum,
                modifier = Modifier.weight(1f),
            ) { Text("Previous album", fontSize = 12.sp, maxLines = 1) }
            OutlinedButton(
                onClick = onNextAlbumClick,
                enabled = canSkipToNextAlbum,
                modifier = Modifier.weight(1f),
            ) { Text("Next album", fontSize = 12.sp, maxLines = 1) }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (canAddToLibrary) {
                IconButton(onClick = onAddToLibraryClick) {
                    Icon(Icons.Outlined.LibraryAdd, contentDescription = "Add to library")
                }
            }
            if (canDownload) {
                if (isDownloadInProgress) {
                    IconButton(onClick = onCancelDownloadClick) {
                        CircularProgressIndicatorMMD(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                } else {
                    IconButton(onClick = onDownloadClick) {
                        Icon(Icons.Outlined.Download, contentDescription = "Download")
                    }
                }
            }
            IconButton(onClick = onAddToPlaylistClick) {
                Icon(Icons.Outlined.PlaylistAdd, contentDescription = "Add to playlist")
            }
            IconButton(onClick = onShuffleClick) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.Shuffle, contentDescription = "Shuffle queue")
                    if (isShuffleOn) ActiveControlDot()
                }
            }
            IconButton(onClick = onRepeatClick) {
                val (icon, description, active) = when (repeatMode) {
                    RepeatMode.OFF -> Triple(Icons.Outlined.Repeat, "Repeat off", false)
                    RepeatMode.QUEUE -> Triple(Icons.Outlined.Repeat, "Repeat queue", true)
                    RepeatMode.ONE -> Triple(Icons.Outlined.RepeatOne, "Repeat current song", true)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(icon, contentDescription = description)
                    if (active) ActiveControlDot()
                }
            }
        }
    }

    if (showQueueDialog) {
        AlertDialog(
            onDismissRequest = { showQueueDialog = false },
            title = { Text("Playback queue · ${queueAlbums.size} albums") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 440.dp)) {
                    items(queueAlbums, key = { it.key }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (item.isCurrentlyPlaying) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.surface,
                                )
                                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    item.title,
                                    fontWeight = if (item.isCurrentlyPlaying) FontWeight.Bold else FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (item.isCurrentlyPlaying) MaterialTheme.colorScheme.onSecondaryContainer
                                    else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    "${item.artist} · ${item.trackCount} tracks",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (item.isCurrentlyPlaying) {
                                    Text(
                                        "NOW PLAYING",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            IconButton(onClick = { onRemoveAlbumFromQueue(item.key) }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Remove ${item.title} from queue")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQueueDialog = false }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun ActiveControlDot() {
    Spacer(Modifier.height(2.dp))
    Box(
        modifier = Modifier
            .size(4.dp)
            .background(MaterialTheme.colorScheme.primary, CircleShape),
    )
}

private fun formatDurationMillisNonNull(millis: Long): String =
    com.calmapps.calmmusic.formatDurationMillis(millis) ?: "0:00"

@Preview(showBackground = true)
@Composable
private fun NowPlayingScreenPreview() {
    NowPlayingScreen(
        title = "Song Title",
        artist = "Artist Name",
        album = "Album Name",
        isPlaying = false,
        isLoading = false,
        currentPosition = 0L,
        duration = 1000L,
        repeatMode = RepeatMode.OFF,
        isShuffleOn = false,
        onPlayPauseClick = {},
        onSeek = {},
        onSeekBackwardClick = {},
        onSeekForwardClick = {},
        onShuffleClick = {},
        onRepeatClick = {},
        onAddToPlaylistClick = {},
    )
}
