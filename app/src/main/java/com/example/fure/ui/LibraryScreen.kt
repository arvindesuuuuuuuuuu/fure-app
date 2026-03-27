package com.example.fure.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.fure.model.Song
import com.example.fure.playback.AlbumUiModel
import com.example.fure.playback.ArtistUiModel
import com.example.fure.playback.LibraryFilter
import com.example.fure.playback.PlayerViewModel
import com.example.fure.playback.PlaylistUiModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(
    viewModel: PlayerViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    var showSearch by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var showPlaylistPicker by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var selectedSongIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var selectedAlbum by remember { mutableStateOf<AlbumUiModel?>(null) }

    val selectedSongs = uiState.songs.filter { it.id in selectedSongIds }
    val isSelectionMode = selectedSongIds.isNotEmpty()

    if (showCreatePlaylistDialog) {
        AlertDialog(
            onDismissRequest = {
                showCreatePlaylistDialog = false
                newPlaylistName = ""
            },
            title = { Text("Create playlist") },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Playlist name") }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = newPlaylistName.trim()
                        if (trimmed.isNotEmpty()) {
                            viewModel.createPlaylist(trimmed)
                            if (selectedSongIds.isNotEmpty()) {
                                viewModel.addSongsToPlaylist(trimmed, selectedSongIds)
                            }
                        }
                        newPlaylistName = ""
                        showCreatePlaylistDialog = false
                        showPlaylistPicker = false
                        selectedSongIds = emptySet()
                    },
                    enabled = newPlaylistName.trim().isNotEmpty()
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        newPlaylistName = ""
                        showCreatePlaylistDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showPlaylistPicker && selectedSongs.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { showPlaylistPicker = false },
            title = { Text("Add to playlist") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (selectedSongs.size == 1) selectedSongs.first().title else "${selectedSongs.size} selected songs",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (uiState.playlists.isEmpty()) {
                        Text("No playlists yet. Create one first.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        uiState.playlists.forEach { playlist ->
                            Button(
                                onClick = {
                                    viewModel.addSongsToPlaylist(playlist.name, selectedSongIds)
                                    showPlaylistPicker = false
                                    selectedSongIds = emptySet()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(playlist.name) }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showPlaylistPicker = false
                    showCreatePlaylistDialog = true
                }) { Text("New playlist") }
            },
            dismissButton = {
                TextButton(onClick = { showPlaylistPicker = false }) { Text("Close") }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LibraryHeader(
            title = when {
                uiState.libraryFilter == LibraryFilter.ALBUMS && selectedAlbum != null -> selectedAlbum?.name.orEmpty()
                isSelectionMode -> "${selectedSongIds.size} selected"
                else -> "Library"
            },
            subtitle = when {
                uiState.libraryFilter == LibraryFilter.ALBUMS && selectedAlbum != null ->
                    "${selectedAlbum?.artist.orEmpty()} - ${selectedAlbum?.songs?.size ?: 0} tracks"
                isSelectionMode -> "Long press and tap songs to add several at once"
                else -> "Tracks, albums, artists, and playlists"
            },
            showSearch = showSearch,
            searchQuery = uiState.searchQuery,
            sortDescending = uiState.sortDescending,
            onToggleSearch = {
                val next = !showSearch
                showSearch = next
                if (!next) viewModel.setSearchQuery("")
            },
            onSearchQueryChange = viewModel::setSearchQuery,
            onToggleSort = viewModel::toggleSortOrder,
            isSelectionMode = isSelectionMode,
            canNavigateBack = uiState.libraryFilter == LibraryFilter.ALBUMS && selectedAlbum != null,
            onNavigateBack = { selectedAlbum = null },
            onSelectAll = { selectedSongIds = uiState.visibleSongs.map(Song::id).toSet() },
            onClearSelection = {
                selectedSongIds = emptySet()
                showPlaylistPicker = false
            }
        )

        LibraryFilters(
            current = uiState.libraryFilter,
            onSelect = { filter ->
                selectedAlbum = null
                selectedSongIds = emptySet()
                viewModel.setLibraryFilter(filter)
            }
        )

        LibraryQuickActions(
            currentFilter = uiState.libraryFilter,
            isSelectionMode = isSelectionMode,
            canPlayAll = when (uiState.libraryFilter) {
                LibraryFilter.TRACKS -> uiState.visibleSongs.isNotEmpty()
                LibraryFilter.PLAYLISTS -> uiState.playlists.isNotEmpty()
                LibraryFilter.ALBUMS -> uiState.albums.isNotEmpty()
                LibraryFilter.ARTISTS -> uiState.artists.isNotEmpty()
            },
            onPlayAll = { viewModel.playAll() },
            onCreatePlaylist = {
                showPlaylistPicker = false
                showCreatePlaylistDialog = true
            },
            onAddSelectedToPlaylist = { showPlaylistPicker = true }
        )

        when {
            uiState.isLoadingLibrary -> CircularProgressIndicator()
            uiState.songs.isEmpty() -> EmptyLibraryMessage()
            uiState.libraryFilter == LibraryFilter.TRACKS -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(uiState.visibleSongs, key = { _, song -> song.id }) { _, song ->
                        SongRow(
                            song = song,
                            isCurrent = uiState.currentSong?.id == song.id,
                            isFavorite = uiState.favorites.contains(song.id),
                            isSelected = song.id in selectedSongIds,
                            isSelectionMode = isSelectionMode,
                            onPlay = { viewModel.playSong(song) },
                            onToggleFavorite = { viewModel.toggleFavorite(song.id) },
                            onAddToPlaylist = {
                                selectedSongIds = setOf(song.id)
                                showPlaylistPicker = true
                            },
                            onToggleSelection = {
                                selectedSongIds = selectedSongIds.toMutableSet().apply {
                                    if (!add(song.id)) remove(song.id)
                                }
                            },
                            onStartSelection = {
                                selectedSongIds = selectedSongIds + song.id
                            }
                        )
                    }
                }
            }
            uiState.libraryFilter == LibraryFilter.ALBUMS -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    selectedAlbum?.let { album ->
                        item(key = "${album.name}_${album.artist}_details") {
                            AlbumSongsCard(
                                album = album,
                                currentSongId = uiState.currentSong?.id,
                                favorites = uiState.favorites,
                                onPlayAlbum = { viewModel.playAlbum(album) },
                                onPlaySong = { song -> viewModel.playSong(song) },
                                onToggleFavorite = { songId -> viewModel.toggleFavorite(songId) },
                                onAddToPlaylist = { song ->
                                    selectedSongIds = setOf(song.id)
                                    showPlaylistPicker = true
                                }
                            )
                        }
                    } ?: items(uiState.albums, key = { "${it.name}_${it.artist}" }) { album ->
                        AlbumRow(
                            album = album,
                            onOpen = { selectedAlbum = album },
                            onPlay = { viewModel.playAlbum(album) }
                        )
                    }
                }
            }
            uiState.libraryFilter == LibraryFilter.ARTISTS -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.artists, key = { it.name }) { artist ->
                        ArtistRow(artist = artist, onPlay = { viewModel.playArtist(artist) })
                    }
                }
            }
            else -> {
                if (uiState.playlists.isEmpty()) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(text = "No playlists yet", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Create one and add songs from the Tracks tab.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(onClick = {
                                showPlaylistPicker = false
                                showCreatePlaylistDialog = true
                            }) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Text(text = "Create playlist", modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(uiState.playlists, key = { it.name }) { playlist ->
                            PlaylistRow(
                                playlist = playlist,
                                onPlay = { viewModel.playPlaylist(playlist.name) },
                                onDelete = { viewModel.deletePlaylist(playlist.name) },
                                onRemoveSong = { songId -> viewModel.removeSongFromPlaylist(playlist.name, songId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryHeader(
    title: String,
    subtitle: String,
    showSearch: Boolean,
    searchQuery: String,
    sortDescending: Boolean,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleSort: () -> Unit,
    isSelectionMode: Boolean,
    canNavigateBack: Boolean,
    onNavigateBack: () -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit
) {
    val headerColor = MaterialTheme.colorScheme.onBackground
    val subheaderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = headerColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = subheaderColor
                )
            }
            Row {
                if (canNavigateBack) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = headerColor)
                    }
                }
                if (isSelectionMode) {
                    IconButton(onClick = onSelectAll) {
                        Icon(Icons.Default.CheckBox, contentDescription = "Select all", tint = headerColor)
                    }
                    IconButton(onClick = onClearSelection) {
                        Icon(Icons.Default.Close, contentDescription = "Clear selection", tint = headerColor)
                    }
                }
                IconButton(onClick = onToggleSearch) {
                    Icon(
                        imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = if (showSearch) "Close search" else "Open search",
                        tint = headerColor
                    )
                }
                IconButton(onClick = onToggleSort) {
                    Icon(
                        Icons.Default.SortByAlpha,
                        contentDescription = if (sortDescending) "Sort descending" else "Sort ascending",
                        tint = headerColor
                    )
                }
            }
        }
        if (showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                label = { Text("Search library") }
            )
        }
    }
}

@Composable
private fun LibraryFilters(
    current: LibraryFilter,
    onSelect: (LibraryFilter) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChip(selected = current == LibraryFilter.TRACKS, onClick = { onSelect(LibraryFilter.TRACKS) }, label = { Text("Tracks") }, leadingIcon = { Icon(Icons.Default.LibraryMusic, contentDescription = null) })
        }
        item {
            FilterChip(selected = current == LibraryFilter.ALBUMS, onClick = { onSelect(LibraryFilter.ALBUMS) }, label = { Text("Albums") }, leadingIcon = { Icon(Icons.Default.Album, contentDescription = null) })
        }
        item {
            FilterChip(selected = current == LibraryFilter.ARTISTS, onClick = { onSelect(LibraryFilter.ARTISTS) }, label = { Text("Artists") }, leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) })
        }
        item {
            FilterChip(selected = current == LibraryFilter.PLAYLISTS, onClick = { onSelect(LibraryFilter.PLAYLISTS) }, label = { Text("Playlists") }, leadingIcon = { Icon(Icons.Default.PlaylistPlay, contentDescription = null) })
        }
    }
}

@Composable
private fun LibraryQuickActions(
    currentFilter: LibraryFilter,
    isSelectionMode: Boolean,
    canPlayAll: Boolean,
    onPlayAll: () -> Unit,
    onCreatePlaylist: () -> Unit,
    onAddSelectedToPlaylist: () -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (currentFilter == LibraryFilter.TRACKS && !isSelectionMode) {
            item {
                Button(onClick = onPlayAll, enabled = canPlayAll) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Text(text = "Play all", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        item {
            FilledTonalButton(onClick = if (isSelectionMode) onAddSelectedToPlaylist else onCreatePlaylist) {
                Icon(Icons.Default.PlaylistAdd, contentDescription = null)
                Text(text = if (isSelectionMode) "Add selected" else "New playlist", modifier = Modifier.padding(start = 8.dp))
            }
        }
        item {
            AssistChip(onClick = {}, label = {
                Text(
                    when {
                        isSelectionMode -> "Multi-select"
                        currentFilter == LibraryFilter.TRACKS -> "Songs"
                        currentFilter == LibraryFilter.ALBUMS -> "Albums"
                        currentFilter == LibraryFilter.ARTISTS -> "Artists"
                        else -> "Playlists"
                    }
                )
            })
        }
    }
}

@Composable
private fun EmptyLibraryMessage() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "No local songs found", style = MaterialTheme.typography.titleLarge)
            Text(text = "Make sure audio permission is granted and your music exists in MediaStore.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SongRow(
    song: Song,
    isCurrent: Boolean,
    isFavorite: Boolean,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onToggleSelection: () -> Unit,
    onStartSelection: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().combinedClickable(
            onClick = { if (isSelectionMode) onToggleSelection() else onPlay() },
            onLongClick = onStartSelection
        ),
        colors = when {
            isSelected -> CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.96f))
            isCurrent -> CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.96f))
            else -> CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
        },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        ListItem(
            headlineContent = {
                Text(text = song.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            supportingContent = {
                Text(text = "${song.artist} - ${song.album}", maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            leadingContent = {
                if (isSelectionMode) {
                    Checkbox(checked = isSelected, onCheckedChange = { onToggleSelection() })
                } else {
                    Icon(Icons.Default.LibraryMusic, contentDescription = null, modifier = Modifier.size(22.dp))
                }
            },
            trailingContent = {
                if (!isSelectionMode) {
                    Row {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (isFavorite) "Remove favorite" else "Add favorite"
                            )
                        }
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More options")
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(text = { Text("Play") }, onClick = {
                                showMenu = false
                                onPlay()
                            })
                            DropdownMenuItem(text = { Text("Add to playlist") }, onClick = {
                                showMenu = false
                                onAddToPlaylist()
                            })
                            DropdownMenuItem(text = { Text(if (isFavorite) "Remove favorite" else "Add favorite") }, onClick = {
                                showMenu = false
                                onToggleFavorite()
                            })
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun AlbumRow(
    album: AlbumUiModel,
    onOpen: () -> Unit,
    onPlay: () -> Unit
) {
    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        ListItem(
            headlineContent = { Text(text = album.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            supportingContent = { Text("${album.artist} - ${album.songs.size} tracks") },
            leadingContent = { Icon(Icons.Default.Album, contentDescription = null) },
            trailingContent = {
                IconButton(onClick = onPlay) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Play album")
                }
            }
        )
    }
}

@Composable
private fun AlbumSongsCard(
    album: AlbumUiModel,
    currentSongId: Long?,
    favorites: Set<Long>,
    onPlayAlbum: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToPlaylist: (Song) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ListItem(
                headlineContent = { Text(text = album.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                supportingContent = { Text("${album.artist} - ${album.songs.size} tracks") },
                leadingContent = { Icon(Icons.Default.Album, contentDescription = null) },
                trailingContent = {
                    Button(onClick = onPlayAlbum, enabled = album.songs.isNotEmpty()) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Text(text = "Play", modifier = Modifier.padding(start = 8.dp))
                    }
                }
            )
            album.songs.forEach { song ->
                SongRow(
                    song = song,
                    isCurrent = currentSongId == song.id,
                    isFavorite = favorites.contains(song.id),
                    isSelected = false,
                    isSelectionMode = false,
                    onPlay = { onPlaySong(song) },
                    onToggleFavorite = { onToggleFavorite(song.id) },
                    onAddToPlaylist = { onAddToPlaylist(song) },
                    onToggleSelection = {},
                    onStartSelection = {}
                )
            }
        }
    }
}

@Composable
private fun ArtistRow(
    artist: ArtistUiModel,
    onPlay: () -> Unit
) {
    Card(
        onClick = onPlay,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        ListItem(
            headlineContent = { Text(text = artist.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            supportingContent = { Text("${artist.songs.size} tracks") },
            leadingContent = { Icon(Icons.Default.Person, contentDescription = null) },
            trailingContent = { Icon(Icons.Default.PlayArrow, contentDescription = "Play artist") }
        )
    }
}

@Composable
private fun PlaylistRow(
    playlist: PlaylistUiModel,
    onPlay: () -> Unit,
    onDelete: () -> Unit,
    onRemoveSong: (Long) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp)) {
            ListItem(
                headlineContent = { Text(text = playlist.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                supportingContent = { Text("${playlist.songs.size} tracks") },
                leadingContent = { Icon(Icons.Default.PlaylistPlay, contentDescription = null) },
                trailingContent = {
                    Row {
                        IconButton(onClick = onPlay, enabled = playlist.songs.isNotEmpty()) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Play playlist")
                        }
                        IconButton(onClick = { expanded = !expanded }) {
                            Icon(
                                imageVector = if (expanded) Icons.Default.Close else Icons.Default.MoreVert,
                                contentDescription = if (expanded) "Collapse" else "Expand"
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete playlist")
                        }
                    }
                }
            )

            if (expanded) {
                if (playlist.songs.isEmpty()) {
                    Text(text = "This playlist is empty.", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.bodyMedium)
                } else {
                    playlist.songs.forEach { song ->
                        PlaylistSongRow(song = song, onRemove = { onRemoveSong(song.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistSongRow(
    song: Song,
    onRemove: () -> Unit
) {
    ListItem(
        headlineContent = { Text(text = song.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = { Text(text = song.artist, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        trailingContent = {
            AssistChip(
                onClick = onRemove,
                label = { Text("Remove") },
                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) }
            )
        }
    )
}
