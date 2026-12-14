package com.calmapps.calmmusic.data

/**
 * Artist metadata for a local track that has no album identity.
 *
 * Album-backed tracks are indexed from AlbumEntity.artist (the ALBUMARTIST tag)
 * instead of their individual SongEntity.artist credit.
 */
internal data class LooseLocalArtist(
    val albumArtist: String?,
    val albumArtistSortName: String? = null,
    val artistSortName: String? = null,
    val trackArtist: String,
    val sourceType: String,
)

/**
 * Builds the Artist-browse index for local music.
 *
 * Album-backed songs contribute their album artist, so compilations with
 * ALBUMARTIST="Various Artists" appear as one artist rather than one entry
 * for every track performer. Tracks without an album remain discoverable,
 * preferring their explicit album artist and falling back to their track artist.
 *
 * SongEntity.artist is deliberately not changed by this index; it remains the
 * per-track credit used by playback UI and Last.fm scrobbling.
 */
internal fun buildLocalArtistEntities(
    albums: List<AlbumEntity>,
    looseTracks: List<LooseLocalArtist>,
): List<ArtistEntity> {
    val artistsById = linkedMapOf<String, ArtistEntity>()

    fun addArtist(name: String?, sortName: String?, id: String?, sourceType: String) {
        val normalizedName = name
            ?.trim()
            ?.replace(Regex("\\s+"), " ")
            ?.takeIf { it.isNotEmpty() }
            ?: return

        val normalizedId = id
            ?.takeIf { it.isNotBlank() }
            ?: "$sourceType:${normalizedName.lowercase()}"

        val normalizedSortName = sortName?.trim()?.takeIf { it.isNotEmpty() }
        val existing = artistsById[normalizedId]
        artistsById[normalizedId] = if (existing == null) {
            ArtistEntity(
                id = normalizedId,
                name = normalizedName,
                sourceType = sourceType,
                artistSortName = normalizedSortName,
            )
        } else if (existing.artistSortName.isNullOrBlank() && normalizedSortName != null) {
            existing.copy(artistSortName = normalizedSortName)
        } else {
            existing
        }
    }

    albums.forEach { album ->
        addArtist(
            name = album.artist,
            sortName = album.artistSortName,
            id = album.artistId,
            sourceType = album.sourceType,
        )
    }

    looseTracks.forEach { track ->
        addArtist(
            name = track.albumArtist?.takeIf { it.isNotBlank() } ?: track.trackArtist,
            sortName = track.albumArtistSortName?.takeIf { track.albumArtist?.isNotBlank() == true } ?: track.artistSortName,
            id = null,
            sourceType = track.sourceType,
        )
    }

    return artistsById.values.toList()
}

/**
 * Uses the explicit MusicBrainz/Picard sort tag when available. Without one,
 * ignore leading English articles so "The Beatles" sorts under B.
 */
internal fun artistSortKey(sortName: String?, displayName: String): String {
    val preferred = sortName?.trim()?.takeIf { it.isNotEmpty() } ?: displayName.trim()
    val withoutLeadingArticle = if (sortName.isNullOrBlank()) {
        preferred.replace(Regex("(?i)^(the|a|an)\\s+"), "")
    } else {
        preferred
    }
    return withoutLeadingArticle.lowercase()
}
