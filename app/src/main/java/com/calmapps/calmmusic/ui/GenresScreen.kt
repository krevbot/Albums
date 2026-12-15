package com.calmapps.calmmusic.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.components.buttons.FloatingActionButtonMMD
import com.mudita.mmd.components.lazy.LazyColumnMMD
import com.mudita.mmd.components.text.TextMMD

data class GenreUiModel(
    val name: String,
    val albumCount: Int,
    val songCount: Int,
)

@Composable
fun GenresScreen(
    genres: List<GenreUiModel>,
    isLoading: Boolean,
    isSyncInProgress: Boolean,
    onGenreClick: (GenreUiModel) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    TextMMD(text = "Loading genres...")
                }
            }

            genres.isEmpty() && isSyncInProgress -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    TextMMD(text = "Music sync is in progress…")
                }
            }

            genres.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp),
                    ) {
                        TextMMD(
                            text = "No genres found",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextMMD(
                            text = "CalmMusic reads genre tags from your local music files. Add genre tags to your music and rescan your library.",
                            fontSize = 16.sp,
                        )
                    }
                }
            }

            else -> {
                LazyColumnMMD(contentPadding = PaddingValues(16.dp)) {
                    items(
                        items = genres,
                        key = { it.name.lowercase() },
                    ) { genre ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onGenreClick(genre) }
                                .padding(bottom = 8.dp),
                        ) {
                            TextMMD(
                                text = genre.name,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            TextMMD(
                                text = "${genre.albumCount} albums • ${genre.songCount} tracks",
                                fontSize = 16.sp,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            DashedDivider(thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GenreDetailsScreen(
    genreName: String,
    albums: List<AlbumUiModel>,
    onAlbumClick: (AlbumUiModel) -> Unit,
    onShuffleAlbumsClick: () -> Unit,
    onShuffleLeastRecentlyPlayedAlbumsClick: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (albums.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                TextMMD(text = "No albums found in this genre")
            }
        } else {
            LazyColumnMMD(contentPadding = PaddingValues(16.dp)) {
                items(
                    items = albums,
                    key = { it.id },
                ) { album ->
                    AlbumItem(
                        album = album,
                        onClick = { onAlbumClick(album) },
                        showDivider = album.id != albums.lastOrNull()?.id,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.End,
            ) {
                FloatingActionButtonMMD(onClick = onShuffleAlbumsClick) {
                    Icon(
                        imageVector = Icons.Outlined.Shuffle,
                        contentDescription = "Shuffle $genreName albums",
                    )
                }
                FloatingActionButtonMMD(onClick = onShuffleLeastRecentlyPlayedAlbumsClick) {
                    Icon(
                        imageVector = Icons.Outlined.AccessTime,
                        contentDescription = "Shuffle $genreName albums by least recently played",
                    )
                }
            }
        }
    }
}
