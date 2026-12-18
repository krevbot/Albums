package com.calmapps.calmmusic.ui

import kotlin.random.Random

/**
 * Splits a genre tag into individual labels while leaving compound names
 * such as "Rock & Roll" intact.
 */
fun splitGenreLabels(rawGenre: String?): List<String> =
    rawGenre.orEmpty()
        .split(';', '|', '\n', '\r')
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinctBy { it.lowercase() }

/**
 * Identifies tracks that belong to the same album. The album ID is preferred;
 * album and artist text are used only when a source did not provide an ID.
 */
fun albumHistoryKey(song: SongUiModel): String? =
    song.albumId?.takeIf { it.isNotBlank() }
        ?: song.album?.takeIf { it.isNotBlank() }?.let { albumName ->
            "fallback:${song.artist.trim().lowercase()}:${albumName.trim().lowercase()}"
        }

private fun albumGroupKey(song: SongUiModel): String =
    albumHistoryKey(song) ?: "single:${song.id}"

enum class AlbumNavigationDirection {
    PREVIOUS,
    NEXT,
}

/**
 * Finds the first track of the adjacent album run in the active queue.
 * The previous direction rewinds to the beginning of the preceding album,
 * even when the current song is partway through that album.
 */
fun findAdjacentAlbumStartIndex(
    queue: List<SongUiModel>,
    currentIndex: Int,
    direction: AlbumNavigationDirection,
): Int? {
    if (queue.isEmpty() || currentIndex !in queue.indices) return null

    val currentAlbumKey = albumGroupKey(queue[currentIndex])

    return when (direction) {
        AlbumNavigationDirection.NEXT -> {
            var index = currentIndex + 1
            while (index < queue.size && albumGroupKey(queue[index]) == currentAlbumKey) {
                index++
            }
            index.takeIf { it < queue.size }
        }

        AlbumNavigationDirection.PREVIOUS -> {
            var index = currentIndex - 1
            while (index >= 0 && albumGroupKey(queue[index]) == currentAlbumKey) {
                index--
            }
            if (index < 0) {
                null
            } else {
                val previousAlbumKey = albumGroupKey(queue[index])
                while (index > 0 && albumGroupKey(queue[index - 1]) == previousAlbumKey) {
                    index--
                }
                index
            }
        }
    }
}

/**
 * Returns every track from each album that has at least one track tagged with
 * the requested genre. This avoids cutting an album short just because only
 * some of its files carry a genre tag.
 */
fun songsForGenre(
    songs: List<SongUiModel>,
    genre: String,
): List<SongUiModel> {
    val targetGenre = genre.trim().lowercase()
    if (targetGenre.isEmpty()) return emptyList()

    val matchingAlbumKeys = songs
        .filter { song -> splitGenreLabels(song.genre).any { it.lowercase() == targetGenre } }
        .map(::albumGroupKey)
        .toSet()

    return songs.filter { albumGroupKey(it) in matchingAlbumKeys }
}

/** Count actual albums represented in a genre, excluding untagged album names. */
fun albumCountForGenre(
    songs: List<SongUiModel>,
    genre: String,
): Int = songsForGenre(songs, genre)
    .filter { !it.album.isNullOrBlank() }
    .map(::albumGroupKey)
    .distinct()
    .size

/**
 * Builds a queue by shuffling album groups while retaining each album's
 * original disc and track sequence. Songs without album metadata are kept
 * in the queue as individual one-track groups.
 */
fun buildAlbumShuffleQueue(
    songs: List<SongUiModel>,
    random: Random = Random.Default,
): List<SongUiModel> {
    if (songs.isEmpty()) return emptyList()

    return songs
        .groupBy(::albumGroupKey)
        .values
        .map { albumSongs ->
            albumSongs.sortedWith(
                compareBy<SongUiModel> { it.discNumber ?: 1 }
                    .thenBy { it.trackNumber ?: Int.MAX_VALUE }
                    .thenBy { it.title.lowercase() },
            )
        }
        .shuffled(random)
        .flatten()
}

/**
 * Builds a queue in listening-history priority order. Never-played albums
 * come first; previously played albums follow from oldest to newest. Albums
 * with the same timestamp are shuffled among themselves, while each album's
 * original disc and track order is preserved. This is deliberately separate
 * from [buildAlbumShuffleQueue], which remains completely random.
 */
fun buildLeastRecentlyPlayedAlbumShuffleQueue(
    songs: List<SongUiModel>,
    lastPlayedAtByAlbumId: Map<String, Long>,
    random: Random = Random.Default,
): List<SongUiModel> {
    if (songs.isEmpty()) return emptyList()

    data class AlbumGroup(
        val historyTimestamp: Long?,
        val tracks: List<SongUiModel>,
    )

    val groups = songs
        .groupBy(::albumGroupKey)
        .map { (groupKey, albumSongs) ->
            AlbumGroup(
                historyTimestamp = lastPlayedAtByAlbumId[groupKey],
                tracks = albumSongs.sortedWith(
                    compareBy<SongUiModel> { it.discNumber ?: 1 }
                        .thenBy { it.trackNumber ?: Int.MAX_VALUE }
                        .thenBy { it.title.lowercase() },
                ),
            )
        }

    val groupsByTimestamp = groups.groupBy { it.historyTimestamp }
    val timestampsOldestFirst = groupsByTimestamp.keys.sortedWith(
        compareBy<Long?> { it ?: Long.MIN_VALUE },
    )

    return timestampsOldestFirst
        .flatMap { timestamp -> groupsByTimestamp[timestamp].orEmpty().shuffled(random) }
        .flatMap { it.tracks }
}


/** Stable grouping key for displaying and editing albums in the playback queue. */
fun playbackQueueAlbumKey(song: SongUiModel): String =
    albumHistoryKey(song) ?: "single:${song.id}"

/**
 * Removes an album from the playback queue. If it is the album currently
 * playing, retain only the current track so it can finish; otherwise remove
 * every track belonging to that album.
 */
fun removeAlbumFromPlaybackQueue(
    queue: List<SongUiModel>,
    currentIndex: Int,
    albumKey: String,
): List<SongUiModel> {
    if (albumKey.isBlank()) return queue
    val currentSong = queue.getOrNull(currentIndex)
    val currentAlbumKey = currentSong?.let(::playbackQueueAlbumKey)

    return queue.filter { song ->
        val songAlbumKey = playbackQueueAlbumKey(song)
        when {
            songAlbumKey != albumKey -> true
            albumKey == currentAlbumKey -> song.id == currentSong?.id
            else -> false
        }
    }
}
