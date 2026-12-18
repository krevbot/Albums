package com.calmapps.calmmusic.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    Column(modifier = Modifier.fillMaxSize()) {
        if (albums.isNotEmpty()) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), contentAlignment = Alignment.CenterEnd) {
                ShuffleActionButtons(
                    onShuffleClick = onShuffleAlbumsClick,
                    onLeastRecentlyPlayedClick = onShuffleLeastRecentlyPlayedAlbumsClick,
                    shuffleDescription = "Shuffle $genreName albums",
                    leastRecentlyPlayedDescription = "Shuffle $genreName albums by least recently played",
                )
            }
        }
        if (albums.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                TextMMD(text = "No albums found in this genre")
            }
        } else {
            LazyColumnMMD(contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp)) {
                items(items = albums, key = { it.id }) { album ->
                    AlbumItem(album = album, onClick = { onAlbumClick(album) }, showDivider = album.id != albums.lastOrNull()?.id)
                }
            }
        }
    }
}
