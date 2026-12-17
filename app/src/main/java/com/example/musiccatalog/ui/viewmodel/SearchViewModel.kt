package com.example.musiccatalog.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.musiccatalog.data.MusicRepository
import com.example.musiccatalog.data.model.Track
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue


class SearchViewModel: ViewModel(){
    private val repository = MusicRepository()
    
    // Состояние экрана хранится в ViewModel и обновляется через Compose
    var tracks by mutableStateOf<List<Track>>(emptyList())
        private set
    
    // Показывает, выполняется ли запрос
    var isLoading by mutableStateOf(false)
        private set
    
    // Хранит текст ошибки для отображения на экране
    var errorMessage by mutableStateOf<String?>(null)
        private set
    
    
    fun search(query: String){
        if (query.isBlank()) return
        
        // Запрос привязан к ViewModel
        viewModelScope.launch { 
            isLoading = true
            errorMessage = null
            
            // finally сбрасывает индикатор загрузки при любом результате запроса
            try{
                tracks = repository.searchTracks(query).results
            }
            catch(e: Exception){
                errorMessage = e.message ?: "Неизвестная ошибка"
            }
            finally{
                isLoading = false
            }
        }
    }
        
}