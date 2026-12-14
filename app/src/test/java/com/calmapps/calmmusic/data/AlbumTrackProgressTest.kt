package com.calmapps.calmmusic.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AlbumTrackProgressTest {
    private val albumTracks = (1..12).map { "track-$it" }.toSet()

    @Test
    fun albumIsIncompleteWhileAnyTrackIsUnaccountedFor() {
        val playedAndSkipped = (1..11).map { "track-$it" }.toSet()
        assertFalse(isAlbumCompletionSatisfied(albumTracks, playedAndSkipped))
    }

    @Test
    fun albumCompletesWhenEveryTrackWasPlayedOrSkippedAcrossSessions() {
        val played = (1..5).map { "track-$it" }.toSet() +
            (9..12).map { "track-$it" }.toSet()
        val skipped = (6..8).map { "track-$it" }.toSet()

        assertTrue(isAlbumCompletionSatisfied(albumTracks, played + skipped))
    }

    @Test
    fun emptyAlbumDoesNotCountAsCompleted() {
        assertFalse(isAlbumCompletionSatisfied(emptySet(), emptySet()))
    }
}
