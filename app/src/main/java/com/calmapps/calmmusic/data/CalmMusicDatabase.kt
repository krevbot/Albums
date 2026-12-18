package com.calmapps.calmmusic.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SongEntity::class,
        AlbumEntity::class,
        ArtistEntity::class,
        PlaylistEntity::class,
        PlaylistTrackEntity::class,
        AlbumPlayHistoryEntity::class,
        AlbumTrackProgressEntity::class,
        AlbumTagEntity::class,
    ],
    version = 15,
    exportSchema = false,
)
abstract class CalmMusicDatabase : RoomDatabase() {

    abstract fun songDao(): SongDao
    abstract fun albumDao(): AlbumDao
    abstract fun artistDao(): ArtistDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun albumPlayHistoryDao(): AlbumPlayHistoryDao
    abstract fun albumTrackProgressDao(): AlbumTrackProgressDao
    abstract fun albumTagDao(): AlbumTagDao

    companion object {
        @Volatile
        private var INSTANCE: CalmMusicDatabase? = null

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE songs ADD COLUMN discNumber INTEGER")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE songs ADD COLUMN releaseYear INTEGER")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE songs ADD COLUMN localLastModifiedMillis INTEGER")
                db.execSQL("ALTER TABLE songs ADD COLUMN localFileSizeBytes INTEGER")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE songs ADD COLUMN genre TEXT")
                db.execSQL("ALTER TABLE songs ADD COLUMN genreMetadataVersion INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS album_play_history (" +
                        "albumId TEXT NOT NULL, " +
                        "lastPlayedAtMillis INTEGER NOT NULL, " +
                        "PRIMARY KEY(albumId))"
                )
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE songs ADD COLUMN lyrics TEXT")
            }
        }

        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS album_track_progress (" +
                        "trackId TEXT NOT NULL, " +
                        "albumId TEXT NOT NULL, " +
                        "completionType TEXT NOT NULL, " +
                        "completedAtMillis INTEGER NOT NULL, " +
                        "PRIMARY KEY(trackId))"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_album_track_progress_albumId ON album_track_progress(albumId)")
                // Previous history recorded a timestamp after any single track.
                // Clear those timestamps so the new all-tracks rule starts cleanly.
                db.execSQL("DELETE FROM album_play_history")
            }
        }

        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE albums ADD COLUMN artistSortName TEXT")
                db.execSQL("ALTER TABLE artists ADD COLUMN artistSortName TEXT")
            }
        }

        private val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS album_tags (albumId TEXT NOT NULL, tagName TEXT NOT NULL, createdAtMillis INTEGER NOT NULL, PRIMARY KEY(albumId, tagName))")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_album_tags_tagName ON album_tags(tagName)")
            }
        }

        fun getDatabase(context: Context): CalmMusicDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CalmMusicDatabase::class.java,
                    "calmmusic.db",
                )
                    .addMigrations(MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
