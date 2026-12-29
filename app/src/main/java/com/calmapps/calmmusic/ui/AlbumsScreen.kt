package com.calmapps.calmmusic.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.mudita.mmd.components.buttons.FloatingActionButtonMMD
import com.mudita.mmd.components.divider.HorizontalDividerMMD
import com.mudita.mmd.components.lazy.LazyColumnMMD
import com.mudita.mmd.components.text.TextMMD
import android.text.format.DateUtils

@Composable
fun ShuffleActionButtons(
    onShuffleClick: () -> Unit,
    onLeastRecentlyPlayedClick: (() -> Unit)? = null,
    shuffleDescription: String = "Shuffle albums",
    leastRecentlyPlayedDescription: String = "Shuffle albums by least recently played",
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        FloatingActionButtonMMD(onClick = onShuffleClick) {
            Icon(Icons.Outlined.Shuffle, contentDescription = shuffleDescription)
        }
        if (onLeastRecentlyPlayedClick != null) {
            FloatingActionButtonMMD(onClick = onLeastRecentlyPlayedClick) {
                Icon(Icons.Outlined.AccessTime, contentDescription = leastRecentlyPlayedDescription)
            }
        }
    }
}

enum class AlbumSortMode(val label: String) {
    TITLE("Album title"),
    ARTIST("Artist"),
    RECENTLY_PLAYED("Recently played"),
    LEAST_RECENTLY_PLAYED("Least recently played"),
    RELEASE_YEAR("Release year (newest first)"),
}

/** UI model for displaying albums in the library. */
data class AlbumUiModel(
    val id: String,
    val title: String,
    val artist: String?,
    val sourceType: String,
    /** Optional release year for display when available. */
    val releaseYear: Int? = null,
    /** Millisecond timestamp persisted separately from the scanned album row. */
    val lastPlayedAtMillis: Long? = null,
)

@Composable
fun AlbumsScreen(
    isAuthenticated: Boolean,
    albums: List<AlbumUiModel>,
    isLoading: Boolean,
    errorMessage: String?,
    isSyncInProgress: Boolean,
    hasAnySongs: Boolean,
    onOpenStreamingSettingsClick: () -> Unit,
    onOpenLocalSettingsClick: () -> Unit,
    onAlbumClick: (AlbumUiModel) -> Unit = {},
    onAlbumLongClick: (AlbumUiModel) -> Unit = {},
    onEnqueueAlbum: (AlbumUiModel, Boolean) -> Unit = { _, _ -> },
    onShuffleAlbumsClick: () -> Unit = {},
    onShuffleLeastRecentlyPlayedAlbumsClick: () -> Unit = {},
) {
    var sortModeName by rememberSaveable { mutableStateOf(AlbumSortMode.TITLE.name) }
    var isSortMenuExpanded by remember { mutableStateOf(false) }
    var albumActionTarget by remember { mutableStateOf<AlbumUiModel?>(null) }
    val sortMode = AlbumSortMode.values().firstOrNull { it.name == sortModeName }
        ?: AlbumSortMode.TITLE
    val sortedAlbums = remember(albums, sortMode) {
        when (sortMode) {
            AlbumSortMode.TITLE -> albums.sortedBy { it.title.lowercase() }
            AlbumSortMode.ARTIST -> albums.sortedWith(
                compareBy<AlbumUiModel> { it.artist.orEmpty().lowercase() }
                    .thenBy { it.title.lowercase() },
            )
            AlbumSortMode.RECENTLY_PLAYED -> albums.sortedWith(
                compareByDescending<AlbumUiModel> { it.lastPlayedAtMillis ?: Long.MIN_VALUE }
                    .thenBy { it.title.lowercase() },
            )
            AlbumSortMode.LEAST_RECENTLY_PLAYED -> albums.sortedWith(
                compareBy<AlbumUiModel> { it.lastPlayedAtMillis ?: Long.MIN_VALUE }
                    .thenBy { it.title.lowercase() },
            )
            AlbumSortMode.RELEASE_YEAR -> albums.sortedWith(
                compareByDescending<AlbumUiModel> { it.releaseYear ?: Int.MIN_VALUE }
                    .thenBy { it.title.lowercase() },
            )
        }
    }

    albumActionTarget?.let { album ->
        AlertDialog(
            onDismissRequest = { albumActionTarget = null },
            title = { Text("Add album to queue", fontSize = 22.sp, fontWeight = FontWeight.Bold) },
            text = { Text("${album.title} — ${album.artist.orEmpty()}") },
            confirmButton = {
                Column {
                    TextButton(onClick = { onEnqueueAlbum(album, true); albumActionTarget = null }) {
                        Text("Play next (after current album)")
                    }
                    TextButton(onClick = { onEnqueueAlbum(album, false); albumActionTarget = null }) {
                        Text("Add to end of queue")
                    }
                }
            },
            dismissButton = { TextButton(onClick = { albumActionTarget = null }) { Text("Cancel") } },
        )
    }
    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    TextMMD(text = "Loading albums...")
                }
            }

            errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        TextMMD(text = "Error loading albums")
                        TextMMD(text = errorMessage)
                    }
                }
            }

            albums.isEmpty() && isSyncInProgress -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    TextMMD(text = "Music sync is in progress…")
                }
            }

            albums.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!hasAnySongs) {
                        LibraryOnboardingEmptyState(
                            title = "No albums yet",
                            body = "Connect Apple Music or choose local folders in Settings to start building your library.",
                            onOpenStreamingSettingsClick = onOpenStreamingSettingsClick,
                            onOpenLocalSettingsClick = onOpenLocalSettingsClick,
                        )
                    } else {
                        TextMMD(text = "No albums to show yet. Once your songs have album info, they'll appear here.")
                    }
                }
            }

            else -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Keep the sort control in its own layout row so the scrolling
                    // album list never passes underneath or collides with it.
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 8.dp, top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TextButton(onClick = { isSortMenuExpanded = true }) {
                            TextMMD(text = "Sort: ${sortMode.label}", fontSize = 16.sp)
                        }
                        ShuffleActionButtons(
                            onShuffleClick = onShuffleAlbumsClick,
                            onLeastRecentlyPlayedClick = onShuffleLeastRecentlyPlayedAlbumsClick,
                            shuffleDescription = "Shuffle albums randomly",
                        )
                        if (isSortMenuExpanded) {
                            AlertDialog(
                                onDismissRequest = { isSortMenuExpanded = false },
                                title = {
                                    Text("Sort albums", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                },
                                text = {
                                    Column {
                                        AlbumSortMode.values().forEach { option ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth().clickable {
                                                    sortModeName = option.name
                                                    isSortMenuExpanded = false
                                                }.padding(vertical = 16.dp, horizontal = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(if (sortMode == option) "●" else "○", fontSize = 18.sp, color = Color.Black)
                                                Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                                                Text(option.label, fontSize = 18.sp, color = Color.Black,
                                                    fontWeight = if (sortMode == option) FontWeight.Bold else FontWeight.Normal)
                                            }
                                            HorizontalDividerMMD()
                                        }
                                    }
                                },
                                confirmButton = {},
                                containerColor = Color.White,
                                titleContentColor = Color.Black,
                                textContentColor = Color.Black,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        val lastAlbumId = sortedAlbums.lastOrNull()?.id
                        LazyColumnMMD(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                top = 8.dp,
                                end = 16.dp,
                                bottom = 152.dp,
                            ),
                        ) {
                            items(
                                items = sortedAlbums,
                                key = { it.id },
                            ) { album ->
                                val isLast = album.id == lastAlbumId
                                AlbumItem(
                                    album = album,
                                    onClick = { onAlbumClick(album) },
                                    onLongClick = { albumActionTarget = album; onAlbumLongClick(album) },
                                    showDivider = !isLast,
                                )
                            }
                        }

                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlbumItem(
    album: AlbumUiModel,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    showDivider: Boolean = true,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(bottom = 8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
        ) {
            TextMMD(
                text = album.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!album.artist.isNullOrBlank() || album.releaseYear != null) {
                Spacer(modifier = Modifier.height(4.dp))
                val subtitle = when {
                    !album.artist.isNullOrBlank() && album.releaseYear != null ->
                        "${album.artist} • ${album.releaseYear}"
                    !album.artist.isNullOrBlank() -> album.artist
                    album.releaseYear != null -> album.releaseYear.toString()
                    else -> ""
                }
                if (subtitle.isNotBlank()) {
                    TextMMD(
                        text = subtitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                val lastPlayedLabel = album.lastPlayedAtMillis?.let { playedAt ->
                    "Last played ${DateUtils.getRelativeTimeSpanString(playedAt)}"
                } ?: "Never played"
                TextMMD(
                    text = lastPlayedLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (showDivider) {
            DashedDivider(thickness = 1.dp)
        }
    }
}
