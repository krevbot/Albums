package com.calmapps.calmmusic.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calmapps.calmmusic.CalmMusicViewModel
import com.mudita.mmd.components.buttons.FloatingActionButtonMMD
import com.mudita.mmd.components.divider.HorizontalDividerMMD
import com.mudita.mmd.components.lazy.LazyColumnMMD
import com.mudita.mmd.components.text.TextMMD

@Composable
fun TagsScreen(
    viewModel: CalmMusicViewModel,
    albums: List<AlbumUiModel>,
    isLoading: Boolean,
    onAlbumClick: (AlbumUiModel) -> Unit,
    onShuffleAlbumsClick: (List<AlbumUiModel>) -> Unit,
    onShuffleLeastRecentlyPlayedAlbumsClick: (List<AlbumUiModel>) -> Unit,
) {
    var tags by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var selectedAlbumIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var albumCounts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    val refreshTrigger by viewModel.libraryRefreshTrigger.collectAsState()

    LaunchedEffect(refreshTrigger) {
        tags = viewModel.getAllAlbumTags()
        val idsByTag = tags.associateWith { viewModel.getAlbumIdsForTag(it) }
        albumCounts = idsByTag.mapValues { it.value.size }
        selectedTag?.let { selectedAlbumIds = idsByTag[it].orEmpty().toSet() }
    }

    LaunchedEffect(selectedTag, refreshTrigger) {
        val tag = selectedTag
        selectedAlbumIds = if (tag == null) emptySet() else viewModel.getAlbumIdsForTag(tag).toSet()
    }

    val taggedAlbums = remember(albums, selectedAlbumIds) {
        albums.filter { it.id in selectedAlbumIds }
            .sortedWith(compareBy<AlbumUiModel> { it.artist.orEmpty().lowercase() }.thenBy { it.title.lowercase() })
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (selectedTag == null) {
            if (tags.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    TextMMD(text = if (isLoading) "Loading tags..." else "No tags yet. Add tags from an album's details.")
                }
            } else {
                LazyColumnMMD(contentPadding = PaddingValues(16.dp)) {
                    items(tags.size) { index ->
                        val tag = tags[index]
                        Column(
                            modifier = Modifier.fillMaxWidth().clickable { selectedTag = tag }.padding(vertical = 12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TextMMD(text = tag, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                TextMMD(text = (albumCounts[tag] ?: 0).toString(), fontSize = 16.sp)
                            }
                            HorizontalDividerMMD()
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                androidx.compose.material3.TextButton(onClick = { selectedTag = null }) {
                    TextMMD(text = "← All tags")
                }
                TextMMD(text = selectedTag.orEmpty(), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            if (taggedAlbums.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    TextMMD(text = "No albums found for this tag.")
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumnMMD(contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 152.dp)) {
                        items(taggedAlbums.size) { index ->
                            val album = taggedAlbums[index]
                            AlbumItem(album = album, onClick = { onAlbumClick(album) }, showDivider = index != taggedAlbums.lastIndex)
                        }
                    }
                    Column(modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.End) {
                        FloatingActionButtonMMD(onClick = { onShuffleAlbumsClick(taggedAlbums) }) {
                            Icon(Icons.Outlined.Shuffle, contentDescription = "Shuffle tagged albums")
                        }
                        FloatingActionButtonMMD(onClick = { onShuffleLeastRecentlyPlayedAlbumsClick(taggedAlbums) }) {
                            Icon(Icons.Outlined.AccessTime, contentDescription = "Shuffle tagged albums by least recently played")
                        }
                    }
                }
            }
        }
    }
}
