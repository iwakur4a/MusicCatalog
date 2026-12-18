
package com.example.musiccatalog.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.musiccatalog.data.model.Playlist
import kotlinx.coroutines.flow.Flow

// Интерфейс для работы с таблицей
@Dao
interface PlaylistDao {

    @Query("SELECT * FROM playlists ORDER BY name ASC")
    fun getAllPlaylists(): Flow<List<Playlist>> // Список плейлистов

    @Insert // Добавить
    suspend fun insertPlaylist(playlist: Playlist)

    @Update // Обновить
    suspend fun updatePlaylist(playlist: Playlist)

    @Delete // Удалить
    suspend fun deletePlaylist(playlist: Playlist)
}
