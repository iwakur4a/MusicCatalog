package com.example.musiccatalog.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.musiccatalog.data.model.PlaylistTrack
import kotlinx.coroutines.flow.Flow


// Інтерфейс для роботи з треками плейлістів
@Dao
interface PlaylistTrackDao{

    @Query("SELECT * FROM playlist_tracks WHERE playlistId = :playlistId")
    fun getPlaylistTracks(playlistId: Int): Flow<List<PlaylistTrack>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrack(track: PlaylistTrack)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun deleteTrack(playlistId: Int, trackId: Long)
}