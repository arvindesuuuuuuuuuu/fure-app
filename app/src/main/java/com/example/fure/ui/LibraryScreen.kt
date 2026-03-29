package com.example.fure.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.fure.model.Song
import com.example.fure.playback.AlbumUiModel
import com.example.fure.playback.ArtistUiModel
import com.example.fure.playback.LibraryFilter
import com.example.fure.playback.LibrarySortMode
import com.example.fure.playback.PlayerUiState
import com.example.fure.playback.PlayerViewModel
import com.example.fure.playback.PlaylistUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class HomeFeedMode {
    ALL,
    MUSIC
}

private enum class SearchBrowseDestination {
    SONGS,
    ALBUMS,
    ARTISTS,
    PLAYLISTS,
    RECENTLY_ADDED,
    FAVORITES,
    LOSSLESS,
    ALBUM_PICKS,
    ARTIST_MIX,
    SINGLES
}

private data class SearchBrowseTile(
    val title: String,
    val subtitle: String,
    val accent: Color,
    val destination: SearchBrowseDestination,
    val artworkSong: Song? = null,
    val song: Song? = null,
    val album: AlbumUiModel? = null,
    val artist: ArtistUiModel? = null,
    val playlistName: String? = null
)

private data class SearchRecentItem(
    val key: String,
    val title: String,
    val subtitle: String,
    val artworkSong: Song?,
    val song: Song? = null,
    val artist: ArtistUiModel? = null
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(
    viewModel: PlayerViewModel,
    preferredFilter: LibraryFilter? = null,
    autoOpenCreatePlaylist: Boolean = false,
    homeLayout: Boolean = false,
    hasMiniPlayer: Boolean = false,
    scrollToTopSignal: Int = 0,
    searchLayout: Boolean = false
) {
    val uiState by viewModel.uiState.collectAsState()
    LibraryScreenContent(
        uiState = uiState,
        preferredFilter = preferredFilter,
        autoOpenCreatePlaylist = autoOpenCreatePlaylist,
        homeLayout = homeLayout,
        hasMiniPlayer = hasMiniPlayer,
        scrollToTopSignal = scrollToTopSignal,
        searchLayout = searchLayout,
        onSetSearchQuery = viewModel::setSearchQuery,
        onSetLibraryFilter = viewModel::setLibraryFilter,
        onSetSortMode = viewModel::setSortMode,
        onToggleSortOrder = viewModel::toggleSortOrder,
        onCreatePlaylist = viewModel::createPlaylist,
        onAddSongsToPlaylist = viewModel::addSongsToPlaylist,
        onPlaySong = viewModel::playSong,
        onPlayAlbum = viewModel::playAlbum,
        onPlayArtist = viewModel::playArtist,
        onPlayPlaylist = viewModel::playPlaylist,
        onPlayAllFromList = viewModel::playAllFromList,
        onToggleFavorite = viewModel::toggleFavorite,
        onDeletePlaylist = viewModel::deletePlaylist,
        onRemoveSongFromPlaylist = viewModel::removeSongFromPlaylist
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LibraryScreenContent(
    uiState: PlayerUiState,
    preferredFilter: LibraryFilter? = null,
    autoOpenCreatePlaylist: Boolean = false,
    homeLayout: Boolean = false,
    hasMiniPlayer: Boolean = false,
    scrollToTopSignal: Int = 0,
    searchLayout: Boolean = false,
    onSetSearchQuery: (String) -> Unit,
    onSetLibraryFilter: (LibraryFilter) -> Unit,
    onSetSortMode: (LibrarySortMode) -> Unit,
    onToggleSortOrder: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onAddSongsToPlaylist: (String, Set<Long>) -> Unit,
    onPlaySong: (Song, List<Song>?) -> Unit,
    onPlayAlbum: (AlbumUiModel) -> Unit,
    onPlayArtist: (ArtistUiModel) -> Unit,
    onPlayPlaylist: (String) -> Unit,
    onPlayAllFromList: (List<Song>, Int) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onRemoveSongFromPlaylist: (String, Long) -> Unit
) {
    val isPlaylistsRoute = preferredFilter == LibraryFilter.PLAYLISTS
    val homeListState = rememberLazyListState()

    var showSearch by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var showPlaylistPicker by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var selectedSongIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var selectedAlbum by remember { mutableStateOf<AlbumUiModel?>(null) }
    var selectedArtist by remember { mutableStateOf<ArtistUiModel?>(null) }

    val visibleTrackSongs = uiState.visibleSongs
    val selectedSongs = uiState.songs.filter { it.id in selectedSongIds }
    val isSelectionMode = selectedSongIds.isNotEmpty()
    val bottomOverlayPadding = if (hasMiniPlayer) 175.dp else 100.dp
    val recentRotationSongs = remember(uiState.songs) {
        uiState.songs.takeRecentAcrossArtists(5)
    }
    val recentSearchSongs = remember(uiState.recentSongIds, uiState.songs, recentRotationSongs) {
        val songsById = uiState.songs.associateBy(Song::id)
        uiState.recentSongIds
            .mapNotNull(songsById::get)
            .distinctBy(Song::id)
            .take(6)
            .ifEmpty { recentRotationSongs }
    }
    val recommendedSongs = remember(uiState.songs, uiState.favorites, uiState.currentSong?.id) {
        recommendedOfflineSongs(uiState)
    }
    val todayRecommendation = remember(recommendedSongs) { recommendedSongs.firstOrNull() }
    val featuredAlbums = remember(uiState.albums) { selectFeaturedAlbums(uiState.albums, 8) }
    val featuredArtists = remember(uiState.artists) { selectFeaturedArtists(uiState.artists, 8) }
    val favoriteArtists = remember(uiState.artists, uiState.favorites) {
        uiState.artists
            .map { artist -> artist to artist.songs.count { it.id in uiState.favorites } }
            .sortedByDescending { it.second }
            .filter { it.second > 0 }
            .map { it.first }
            .take(8)
            .ifEmpty { featuredArtists }
    }
    val offlineEssentials = remember(uiState.songs, uiState.favorites) {
        uiState.songs
            .filter { it.id in uiState.favorites || it.isLosslessSource() }
            .sortedByDescending(Song::dateAdded)
            .takeDiverseSongs(8)
    }
    val searchArtworkPool = remember(uiState.songs) {
        uiState.songs
            .filter { !it.albumArtUri.isNullOrBlank() }
            .distinctBy { it.albumArtUri }
            .ifEmpty { uiState.songs.distinctBy { it.album } }
            .shuffled()
    }
    val tileArtworkAt: (Int) -> Song? = { index ->
        searchArtworkPool.takeIf { it.isNotEmpty() }?.let { pool ->
            pool[index % pool.size]
        }
    }
    var selectedHomeFeed by remember { mutableStateOf(HomeFeedMode.ALL) }
    val startBrowsingTiles = remember(
        uiState.songs,
        uiState.albums,
        uiState.artists,
        uiState.playlists,
        searchArtworkPool
    ) {
        buildList {
            uiState.songs.firstOrNull()?.let { song ->
                add(
                    SearchBrowseTile(
                        title = "Songs",
                        subtitle = "${uiState.songs.size} local tracks",
                        accent = Color(0xFFD91B8E),
                        destination = SearchBrowseDestination.SONGS,
                        artworkSong = tileArtworkAt(size),
                        song = song
                    )
                )
            }
            uiState.albums.firstOrNull()?.let { album ->
                add(
                    SearchBrowseTile(
                        title = "Albums",
                        subtitle = "${uiState.albums.size} releases",
                        accent = Color(0xFF0B7A63),
                        destination = SearchBrowseDestination.ALBUMS,
                        artworkSong = tileArtworkAt(size),
                        song = album.songs.firstOrNull(),
                        album = album
                    )
                )
            }
            uiState.artists.firstOrNull()?.let { artist ->
                add(
                    SearchBrowseTile(
                        title = "Artists",
                        subtitle = "${uiState.artists.size} local artists",
                        accent = Color(0xFF7A11E8),
                        destination = SearchBrowseDestination.ARTISTS,
                        artworkSong = tileArtworkAt(size),
                        song = artist.songs.firstOrNull(),
                        artist = artist
                    )
                )
            }
            uiState.playlists.firstOrNull()?.let { playlist ->
                add(
                    SearchBrowseTile(
                        title = "Playlists",
                        subtitle = "${uiState.playlists.size} collections",
                        accent = Color(0xFF3A57D6),
                        destination = SearchBrowseDestination.PLAYLISTS,
                        artworkSong = tileArtworkAt(size),
                        song = playlist.songs.firstOrNull(),
                        playlistName = playlist.name
                    )
                )
            }
        }
    }
    val browseAllTiles = remember(
        uiState.songs,
        uiState.albums,
        uiState.artists,
        recentRotationSongs,
        recommendedSongs,
        offlineEssentials,
        searchArtworkPool
    ) {
        listOfNotNull(
            recentRotationSongs.firstOrNull()?.let {
                SearchBrowseTile(
                    title = "Recently added",
                    subtitle = "${recentRotationSongs.size} fresh picks",
                    accent = Color(0xFFDF5A23),
                    destination = SearchBrowseDestination.RECENTLY_ADDED,
                    artworkSong = tileArtworkAt(0),
                    song = it
                )
            },
            recommendedSongs.firstOrNull()?.let {
                SearchBrowseTile(
                    title = "Favorites",
                    subtitle = "${uiState.favorites.size} saved tracks",
                    accent = Color(0xFF268B73),
                    destination = SearchBrowseDestination.FAVORITES,
                    artworkSong = tileArtworkAt(1),
                    song = it
                )
            },
            offlineEssentials.firstOrNull()?.let {
                SearchBrowseTile(
                    title = "Lossless",
                    subtitle = "${offlineEssentials.size} quality picks",
                    accent = Color(0xFF8B2AE3),
                    destination = SearchBrowseDestination.LOSSLESS,
                    artworkSong = tileArtworkAt(2),
                    song = it
                )
            },
            uiState.albums.firstOrNull()?.let { album ->
                SearchBrowseTile(
                    title = "Album picks",
                    subtitle = album.artist,
                    accent = Color(0xFF3156C9),
                    destination = SearchBrowseDestination.ALBUM_PICKS,
                    artworkSong = tileArtworkAt(3),
                    song = album.songs.firstOrNull(),
                    album = album
                )
            },
            uiState.artists.firstOrNull()?.let { artist ->
                SearchBrowseTile(
                    title = "Artist mix",
                    subtitle = artist.name,
                    accent = Color(0xFFD1495B),
                    destination = SearchBrowseDestination.ARTIST_MIX,
                    artworkSong = tileArtworkAt(4),
                    song = artist.songs.firstOrNull(),
                    artist = artist
                )
            },
            uiState.songs.drop(1).firstOrNull()?.let {
                SearchBrowseTile(
                    title = "Singles",
                    subtitle = "Local standouts",
                    accent = Color(0xFF147A96),
                    destination = SearchBrowseDestination.SINGLES,
                    artworkSong = tileArtworkAt(5),
                    song = it
                )
            }
        )
    }
    val recentSearchItems = remember(recentSearchSongs, favoriteArtists) {
        buildList {
            recentSearchSongs.forEach { song ->
                add(
                    SearchRecentItem(
                        key = "song_${song.id}",
                        title = song.title,
                        subtitle = "Song - ${song.artist}",
                        artworkSong = song,
                        song = song
                    )
                )
            }
            favoriteArtists.take(2).forEach { artist ->
                add(
                    SearchRecentItem(
                        key = "artist_${artist.name}",
                        title = artist.name,
                        subtitle = "Artist",
                        artworkSong = artist.songs.firstOrNull(),
                        artist = artist
                    )
                )
            }
        }
    }
    var isSearchActive by remember(searchLayout) { mutableStateOf(false) }
    var selectedSearchDestination by remember(searchLayout) { mutableStateOf<SearchBrowseDestination?>(null) }
    var clearedRecentSearches by remember(searchLayout) { mutableStateOf(false) }
    var removedRecentSearchKeys by remember(searchLayout) { mutableStateOf<Set<String>>(emptySet()) }
    val visibleRecentSearchItems = if (clearedRecentSearches) {
        emptyList()
    } else {
        recentSearchItems.filterNot { it.key in removedRecentSearchKeys }
    }
    val libraryStatusTitle = when {
        uiState.isLoadingLibrary -> "Loading local songs"
        uiState.searchQuery.isNotBlank() -> "Searching local songs"
        uiState.scanMessage != null -> "Local library update"
        else -> null
    }
    val libraryStatusBody = when {
        uiState.isLoadingLibrary -> "Scanning your device and refreshing local music."
        uiState.searchQuery.isNotBlank() -> "Looking for \"${uiState.searchQuery.trim()}\" in your offline library."
        uiState.scanMessage != null -> uiState.scanMessage
        else -> null
    }

    LaunchedEffect(isPlaylistsRoute) {
        showSearch = false
        showPlaylistPicker = false
        showCreatePlaylistDialog = false
        newPlaylistName = ""
        selectedAlbum = null
        selectedArtist = null
        selectedSongIds = emptySet()
        onSetSearchQuery("")
        onSetLibraryFilter(if (isPlaylistsRoute) LibraryFilter.PLAYLISTS else LibraryFilter.TRACKS)
    }

    LaunchedEffect(preferredFilter, uiState.libraryFilter) {
        if (preferredFilter == LibraryFilter.PLAYLISTS && uiState.libraryFilter != preferredFilter) {
            selectedAlbum = null
            selectedArtist = null
            selectedSongIds = emptySet()
            onSetLibraryFilter(preferredFilter)
        } else if (preferredFilter == null && uiState.libraryFilter == LibraryFilter.PLAYLISTS) {
            selectedAlbum = null
            selectedArtist = null
            selectedSongIds = emptySet()
            onSetLibraryFilter(LibraryFilter.TRACKS)
        }
    }

    LaunchedEffect(autoOpenCreatePlaylist) {
        if (autoOpenCreatePlaylist) {
            showPlaylistPicker = false
            showCreatePlaylistDialog = true
        }
    }

    LaunchedEffect(searchLayout) {
        if (searchLayout && uiState.libraryFilter != LibraryFilter.TRACKS) {
            selectedAlbum = null
            selectedArtist = null
            selectedSongIds = emptySet()
            selectedSearchDestination = null
            onSetLibraryFilter(LibraryFilter.TRACKS)
        }
    }
    LaunchedEffect(uiState.searchQuery, searchLayout) {
        if (searchLayout && uiState.searchQuery.isNotBlank()) {
            isSearchActive = true
        }
    }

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
                            onCreatePlaylist(trimmed)
                            if (selectedSongIds.isNotEmpty()) {
                                onAddSongsToPlaylist(trimmed, selectedSongIds)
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
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text(
                            text = if (selectedSongs.size == 1) selectedSongs.first().title else "${selectedSongs.size} selected songs",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    if (uiState.playlists.isEmpty()) {
                        item {
                            Text("No playlists yet. Create one first.", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        items(uiState.playlists, key = { it.name }) { playlist ->
                            Button(
                                onClick = {
                                    onAddSongsToPlaylist(playlist.name, selectedSongIds)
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

    if (homeLayout) {
        LaunchedEffect(scrollToTopSignal) {
            if (scrollToTopSignal > 0) {
                var targetIndex = homeListState.firstVisibleItemIndex
                while (targetIndex > 0) {
                    targetIndex = (targetIndex - 4).coerceAtLeast(0)
                    homeListState.animateScrollToItem(targetIndex)
                }
                homeListState.animateScrollToItem(0)
            }
        }
        LazyColumn(
            state = homeListState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentPadding = PaddingValues(bottom = bottomOverlayPadding),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                HomeHeaderCard(
                    selectedMode = selectedHomeFeed,
                    onSelectAll = { selectedHomeFeed = HomeFeedMode.ALL },
                    onSelectMusic = { selectedHomeFeed = HomeFeedMode.MUSIC }
                )
            }
            if (selectedHomeFeed == HomeFeedMode.MUSIC) {
                item {
                    HomeSectionTitle(
                        title = "Recommended for today",
                        subtitle = "Offline picks chosen from what you already play"
                    )
                }
                item {
                    val rowState = rememberLazyListState()
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        state = rowState,
                        contentPadding = PaddingValues(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        flingBehavior = rememberSnapFlingBehavior(
                            lazyListState = rowState,
                            snapPosition = SnapPosition.Start
                        )
                    ) {
                        items(recommendedSongs.take(6), key = { it.contentUri }) { song ->
                            HomeRecommendationCard(
                                song = song,
                                reason = recommendationReason(song, uiState),
                                onPlay = { onPlaySong(song, uiState.songs) }
                            )
                        }
                    }
                }
                item {
                    HomeSectionTitle(
                        title = "Recents",
                        subtitle = "Tracks you came back to lately"
                    )
                }
                if (recentRotationSongs.isEmpty()) {
                    item { EmptyLibraryMessage() }
                } else {
                    items(recentRotationSongs, key = { it.contentUri }) { song ->
                        HomeRecentTrackRow(
                            song = song,
                            onPlay = { onPlaySong(song, uiState.songs) }
                        )
                    }
                }
                if (favoriteArtists.isNotEmpty()) {
                    item {
                        HomeSectionTitle(
                            title = "Your favorite artists",
                            subtitle = "Artists built from the songs you save most"
                        )
                    }
                    item {
                        val rowState = rememberLazyListState()
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            state = rowState,
                            contentPadding = PaddingValues(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            flingBehavior = rememberSnapFlingBehavior(
                                lazyListState = rowState,
                                snapPosition = SnapPosition.Start
                            )
                        ) {
                            items(favoriteArtists, key = { it.name }) { artist ->
                                HomeArtistCard(
                                    artist = artist,
                                    onPlay = { onPlayArtist(artist) }
                                )
                            }
                        }
                    }
                }
                if (featuredAlbums.isNotEmpty()) {
                    item {
                        HomeSectionTitle(
                            title = "Popular albums and singles",
                            subtitle = "Stronger album picks and standout local releases"
                        )
                    }
                    item {
                        val rowState = rememberLazyListState()
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            state = rowState,
                            contentPadding = PaddingValues(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            flingBehavior = rememberSnapFlingBehavior(
                                lazyListState = rowState,
                                snapPosition = SnapPosition.Start
                            )
                        ) {
                            items(featuredAlbums, key = { "${it.name}_${it.artist}" }) { album ->
                                HomeAlbumCard(
                                    album = album,
                                    onPlay = { onPlayAlbum(album) }
                                )
                            }
                        }
                    }
                }
                item {
                    HomeSectionTitle(
                        title = "Based on your recent listening",
                        subtitle = "Similar local tracks connected to your recent plays"
                    )
                }
                item {
                    val rowState = rememberLazyListState()
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        state = rowState,
                        contentPadding = PaddingValues(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        flingBehavior = rememberSnapFlingBehavior(
                            lazyListState = rowState,
                            snapPosition = SnapPosition.Start
                        )
                    ) {
                        items(recommendedSongs.drop(1).ifEmpty { recommendedSongs }, key = { it.contentUri }) { song ->
                            HomeRecommendationCard(
                                song = song,
                                reason = recommendationReason(song, uiState),
                                onPlay = { onPlaySong(song, uiState.songs) }
                            )
                        }
                    }
                }
            } else {
                item {
                    HomeSectionTitle(
                        title = "Your recent rotation",
                        subtitle = "Fresh local picks from your device"
                    )
                }
                if (recentRotationSongs.isEmpty()) {
                    item { EmptyLibraryMessage() }
                } else {
                    items(recentRotationSongs, key = { it.contentUri }) { song ->
                        HomeRecentTrackRow(
                            song = song,
                            onPlay = { onPlaySong(song, uiState.songs) }
                        )
                    }
                }
                todayRecommendation?.let { song ->
                    item {
                        HomeSectionTitle(
                            title = "Recommendation for today",
                            subtitle = "One offline pick based on what you already keep locally"
                        )
                    }
                    item {
                        HomeTodayRecommendationCard(
                            song = song,
                            reason = recommendationReason(song, uiState),
                            onPlay = { onPlaySong(song, uiState.songs) }
                        )
                    }
                }
                item {
                    HomeSectionTitle(
                        title = "Recommended for offline listening",
                        subtitle = "Based on your local favorites, artists, and recent adds"
                    )
                }
                item {
                    val rowState = rememberLazyListState()
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        state = rowState,
                        contentPadding = PaddingValues(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        flingBehavior = rememberSnapFlingBehavior(
                            lazyListState = rowState,
                            snapPosition = SnapPosition.Start
                        )
                    ) {
                        items(recommendedSongs, key = { it.contentUri }) { song ->
                            HomeRecommendationCard(
                                song = song,
                                reason = recommendationReason(song, uiState),
                                onPlay = { onPlaySong(song, uiState.songs) }
                            )
                        }
                    }
                }
                if (featuredAlbums.isNotEmpty()) {
                    item {
                        HomeSectionTitle(
                            title = "Featured albums",
                            subtitle = "Strong full-album listens already in your library"
                        )
                    }
                    item {
                        val rowState = rememberLazyListState()
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            state = rowState,
                            contentPadding = PaddingValues(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            flingBehavior = rememberSnapFlingBehavior(
                                lazyListState = rowState,
                                snapPosition = SnapPosition.Start
                            )
                        ) {
                            items(featuredAlbums, key = { "${it.name}_${it.artist}" }) { album ->
                                HomeAlbumCard(
                                    album = album,
                                    onPlay = { onPlayAlbum(album) }
                                )
                            }
                        }
                    }
                }
                if (featuredArtists.isNotEmpty()) {
                    item {
                        HomeSectionTitle(
                            title = "Featured artists",
                            subtitle = "Artists worth revisiting from your offline collection"
                        )
                    }
                    item {
                        val rowState = rememberLazyListState()
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            state = rowState,
                            contentPadding = PaddingValues(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            flingBehavior = rememberSnapFlingBehavior(
                                lazyListState = rowState,
                                snapPosition = SnapPosition.Start
                            )
                        ) {
                            items(featuredArtists, key = { it.name }) { artist ->
                                HomeArtistCard(
                                    artist = artist,
                                    onPlay = { onPlayArtist(artist) }
                                )
                            }
                        }
                    }
                }
                if (offlineEssentials.isNotEmpty()) {
                    item {
                        HomeSectionTitle(
                            title = "Offline essentials",
                            subtitle = "Favorites and higher-quality files ready anytime"
                        )
                    }
                    item {
                        val rowState = rememberLazyListState()
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            state = rowState,
                            contentPadding = PaddingValues(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            flingBehavior = rememberSnapFlingBehavior(
                                lazyListState = rowState,
                                snapPosition = SnapPosition.Start
                            )
                        ) {
                            items(offlineEssentials, key = { it.contentUri }) { song ->
                                HomeRecommendationCard(
                                    song = song,
                                    reason = if (song.id in uiState.favorites) "Saved by you" else "Lossless offline pick",
                                    onPlay = { onPlaySong(song, uiState.songs) }
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    if (searchLayout) {
        val normalizedSearchQuery = uiState.searchQuery.trim()
        val matchesSong: (Song) -> Boolean = { song ->
            normalizedSearchQuery.isBlank() ||
                song.title.contains(normalizedSearchQuery, ignoreCase = true) ||
                song.artist.contains(normalizedSearchQuery, ignoreCase = true) ||
                song.album.contains(normalizedSearchQuery, ignoreCase = true)
        }
        val matchesAlbum: (AlbumUiModel) -> Boolean = { album ->
            normalizedSearchQuery.isBlank() ||
                album.name.contains(normalizedSearchQuery, ignoreCase = true) ||
                album.artist.contains(normalizedSearchQuery, ignoreCase = true) ||
                album.songs.any(matchesSong)
        }
        val matchesArtist: (ArtistUiModel) -> Boolean = { artist ->
            normalizedSearchQuery.isBlank() ||
                artist.name.contains(normalizedSearchQuery, ignoreCase = true) ||
                artist.songs.any(matchesSong)
        }
        val matchesPlaylist: (PlaylistUiModel) -> Boolean = { playlist ->
            normalizedSearchQuery.isBlank() ||
                playlist.name.contains(normalizedSearchQuery, ignoreCase = true) ||
                playlist.songs.any(matchesSong)
        }
        val activeSearchDestination = selectedSearchDestination

        if (activeSearchDestination != null) {
            SearchBrowseDetailScreen(
                destination = activeSearchDestination,
                bottomOverlayPadding = bottomOverlayPadding,
                recommendedSongs = recommendedSongs,
                recentSongs = recentRotationSongs,
                featuredAlbums = featuredAlbums,
                favoriteArtists = favoriteArtists,
                playlists = uiState.playlists,
                allSongs = uiState.songs,
                allAlbums = uiState.albums,
                allArtists = uiState.artists,
                favorites = uiState.favorites,
                offlineEssentials = offlineEssentials,
                onBack = {
                    selectedSearchDestination = null
                    onSetSearchQuery("")
                },
                onPlaySong = onPlaySong,
                onPlayAlbum = onPlayAlbum,
                onPlayArtist = onPlayArtist,
                onPlayPlaylist = onPlayPlaylist
            )
            return
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentPadding = PaddingValues(bottom = bottomOverlayPadding),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                SearchHeader(
                    isActive = isSearchActive,
                    query = uiState.searchQuery,
                    onQueryChange = onSetSearchQuery,
                    onActivate = { isSearchActive = true },
                    onDismiss = {
                        isSearchActive = false
                        onSetSearchQuery("")
                    }
                )
            }
            if (libraryStatusTitle != null && libraryStatusBody != null) {
                item {
                    LocalLibraryStatusBanner(
                        title = libraryStatusTitle,
                        body = libraryStatusBody,
                        loading = uiState.isLoadingLibrary,
                        searching = !uiState.isLoadingLibrary && uiState.searchQuery.isNotBlank()
                    )
                }
            }
            if (isSearchActive) {
                if (uiState.searchQuery.isBlank()) {
                    item {
                        Text(
                            text = "Recents",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Black
                        )
                    }
                    if (visibleRecentSearchItems.isEmpty()) {
                        item {
                            EmptyLibraryMessage()
                        }
                    } else {
                        items(visibleRecentSearchItems, key = { it.key }) { item ->
                            SearchRecentRow(
                                item = item,
                                isSaved = item.song?.let { song ->
                                    song.id in uiState.favorites || uiState.playlists.any { playlist ->
                                        playlist.songs.any { it.id == song.id }
                                    }
                                } == true,
                                onClick = {
                                    when {
                                        item.song != null -> onPlaySong(item.song, uiState.songs)
                                        item.artist != null -> onPlayArtist(item.artist)
                                    }
                                },
                                onToggleAdd = {
                                    item.song?.let { onToggleFavorite(it.id) }
                                },
                                onRemove = {
                                    removedRecentSearchKeys = removedRecentSearchKeys + item.key
                                }
                            )
                        }
                        item {
                            SearchClearButton(
                                onClick = {
                                    clearedRecentSearches = true
                                }
                            )
                        }
                    }
                } else {
                    item {
                        Text(
                            text = "Results",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Black
                        )
                    }
                    if (visibleTrackSongs.isEmpty() && uiState.artists.isEmpty()) {
                        item { EmptyLibraryMessage() }
                    } else {
                        items(visibleTrackSongs, key = { it.contentUri }) { song ->
                            SearchRecentRow(
                                item = SearchRecentItem(
                                    key = "result_song_${song.id}",
                                    title = song.title,
                                    subtitle = "Song - ${song.artist}",
                                    artworkSong = song,
                                    song = song
                                ),
                                isSaved = song.id in uiState.favorites || uiState.playlists.any { playlist ->
                                    playlist.songs.any { it.id == song.id }
                                },
                                onClick = { onPlaySong(song, uiState.songs) },
                                onToggleAdd = { onToggleFavorite(song.id) },
                                onRemove = {}
                            )
                        }
                    }
                }
            } else if (uiState.searchQuery.isBlank()) {
                item {
                    HomeSectionTitle(
                        title = "Recently added from your device",
                        subtitle = "Fresh local tracks ready to play"
                    )
                }
                item {
                    SearchBrowseSongRow(
                        songs = recentRotationSongs.ifEmpty { uiState.songs.take(8) },
                        subtitleForSong = { song -> "${song.artist} | ${song.album}" },
                        onPlaySong = { song -> onPlaySong(song, uiState.songs) }
                    )
                }
                if (recommendedSongs.isNotEmpty()) {
                    item {
                        HomeSectionTitle(
                            title = "Picked from your library",
                            subtitle = "Recommendations built from your local listening"
                        )
                    }
                    item {
                        SearchBrowseSongRow(
                            songs = recommendedSongs,
                            subtitleForSong = { song -> recommendationReason(song, uiState) },
                            onPlaySong = { song -> onPlaySong(song, uiState.songs) }
                        )
                    }
                }
                if (featuredAlbums.isNotEmpty()) {
                    item {
                        HomeSectionTitle(
                            title = "Albums on your device",
                            subtitle = "Full releases already in your offline collection"
                        )
                    }
                    item {
                        SearchBrowseAlbumRow(
                            albums = featuredAlbums,
                            onPlayAlbum = onPlayAlbum
                        )
                    }
                }
                val searchArtists = favoriteArtists.ifEmpty { featuredArtists }.take(8)
                if (searchArtists.isNotEmpty()) {
                    item {
                        HomeSectionTitle(
                            title = "Artists in your library",
                            subtitle = "People you already have saved locally"
                        )
                    }
                    item {
                        SearchBrowseArtistRow(
                            artists = searchArtists,
                            onPlayArtist = onPlayArtist
                        )
                    }
                }
                if (uiState.playlists.isNotEmpty()) {
                    item {
                        HomeSectionTitle(
                            title = "Your playlists",
                            subtitle = "Real collections built from your local songs"
                        )
                    }
                    item {
                        SearchBrowsePlaylistRow(
                            playlists = uiState.playlists.take(8),
                            realPlaylistNames = uiState.playlists.map { it.name }.toSet(),
                            onPlayPlaylist = onPlayPlaylist,
                            onPlayGeneratedPlaylist = { songs ->
                                if (songs.isNotEmpty()) onPlaySong(songs.first(), songs)
                            }
                        )
                    }
                }
                if (offlineEssentials.isNotEmpty()) {
                    item {
                        HomeSectionTitle(
                            title = "Favorites and lossless picks",
                            subtitle = "Saved tracks and quality files from your device"
                        )
                    }
                    item {
                        SearchBrowseSongRow(
                            songs = offlineEssentials,
                            subtitleForSong = { song -> "${song.artist} | ${song.album}" },
                            onPlaySong = { song -> onPlaySong(song, uiState.songs) }
                        )
                    }
                }
            } else {
                item {
                    HomeSectionTitle(
                        title = "Browse all",
                        subtitle = "Matching songs from your local library"
                    )
                }
                if (visibleTrackSongs.isEmpty()) {
                    item { EmptyLibraryMessage() }
                } else {
                    items(visibleTrackSongs, key = { it.contentUri }) { song ->
                        HomeRecentTrackRow(
                            song = song,
                            onPlay = { onPlaySong(song, uiState.songs) }
                        )
                    }
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LibraryHeader(
            title = when {
                uiState.libraryFilter == LibraryFilter.ALBUMS && selectedAlbum != null -> selectedAlbum?.name.orEmpty()
                uiState.libraryFilter == LibraryFilter.ARTISTS && selectedArtist != null -> selectedArtist?.name.orEmpty()
                isSelectionMode -> "${selectedSongIds.size} selected"
                isPlaylistsRoute && uiState.libraryFilter == LibraryFilter.PLAYLISTS -> "Playlist"
                else -> "Search"
            },
            subtitle = when {
                uiState.libraryFilter == LibraryFilter.ALBUMS && selectedAlbum != null ->
                    "${selectedAlbum?.artist.orEmpty()} | ${selectedAlbum?.songs?.size ?: 0} tracks | ${selectedAlbum?.songs.orEmpty().totalDurationLabel()}"
                uiState.libraryFilter == LibraryFilter.ARTISTS && selectedArtist != null ->
                    "${selectedArtist?.songs?.size ?: 0} tracks | ${selectedArtist?.songs.orEmpty().totalDurationLabel()}"
                isSelectionMode -> "Long press and tap songs to add several at once"
                isPlaylistsRoute && uiState.libraryFilter == LibraryFilter.PLAYLISTS ->
                    "Your saved song collections"
                uiState.losslessOnlyEnabled -> "Lossless-only local library"
                else -> "Find songs, albums, and artists"
            },
            showSearch = showSearch || (!isPlaylistsRoute && selectedAlbum == null && selectedArtist == null && !isSelectionMode),
            searchQuery = uiState.searchQuery,
            onToggleSearch = {
                val next = !showSearch
                showSearch = next
                if (!next) onSetSearchQuery("")
            },
            onSearchQueryChange = onSetSearchQuery,
            isSelectionMode = isSelectionMode,
            canNavigateBack = (uiState.libraryFilter == LibraryFilter.ALBUMS && selectedAlbum != null) ||
                (uiState.libraryFilter == LibraryFilter.ARTISTS && selectedArtist != null),
            onNavigateBack = {
                selectedAlbum = null
                selectedArtist = null
            },
            onSelectAll = { selectedSongIds = visibleTrackSongs.map(Song::id).toSet() },
            onClearSelection = {
                selectedSongIds = emptySet()
                showPlaylistPicker = false
            },
            headlineIcon = when {
                uiState.libraryFilter == LibraryFilter.ALBUMS -> Icons.Default.Album
                uiState.libraryFilter == LibraryFilter.ARTISTS -> Icons.Default.Person
                isSelectionMode -> Icons.Default.CheckBox
                isPlaylistsRoute && uiState.libraryFilter == LibraryFilter.PLAYLISTS -> Icons.AutoMirrored.Filled.PlaylistPlay
                else -> Icons.Default.Search
            }
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!isPlaylistsRoute) {
                LibraryFilters(
                    current = uiState.libraryFilter,
                    showPlaylistsFilter = false,
                    onSelect = { filter ->
                        selectedAlbum = null
                        selectedArtist = null
                        selectedSongIds = emptySet()
                        onSetLibraryFilter(filter)
                    }
                )
            }

            LibrarySortControls(
                sortMode = uiState.sortMode,
                sortDescending = uiState.sortDescending,
                onSelectSort = onSetSortMode,
                onToggleSort = onToggleSortOrder
            )

            if (libraryStatusTitle != null && libraryStatusBody != null) {
                LocalLibraryStatusBanner(
                    title = libraryStatusTitle,
                    body = libraryStatusBody,
                    loading = uiState.isLoadingLibrary,
                    searching = !uiState.isLoadingLibrary && uiState.searchQuery.isNotBlank()
                )
            }
        }

        if (!(isPlaylistsRoute && uiState.playlists.isEmpty() && uiState.libraryFilter == LibraryFilter.PLAYLISTS)) {
            LibraryQuickActions(
                currentFilter = uiState.libraryFilter,
                isSelectionMode = isSelectionMode,
                showCreatePlaylistAction = isPlaylistsRoute,
                showSummaryChip = !isPlaylistsRoute,
                canPlayAll = when (uiState.libraryFilter) {
                    LibraryFilter.TRACKS -> visibleTrackSongs.isNotEmpty()
                    LibraryFilter.ALBUMS -> selectedAlbum?.songs?.isNotEmpty() == true
                    LibraryFilter.PLAYLISTS -> false
                    LibraryFilter.ARTISTS -> false
                },
                onPlayAll = {
                    if (uiState.libraryFilter == LibraryFilter.ALBUMS && selectedAlbum != null) {
                        onPlayAlbum(selectedAlbum!!)
                    } else {
                        onPlayAllFromList(visibleTrackSongs, 0)
                    }
                },
                onCreatePlaylist = {
                    showPlaylistPicker = false
                    showCreatePlaylistDialog = true
                },
                onAddSelectedToPlaylist = { showPlaylistPicker = true }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when {
                uiState.isLoadingLibrary -> CircularProgressIndicator()
                uiState.songs.isEmpty() -> EmptyLibraryMessage()
                uiState.libraryFilter == LibraryFilter.TRACKS -> {
                    if (visibleTrackSongs.isEmpty()) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "No tracks match this view",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Try a different search or sort.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(bottom = bottomOverlayPadding)
                        ) {
                            itemsIndexed(visibleTrackSongs, key = { _, song -> song.contentUri }) { _, song ->
                                SongRow(
                                    song = song,
                                    isCurrent = uiState.currentSong?.id == song.id,
                                    isFavorite = uiState.favorites.contains(song.id),
                                    isSelected = song.id in selectedSongIds,
                                    isSelectionMode = isSelectionMode,
                                    onPlay = { onPlaySong(song, visibleTrackSongs) },
                                    onToggleFavorite = { onToggleFavorite(song.id) },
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
                }
                uiState.libraryFilter == LibraryFilter.ALBUMS -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = bottomOverlayPadding)
                    ) {
                        selectedAlbum?.let { album ->
                            item(key = "${album.name}_${album.artist}_details") {
                                AlbumSongsCard(
                                    album = album,
                                    currentSongId = uiState.currentSong?.id,
                                    favorites = uiState.favorites,
                                    onPlayAlbum = { onPlayAlbum(album) },
                                    onPlaySong = { song -> onPlaySong(song, album.songs) },
                                    onToggleFavorite = onToggleFavorite,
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
                                onPlay = { onPlayAlbum(album) }
                            )
                        }
                    }
                }
                uiState.libraryFilter == LibraryFilter.ARTISTS -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = bottomOverlayPadding)
                    ) {
                        selectedArtist?.let { artist ->
                            item(key = "${artist.name}_details") {
                                ArtistSongsCard(
                                    artist = artist,
                                    currentSongId = uiState.currentSong?.id,
                                    favorites = uiState.favorites,
                                    onPlayArtist = { onPlayArtist(artist) },
                                    onPlaySong = { song -> onPlaySong(song, artist.songs) },
                                    onToggleFavorite = onToggleFavorite,
                                    onAddToPlaylist = { song ->
                                        selectedSongIds = setOf(song.id)
                                        showPlaylistPicker = true
                                    }
                                )
                            }
                        } ?: items(uiState.artists, key = { it.name }) { artist ->
                            ArtistRow(
                                artist = artist,
                                onOpen = { selectedArtist = artist },
                                onPlay = { onPlayArtist(artist) }
                            )
                        }
                    }
                }
                else -> {
                    if (uiState.playlists.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            PlaylistsEmptyState(
                                onCreatePlaylist = {
                                    showPlaylistPicker = false
                                    showCreatePlaylistDialog = true
                                }
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = bottomOverlayPadding)
                        ) {
                            items(uiState.playlists, key = { it.name }) { playlist ->
                                PlaylistRow(
                                    playlist = playlist,
                                    onPlay = { onPlayPlaylist(playlist.name) },
                                    onDelete = { onDeletePlaylist(playlist.name) },
                                    onRemoveSong = { songId -> onRemoveSongFromPlaylist(playlist.name, songId) }
                                )
                            }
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
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    isSelectionMode: Boolean,
    canNavigateBack: Boolean,
    onNavigateBack: () -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    headlineIcon: ImageVector
) {
    val headerColor = MaterialTheme.colorScheme.onBackground
    val subheaderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)
    val eyebrowLabel = when {
        isSelectionMode -> "Selection mode"
        canNavigateBack -> "Detail view"
        showSearch -> "Search"
        else -> "Songs"
    }
    val actionButtonColors = androidx.compose.material3.IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = Color(0xFF1A1A1A),
        contentColor = headerColor
    )
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF141414),
                            Color(0xFF111111)
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(18.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = headlineIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = eyebrowLabel.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = headerColor
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = subheaderColor
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (canNavigateBack) {
                        FilledTonalIconButton(onClick = onNavigateBack, colors = actionButtonColors) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = headerColor)
                        }
                    }
                    if (isSelectionMode) {
                        FilledTonalIconButton(onClick = onSelectAll, colors = actionButtonColors) {
                            Icon(Icons.Default.CheckBox, contentDescription = "Select all", tint = headerColor)
                        }
                        FilledTonalIconButton(onClick = onClearSelection, colors = actionButtonColors) {
                            Icon(Icons.Default.Close, contentDescription = "Clear selection", tint = headerColor)
                        }
                    }
                    FilledTonalIconButton(onClick = onToggleSearch, colors = actionButtonColors) {
                        Icon(
                            imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = if (showSearch) "Close search" else "Open search",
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
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF111111),
                        unfocusedContainerColor = Color(0xFF111111),
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text("Search songs") }
                )
            }
        }
    }
}

@Composable
private fun LibraryFilters(
    current: LibraryFilter,
    showPlaylistsFilter: Boolean,
    onSelect: (LibraryFilter) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(
            buildList {
                add(LibraryFilter.TRACKS to "Songs")
                add(LibraryFilter.ALBUMS to "Albums")
                add(LibraryFilter.ARTISTS to "Artists")
                if (showPlaylistsFilter) {
                    add(LibraryFilter.PLAYLISTS to "Lists")
                }
            }
        ) { (filter, label) ->
            FilterChip(
                selected = current == filter,
                onClick = { onSelect(filter) },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color(0xFF041109),
                    selectedLeadingIconColor = Color(0xFF041109),
                    containerColor = Color(0xFF151515),
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    iconColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                leadingIcon = {
                    Icon(
                        imageVector = filter.icon(),
                        contentDescription = null
                    )
                }
            )
        }
    }
}

@Composable
private fun LibrarySortControls(
    sortMode: LibrarySortMode,
    sortDescending: Boolean,
    onSelectSort: (LibrarySortMode) -> Unit,
    onToggleSort: () -> Unit
) {
    var showSortMenu by remember { mutableStateOf(false) }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Box {
                AssistChip(
                    onClick = { showSortMenu = true },
                    label = { Text(sortMode.label()) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = Color(0xFF151515),
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        leadingIconContentColor = MaterialTheme.colorScheme.primary
                    ),
                    leadingIcon = {
                        Icon(sortMode.icon(), contentDescription = null)
                    }
                )
                DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                    LibrarySortMode.entries.forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(mode.label()) },
                            leadingIcon = { Icon(mode.icon(), contentDescription = null) },
                            onClick = {
                                showSortMenu = false
                                onSelectSort(mode)
                            }
                        )
                    }
                }
            }
        }
        item {
            AssistChip(
                onClick = onToggleSort,
                label = { Text(if (sortDescending) "Descending" else "Ascending") },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = Color(0xFF151515),
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconContentColor = MaterialTheme.colorScheme.primary
                ),
                leadingIcon = {
                    Icon(
                        imageVector = if (sortDescending) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                        contentDescription = null
                    )
                }
            )
        }
    }
}

@Composable
private fun LibraryQuickActions(
    currentFilter: LibraryFilter,
    isSelectionMode: Boolean,
    showCreatePlaylistAction: Boolean,
    showSummaryChip: Boolean,
    canPlayAll: Boolean,
    onPlayAll: () -> Unit,
    onCreatePlaylist: () -> Unit,
    onAddSelectedToPlaylist: () -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (currentFilter == LibraryFilter.TRACKS && !isSelectionMode) {
            item {
                FilledTonalButton(
                    onClick = onPlayAll,
                    enabled = canPlayAll,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color(0xFF041109)
                    )
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Text(text = "Play all", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        if (isSelectionMode || showCreatePlaylistAction) {
            item {
                FilledTonalButton(
                    onClick = if (isSelectionMode) onAddSelectedToPlaylist else onCreatePlaylist,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color(0xFF151515),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null)
                    Text(text = if (isSelectionMode) "Add selected" else "New playlist", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        if (showSummaryChip || isSelectionMode) {
            item {
                AssistChip(
                    onClick = {},
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = Color(0xFF151515),
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        leadingIconContentColor = MaterialTheme.colorScheme.primary
                    ),
                    label = {
                        Text(
                            when {
                                isSelectionMode -> "Selected"
                                else -> currentFilter.summaryLabel()
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (isSelectionMode) Icons.Default.CheckBox else currentFilter.icon(),
                            contentDescription = null
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun EmptyLibraryMessage() {
    val titleColor = MaterialTheme.colorScheme.onSurface
    val bodyColor = MaterialTheme.colorScheme.onSurfaceVariant
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        )
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "No local songs found",
                style = MaterialTheme.typography.titleLarge,
                color = titleColor
            )
            Text(
                text = "Make sure audio permission is granted and your music exists in MediaStore.",
                style = MaterialTheme.typography.bodyMedium,
                color = bodyColor
            )
        }
    }
}

@Composable
private fun LocalLibraryStatusBanner(
    title: String,
    body: String,
    loading: Boolean,
    searching: Boolean
) {
    val containerColor = when {
        loading -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        searching -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
    }
    val accentColor = when {
        loading -> MaterialTheme.colorScheme.primary
        searching -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            accentColor.copy(alpha = 0.18f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.5.dp,
                    color = accentColor
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (searching) Icons.Default.Search else Icons.Default.Sync,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun HomeHeaderCard(
    selectedMode: HomeFeedMode,
    onSelectAll: () -> Unit,
    onSelectMusic: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "Fu",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = (-1.2).sp
            )
            Text(
                text = "re",
                modifier = Modifier.offset(y = (-2).dp),
                style = MaterialTheme.typography.displayMedium,
                color = Color(0xFF1ED760),
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = (-1.2).sp
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = selectedMode == HomeFeedMode.ALL,
                onClick = onSelectAll,
                label = {
                    Text(
                        text = "All",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF1ED760),
                    selectedLabelColor = Color(0xFF041106),
                    containerColor = Color(0xFF2A2A2A),
                    labelColor = MaterialTheme.colorScheme.onBackground
                )
            )
            FilterChip(
                selected = selectedMode == HomeFeedMode.MUSIC,
                onClick = onSelectMusic,
                label = {
                    Text(
                        text = "Music",
                        fontWeight = if (selectedMode == HomeFeedMode.MUSIC) FontWeight.SemiBold else FontWeight.Medium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF1ED760),
                    selectedLabelColor = Color(0xFF041106),
                    containerColor = Color(0xFF2A2A2A),
                    labelColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.92f)
                )
            )
        }
    }
}

@Composable
private fun SearchHeader(
    isActive: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onActivate: () -> Unit,
    onDismiss: () -> Unit
) {
    if (isActive) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF2C2C2C))
                .height(60.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = {
                    Text(
                        text = "What do you want to listen to?",
                        color = Color(0xFFB0B0B0),
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                shape = RoundedCornerShape(0.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.White
                )
            )
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Search",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Black
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .clickable(onClick = onActivate)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = Color(0xFF111111),
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "What do you want to listen to?",
                        color = Color(0xFF5B5B5B),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchFocusedHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2C2C2C))
            .height(60.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            placeholder = {
                Text(
                    text = "What do you want to listen to?",
                    color = Color(0xFFB0B0B0),
                    fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            shape = RoundedCornerShape(0.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Color.White
            )
        )
    }
}

private fun SearchBrowseDestination.searchTitle(): String = when (this) {
    SearchBrowseDestination.SONGS -> "Songs"
    SearchBrowseDestination.ALBUMS -> "Albums"
    SearchBrowseDestination.ARTISTS -> "Artists"
    SearchBrowseDestination.PLAYLISTS -> "Playlists"
    SearchBrowseDestination.RECENTLY_ADDED -> "Recently added"
    SearchBrowseDestination.FAVORITES -> "Favorites"
    SearchBrowseDestination.LOSSLESS -> "Lossless"
    SearchBrowseDestination.ALBUM_PICKS -> "Album picks"
    SearchBrowseDestination.ARTIST_MIX -> "Artist mix"
    SearchBrowseDestination.SINGLES -> "Singles"
}

@Composable
private fun SearchBrowseCard(
    tile: SearchBrowseTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val cardHeight = if (compact) 108.dp else 156.dp
    Card(
        onClick = onClick,
        modifier = modifier.height(cardHeight),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = tile.accent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(if (compact) 86.dp else 108.dp)
                    .rotate(16f)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.18f),
                                Color.Transparent
                            )
                        ),
                        RoundedCornerShape(14.dp)
                    )
            )
            Text(
                text = tile.title,
                style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Black,
                modifier = Modifier.align(Alignment.TopStart),
                maxLines = if (compact) 2 else 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tile.subtitle,
                style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.86f),
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(end = if (compact) 68.dp else 84.dp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            (tile.artworkSong ?: tile.song)?.let { artworkSong ->
                SongArtworkThumb(
                    song = artworkSong,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(if (compact) 62.dp else 76.dp)
                        .rotate(14f)
                        .offset(x = 12.dp, y = 12.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }
        }
    }
}

@Composable
private fun SearchRecentRow(
    item: SearchRecentItem,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SongArtworkThumb(
            song = item.artworkSong ?: item.song ?: Song(
                id = -1L,
                title = item.title,
                artist = item.title,
                album = item.title,
                duration = 0L,
                contentUri = item.key
            ),
            modifier = Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(if (item.artist != null) 31.dp else 10.dp))
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.68f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (item.song != null) {
            IconButton(onClick = onToggleAdd) {
                Icon(
                    imageVector = if (isSaved) Icons.Default.Check else Icons.Default.Add,
                    contentDescription = if (isSaved) "Added" else "Add",
                    tint = if (isSaved) Color(0xFF1ED760) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                )
            }
        }
        IconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove",
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun SearchClearButton(
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            onClick = onClick,
            shape = RoundedCornerShape(999.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.onBackground.copy(alpha = 0.34f)
            )
        ) {
            Text(
                text = "Clear recent searches",
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SearchBrowseDetailScreen(
    destination: SearchBrowseDestination,
    bottomOverlayPadding: Dp,
    recommendedSongs: List<Song>,
    recentSongs: List<Song>,
    featuredAlbums: List<AlbumUiModel>,
    favoriteArtists: List<ArtistUiModel>,
    playlists: List<PlaylistUiModel>,
    allSongs: List<Song>,
    allAlbums: List<AlbumUiModel>,
    allArtists: List<ArtistUiModel>,
    favorites: Set<Long>,
    offlineEssentials: List<Song>,
    onBack: () -> Unit,
    onPlaySong: (Song, List<Song>?) -> Unit,
    onPlayAlbum: (AlbumUiModel) -> Unit,
    onPlayArtist: (ArtistUiModel) -> Unit,
    onPlayPlaylist: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomOverlayPadding),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        item {
            SearchBrowseHero(
                title = destination.heroTitle(),
                colors = destination.heroGradient(),
                onBack = onBack
            )
        }
        when (destination) {
            SearchBrowseDestination.SONGS -> {
                item {
                    SearchBrowseSection(title = "Discover new music")
                }
                item {
                    SearchBrowseSongRow(
                        songs = recommendedSongs.ifEmpty { allSongs.take(6) },
                        subtitleForSong = { song -> "${song.artist} | ${song.album}" },
                        onPlaySong = { song -> onPlaySong(song, allSongs) }
                    )
                }
                item {
                    SearchBrowseSection(title = "Playlists from your library")
                }
                item {
                    SearchBrowsePlaylistRow(
                        playlists = playlists.ifEmpty {
                            buildGeneratedPlaylists(recommendedSongs, recentSongs, favorites)
                        },
                        realPlaylistNames = playlists.map { it.name }.toSet(),
                        onPlayPlaylist = onPlayPlaylist,
                        onPlayGeneratedPlaylist = { songs ->
                            if (songs.isNotEmpty()) onPlaySong(songs.first(), songs)
                        }
                    )
                }
            }

            SearchBrowseDestination.ALBUMS,
            SearchBrowseDestination.ALBUM_PICKS -> {
                item {
                    SearchBrowseSection(title = "Featured albums")
                }
                item {
                    SearchBrowseAlbumRow(
                        albums = featuredAlbums.ifEmpty { allAlbums.take(8) },
                        onPlayAlbum = onPlayAlbum
                    )
                }
                item {
                    SearchBrowseSection(title = "Browse all albums")
                }
                item {
                    SearchBrowseAlbumRow(
                        albums = allAlbums.take(12),
                        onPlayAlbum = onPlayAlbum
                    )
                }
            }

            SearchBrowseDestination.ARTISTS,
            SearchBrowseDestination.ARTIST_MIX -> {
                item {
                    SearchBrowseSection(title = "Your favorite artists")
                }
                item {
                    SearchBrowseArtistRow(
                        artists = favoriteArtists.ifEmpty { allArtists.take(8) },
                        onPlayArtist = onPlayArtist
                    )
                }
                item {
                    SearchBrowseSection(title = "Based on your local library")
                }
                item {
                    SearchBrowseArtistRow(
                        artists = allArtists.take(12),
                        onPlayArtist = onPlayArtist
                    )
                }
            }

            SearchBrowseDestination.PLAYLISTS -> {
                item {
                    SearchBrowseSection(title = "Playlists from your library")
                }
                item {
                    SearchBrowsePlaylistRow(
                        playlists = playlists.ifEmpty {
                            buildGeneratedPlaylists(recommendedSongs, recentSongs, favorites)
                        },
                        realPlaylistNames = playlists.map { it.name }.toSet(),
                        onPlayPlaylist = onPlayPlaylist,
                        onPlayGeneratedPlaylist = { songs ->
                            if (songs.isNotEmpty()) onPlaySong(songs.first(), songs)
                        }
                    )
                }
                item {
                    SearchBrowseSection(title = "More local mixes")
                }
                item {
                    SearchBrowseSongRow(
                        songs = recommendedSongs.ifEmpty { allSongs.take(6) },
                        subtitleForSong = { song -> "Picked from ${song.artist}" },
                        onPlaySong = { song -> onPlaySong(song, allSongs) }
                    )
                }
            }

            SearchBrowseDestination.RECENTLY_ADDED -> {
                item {
                    SearchBrowseSection(title = "Fresh from your library")
                }
                item {
                    SearchBrowseSongRow(
                        songs = recentSongs.ifEmpty { allSongs.take(8) },
                        subtitleForSong = { song -> "${song.artist} | Recent add" },
                        onPlaySong = { song -> onPlaySong(song, allSongs) }
                    )
                }
                item {
                    SearchBrowseSection(title = "Albums you just added")
                }
                item {
                    SearchBrowseAlbumRow(
                        albums = allAlbums.take(10),
                        onPlayAlbum = onPlayAlbum
                    )
                }
            }

            SearchBrowseDestination.FAVORITES -> {
                val favoriteSongs = allSongs.filter { it.id in favorites }
                item {
                    SearchBrowseSection(title = "Favorite tracks")
                }
                item {
                    SearchBrowseSongRow(
                        songs = favoriteSongs.ifEmpty { recommendedSongs.take(6) },
                        subtitleForSong = { song -> "${song.artist} | Saved by you" },
                        onPlaySong = { song -> onPlaySong(song, favoriteSongs.ifEmpty { allSongs }) }
                    )
                }
                item {
                    SearchBrowseSection(title = "Favorite artists")
                }
                item {
                    SearchBrowseArtistRow(
                        artists = favoriteArtists.ifEmpty { allArtists.take(8) },
                        onPlayArtist = onPlayArtist
                    )
                }
            }

            SearchBrowseDestination.LOSSLESS -> {
                item {
                    SearchBrowseSection(title = "Lossless essentials")
                }
                item {
                    SearchBrowseSongRow(
                        songs = offlineEssentials.ifEmpty { allSongs.take(8) },
                        subtitleForSong = { song -> "${song.artist} | Offline quality pick" },
                        onPlaySong = { song -> onPlaySong(song, offlineEssentials.ifEmpty { allSongs }) }
                    )
                }
                item {
                    SearchBrowseSection(title = "Albums worth hearing fully")
                }
                item {
                    SearchBrowseAlbumRow(
                        albums = featuredAlbums.ifEmpty { allAlbums.take(8) },
                        onPlayAlbum = onPlayAlbum
                    )
                }
            }

            SearchBrowseDestination.SINGLES -> {
                item {
                    SearchBrowseSection(title = "Discover new music")
                }
                item {
                    SearchBrowseSongRow(
                        songs = recommendedSongs.ifEmpty { allSongs.take(8) },
                        subtitleForSong = { song -> "${song.artist} | Single pick" },
                        onPlaySong = { song -> onPlaySong(song, allSongs) }
                    )
                }
                item {
                    SearchBrowseSection(title = "Based on your recent listening")
                }
                item {
                    SearchBrowseSongRow(
                        songs = recentSongs.ifEmpty { allSongs.take(8) },
                        subtitleForSong = { song -> "${song.artist} | Similar local vibe" },
                        onPlaySong = { song -> onPlaySong(song, allSongs) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchBrowseHero(
    title: String,
    colors: List<Color>,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(232.dp)
            .background(
                Brush.verticalGradient(colors)
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 18.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart)) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.displayLarge,
            color = Color.White,
            fontWeight = FontWeight.Black,
            modifier = Modifier.align(Alignment.BottomStart)
        )
    }
}

@Composable
private fun SearchBrowseSection(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(horizontal = 16.dp),
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onBackground,
        fontWeight = FontWeight.Black
    )
}

@Composable
private fun SearchBrowseSongRow(
    songs: List<Song>,
    subtitleForSong: (Song) -> String,
    onPlaySong: (Song) -> Unit
) {
    val rowState = rememberLazyListState()
    LazyRow(
        state = rowState,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        flingBehavior = rememberSnapFlingBehavior(
            lazyListState = rowState,
            snapPosition = SnapPosition.Start
        )
    ) {
        items(songs.take(10), key = { it.contentUri }) { song ->
            SearchEditorialCard(
                title = song.title,
                subtitle = subtitleForSong(song),
                artworkSong = song,
                onClick = { onPlaySong(song) }
            )
        }
    }
}

@Composable
private fun SearchBrowseAlbumRow(
    albums: List<AlbumUiModel>,
    onPlayAlbum: (AlbumUiModel) -> Unit
) {
    val rowState = rememberLazyListState()
    LazyRow(
        state = rowState,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        flingBehavior = rememberSnapFlingBehavior(
            lazyListState = rowState,
            snapPosition = SnapPosition.Start
        )
    ) {
        items(albums, key = { "${it.name}_${it.artist}" }) { album ->
            val artworkSong = album.songs.firstOrNull() ?: Song(
                id = -1L,
                title = album.name,
                artist = album.artist,
                album = album.name,
                duration = 0L,
                contentUri = "album:${album.name}:${album.artist}"
            )
            SearchEditorialCard(
                title = album.name,
                subtitle = "${album.artist} | ${album.songs.size} tracks",
                artworkSong = artworkSong,
                onClick = { onPlayAlbum(album) }
            )
        }
    }
}

@Composable
private fun SearchBrowseArtistRow(
    artists: List<ArtistUiModel>,
    onPlayArtist: (ArtistUiModel) -> Unit
) {
    val rowState = rememberLazyListState()
    LazyRow(
        state = rowState,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        flingBehavior = rememberSnapFlingBehavior(
            lazyListState = rowState,
            snapPosition = SnapPosition.Start
        )
    ) {
        items(artists, key = { it.name }) { artist ->
            val artworkSong = artist.songs.firstOrNull() ?: Song(
                id = -1L,
                title = artist.name,
                artist = artist.name,
                album = artist.name,
                duration = 0L,
                contentUri = "artist:${artist.name}"
            )
            SearchEditorialCard(
                title = artist.name,
                subtitle = "${artist.songs.size} tracks in your library",
                artworkSong = artworkSong,
                onClick = { onPlayArtist(artist) }
            )
        }
    }
}

@Composable
private fun SearchBrowsePlaylistRow(
    playlists: List<PlaylistUiModel>,
    realPlaylistNames: Set<String>,
    onPlayPlaylist: (String) -> Unit,
    onPlayGeneratedPlaylist: (List<Song>) -> Unit
) {
    val rowState = rememberLazyListState()
    LazyRow(
        state = rowState,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        flingBehavior = rememberSnapFlingBehavior(
            lazyListState = rowState,
            snapPosition = SnapPosition.Start
        )
    ) {
        items(playlists, key = { it.name }) { playlist ->
            val artworkSong = playlist.songs.firstOrNull() ?: Song(
                id = -1L,
                title = playlist.name,
                artist = playlist.name,
                album = playlist.name,
                duration = 0L,
                contentUri = "playlist:${playlist.name}"
            )
            SearchEditorialCard(
                title = playlist.name,
                subtitle = if (playlist.songs.isEmpty()) "Generated from your library" else "Playlist | ${playlist.songs.size} tracks",
                artworkSong = artworkSong,
                onClick = {
                    if (playlist.name in realPlaylistNames) onPlayPlaylist(playlist.name) else onPlayGeneratedPlaylist(playlist.songs)
                }
            )
        }
    }
}

@Composable
private fun SearchEditorialCard(
    title: String,
    subtitle: String,
    artworkSong: Song,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(176.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SongArtworkThumb(
                song = artworkSong,
                modifier = Modifier
                    .size(176.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.62f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            )
        }
    }
}

private fun buildGeneratedPlaylists(
    recommendedSongs: List<Song>,
    recentSongs: List<Song>,
    favorites: Set<Long>
): List<PlaylistUiModel> {
    val discover = recommendedSongs.take(8)
    val recents = recentSongs.take(8)
    val favoritesMix = (recommendedSongs + recentSongs).distinctBy { it.id }.filter { it.id in favorites }.take(8)
    return listOfNotNull(
        discover.takeIf { it.isNotEmpty() }?.let { PlaylistUiModel("Discover new music", it) },
        recents.takeIf { it.isNotEmpty() }?.let { PlaylistUiModel("Local recents", it) },
        favoritesMix.takeIf { it.isNotEmpty() }?.let { PlaylistUiModel("Saved favorites", it) }
    )
}

private fun SearchBrowseDestination.heroTitle(): String = when (this) {
    SearchBrowseDestination.SONGS -> "Music"
    SearchBrowseDestination.ALBUMS -> "Albums"
    SearchBrowseDestination.ARTISTS -> "Artists"
    SearchBrowseDestination.PLAYLISTS -> "Playlists"
    SearchBrowseDestination.RECENTLY_ADDED -> "Recently added"
    SearchBrowseDestination.FAVORITES -> "Favorites"
    SearchBrowseDestination.LOSSLESS -> "Lossless"
    SearchBrowseDestination.ALBUM_PICKS -> "Album picks"
    SearchBrowseDestination.ARTIST_MIX -> "Artist mix"
    SearchBrowseDestination.SINGLES -> "Singles"
}

private fun SearchBrowseDestination.heroGradient(): List<Color> = when (this) {
    SearchBrowseDestination.SONGS -> listOf(Color(0xFFE21A93), Color(0xFF66134A), Color(0xFF121212))
    SearchBrowseDestination.ALBUMS -> listOf(Color(0xFF3855FF), Color(0xFF18215C), Color(0xFF121212))
    SearchBrowseDestination.ARTISTS -> listOf(Color(0xFF8A44FF), Color(0xFF381960), Color(0xFF121212))
    SearchBrowseDestination.PLAYLISTS -> listOf(Color(0xFF0F8E72), Color(0xFF144A40), Color(0xFF121212))
    SearchBrowseDestination.RECENTLY_ADDED -> listOf(Color(0xFFFF7A18), Color(0xFF6D3412), Color(0xFF121212))
    SearchBrowseDestination.FAVORITES -> listOf(Color(0xFFE53935), Color(0xFF5C1917), Color(0xFF121212))
    SearchBrowseDestination.LOSSLESS -> listOf(Color(0xFF00A896), Color(0xFF0E4C47), Color(0xFF121212))
    SearchBrowseDestination.ALBUM_PICKS -> listOf(Color(0xFF2B7FFF), Color(0xFF183969), Color(0xFF121212))
    SearchBrowseDestination.ARTIST_MIX -> listOf(Color(0xFF7B61FF), Color(0xFF2C2556), Color(0xFF121212))
    SearchBrowseDestination.SINGLES -> listOf(Color(0xFFEF5DA8), Color(0xFF612846), Color(0xFF121212))
}

@Composable
private fun HomeSectionTitle(
    title: String,
    subtitle: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
        )
    }
}

@Composable
private fun HomeRecentTrackRow(
    song: Song,
    onPlay: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SongArtworkThumb(
            song = song,
            modifier = Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(10.dp))
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artist,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onPlay) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = MaterialTheme.colorScheme.onBackground)
        }
    }
}

@Composable
private fun HomeRecommendationCard(
    song: Song,
    reason: String,
    onPlay: () -> Unit
) {
    Card(
        onClick = onPlay,
        modifier = Modifier.width(212.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131313)),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SongArtworkThumb(
                song = song,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 168.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${song.artist} • $reason",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeTodayRecommendationCard(
    song: Song,
    reason: String,
    onPlay: () -> Unit
) {
    Card(
        onClick = onPlay,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SongArtworkThumb(
                song = song,
                modifier = Modifier
                    .size(108.dp)
                    .clip(RoundedCornerShape(24.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${song.artist} - ${song.album}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.74f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                FilledTonalButton(
                    onClick = onPlay,
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                    Text("Play now")
                }
            }
        }
    }
}

@Composable
private fun HomeAlbumCard(
    album: AlbumUiModel,
    onPlay: () -> Unit
) {
    val albumSong = album.songs.firstOrNull() ?: Song(
        id = -1L,
        title = album.name,
        artist = album.artist,
        album = album.name,
        duration = 0L,
        contentUri = "album:${album.name}:${album.artist}"
    )

    Card(
        onClick = onPlay,
        modifier = Modifier.width(198.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131313)),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SongArtworkThumb(
                song = albumSong,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 158.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Text(
                text = album.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${album.artist} - ${album.songs.size} tracks",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeArtistCard(
    artist: ArtistUiModel,
    onPlay: () -> Unit
) {
    val artistSong = artist.songs.firstOrNull() ?: Song(
        id = -1L,
        title = artist.name,
        artist = artist.name,
        album = artist.name,
        duration = 0L,
        contentUri = "artist:${artist.name}"
    )

    Card(
        onClick = onPlay,
        modifier = Modifier.width(184.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131313)),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SongArtworkThumb(
                song = artistSong,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 150.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Text(
                text = artist.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${artist.songs.size} tracks in your library",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SongArtworkThumb(
    song: Song,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = song.albumArtUri, key2 = song.contentUri) {
        value = withContext(Dispatchers.IO) {
            loadArtworkImageBitmap(context, song.albumArtUri, song.contentUri)
        }
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = "Album art",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LibraryMusic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
private fun PlaylistsEmptyState(
    onCreatePlaylist: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.PlaylistPlay,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "No playlists yet",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Create your first playlist and start grouping songs into something intentional.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.74f)
            )
            Button(onClick = onCreatePlaylist) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text(text = "Create playlist", modifier = Modifier.padding(start = 8.dp))
            }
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
    val titleColor = MaterialTheme.colorScheme.onBackground
    val metaColor = titleColor.copy(alpha = 0.72f)
    val cardContainerColor = when {
        isSelected -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.82f)
        isCurrent -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.84f)
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
    }
    val cardBorderColor = when {
        isSelected -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.24f)
        isCurrent -> MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
    }

    Card(
        modifier = Modifier.fillMaxWidth().combinedClickable(
            onClick = { if (isSelectionMode) onToggleSelection() else onPlay() },
            onLongClick = onStartSelection
        ),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            cardBorderColor
        ),
        colors = CardDefaults.cardColors(containerColor = cardContainerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSelectionMode) {
                Checkbox(checked = isSelected, onCheckedChange = { onToggleSelection() })
            } else {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.14f),
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.LibraryMusic, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${song.artist} | ${song.album}",
                    style = MaterialTheme.typography.labelMedium,
                    color = metaColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!isSelectionMode) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More options", modifier = Modifier.size(17.dp))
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
        }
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
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.74f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        ListItem(
            headlineContent = {
                Text(
                    text = album.name,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            supportingContent = {
                Text(
                    "${album.artist} - ${album.songs.size} tracks",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                )
            },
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
        shape = RoundedCornerShape(26.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.76f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ListItem(
                headlineContent = {
                    Text(
                        text = album.name,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                supportingContent = {
                    Text(
                        "${album.artist} - ${album.songs.size} tracks",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                    )
                },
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ArtistRow(
    artist: ArtistUiModel,
    onOpen: () -> Unit,
    onPlay: () -> Unit
) {
    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.74f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        ListItem(
            headlineContent = {
                Text(
                    text = artist.name,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            supportingContent = {
                Text(
                    "${artist.songs.size} tracks | ${artist.songs.totalDurationLabel()}",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                )
            },
            leadingContent = { Icon(Icons.Default.Person, contentDescription = null) },
            trailingContent = {
                IconButton(onClick = onPlay) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Play artist")
                }
            }
        )
    }
}

@Composable
private fun ArtistSongsCard(
    artist: ArtistUiModel,
    currentSongId: Long?,
    favorites: Set<Long>,
    onPlayArtist: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToPlaylist: (Song) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.76f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ListItem(
                headlineContent = {
                    Text(
                        text = artist.name,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                supportingContent = {
                    Text(
                        "${artist.songs.size} tracks | ${artist.songs.totalDurationLabel()}",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                    )
                },
                leadingContent = { Icon(Icons.Default.Person, contentDescription = null) },
                trailingContent = {
                    Button(onClick = onPlayArtist, enabled = artist.songs.isNotEmpty()) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Text(text = "Play", modifier = Modifier.padding(start = 8.dp))
                    }
                }
            )
            artist.songs.forEach { song ->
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
private fun PlaylistRow(
    playlist: PlaylistUiModel,
    onPlay: () -> Unit,
    onDelete: () -> Unit,
    onRemoveSong: (Long) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.74f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.14f),
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.PlaylistPlay,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = playlist.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${playlist.songs.size} tracks | ${playlist.songs.totalDurationLabel()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPlay, enabled = playlist.songs.isNotEmpty(), modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play playlist", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.Close else Icons.Default.MoreVert,
                            contentDescription = if (expanded) "Collapse" else "Expand",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete playlist", modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (expanded) {
                if (playlist.songs.isEmpty()) {
                    Text(
                        text = "This playlist is empty.",
                        modifier = Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    playlist.songs.take(6).forEach { song ->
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = song.title,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${song.artist} | ${song.album}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        AssistChip(
            onClick = onRemove,
            label = { Text("Remove") },
            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) }
        )
    }
}

private fun List<Song>.totalDurationLabel(): String {
    val totalMinutes = (sumOf { it.duration } / 1000L / 60L).coerceAtLeast(0L)
    return if (totalMinutes >= 60L) {
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        "${hours}h ${minutes}m"
    } else {
        "${totalMinutes} min"
    }
}

private fun List<Song>.takeRecentAcrossArtists(limit: Int): List<Song> {
    return sortedByDescending(Song::dateAdded).takeDiverseSongs(limit)
}

private fun List<Song>.takeDiverseSongs(limit: Int): List<Song> {
    if (limit <= 0 || isEmpty()) return emptyList()

    val selected = mutableListOf<Song>()
    val selectedIds = mutableSetOf<Long>()
    val usedArtists = mutableSetOf<String>()
    val usedAlbums = mutableSetOf<String>()

    fun tryAdd(song: Song, trackAlbumDiversity: Boolean) {
        if (song.id in selectedIds || selected.size >= limit) return
        val artistKey = song.artist.trim().lowercase()
        val albumKey = "${song.artist}::${song.album}".trim().lowercase()
        if (trackAlbumDiversity && albumKey in usedAlbums) return
        if (!usedArtists.add(artistKey)) return
        if (trackAlbumDiversity) usedAlbums += albumKey
        selected += song
        selectedIds += song.id
    }

    forEach { song -> tryAdd(song, trackAlbumDiversity = true) }
    if (selected.size < limit) {
        forEach { song ->
            if (song.id !in selectedIds) {
                val albumKey = "${song.artist}::${song.album}".trim().lowercase()
                if (albumKey !in usedAlbums) {
                    usedAlbums += albumKey
                    selected += song
                    selectedIds += song.id
                    if (selected.size >= limit) return@forEach
                }
            }
        }
    }
    if (selected.size < limit) {
        forEach { song ->
            if (song.id !in selectedIds) {
                selected += song
                selectedIds += song.id
                if (selected.size >= limit) return@forEach
            }
        }
    }

    return selected.take(limit)
}

private fun selectFeaturedAlbums(albums: List<AlbumUiModel>, limit: Int): List<AlbumUiModel> {
    val ordered = albums.sortedWith(
        compareByDescending<AlbumUiModel> { album -> album.songs.maxOfOrNull(Song::dateAdded) ?: 0L }
            .thenByDescending { album -> album.songs.size }
    )
    val primary = ordered.distinctBy { it.artist.trim().lowercase() }.take(limit)
    return if (primary.size >= limit) {
        primary
    } else {
        (primary + ordered.filterNot { album -> primary.any { it.name == album.name && it.artist == album.artist } })
            .take(limit)
    }
}

private fun selectFeaturedArtists(artists: List<ArtistUiModel>, limit: Int): List<ArtistUiModel> {
    return artists
        .sortedWith(compareByDescending<ArtistUiModel> { it.songs.size }.thenBy { it.name.lowercase() })
        .take(limit)
}

private fun recommendedOfflineSongs(uiState: PlayerUiState): List<Song> {
    val favorites = uiState.songs.filter { it.id in uiState.favorites }
    val favoriteArtists = favorites.map(Song::artist).toSet()
    val favoriteAlbums = favorites.map(Song::album).toSet()

    val recommended = linkedSetOf<Song>()
    uiState.currentSong?.let { current ->
        uiState.songs
            .filter { it.id != current.id && (it.artist == current.artist || it.album == current.album) }
            .sortedByDescending(Song::dateAdded)
            .takeDiverseSongs(3)
            .forEach(recommended::add)
    }
    uiState.songs
        .filter { it.id !in uiState.favorites && (it.artist in favoriteArtists || it.album in favoriteAlbums) }
        .sortedByDescending(Song::dateAdded)
        .takeDiverseSongs(5)
        .forEach(recommended::add)
    uiState.songs
        .filter { it.isLosslessSource() }
        .sortedByDescending(Song::dateAdded)
        .takeDiverseSongs(4)
        .forEach(recommended::add)
    uiState.songs
        .sortedByDescending(Song::dateAdded)
        .takeDiverseSongs(8)
        .forEach(recommended::add)

    return recommended.toList().takeDiverseSongs(8)
}

private fun recommendationReason(song: Song, uiState: PlayerUiState): String {
    return when {
        uiState.currentSong != null && (song.artist == uiState.currentSong.artist || song.album == uiState.currentSong.album) ->
            "Similar to what’s playing"
        song.id in uiState.favorites -> "From your liked songs"
        song.isLosslessSource() -> "Great offline lossless pick"
        else -> "From your local library"
    }
}

private fun LibrarySortMode.label(): String = when (this) {
    LibrarySortMode.RECENTLY_ADDED -> "Recent"
    LibrarySortMode.TITLE -> "Title"
    LibrarySortMode.ARTIST -> "Artist"
    LibrarySortMode.ALBUM -> "Album"
}

private fun LibrarySortMode.icon(): ImageVector = when (this) {
    LibrarySortMode.RECENTLY_ADDED -> Icons.Default.AccessTime
    LibrarySortMode.TITLE -> Icons.Default.SortByAlpha
    LibrarySortMode.ARTIST -> Icons.Default.Person
    LibrarySortMode.ALBUM -> Icons.Default.Album
}

private fun LibraryFilter.icon(): ImageVector = when (this) {
    LibraryFilter.TRACKS -> Icons.Default.LibraryMusic
    LibraryFilter.ALBUMS -> Icons.Default.Album
    LibraryFilter.ARTISTS -> Icons.Default.Person
    LibraryFilter.PLAYLISTS -> Icons.AutoMirrored.Filled.PlaylistPlay
}

private fun LibraryFilter.summaryLabel(): String = when (this) {
    LibraryFilter.TRACKS -> "All tracks"
    LibraryFilter.ALBUMS -> "Album view"
    LibraryFilter.ARTISTS -> "Artist view"
    LibraryFilter.PLAYLISTS -> "Playlist view"
}
