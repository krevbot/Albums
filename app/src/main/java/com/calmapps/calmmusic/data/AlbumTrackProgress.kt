package com.calmapps.calmmusic.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

/**
 * Per-track progress toward completing an album listening session.
 * A track is accounted for once it has been meaningfully played or explicitly skipped.
 */
@Entity(
    tableName = "album_track_progress",
    indices = [Index("albumId")],
)
data class AlbumTrackProgressEntity(
    @PrimaryKey val trackId: String,
    val albumId: String,
    val completionType: String,
    val completedAtMillis: Long,
)

@Dao
interface AlbumTrackProgressDao {
    @Query("SELECT trackId FROM album_track_progress WHERE albumId = :albumId")
    suspend fun getCompletedTrackIds(albumId: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: AlbumTrackProgressEntity)

    @Query("DELETE FROM album_track_progress WHERE albumId = :albumId")
    suspend fun deleteForAlbum(albumId: String)
}

/** True only when every known album track has been played or skipped. */
fun isAlbumCompletionSatisfied(
    expectedTrackIds: Set<String>,
    completedTrackIds: Set<String>,
): Boolean = expectedTrackIds.isNotEmpty() && completedTrackIds.containsAll(expectedTrackIds)
