package com.calmapps.calmmusic.data

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalArtistIndexTest {

    @Test
    fun compilationAppearsAsItsAlbumArtistInsteadOfItsTrackArtists() {
        val compilation = AlbumEntity(
            id = "LOCAL_FILE:various artists:ska sampler",
            name = "Ska Sampler",
            artist = "Various Artists",
            sourceType = "LOCAL_FILE",
            artistId = "LOCAL_FILE:various artists",
        )

        val artists = buildLocalArtistEntities(
            albums = listOf(compilation),
            looseTracks = emptyList(),
        )

        assertEquals(1, artists.size)
        assertEquals("Various Artists", artists.single().name)
        assertEquals("LOCAL_FILE:various artists", artists.single().id)
    }

    @Test
    fun sameAlbumArtistIsListedOnlyOnceAcrossMultipleAlbums() {
        val albums = listOf(
            AlbumEntity(
                id = "album-1",
                name = "First Album",
                artist = "The Holophonics",
                sourceType = "LOCAL_FILE",
                artistId = "LOCAL_FILE:the holophonics",
            ),
            AlbumEntity(
                id = "album-2",
                name = "Second Album",
                artist = "The Holophonics",
                sourceType = "LOCAL_FILE",
                artistId = "LOCAL_FILE:the holophonics",
            ),
        )

        val artists = buildLocalArtistEntities(albums, emptyList())

        assertEquals(1, artists.size)
        assertEquals("The Holophonics", artists.single().name)
    }

    @Test
    fun unalbumedTrackPrefersExplicitAlbumArtist() {
        val artists = buildLocalArtistEntities(
            albums = emptyList(),
            looseTracks = listOf(
                LooseLocalArtist(
                    albumArtist = "Various Artists",
                    trackArtist = "Guest Performer",
                    sourceType = "LOCAL_FILE",
                ),
            ),
        )

        assertEquals(listOf("Various Artists"), artists.map { it.name })
    }

    @Test
    fun unalbumedTrackFallsBackToTrackArtistWhenAlbumArtistIsMissing() {
        val artists = buildLocalArtistEntities(
            albums = emptyList(),
            looseTracks = listOf(
                LooseLocalArtist(
                    albumArtist = null,
                    trackArtist = "Solo Artist",
                    sourceType = "LOCAL_FILE",
                ),
            ),
        )

        assertEquals(listOf("Solo Artist"), artists.map { it.name })
    }

    @Test
    fun blankArtistNamesAreNotAddedToBrowseIndex() {
        val albums = listOf(
            AlbumEntity(
                id = "album-1",
                name = "Untitled",
                artist = "   ",
                sourceType = "LOCAL_FILE",
                artistId = "LOCAL_FILE:",
            ),
        )

        assertEquals(emptyList<ArtistEntity>(), buildLocalArtistEntities(albums, emptyList()))
    }
    @Test
    fun explicitArtistSortNameIsUsedAsProvided() {
        assertEquals("beatles, the", artistSortKey("Beatles, The", "The Beatles"))
        assertEquals("beatles", artistSortKey("Beatles", "The Beatles"))
    }

    @Test
    fun missingArtistSortNameIgnoresLeadingArticles() {
        assertEquals("beatles", artistSortKey(null, "The Beatles"))
        assertEquals("eagles", artistSortKey(null, "The Eagles"))
        assertEquals("who", artistSortKey(null, "The Who"))
        assertEquals("a perfect circle", artistSortKey(null, "A Perfect Circle"))
    }


}
