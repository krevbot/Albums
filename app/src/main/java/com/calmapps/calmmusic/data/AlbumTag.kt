package com.calmapps.calmmusic.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Entity(
    tableName = "album_tags",
    primaryKeys = ["albumId", "tagName"],
    indices = [Index("tagName")],
)
data class AlbumTagEntity(
    val albumId: String,
    val tagName: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Dao
interface AlbumTagDao {
    @Query("SELECT tagName FROM album_tags WHERE albumId = :albumId ORDER BY tagName COLLATE NOCASE")
    suspend fun getTagsForAlbum(albumId: String): List<String>

    @Query("SELECT DISTINCT tagName FROM album_tags ORDER BY tagName COLLATE NOCASE")
    suspend fun getAllTags(): List<String>

    @Query("SELECT albumId FROM album_tags WHERE tagName = :tagName ORDER BY albumId")
    suspend fun getAlbumIdsForTag(tagName: String): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addTag(tag: AlbumTagEntity)

    @Query("DELETE FROM album_tags WHERE albumId = :albumId AND tagName = :tagName")
    suspend fun removeTag(albumId: String, tagName: String)
}
