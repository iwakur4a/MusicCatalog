
package com.example.musiccatalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.musiccatalog.data.model.Track
import com.example.musiccatalog.ui.theme.MusicCatalogTheme
import com.example.musiccatalog.ui.viewmodel.SearchViewModel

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
fun SearchScreen(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel()
) {
    // Состояния ViewModel читаются экраном и автоматически обновляют интерфейс
    val tracks = viewModel.tracks
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    var searchQuery by remember { mutableStateOf("") }

    // Отдельное состояние для выбранного элемента списка
    var selectedTrack by remember { mutableStateOf<Track?>(null) }

    Column(modifier = modifier.padding(16.dp)) {

        // Если трек не выбран — показываем каталог
        if (selectedTrack == null) {

            Text("MusicCatalog")

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Поиск музыки") }
            )

            if (searchQuery.isEmpty()) {
                Text("Что ищем")
            } else {
                Text("Ищем $searchQuery")

                Button(onClick = { searchQuery = "" }) {
                    Text("Очистить")
                }
            }

            Button(
                onClick = { viewModel.search(searchQuery) }
            ) {
                Text("Найти")
            }

            if (isLoading) {
                CircularProgressIndicator()
            }

            if (errorMessage != null) {
                Text("Ошибка: $errorMessage")
            }

            Text("Найдено треков: ${tracks.size}")

            // LazyColumn создаёт элементы списка только для видимой части результата
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(tracks) { track ->

                    Card(
                        onClick = { selectedTrack = track },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AsyncImage(
                                model = track.artworkUrl100,
                                contentDescription = "Обложка трека",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(track.trackName ?: "Без названия")
                                Text(track.artistName ?: "Неизвестный испольнитель")
                                Text(track.collectionName ?: "Альбом неизвестен")
                            }
                        }
                    }
                }
            }

        } else {

            // Экран подробной информации о треке
            Text("Подробности трека")

            AsyncImage(
                model = selectedTrack?.artworkUrl100,
                contentDescription = "Обложка трека",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Text(selectedTrack?.trackName ?: "Без названия")
            Text(selectedTrack?.artistName ?: "Неизвестный исполнитель")
            Text(selectedTrack?.collectionName ?: "Альбом неизвестен")

            Button( 
                onClick = { selectedTrack = null }
            ) {
                Text("Назад")
            }
        }
    }
}
