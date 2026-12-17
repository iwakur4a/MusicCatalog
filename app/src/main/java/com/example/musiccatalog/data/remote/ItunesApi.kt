package com.example.musiccatalog.data.remote

import com.example.musiccatalog.data.model.ItunesResponse
import retrofit2.http.GET
import retrofit2.http.Query


interface ItunesApi{
    // Относительный адрес объединяется с baseUrl из RetrofitInstance
    @GET("search")
    suspend fun searchTrack(
        @Query("term") term: String,
        // Остальные параметры задают регион и формат результатов поиска
        @Query("country") country: String = "US",
        @Query("media") media: String = "music",
        @Query("entity") entity: String = "song",
        @Query("limit") limit: Int = 25
    ): ItunesResponse
}