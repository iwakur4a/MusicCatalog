
package com.example.musiccatalog.data.remote

import com.example.musiccatalog.data.model.ArtistResponse
import com.example.musiccatalog.data.model.ItunesResponse
import com.example.musiccatalog.data.model.AlbumResponse
import retrofit2.http.GET
import retrofit2.http.Query


interface ItunesApi{
    // Відносна адреса об’єднується з baseUrl з RetrofitInstance
    @GET("search")
    suspend fun searchTrack( // Пошук треків
        @Query("term") term: String,
        // Решта параметрів задають регіон і формат результатів пошуку
        @Query("country") country: String = "US",
        @Query("media") media: String = "music",
        @Query("entity") entity: String = "song",
        @Query("limit") limit: Int = 25
    ): ItunesResponse

    @GET("search")
    suspend fun searchArtist( // Пошук виконавців
        @Query("term") term: String,
        @Query("country") country: String = "US",
        @Query("entity") entity: String = "musicArtist",
        @Query("limit") limit: Int = 25
    ): ArtistResponse

    @GET("lookup")
    suspend fun lookupAlbums( // Отримання альбомів за виконавцями
        @Query("id") artistId: Long,
        @Query("entity") entity: String = "album"
    ): AlbumResponse

    @GET("lookup")
    suspend fun lookupTrack( // Отримання подробиць треку
        @Query("id") trackId: Long
    ): ItunesResponse

    @GET("lookup")
    suspend fun lookupAlbumTracks( // Отримання треків альбому
        @Query("id") collectionId: Long,
        @Query("entity") entity: String = "song"
    ): ItunesResponse
}
