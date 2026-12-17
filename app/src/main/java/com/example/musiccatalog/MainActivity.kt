package com.example.musiccatalog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Button

import androidx.compose.foundation.layout.height
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.musiccatalog.ui.theme.MusicCatalogTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.musiccatalog.ui.viewmodel.SearchViewModel
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.musiccatalog.data.model.Track

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MusicCatalogTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SearchScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun SearchScreen(modifier: Modifier = Modifier,
                 viewModel: SearchViewModel = viewModel()){
    // Состояния ViewModel читаются экраном и автоматически обновляют интерфейс
    val tracks = viewModel.tracks
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    var searchQuery by remember {mutableStateOf("")}
    // Отдельное состояние для выбранного элемента списка
    var selectedTrack by remember {mutableStateOf<Track?>(null)}

    Column(modifier = modifier.padding(16.dp)){
        Text("MusicCatalog")
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = searchQuery,
            onValueChange = {searchQuery = it},
            label = {Text("Поиск музыки")}
        )
        if (searchQuery.isEmpty()){
                Text("чо искать")
        } else{
            Text("ищем $searchQuery")
            Button(onClick = {searchQuery = ""}){Text("Очистить")}
        }
        Button(
            onClick = {viewModel.search(searchQuery)}
        ){Text("найти")}
        if (isLoading){
            CircularProgressIndicator()
        }
        if (errorMessage != null){
            Text("ошибка: $errorMessage")
        }

        Text("найдено треков: ${tracks.size}")

        // LazyColumn создаёт элементы списка только для видимой части результата
        LazyColumn(modifier = Modifier.weight(1f)){
            items(tracks){track->
                Card(
                    onClick = {selectedTrack = track},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ){
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ){
                    AsyncImage(
                        model = track.artworkUrl100,
                        contentDescription = "обложка трека",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Column(
                        modifier = Modifier.weight(1f)
                    ){
                        Text(track.trackName ?: "без названия")
                        Text(track.artistName ?: "неизвестен")
                        Text(track.collectionNmae ?: "немае")
                    }}
                }
            }
        }
    }
}

