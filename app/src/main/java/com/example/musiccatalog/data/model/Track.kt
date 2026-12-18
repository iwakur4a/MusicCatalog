package com.example.musiccatalog.data.model

data class Track(
    val trackId: Long?,
    val trackName: String?,
    val artistName: String?,
    val collectionName: String?,
    val artworkUrl100: String?,
    val previewUrl: String?,
    val primaryGenreName: String? = null,
    val releaseDate: String? = null,
    val trackTimeMillis: Long? = null,
    val trackNumber: Int? = null,
    val discNumber: Int? = null,
    val country: String? = null,
    val kind: String? = null,
    val trackViewUrl: String? = null,
    val collectionViewUrl: String? = null
)
