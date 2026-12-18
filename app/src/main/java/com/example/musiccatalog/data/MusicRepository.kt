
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
    // Передача названий в API
    suspend fun searchTracks(query: String) =
        RetrofitInstance.api.searchTrack(query)

        
    suspend fun searchArtists(query: String): ArtistResponse {
        return RetrofitInstance.api.searchArtist(query)
    }
    

    // Передача id в API
    suspend fun getArtistAlbums(artistId: Long) =
        RetrofitInstance.api.lookupAlbums(artistId)

    // Получение подробностей трека
    suspend fun getTrackDetails(trackId: Long) =
        RetrofitInstance.api.lookupTrack(trackId)

    // Получение треков альбома
    suspend fun getAlbumTracks(collectionId: Long) =
        RetrofitInstance.api.lookupAlbumTracks(collectionId)
    
    
    // Работа с плейлистами в базе данных
    fun getAllPlaylists(): Flow<List<Playlist>> =
        playlistDao.getAllPlaylists()

        
    suspend fun insertPlaylist(playlist: Playlist) =
        playlistDao.insertPlaylist(playlist)

        
    suspend fun updatePlaylist(playlist: Playlist) =
        playlistDao.updatePlaylist(playlist)

        
    suspend fun deletePlaylist(playlist: Playlist) =
        playlistDao.deletePlaylist(playlist)
    
        
    // Работа с треками плейлистов
    fun getPlaylistTracks(playlistId: Int): Flow<List<PlaylistTrack>> =
        playlistTrackDao.getPlaylistTracks(playlistId)


    suspend fun insertTrack(track: PlaylistTrack) =
        playlistTrackDao.insertTrack(track)


    suspend fun deleteTrack(playlistId: Int, trackId: Long) =
        playlistTrackDao.deleteTrack(playlistId, trackId)
    
    
    // Работа с избранным
    fun getFavoriteTracks(): Flow<List<FavoriteTrack>> =
        favoriteTrackDao.getFavoriteTracks()


    suspend fun insertFavorite(track: FavoriteTrack) =
        favoriteTrackDao.insertFavorite(track)


    suspend fun deleteFavorite(track: FavoriteTrack) =
        favoriteTrackDao.deleteFavorite(track)


    suspend fun isFavorite(trackId: Long): Boolean =
        favoriteTrackDao.isFavorite(trackId)
}
