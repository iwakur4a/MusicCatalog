
package com.example.musiccatalog.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.musiccatalog.data.model.FavoriteTrack
import kotlinx.coroutines.flow.Flow

// Интерфейс для работы с избранным
@Dao
interface FavoriteTrackDao{

    @Query("SELECT * FROM favorite_tracks ORDER BY trackName ASC")
    fun getFavoriteTracks(): Flow<List<FavoriteTrack>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavorite(track: FavoriteTrack)

    @Delete
    suspend fun deleteFavorite(track: FavoriteTrack)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_tracks WHERE trackId = :trackId)")
    suspend fun isFavorite(trackId: Long): Boolean
}
