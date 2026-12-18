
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
import com.example.musiccatalog.data.model.Artist
import com.example.musiccatalog.data.model.Playlist
import com.example.musiccatalog.data.model.PlaylistTrack
import com.example.musiccatalog.data.model.FavoriteTrack
import com.example.musiccatalog.data.model.Album
import com.example.musiccatalog.ui.theme.MusicCatalogTheme
import com.example.musiccatalog.ui.viewmodel.SearchViewModel
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow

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
    val artists = viewModel.artists
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val playlists by viewModel.playlists.collectAsState(initial = emptyList())
    val favoriteTracks by viewModel.favoriteTracks.collectAsState(initial = emptyList())

    var searchQuery by remember {mutableStateOf("")}
    var searchType by remember {mutableStateOf(0)}
    var newPlaylistName by remember {mutableStateOf("")}

    // Отдельное состояние для выбранного элемента списка
    var selectedTrack by remember {mutableStateOf<Track?>(null)}
    var selectedArtist by remember {mutableStateOf<Artist?>(null)}
    var selectedPlaylist by remember {mutableStateOf<Playlist?>(null)}
    var selectedAlbum by remember {mutableStateOf<Album?>(null)}

    // Загрузка треков выбранного плейлиста
    val playlistTracksFlow = remember(selectedPlaylist?.id) {
        selectedPlaylist?.let {
            viewModel.getPlaylistTracks(it.id)
        }
    }

    val playlistTracks = playlistTracksFlow
        ?.collectAsState(initial = emptyList())
        ?.value ?: emptyList()

    val albumTracks = viewModel.albumTracks

    val openTrack: (Track) -> Unit = { track ->
        selectedTrack = track
        track.trackId?.let {
            viewModel.loadTrackDetails(it)
        }
    }

    Column(modifier = modifier.padding(16.dp)) {

        // Если элемент не выбран — показываем каталог
        if (selectedTrack == null && selectedArtist == null && selectedPlaylist == null && selectedAlbum == null){

            Text("MusicCatalog")

            TabRow(selectedTabIndex = searchType){
                Tab(
                    selected = searchType == 0,
                    onClick = {searchType = 0},
                    text = {Text("Треки")}
                )

                Tab(
                    selected = searchType == 1,
                    onClick = {searchType = 1},
                    text = {Text("Исполнители")}
                )

                Tab(
                    selected = searchType == 2,
                    onClick = {searchType = 2},
                    text = {Text("Плейлисты")}
                )
                Tab(
                    selected = searchType == 3,
                    onClick = {searchType = 3},
                    text = {Text("Избранное")}
                )
            }

            // Вкладка плейлистов
            if (searchType == 2){

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = newPlaylistName,
                    onValueChange = {newPlaylistName = it},
                    label = {Text("Название плейлиста")},
                    singleLine = true
                )

                Button(
                    onClick = {
                        viewModel.createPlaylist(newPlaylistName)
                        newPlaylistName = ""
                    },
                    enabled = newPlaylistName.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ){
                    Text("Создать плейлист")
                }

                if (playlists.isEmpty()){
                    Text("Плейлистов пока нет")
                }
                else {
                    LazyColumn(modifier = Modifier.weight(1f)){
                        items(playlists, key = {it.id}){ playlist ->

                            PlaylistItem(
                                playlist = playlist,
                                onOpen = {
                                    selectedPlaylist = playlist
                                },
                                onDelete = {
                                    viewModel.deletePlaylist(playlist)
                                }
                            )
                        }
                    }
                }
            }
            else if (searchType == 3){

                if (favoriteTracks.isEmpty()){
                    Text("Избранного пока нет")
                }
                else {
                    LazyColumn(modifier = Modifier.weight(1f)){
                        items(favoriteTracks, key = {it.trackId}) { track ->

                            FavoriteTrackItem(
                                track = track,
                                onOpen = {
                                    openTrack(
                                        Track(
                                            trackId = track.trackId,
                                            trackName = track.trackName,
                                            artistName = track.artistName,
                                            collectionName = track.collectionName,
                                            artworkUrl100 = track.artworkUrl100,
                                            previewUrl = track.previewUrl
                                        )
                                    )
                                },
                                onDelete = {
                                    viewModel.removeFromFavorites(track)
                                }
                            )
                        }
                    }
                }
            }

            // Вкладки треков и исполнителей
            else{

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = searchQuery,
                    onValueChange = {searchQuery = it},
                    label = {Text("Поиск музыки")}
                )

                if (searchQuery.isEmpty()) {
                    Text("Что ищем")
                }
                else {
                    Text("Ищем $searchQuery")

                    Button(onClick = {searchQuery = ""}){
                        Text("Очистить")
                    }
                }

                Button(
                    onClick = {
                        if (searchType == 0){
                            viewModel.search(searchQuery)
                        }
                        else{
                            viewModel.searchArtists(searchQuery)
                        }
                    }
                ){
                    Text("найти")
                }

                if (isLoading){
                    CircularProgressIndicator()
                }

                if (errorMessage != null){
                    Text("Ошибка: $errorMessage")
                }

                // LazyColumn создаёт элементы списка только для видимой части результата
                LazyColumn(modifier = Modifier.weight(1f)) {

                    if (searchType == 0){
                        items(tracks) { track ->

                            Card(
                                onClick = { openTrack(track) },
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
                                        contentDescription = "Обложка трека",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(100.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ){
                                        Text(track.trackName ?: "Без названия")
                                        Text(track.artistName ?: "Неизвестный исполнитель")
                                        Text(track.collectionName ?: "Альбом неизвестен")
                                    }
                                }
                            }
                        }
                    }
                    else{
                        items(artists){ artist ->
                            Card(
                                onClick = {
                                    selectedArtist = artist
                                    artist.artistId?.let {
                                        viewModel.loadArtistAlbums(it)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ){
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ){
                                    Column{
                                        Text(artist.artistName ?: "Неизвестный исполнитель")
                                        Text(artist.primaryGenreName ?: "Жанр неизвестен")
                                    }
                                }
                            }
                        }
                    }
                }
            }

        }

        // Подробности трека
        else if (selectedTrack != null) {

            val track = viewModel.trackDetails ?: selectedTrack!!

            if (isLoading && viewModel.trackDetails == null){
                CircularProgressIndicator()
            }

            if (errorMessage != null){
                Text("Ошибка: $errorMessage")
            }

            Text("Подробности трека")

            AsyncImage(
                model = track.artworkUrl100,
                contentDescription = "Обложка трека",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Text(track.trackName ?: "Без названия")
            Text(track.artistName ?: "Неизвестный исполнитель")
            Text(track.collectionName ?: "Альбом неизвестен")
            Text("Дополнительная информация")
            Text("Жанр: ${track.primaryGenreName ?: "Неизвестен"}")
            Text("Дата выпуска: ${track.releaseDate?.take(10) ?: "Неизвестна"}")
            Text("Продолжительность: ${track.trackTimeMillis?.let {
                val minutes = it / 60000
                val seconds = (it % 60000) / 1000
                "%d:%02d".format(minutes, seconds)
            } ?: "Неизвестна"}")
            Text("Номер трека: ${track.trackNumber ?: "Неизвестен"}")
            Text("Диск: ${track.discNumber ?: "Неизвестен"}")
            Text("Страна: ${track.country ?: "Неизвестна"}")
            Text("Тип: ${track.kind ?: "Неизвестен"}")

            val isFavorite = favoriteTracks.any {it.trackId == track.trackId}

            Button(
                onClick = {
                    if (isFavorite){
                        favoriteTracks.find {it.trackId == track.trackId}?.let{
                            viewModel.removeFromFavorites(it)
                        }
                    }
                    else{
                        viewModel.addToFavorites(track)
                    }
                },
                enabled = track.trackId != null
            ){
                Text(if (isFavorite) "Удалить из избранного" else "В избранное")
            }

            Text("Добавить в плейлист")

            if (playlists.isEmpty()){
                Text("Сначала создай плейлист")
            }
            else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ){
                    items(playlists, key = {it.id}) { playlist ->

                        Button(
                            onClick = {
                                viewModel.addTrackToPlaylist(track, playlist.id)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ){
                            Text(playlist.name)
                        }
                    }
                }
            }

            Button(
                onClick = {
                    selectedTrack = null
                    viewModel.clearTrackDetails()
                }
            ){
                Text("Назад")
            }
        }

        // Подробности альбома
        else if (selectedAlbum != null) {

            Text("Подробности альбома")

            AsyncImage(
                model = selectedAlbum!!.artworkUrl100,
                contentDescription = "Обложка альбома",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Text(selectedAlbum!!.collectionName ?: "Без названия")
            Text(selectedAlbum!!.artistName ?: "Неизвестный исполнитель")
            Text("Год выпуска: ${selectedAlbum!!.releaseDate?.take(4) ?: "Неизвестен"}")
            Text("Количество треков: ${selectedAlbum!!.trackCount ?: 0}")
            Text("Треки альбома")

            if (isLoading && albumTracks.isEmpty()){
                CircularProgressIndicator()
            }

            if (errorMessage != null){
                Text("Ошибка: $errorMessage")
            }

            if (albumTracks.isEmpty() && !isLoading){
                Text("Треки не найдены")
            }
            else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ){
                    items(albumTracks, key = {it.trackId ?: 0L}) { track ->

                        Card(
                            onClick = {openTrack(track)},
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ){
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ){
                                Column(
                                    modifier = Modifier.weight(1f)
                                ){
                                    Text(track.trackName ?: "Без названия")
                                    Text(track.artistName ?: "Неизвестный исполнитель")
                                    Text(track.trackTimeMillis?.let {
                                        val minutes = it / 60000
                                        val seconds = (it % 60000) / 1000
                                        "%d:%02d".format(minutes, seconds)
                                    } ?: "Продолжительность неизвестна")
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {selectedAlbum = null}
            ){
                Text("Назад")
            }
        }

        // Содержимое выбранного плейлиста
        else if (selectedPlaylist != null) {

            Text("Плейлист")
            Text(selectedPlaylist!!.name)

            if (playlistTracks.isEmpty()){
                Text("В этом плейлисте пока нет треков")
            }
            else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ){
                    items(playlistTracks, key = {it.trackId}) { track ->

                        PlaylistTrackItem(
                            track = track,
                            onOpen = {
                                openTrack(
                                    Track(
                                        trackId = track.trackId,
                                        trackName = track.trackName,
                                        artistName = track.artistName,
                                        collectionName = track.collectionName,
                                        artworkUrl100 = track.artworkUrl100,
                                        previewUrl = track.previewUrl
                                    )
                                )
                            },
                            onDelete = {
                                viewModel.removeTrackFromPlaylist(
                                    selectedPlaylist!!.id,
                                    track.trackId
                                )
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {selectedPlaylist = null}
            ){
                Text("Назад")
            }
        }

        // Подробности исполнителя
        else if (selectedArtist != null) {

            Text("Подробности исполнителя")

            Text(selectedArtist?.artistName ?: "Неизвестный исполнитель")
            Text(selectedArtist?.primaryGenreName ?: "Жанр неизвестен")
            Text("Альбомы")

            if (isLoading){
                CircularProgressIndicator()
            }

            if (errorMessage != null){
                Text("Ошибка: $errorMessage")
            }

            LazyColumn(
                modifier = Modifier.weight(1f)
            ){
                items(viewModel.albums) { album ->
                    Card(
                        onClick = {
                            selectedAlbum = album
                            album.collectionId?.let {
                                viewModel.loadAlbumTracks(it)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ){
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ){
                            AsyncImage(
                                model = album.artworkUrl100,
                                contentDescription = null,
                                modifier = Modifier.size(70.dp)
                            )

                            Column(
                                modifier = Modifier.padding(start = 12.dp)
                            ){
                                Text(album.collectionName ?: "Без названия")
                                Text(album.releaseDate?.take(4) ?: "Год неизвестен")
                                Text("Треков: ${album.trackCount ?: 0}")
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {selectedArtist = null}
            ){
                Text("Назад")
            }
        }
    }
}

// Отображение отдельного плейлиста
@Composable
fun PlaylistItem(
    playlist: Playlist,
    onOpen: () -> Unit,
    onDelete: () -> Unit
){
    Card(
        onClick = onOpen,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ){
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            Text(
                text = playlist.name,
                modifier = Modifier.weight(1f)
            )

            Button(onClick = onDelete){
                Text("Удалить")
            }
        }
    }
}

// Отображение трека внутри плейлиста
@Composable
fun PlaylistTrackItem(
    onOpen: () -> Unit,
    track: PlaylistTrack,
    onDelete: () -> Unit
){
    Card(
        onClick = onOpen,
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
                contentDescription = "Обложка трека",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Column(
                modifier = Modifier.weight(1f)
            ){
                Text(track.trackName ?: "Без названия")
                Text(track.artistName ?: "Неизвестный исполнитель")
                Text(track.collectionName ?: "Альбом неизвестен")
            }

            Button(onClick = onDelete){
                Text("Удалить")
            }
        }
    }
}


// Отображение трека в избранном
@Composable
fun FavoriteTrackItem(
    onOpen: () -> Unit,
    track: FavoriteTrack,
    onDelete: () -> Unit
){
    Card(
        onClick = onOpen,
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
                contentDescription = "Обложка трека",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Column(
                modifier = Modifier.weight(1f)
            ){
                Text(track.trackName ?: "Без названия")
                Text(track.artistName ?: "Неизвестный исполнитель")
                Text(track.collectionName ?: "Альбом неизвестен")
            }

            Button(onClick = onDelete){
                Text("Удалить")
            }
        }
    }
}
