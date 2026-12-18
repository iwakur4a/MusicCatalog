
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
    // Стани ViewModel зчитуються екраном і автоматично оновлюють інтерфейс
    val tracks = viewModel.tracks
    val artists = viewModel.artists
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val playlists by viewModel.playlists.collectAsState(initial = emptyList())
    val favoriteTracks by viewModel.favoriteTracks.collectAsState(initial = emptyList())

    var searchQuery by remember {mutableStateOf("")}
    var searchType by remember {mutableStateOf(0)}
    var newPlaylistName by remember {mutableStateOf("")}

    // Окремий стан для вибраного елемента списку
    var selectedTrack by remember {mutableStateOf<Track?>(null)}
    var selectedArtist by remember {mutableStateOf<Artist?>(null)}
    var selectedPlaylist by remember {mutableStateOf<Playlist?>(null)}
    var selectedAlbum by remember {mutableStateOf<Album?>(null)}

    // Завантаження треків вибраного плейліста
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

        // Якщо елемент не вибрано — показуємо каталог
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
                    text = {Text("Виконавці")}
                )

                Tab(
                    selected = searchType == 2,
                    onClick = {searchType = 2},
                    text = {Text("Плейлісти")}
                )
                Tab(
                    selected = searchType == 3,
                    onClick = {searchType = 3},
                    text = {Text("Обране")}
                )
            }

            // Вкладка плейлістів
            if (searchType == 2){

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = newPlaylistName,
                    onValueChange = {newPlaylistName = it},
                    label = {Text("Назва плейліста")},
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
                    Text("Створити плейліст")
                }

                if (playlists.isEmpty()){
                    Text("Плейлістів ще немає")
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
                    Text("Обраного ще немає")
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

            // Вкладки треків і виконавців
            else{

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = searchQuery,
                    onValueChange = {searchQuery = it},
                    label = {Text("Пошук музики")}
                )

                if (searchQuery.isEmpty()) {
                    Text("Що шукаємо")
                }
                else {
                    Text("Шукаємо $searchQuery")

                    Button(onClick = {searchQuery = ""}){
                        Text("Очистити")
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
                    Text("знайти")
                }

                if (isLoading){
                    CircularProgressIndicator()
                }

                if (errorMessage != null){
                    Text("Помилка: $errorMessage")
                }

                // LazyColumn створює елементи списку лише для видимої частини результату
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
                                        contentDescription = "Обкладинка треку",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(100.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ){
                                        Text(track.trackName ?: "Без назви")
                                        Text(track.artistName ?: "Невідомий виконавець")
                                        Text(track.collectionName ?: "Альбом невідомий")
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
                                        Text(artist.artistName ?: "Невідомий виконавець")
                                        Text(artist.primaryGenreName ?: "Жанр невідомий")
                                    }
                                }
                            }
                        }
                    }
                }
            }

        }

        // Подробиці треку
        else if (selectedTrack != null) {

            val track = viewModel.trackDetails ?: selectedTrack!!

            if (isLoading && viewModel.trackDetails == null){
                CircularProgressIndicator()
            }

            if (errorMessage != null){
                Text("Помилка: $errorMessage")
            }

            Text("Подробиці треку")

            AsyncImage(
                model = track.artworkUrl100,
                contentDescription = "Обкладинка треку",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Text(track.trackName ?: "Без назви")
            Text(track.artistName ?: "Невідомий виконавець")
            Text(track.collectionName ?: "Альбом невідомий")
            Text("Додаткова інформація")
            Text("Жанр: ${track.primaryGenreName ?: "Невідомий"}")
            Text("Дата випуску: ${track.releaseDate?.take(10) ?: "Невідома"}")
            Text("Тривалість: ${track.trackTimeMillis?.let {
                val minutes = it / 60000
                val seconds = (it % 60000) / 1000
                "%d:%02d".format(minutes, seconds)
            } ?: "Невідома"}")
            Text("Номер треку: ${track.trackNumber ?: "Невідомий"}")
            Text("Диск: ${track.discNumber ?: "Невідомий"}")
            Text("Країна: ${track.country ?: "Невідома"}")
            Text("Тип: ${track.kind ?: "Невідомий"}")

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
                Text(if (isFavorite) "Видалити з обраного" else "До обраного")
            }

            Text("Додати до плейліста")

            if (playlists.isEmpty()){
                Text("Спочатку створіть плейліст")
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

        // Подробиці альбому
        else if (selectedAlbum != null) {

            Text("Подробиці альбому")

            AsyncImage(
                model = selectedAlbum!!.artworkUrl100,
                contentDescription = "Обкладинка альбому",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Text(selectedAlbum!!.collectionName ?: "Без назви")
            Text(selectedAlbum!!.artistName ?: "Невідомий виконавець")
            Text("Рік випуску: ${selectedAlbum!!.releaseDate?.take(4) ?: "Невідомий"}")
            Text("Кількість треків: ${selectedAlbum!!.trackCount ?: 0}")
            Text("Треки альбому")

            if (isLoading && albumTracks.isEmpty()){
                CircularProgressIndicator()
            }

            if (errorMessage != null){
                Text("Помилка: $errorMessage")
            }

            if (albumTracks.isEmpty() && !isLoading){
                Text("Треки не знайдено")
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
                                    Text(track.trackName ?: "Без назви")
                                    Text(track.artistName ?: "Невідомий виконавець")
                                    Text(track.trackTimeMillis?.let {
                                        val minutes = it / 60000
                                        val seconds = (it % 60000) / 1000
                                        "%d:%02d".format(minutes, seconds)
                                    } ?: "Тривалість невідома")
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

        // Вміст вибраного плейліста
        else if (selectedPlaylist != null) {

            Text("Плейліст")
            Text(selectedPlaylist!!.name)

            if (playlistTracks.isEmpty()){
                Text("У цьому плейлісті ще немає треків")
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

        // Подробиці виконавця
        else if (selectedArtist != null) {

            Text("Подробиці виконавця")

            Text(selectedArtist?.artistName ?: "Невідомий виконавець")
            Text(selectedArtist?.primaryGenreName ?: "Жанр невідомий")
            Text("Альбоми")

            if (isLoading){
                CircularProgressIndicator()
            }

            if (errorMessage != null){
                Text("Помилка: $errorMessage")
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
                                Text(album.collectionName ?: "Без назви")
                                Text(album.releaseDate?.take(4) ?: "Рік невідомий")
                                Text("Треків: ${album.trackCount ?: 0}")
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

// Відображення окремого плейліста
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
                Text("Видалити")
            }
        }
    }
}

// Відображення треку всередині плейліста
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
                contentDescription = "Обкладинка треку",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Column(
                modifier = Modifier.weight(1f)
            ){
                Text(track.trackName ?: "Без назви")
                Text(track.artistName ?: "Невідомий виконавець")
                Text(track.collectionName ?: "Альбом невідомий")
            }

            Button(onClick = onDelete){
                Text("Видалити")
            }
        }
    }
}


// Відображення треку в обраному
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
                contentDescription = "Обкладинка треку",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Column(
                modifier = Modifier.weight(1f)
            ){
                Text(track.trackName ?: "Без назви")
                Text(track.artistName ?: "Невідомий виконавець")
                Text(track.collectionName ?: "Альбом невідомий")
            }

            Button(onClick = onDelete){
                Text("Видалити")
            }
        }
    }
}
