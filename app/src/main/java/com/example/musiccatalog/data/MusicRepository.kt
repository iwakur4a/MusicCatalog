
package com.example.musiccatalog.data

import com.example.musiccatalog.data.remote.RetrofitInstance
import com.example.musiccatalog.data.model.ArtistResponse
import com.example.musiccatalog.data.model.Playlist
import com.example.musiccatalog.data.model.PlaylistTrack
import com.example.musiccatalog.data.model.FavoriteTrack
import kotlinx.coroutines.flow.Flow


class MusicRepository(
    private val playlistDao: PlaylistDao,
    private val playlistTrackDao: PlaylistTrackDao,
    private val favoriteTrackDao: FavoriteTrackDao
    ){
    // Передача назв до API
    suspend fun searchTracks(query: String) =
        RetrofitInstance.api.searchTrack(query)

        
    suspend fun searchArtists(query: String): ArtistResponse {
        return RetrofitInstance.api.searchArtist(query)
    }
    

    // Передача id до API
    suspend fun getArtistAlbums(artistId: Long) =
        RetrofitInstance.api.lookupAlbums(artistId)

    // Отримання подробиць треку
    suspend fun getTrackDetails(trackId: Long) =
        RetrofitInstance.api.lookupTrack(trackId)

    // Отримання треків альбому
    suspend fun getAlbumTracks(collectionId: Long) =
        RetrofitInstance.api.lookupAlbumTracks(collectionId)
    
    
    // Робота з плейлістами в базі даних
    fun getAllPlaylists(): Flow<List<Playlist>> =
        playlistDao.getAllPlaylists()

        
    suspend fun insertPlaylist(playlist: Playlist) =
        playlistDao.insertPlaylist(playlist)

        
    suspend fun updatePlaylist(playlist: Playlist) =
        playlistDao.updatePlaylist(playlist)

        
    suspend fun deletePlaylist(playlist: Playlist) =
        playlistDao.deletePlaylist(playlist)
    
        
    // Робота з треками плейлістів
    fun getPlaylistTracks(playlistId: Int): Flow<List<PlaylistTrack>> =
        playlistTrackDao.getPlaylistTracks(playlistId)


    suspend fun insertTrack(track: PlaylistTrack) =
        playlistTrackDao.insertTrack(track)


    suspend fun deleteTrack(playlistId: Int, trackId: Long) =
        playlistTrackDao.deleteTrack(playlistId, trackId)
    
    
    // Робота з обраним
    fun getFavoriteTracks(): Flow<List<FavoriteTrack>> =
        favoriteTrackDao.getFavoriteTracks()


    suspend fun insertFavorite(track: FavoriteTrack) =
        favoriteTrackDao.insertFavorite(track)


    suspend fun deleteFavorite(track: FavoriteTrack) =
        favoriteTrackDao.deleteFavorite(track)


    suspend fun isFavorite(trackId: Long): Boolean =
        favoriteTrackDao.isFavorite(trackId)
}
