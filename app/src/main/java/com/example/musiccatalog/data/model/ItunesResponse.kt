package com.example.musiccatalog.data.model

data class ItunesResponse(
    val resultCount: Int,
    val results: List<Track>
)