
package com.example.musiccatalog.data.remote

import com.example.musiccatalog.data.model.ArtistResponse
import com.example.musiccatalog.data.model.ItunesResponse
import com.example.musiccatalog.data.model.AlbumResponse
import retrofit2.http.GET
import retrofit2.http.Query


interface ItunesApi{
    // Относительный адрес объединяется с baseUrl из RetrofitInstance
    @GET("search")
    suspend fun searchTrack( // Поиск треков
        @Query("term") term: String,
        // Остальные параметры задают регион и формат результатов поиска
        @Query("country") country: String = "US",
        @Query("media") media: String = "music",
        @Query("entity") entity: String = "song",
        @Query("limit") limit: Int = 25
    ): ItunesResponse

    @GET("search")
    suspend fun searchArtist( // Поиск исполнителей
        @Query("term") term: String,
        @Query("country") country: String = "US",
        @Query("entity") entity: String = "musicArtist",
        @Query("limit") limit: Int = 25
    ): ArtistResponse

    @GET("lookup")
    suspend fun lookupAlbums( // Получение альбомов по исполнителям
        @Query("id") artistId: Long,
        @Query("entity") entity: String = "album"
    ): AlbumResponse

    @GET("lookup")
    suspend fun lookupTrack( // Получение подробностей трека
        @Query("id") trackId: Long
    ): ItunesResponse

    @GET("lookup")
    suspend fun lookupAlbumTracks( // Получение треков альбома
        @Query("id") collectionId: Long,
        @Query("entity") entity: String = "song"
    ): ItunesResponse
}
