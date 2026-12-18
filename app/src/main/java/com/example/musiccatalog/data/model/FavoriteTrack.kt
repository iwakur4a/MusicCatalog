
package com.example.musiccatalog.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Избранные треки
@Entity(tableName = "favorite_tracks")
data class FavoriteTrack(
    @PrimaryKey
    val trackId: Long,
    val trackName: String?,
    val artistName: String?,
    val collectionName: String?,
    val artworkUrl100: String?,
    val previewUrl: String?
)
