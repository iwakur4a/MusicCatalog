package com.example.musiccatalog.data.model

data class AlbumResponse(
    val resultCount: Int,
    val results: List<Album>
)