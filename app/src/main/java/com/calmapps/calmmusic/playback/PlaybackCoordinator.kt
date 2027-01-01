package com.calmapps.calmmusic.playback

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.calmapps.calmmusic.ui.SongUiModel

/** Maximum number of local tracks submitted to Media3 at one time. */
const val LOCAL_PLAYBACK_WINDOW_SIZE = 25

/**
 * Finds the exclusive end of the contiguous local-playback window beginning
 * at [startIndex]. It never crosses into a YouTube/Apple Music queue segment.
 */
fun localPlaybackWindowEndIndex(
    queue: List<SongUiModel>,
    startIndex: Int,
    maxTracks: Int = LOCAL_PLAYBACK_WINDOW_SIZE,
): Int {
    if (startIndex !in queue.indices || maxTracks <= 0) return startIndex

    var endIndex = startIndex
    while (
        endIndex < queue.size &&
        endIndex - startIndex < maxTracks &&
        (queue[endIndex].sourceType == "LOCAL_FILE" ||
            queue[endIndex].sourceType == "YOUTUBE_DOWNLOAD")
    ) {
        endIndex++
    }
    return endIndex
}

/**
 * Encapsulates per-source playback subqueues and index maps for the current
 * playback queue. Media3 items are built only for the contiguous local segment
 * being played, keeping mixed-source queue boundaries explicit.
 */
class PlaybackCoordinator {

    var applePlaybackSubqueue: List<SongUiModel> = emptyList()
        private set

    var localPlaybackSubqueue: List<SongUiModel> = emptyList()
        private set

    var appleIndexByGlobal: IntArray? = null
        private set

    var localIndexByGlobal: IntArray? = null
        private set

    var appleCatalogIdsForQueue: List<String> = emptyList()
        private set

    var appleQueueInitialized: Boolean = false
    var localQueueInitialized: Boolean = false

    private var indexedQueue: List<SongUiModel>? = null

    /**
     * Rebuilds per-source subqueues and index maps only when the queue object
     * changes. Normal next/previous-track transitions reuse the same queue.
     */
    fun rebuildPlaybackSubqueues(queue: List<SongUiModel>) {
        if (indexedQueue === queue) return
        indexedQueue = queue

        if (queue.isEmpty()) {
            applePlaybackSubqueue = emptyList()
            localPlaybackSubqueue = emptyList()
            appleIndexByGlobal = null
            localIndexByGlobal = null
            appleCatalogIdsForQueue = emptyList()
            appleQueueInitialized = false
            localQueueInitialized = false
            return
        }

        val appleList = mutableListOf<SongUiModel>()
        val localList = mutableListOf<SongUiModel>()
        val appleMap = IntArray(queue.size) { -1 }
        val localMap = IntArray(queue.size) { -1 }

        var appleCounter = 0
        var localCounter = 0

        queue.forEachIndexed { globalIndex, song ->
            when (song.sourceType) {
                "APPLE_MUSIC" -> {
                    appleMap[globalIndex] = appleCounter
                    appleList += song
                    appleCounter++
                }

                "LOCAL_FILE", "YOUTUBE_DOWNLOAD" -> {
                    if (!song.audioUri.isNullOrBlank()) {
                        localMap[globalIndex] = localCounter
                        localList += song
                        localCounter++
                    }
                }
            }
        }

        applePlaybackSubqueue = appleList
        localPlaybackSubqueue = localList
        appleIndexByGlobal = appleMap
        localIndexByGlobal = localMap
        appleCatalogIdsForQueue = appleList.map { it.audioUri ?: it.id }

        appleQueueInitialized = false
        localQueueInitialized = false
    }

    /**
     * Returns only playable local songs in the requested global queue range.
     * This selection stays independent of Android/Media3 so it can be tested
     * by the normal local JVM unit-test runner.
     */
    fun localSongsInRange(
        globalStartIndex: Int,
        globalEndIndexExclusive: Int,
    ): List<SongUiModel> {
        val indexMap = localIndexByGlobal ?: return emptyList()
        if (globalStartIndex < 0 || globalEndIndexExclusive <= globalStartIndex) {
            return emptyList()
        }

        return (globalStartIndex until globalEndIndexExclusive).mapNotNull { globalIndex ->
            val localIndex = indexMap.getOrNull(globalIndex) ?: -1
            if (localIndex < 0) return@mapNotNull null
            localPlaybackSubqueue.getOrNull(localIndex)
        }
    }

    /**
     * Builds only the Media3 items in the requested global queue range.
     * This keeps a library-wide album shuffle from submitting hundreds or
     * thousands of media items before the first track can start.
     */
    fun buildLocalMediaItems(
        globalStartIndex: Int,
        globalEndIndexExclusive: Int,
    ): List<MediaItem> {
        return localSongsInRange(globalStartIndex, globalEndIndexExclusive)
            .mapNotNull { song ->
                val uri = song.audioUri?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val metadata = MediaMetadata.Builder()
                    .setTitle(song.title)
                    .setArtist(song.artist)
                    .setAlbumTitle(song.album)
                    .build()

                MediaItem.Builder()
                    .setMediaId(song.id)
                    .setUri(uri)
                    .setMediaMetadata(metadata)
                    .build()
            }
    }
}
