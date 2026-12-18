package com.example.musiccatalog.data.model

data class Album(
    val collectionId: Long?,
    val collectionName: String?,
    val artistName: String?,
    val artworkUrl100: String?,
    val releaseDate: String?,
    val trackCount: Int?
)