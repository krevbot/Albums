package com.calmapps.calmmusic.data

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import org.jaudiotagger.tag.TagTextField
import org.jaudiotagger.tag.TagOptionSingleton
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * Wrapper for a scanned song that includes metadata not directly stored in [SongEntity],
 * such as the explicit [albumArtist] string. This is crucial for correctly populating
 * [AlbumEntity] rows (e.g. preserving "Various Artists" display text).
 */
data class ScannedLocalAudio(
    val song: SongEntity,
    val albumArtist: String?,
    val albumArtistSortName: String? = null,
    val artistSortName: String? = null,
)

object LocalMusicScanner {
    private const val TAG = "LocalMusicScanner"
    private const val GENRE_METADATA_VERSION = 10
    private val AUDIO_EXTENSIONS = setOf("mp3", "m4a", "aac", "flac", "wav", "ogg", "mp4", "opus")

    /**
     * Scan the given folders for audio files.
     */
    suspend fun scanFolders(
        context: Context,
        folderUris: Set<String>,
        existingSongsByUri: Map<String, SongEntity> = emptyMap(),
        lastScanMillis: Long = 0L,
        onProgress: suspend (processed: Int, total: Int) -> Unit = { _, _ -> },
    ): List<ScannedLocalAudio> {
        val result = mutableListOf<ScannedLocalAudio>()

        data class Candidate(
            val uri: Uri,
            val name: String,
            val lastModified: Long,
            val fileSize: Long,
            val existing: SongEntity?,
        )

        val candidates = mutableListOf<Candidate>()

        for (uriString in folderUris) {
            val treeUri = try {
                uriString.toUri()
            } catch (error: Exception) {
                throw IOException("Invalid music folder URI: " + uriString, error)
            }
            val root = DocumentFile.fromTreeUri(context, treeUri)
                ?: throw IOException("Unable to open selected music folder: " + uriString)
            if (!root.exists() || !root.canRead()) {
                throw IOException("Selected music folder is unavailable or unreadable: " + (root.name ?: uriString))
            }
            val stack = ArrayDeque<DocumentFile>()
            stack.add(root)

            while (stack.isNotEmpty()) {
                val dir = stack.removeFirst()
                if (!dir.exists() || !dir.canRead()) {
                    throw IOException("Unable to read music folder: " + (dir.name ?: dir.uri.toString()))
                }
                val children = try {
                    dir.listFiles().toList()
                } catch (error: Exception) {
                    throw IOException("Failed to list music folder: " + (dir.name ?: dir.uri.toString()), error)
                }

                for (child in children) {
                    if (child.isDirectory) {
                        stack.add(child)
                    } else if (child.isFile) {
                        val name = child.name ?: continue
                        val ext = name.substringAfterLast('.', "").lowercase()
                        if (ext in AUDIO_EXTENSIONS) {
                            val uri = child.uri
                            val uriString = uri.toString()
                            val lastModified = child.lastModified()
                            val fileSize = child.length()

                            val existing = existingSongsByUri[uriString]
                            candidates.add(
                                Candidate(
                                    uri = uri,
                                    name = name,
                                    lastModified = lastModified,
                                    fileSize = fileSize,
                                    existing = existing,
                                ),
                            )
                        }
                    }
                }
            }
        }

        if (candidates.isEmpty()) {
            onProgress(0, 0)
            return emptyList()
        }

        val (unchanged, changed) = candidates.partition { candidate ->
            val existing = candidate.existing
            existing != null &&
                    existing.sourceType == "LOCAL_FILE" &&
                    existing.genreMetadataVersion >= GENRE_METADATA_VERSION &&
                    existing.localLastModifiedMillis == candidate.lastModified &&
                    existing.localFileSizeBytes == candidate.fileSize
        }

        val (recentChanged, olderChanged) = changed.partition { candidate ->
            candidate.lastModified > lastScanMillis
        }

        val orderedCandidates =
            (recentChanged.sortedByDescending { it.lastModified } +
                    olderChanged.sortedByDescending { it.lastModified } +
                    unchanged)

        val total = orderedCandidates.size
        var processed = 0
        var lastProgressUpdateTime = 0L

        suspend fun maybeReportProgress() {
            val now = System.currentTimeMillis()
            if (processed == total || now - lastProgressUpdateTime > 200L) {
                lastProgressUpdateTime = now
                onProgress(processed, total)
            }
        }

        for (candidate in orderedCandidates) {
            val existing = candidate.existing
            if (existing != null &&
                existing.sourceType == "LOCAL_FILE" &&
                existing.genreMetadataVersion >= GENRE_METADATA_VERSION &&
                existing.localLastModifiedMillis == candidate.lastModified &&
                existing.localFileSizeBytes == candidate.fileSize
            ) {
                result.add(ScannedLocalAudio(existing, null))
                processed++
                maybeReportProgress()
                continue
            }

            val scanned = buildSongEntityFromFile(
                context = context,
                uri = candidate.uri,
                name = candidate.name,
                lastModified = candidate.lastModified,
                fileSize = candidate.fileSize,
                existing = existing,
            )

            result.add(scanned)

            processed++
            maybeReportProgress()
        }

        onProgress(processed, total.coerceAtLeast(processed))

        return result
    }

    fun buildSongEntityFromFile(
        context: Context,
        uri: Uri,
        name: String,
        lastModified: Long,
        fileSize: Long,
        existing: SongEntity? = null,
    ): ScannedLocalAudio {
        val meta = extractMetadata(context, uri)
        val titleFromName = name.substringBeforeLast('.', name)

        val existingArtist = existing?.artist?.takeIf { it.isNotBlank() }
        val existingAlbum = existing?.album?.takeIf { it.isNotBlank() }
        val existingArtistId = existing?.artistId
        val existingAlbumId = existing?.albumId

        val explicitAlbumArtist = meta.albumArtist?.trim()?.takeIf { it.isNotBlank() }

        val baseArtistCandidate = meta.artist?.takeIf { it.isNotBlank() }
            ?: existingArtist
            ?: explicitAlbumArtist

        val trackArtistDisplay = baseArtistCandidate?.trim().orEmpty()
        val trackArtistIdComponent = trackArtistDisplay.takeIf { it.isNotBlank() }?.normalizeForIdComponent()

        val artistId = trackArtistIdComponent?.let { "LOCAL_FILE:$it" } ?: existingArtistId

        val effectiveAlbumArtist = explicitAlbumArtist ?: trackArtistDisplay
        val albumArtistIdComponent = effectiveAlbumArtist.takeIf { it.isNotBlank() }?.normalizeForIdComponent()

        val albumNameDisplay = meta.album?.trim()?.takeIf { it.isNotBlank() } ?: existingAlbum
        val albumNameIdComponent = albumNameDisplay?.normalizeForIdComponent()

        val albumId = if (albumNameIdComponent != null && albumArtistIdComponent != null) {
            "LOCAL_FILE:${albumArtistIdComponent}:${albumNameIdComponent}"
        } else existingAlbumId

        val uriString = uri.toString()
        val song = SongEntity(
            id = uriString,
            title = meta.title ?: existing?.title ?: titleFromName,
            artist = trackArtistDisplay,
            album = albumNameDisplay,
            albumId = albumId,
            discNumber = meta.discNumber ?: existing?.discNumber,
            trackNumber = meta.trackNumber ?: existing?.trackNumber,
            durationMillis = meta.durationMillis ?: existing?.durationMillis,
            sourceType = "LOCAL_FILE",
            audioUri = uriString,
            artistId = artistId,
            releaseYear = meta.year ?: existing?.releaseYear,
            localLastModifiedMillis = lastModified,
            localFileSizeBytes = fileSize,
            genre = meta.genre ?: existing?.genre,
            lyrics = meta.lyrics ?: existing?.lyrics,
            genreMetadataVersion = GENRE_METADATA_VERSION,
        )

        return ScannedLocalAudio(song, explicitAlbumArtist, meta.albumArtistSortName, meta.artistSortName)
    }

    private data class LocalMetadata(
        val title: String?,
        val artist: String?,
        val albumArtist: String?,
        val albumArtistSortName: String?,
        val artistSortName: String?,
        val album: String?,
        val discNumber: Int?,
        val trackNumber: Int?,
        val durationMillis: Long?,
        val year: Int?,
        val genre: String?,
        val lyrics: String?,
    )

    private fun extractMetadata(context: Context, uri: Uri): LocalMetadata {
        val retriever = MediaMetadataRetriever()
        var meta = try {
            retriever.setDataSource(context, uri)

            val rawTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            val rawArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            val rawAlbumArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)
            val rawAlbum = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)

            val discStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DISC_NUMBER)
            val trackStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER)
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val yearStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_YEAR)
            val rawGenre = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)

            LocalMetadata(
                title = rawTitle.normalizeTagString(),
                artist = rawArtist.normalizeTagString(),
                albumArtist = rawAlbumArtist.normalizeTagString(),
                albumArtistSortName = null,
                artistSortName = null,
                album = rawAlbum.normalizeTagString(),
                discNumber = discStr?.substringBefore('/')?.trim()?.toIntOrNull(),
                trackNumber = trackStr?.substringBefore('/')?.trim()?.toIntOrNull(),
                durationMillis = durationStr?.toLongOrNull(),
                year = extractReleaseYear(listOf(yearStr)),
                genre = rawGenre.normalizeTagString(),
                lyrics = null,
            )
        } catch (_: Exception) {
            LocalMetadata(null, null, null, null, null, null, null, null, null, null, null, null)
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }

        // Lyrics are not exposed by MediaMetadataRetriever. Do not force a full-file jaudiotagger
        // parse for every unchanged audio file just to probe for lyrics; existing lyrics are
        // preserved below, and deep tag parsing remains available when other metadata is missing.
        if (meta.year == null || meta.albumArtist.isNullOrBlank() || meta.albumArtistSortName.isNullOrBlank() || meta.artistSortName.isNullOrBlank() || meta.genre.isNullOrBlank()) {
            val tempFile = copyUriToTempFile(context, uri)
            if (tempFile != null) {
                try {
                    TagOptionSingleton.getInstance().isAndroid = true

                    val audioFile = AudioFileIO.read(tempFile)
                    val tag = audioFile.tag
                    if (tag != null) {
                        if (meta.year == null) {
                            // Read every release-date value; deliberately do not fall back to ORIGINALYEAR.
                            val releaseDateValues = mutableListOf<String>()
                            runCatching { tag.getAll(FieldKey.YEAR) }
                                .getOrDefault(emptyList())
                                .filterNotNullTo(releaseDateValues)
                            runCatching { tag.getFields("DATE") }
                                .getOrDefault(emptyList())
                                .mapNotNull { (it as? TagTextField)?.content }
                                .filterTo(releaseDateValues) { it.isNotBlank() }
                            val releaseYear = extractReleaseYear(releaseDateValues)
                            if (releaseYear != null) {
                                meta = meta.copy(year = releaseYear)
                            }
                        }
                        val deepAlbumArtist = tag.getFirst(FieldKey.ALBUM_ARTIST)
                        val albumArtistSort = sequenceOf(
                            tag.getFirst("ALBUMARTISTSORT"),
                            tag.getFirst("ALBUM ARTIST SORT"),
                            tag.getFirst("ALBUM ARTIST SORT ORDER"),
                        ).firstOrNull { !it.isNullOrBlank() }
                        val artistSort = sequenceOf(
                            tag.getFirst("ARTISTSORT"),
                            tag.getFirst("ARTIST SORT"),
                            tag.getFirst("ARTIST SORT ORDER"),
                        ).firstOrNull { !it.isNullOrBlank() }
                        if (!albumArtistSort.isNullOrBlank()) {
                            meta = meta.copy(albumArtistSortName = albumArtistSort.normalizeTagString())
                        }
                        if (!artistSort.isNullOrBlank()) {
                            meta = meta.copy(artistSortName = artistSort.normalizeTagString())
                        }


                        if (!deepAlbumArtist.isNullOrBlank()) {
                            meta = meta.copy(albumArtist = deepAlbumArtist.normalizeTagString())
                        }

                        if (meta.artist.isNullOrBlank()) {
                            meta = meta.copy(artist = tag.getFirst(FieldKey.ARTIST).normalizeTagString())
                        }
                        if (meta.album.isNullOrBlank()) {
                            meta = meta.copy(album = tag.getFirst(FieldKey.ALBUM).normalizeTagString())
                        }
                        if (meta.genre.isNullOrBlank()) {
                            meta = meta.copy(genre = tag.getFirst(FieldKey.GENRE).normalizeTagString())
                        }
                        if (meta.lyrics.isNullOrBlank()) {
                            // Try the generic mapping first, then common raw Vorbis-comment keys.
                            val lyrics = sequenceOf(
                                tag.getFirst(FieldKey.LYRICS),
                                tag.getFirst("LYRICS"),
                                tag.getFirst("UNSYNCEDLYRICS"),
                                tag.getFirst("LYRICSENG"),
                            ).firstOrNull { !it.isNullOrBlank() }
                            meta = meta.copy(lyrics = lyrics.normalizeTagString())
                        }
                        if (uri.toString().contains("Ancient Doors", ignoreCase = true) ||
                            uri.lastPathSegment?.contains("Ancient Doors", ignoreCase = true) == true
                        ) {
                            Log.i(TAG, "Lyrics diagnostic: tagType=${tag.javaClass.simpleName}, " +
                                "lyricsFound=${!meta.lyrics.isNullOrBlank()}, lyricsLength=${meta.lyrics?.length ?: 0}")
                        }
                    } else {
                        Log.w(TAG, "jaudiotagger returned no tag for ${uri.lastPathSegment}")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "jaudiotagger metadata read failed for ${uri.lastPathSegment}", e)
                } finally {
                    tempFile.delete()
                }
            }
        }

        return meta
    }

    private fun copyUriToTempFile(context: Context, uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            // jaudiotagger uses the file extension to select its audio reader.
            // Preserve the source extension; a generic .tmp suffix prevents FLAC parsing.
            val sourceName = Uri.decode(uri.lastPathSegment.orEmpty())
            val extension = sourceName.substringAfterLast('.', "")
                .lowercase()
                .takeIf { it.matches(Regex("[a-z0-9]{2,5}")) }
                ?: "flac"
            val tempFile = File.createTempFile("scanner_probe_", ".$extension", context.cacheDir)
            FileOutputStream(tempFile).use { output ->
                inputStream.copyTo(output)
            }
            inputStream.close()
            tempFile
        } catch (e: Exception) {
            null
        }
    }
}


/**
 * Returns the first valid four-digit release year from YEAR/DATE metadata values.
 * Accepts bare years and dates whose first component is a four-digit year
 * (for example 2001-07-17, 2001/07/17, or 2001.07.17).
 */
internal fun extractReleaseYear(values: Iterable<String?>): Int? {
    val yearPattern = Regex("^(\\d{4})(?:$|[-/.T]\\d.*)$")
    for (value in values) {
        val normalized = value?.trim()?.takeIf { it.isNotEmpty() } ?: continue
        val match = yearPattern.matchEntire(normalized) ?: continue
        val year = match.groupValues[1].toIntOrNull() ?: continue
        if (year in 1000..9999) return year
    }
    return null
}

private fun String?.normalizeTagString(): String? {
    if (this == null) return null
    val trimmed = trim()
    if (trimmed.isEmpty()) return null
    return trimmed.fixCommonTagMojibake()
}

private fun String.fixCommonTagMojibake(): String {
    var fixed = this
    val replacements = mapOf(
        "â€™" to "’",
        "â€˜" to "‘",
        "â€œ" to "“",
        "â€ " to "”",
        "â€“" to "–",
        "â€”" to "—",
        "â€¦" to "…",
    )
    for ((bad, good) in replacements) {
        if (fixed.contains(bad)) {
            fixed = fixed.replace(bad, good)
        }
    }
    return fixed
}

private fun String.normalizeForIdComponent(): String =
    trim()
        .replace(Regex("\\s+"), " ")
        .lowercase()