
package com.example.musiccatalog.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.musiccatalog.data.model.Playlist
import com.example.musiccatalog.data.model.PlaylistTrack
import com.example.musiccatalog.data.model.FavoriteTrack

@Database(
    entities = [Playlist::class, PlaylistTrack::class, FavoriteTrack::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase(){

    abstract fun playlistDao(): PlaylistDao
    abstract fun playlistTrackDao(): PlaylistTrackDao
    abstract fun favoriteTrackDao(): FavoriteTrackDao

    companion object{
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2){
            override fun migrate(database: SupportSQLiteDatabase){
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS playlist_tracks (
                        playlistId INTEGER NOT NULL,
                        trackId INTEGER NOT NULL,
                        trackName TEXT,
                        artistName TEXT,
                        collectionName TEXT,
                        artworkUrl100 TEXT,
                        previewUrl TEXT,
                        PRIMARY KEY(playlistId, trackId),
                        FOREIGN KEY(playlistId) REFERENCES playlists(id)
                        ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())

                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_playlist_tracks_playlistId ON playlist_tracks(playlistId)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3){
            override fun migrate(database: SupportSQLiteDatabase){
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS favorite_tracks (
                        trackId INTEGER NOT NULL,
                        trackName TEXT,
                        artistName TEXT,
                        collectionName TEXT,
                        artworkUrl100 TEXT,
                        previewUrl TEXT,
                        PRIMARY KEY(trackId)
                    )
                """.trimIndent())
            }
        }

        fun getDatabase(context: Context): AppDatabase{
            return INSTANCE ?: synchronized(this){
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "music_catalog_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
