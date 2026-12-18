package com.example.musiccatalog.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// База данных
@Entity(tableName = "playlists")
data class Playlist(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String
)