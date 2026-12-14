package com.calmapps.calmmusic.playback

import androidx.media3.common.Player

/**
 * Small, pure decisions used by local playback controls.
 *
 * MediaController can retain playWhenReady across IDLE/ENDED states. Those states
 * are not active playback and need an explicit prepare/seek recovery before play.
 */
internal object PlaybackStatePolicy {
    fun needsLocalQueueInitialization(
        queueInitialized: Boolean,
        hasCurrentMediaItem: Boolean,
    ): Boolean = !queueInitialized || !hasCurrentMediaItem

    fun isPlayCommandActive(
        playWhenReady: Boolean,
        playbackState: Int,
    ): Boolean = playWhenReady &&
            playbackState != Player.STATE_ENDED &&
            playbackState != Player.STATE_IDLE

    /**
     * Media3 may transition directly to the next playlist item without exposing
     * STATE_ENDED to a polling observer. The previous item is considered
     * naturally completed only when its last observed position was within the
     * completion tolerance of its known duration.
     */
    fun wasTrackNaturallyCompleted(
        previousPositionMs: Long,
        previousDurationMs: Long,
        completionToleranceMs: Long = 2_000L,
    ): Boolean = previousDurationMs > 0L &&
            previousPositionMs >= (previousDurationMs - completionToleranceMs).coerceAtLeast(0L)
}
