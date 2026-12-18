
package com.example.musiccatalog.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.musiccatalog.data.AppDatabase
import com.example.musiccatalog.data.MusicRepository
import com.example.musiccatalog.data.model.Track
import com.example.musiccatalog.data.model.Artist
import com.example.musiccatalog.data.model.Album
import com.example.musiccatalog.data.model.Playlist
import com.example.musiccatalog.data.model.PlaylistTrack
import com.example.musiccatalog.data.model.FavoriteTrack
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch


class SearchViewModel(application: Application) : AndroidViewModel(application){
    private val database = AppDatabase.getDatabase(application)
    private val repository = MusicRepository(
        database.playlistDao(),
        database.playlistTrackDao(),
        database.favoriteTrackDao()
    )
    
    // Стан екрана зберігається у ViewModel і оновлюється через Compose
    var tracks by mutableStateOf<List<Track>>(emptyList())
        private set
    var artists by mutableStateOf<List<Artist>>(emptyList())
        private set
    var albums by mutableStateOf<List<Album>>(emptyList())
        private set

    // Подробиці вибраного треку
    var trackDetails by mutableStateOf<Track?>(null)
        private set

    // Треки вибраного альбому
    var albumTracks by mutableStateOf<List<Track>>(emptyList())
        private set
    
    // Показує, чи виконується запит
    var isLoading by mutableStateOf(false)
        private set
    
    // Зберігає текст помилки для відображення на екрані
    var errorMessage by mutableStateOf<String?>(null)
        private set
    
    // Плейлісти
    val playlists: Flow<List<Playlist>> = repository.getAllPlaylists()

    // Обрані треки
    val favoriteTracks: Flow<List<FavoriteTrack>> = repository.getFavoriteTracks()

    
    // Створення плейліста
    fun createPlaylist(name: String) {
        if (name.isBlank()) return

        viewModelScope.launch {
            repository.insertPlaylist(
                Playlist(name = name.trim())
            )
        }
    }
    
    
    // Видалення плейліста
    fun deletePlaylist(playlist: Playlist) {
        viewModelScope.launch {
            repository.deletePlaylist(playlist)
        }
    }

    
    // Перейменування плейліста
    fun renamePlaylist(playlist: Playlist, newName: String) {
        if (newName.isBlank()) return

        viewModelScope.launch {
            repository.updatePlaylist(
                playlist.copy(name = newName.trim())
            )
        }
    }

    
    // Пошук треків
    fun search(query: String){
        if (query.isBlank()) return
        
        viewModelScope.launch { 
            isLoading = true
            errorMessage = null
            
            try{
                tracks = repository.searchTracks(query).results
            }
            catch(e: Exception){
                errorMessage = e.message ?: "Невідома помилка"
            }
            finally{
                isLoading = false
            }
        }
    }


    fun searchArtists(query: String) {
        if (query.isBlank()) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try{
                artists = repository.searchArtists(query).results
            }
            catch (e: Exception) {
                errorMessage = e.message ?: "Невідома помилка"
            }
            finally {
                isLoading = false
            }
        }
    }


    fun loadArtistAlbums(artistId: Long){
        viewModelScope.launch{
            isLoading = true
            errorMessage = null
            
            try{
                albums = repository.getArtistAlbums(artistId).results
                    .filter{it.collectionId != null}
            }
            catch (e: Exception){
                errorMessage = e.message ?: "Невідома помилка"
            }
            finally{
                isLoading = false
            }
        }
    }


    // Отримання подробиць треку
    fun loadTrackDetails(trackId: Long){
        viewModelScope.launch{
            trackDetails = null
            isLoading = true
            errorMessage = null

            try{
                trackDetails = repository.getTrackDetails(trackId).results
                    .firstOrNull {it.trackId == trackId}
            }
            catch (e: Exception){
                errorMessage = e.message ?: "Не вдалося завантажити подробиці треку"
            }
            finally{
                isLoading = false
            }
        }
    }


    // Отримання треків альбому
    fun loadAlbumTracks(collectionId: Long){
        viewModelScope.launch{
            albumTracks = emptyList()
            isLoading = true
            errorMessage = null

            try{
                albumTracks = repository.getAlbumTracks(collectionId).results
                    .filter {it.trackId != null}
            }
            catch (e: Exception){
                errorMessage = e.message ?: "Не вдалося завантажити треки альбому"
            }
            finally{
                isLoading = false
            }
        }
    }
    
    
    // Отримання треків конкретного плейліста
    fun getPlaylistTracks(playlistId: Int): Flow<List<PlaylistTrack>> {
        return repository.getPlaylistTracks(playlistId)
    }


    // Додавання треку до плейліста
    fun addTrackToPlaylist(track: Track, playlistId: Int) {
        val trackId = track.trackId ?: return

        viewModelScope.launch {
            repository.insertTrack(
                PlaylistTrack(
                    playlistId = playlistId,
                    trackId = trackId,
                    trackName = track.trackName,
                    artistName = track.artistName,
                    collectionName = track.collectionName,
                    artworkUrl100 = track.artworkUrl100,
                    previewUrl = track.previewUrl
                )
            )
        }
    }


    // Видалення треку з плейліста
    fun removeTrackFromPlaylist(playlistId: Int, trackId: Long) {
        viewModelScope.launch {
            repository.deleteTrack(playlistId, trackId)
        }
    }
    
    
    // Додавання треку до обраного
    fun addToFavorites(track: Track) {
        val trackId = track.trackId ?: return

        viewModelScope.launch {
            repository.insertFavorite(
                FavoriteTrack(
                    trackId = trackId,
                    trackName = track.trackName,
                    artistName = track.artistName,
                    collectionName = track.collectionName,
                    artworkUrl100 = track.artworkUrl100,
                    previewUrl = track.previewUrl
                )
            )
        }
    }


    // Видалення з обраного
    fun removeFromFavorites(track: FavoriteTrack) {
        viewModelScope.launch {
            repository.deleteFavorite(track)
        }
    }


    // Перевірка, чи знаходиться трек в обраному
    suspend fun isFavorite(trackId: Long): Boolean {
        return repository.isFavorite(trackId)
    }
    
    
    fun clearTrackDetails(){
        trackDetails = null
    }
}
