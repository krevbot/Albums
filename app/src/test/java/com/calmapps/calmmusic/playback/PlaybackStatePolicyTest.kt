package com.calmapps.calmmusic.playback

import androidx.media3.common.Player
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackStatePolicyTest {

    @Test
    fun queueNeedsInitializationWhenNotInitialized() {
        assertTrue(
            PlaybackStatePolicy.needsLocalQueueInitialization(
                queueInitialized = false,
                hasCurrentMediaItem = true,
            )
        )
    }

    @Test
    fun queueNeedsInitializationWhenControllerHasNoMediaItem() {
        assertTrue(
            PlaybackStatePolicy.needsLocalQueueInitialization(
                queueInitialized = true,
                hasCurrentMediaItem = false,
            )
        )
    }

    @Test
    fun initializedQueueWithCurrentMediaItemDoesNotNeedInitialization() {
        assertFalse(
            PlaybackStatePolicy.needsLocalQueueInitialization(
                queueInitialized = true,
                hasCurrentMediaItem = true,
            )
        )
    }

    @Test
    fun playWhenReadyInReadyOrBufferingStateIsActivePlaybackIntent() {
        assertTrue(
            PlaybackStatePolicy.isPlayCommandActive(
                playWhenReady = true,
                playbackState = Player.STATE_READY,
            )
        )
        assertTrue(
            PlaybackStatePolicy.isPlayCommandActive(
                playWhenReady = true,
                playbackState = Player.STATE_BUFFERING,
            )
        )
    }

    @Test
    fun pausedEndedAndIdleStatesAreNotActivePlaybackIntent() {
        assertFalse(
            PlaybackStatePolicy.isPlayCommandActive(
                playWhenReady = false,
                playbackState = Player.STATE_READY,
            )
        )
        assertFalse(
            PlaybackStatePolicy.isPlayCommandActive(
                playWhenReady = true,
                playbackState = Player.STATE_ENDED,
            )
        )
        assertFalse(
            PlaybackStatePolicy.isPlayCommandActive(
                playWhenReady = true,
                playbackState = Player.STATE_IDLE,
            )
        )
    }
    @Test
    fun naturalCompletionIsRecognizedNearEndOfPreviousTrack() {
        assertTrue(
            PlaybackStatePolicy.wasTrackNaturallyCompleted(
                previousPositionMs = 239_000L,
                previousDurationMs = 240_000L,
            )
        )
    }

    @Test
    fun naturalCompletionAllowsSmallPositionPollingGap() {
        assertTrue(
            PlaybackStatePolicy.wasTrackNaturallyCompleted(
                previousPositionMs = 238_100L,
                previousDurationMs = 240_000L,
            )
        )
    }

    @Test
    fun manualSkipWellBeforeTrackEndIsNotNaturalCompletion() {
        assertFalse(
            PlaybackStatePolicy.wasTrackNaturallyCompleted(
                previousPositionMs = 90_000L,
                previousDurationMs = 240_000L,
            )
        )
    }

    @Test
    fun unknownOrZeroDurationIsNotNaturalCompletion() {
        assertFalse(
            PlaybackStatePolicy.wasTrackNaturallyCompleted(
                previousPositionMs = 10_000L,
                previousDurationMs = 0L,
            )
        )
    }

}
