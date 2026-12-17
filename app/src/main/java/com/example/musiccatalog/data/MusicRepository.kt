package com.example.musiccatalog.data

import com.example.musiccatalog.data.remote.RetrofitInstance


class MusicRepository{
    suspend fun searchTracks(query: String) =
        RetrofitInstance.api.searchTrack(query)
}