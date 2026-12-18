
package com.example.musiccatalog.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.musiccatalog.data.model.Playlist
import kotlinx.coroutines.flow.Flow

// Інтерфейс для роботи з таблицею
@Dao
interface PlaylistDao {

    @Query("SELECT * FROM playlists ORDER BY name ASC")
    fun getAllPlaylists(): Flow<List<Playlist>> // Список плейлістів

    @Insert // Додати
    suspend fun insertPlaylist(playlist: Playlist)

    @Update // Оновити
    suspend fun updatePlaylist(playlist: Playlist)

    @Delete // Видалити
    suspend fun deletePlaylist(playlist: Playlist)
}
