package com.example.fure.playback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fure.AppReference
import com.example.fure.data.AppPreferences
import com.example.fure.data.CustomThemeConfig
import com.example.fure.data.MusicRepository
import com.example.fure.data.ThemeMode
import com.example.fure.model.Song
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PlayerViewModel(
    private val musicRepository: MusicRepository,
    private val appPreferences: AppPreferences,
    private val playbackConnection: PlaybackConnection,
    private val playbackManager: PlaybackManager
) : ViewModel() {

    private val songs = MutableStateFlow<List<Song>>(emptyList())
    private val isLoadingLibrary = MutableStateFlow(false)
    private val searchQuery = MutableStateFlow("")
    private val libraryFilter = MutableStateFlow(LibraryFilter.TRACKS)
    private val sortDescending = MutableStateFlow(false)

    private data class PreferencesSnapshot(
        val favorites: Set<Long>,
        val themeMode: ThemeMode,
        val customTheme: CustomThemeConfig,
        val bitPerfectEnabled: Boolean,
        val playlists: Map<String, Set<Long>>
    )

    private data class ControlsSnapshot(
        val searchQuery: String,
        val libraryFilter: LibraryFilter,
        val sortDescending: Boolean
    )

    private data class LibrarySnapshot(
        val songs: List<Song>,
        val visibleSongs: List<Song>,
        val albums: List<AlbumUiModel>,
        val artists: List<ArtistUiModel>,
        val playlists: List<PlaylistUiModel>,
        val favorites: Set<Long>,
        val themeMode: ThemeMode,
        val customTheme: CustomThemeConfig,
        val bitPerfectEnabled: Boolean,
        val searchQuery: String,
        val libraryFilter: LibraryFilter,
        val sortDescending: Boolean,
        val isLoadingLibrary: Boolean
    )

    private val preferencesSnapshot = combine(
        appPreferences.favoriteIds,
        appPreferences.themeMode,
        appPreferences.customTheme,
        appPreferences.bitPerfectEnabled,
        appPreferences.playlists
    ) { favorites, themeMode, customTheme, bitPerfectEnabled, playlists ->
        PreferencesSnapshot(
            favorites = favorites,
            themeMode = themeMode,
            customTheme = customTheme,
            bitPerfectEnabled = bitPerfectEnabled,
            playlists = playlists
        )
    }

    private val controlsSnapshot = combine(
        searchQuery,
        libraryFilter
    ) { query, filter ->
        query to filter
    }.combine(sortDescending) { pair, descending ->
        ControlsSnapshot(
            searchQuery = pair.first,
            libraryFilter = pair.second,
            sortDescending = descending
        )
    }

    private val baseSnapshot = combine(
        songs,
        isLoadingLibrary
    ) { songsValue, loading ->
        songsValue to loading
    }

    private val librarySnapshot = combine(
        baseSnapshot,
        preferencesSnapshot
    ) { base, preferences ->
        base to preferences
    }.combine(controlsSnapshot) { combined, controls ->
        val songsValue = combined.first.first
        val loadingValue = combined.first.second
        val preferences = combined.second

        val descending = controls.sortDescending
        val normalizedQuery = controls.searchQuery.trim()
        val sortedSongs = sortTracksByRecent(songsValue, descending)
        val groupedSongs = sortSongsAlphabetically(songsValue, descending)

        val visibleSongs = sortedSongs.filter { song ->
            normalizedQuery.isBlank() ||
                    song.title.contains(normalizedQuery, ignoreCase = true) ||
                    song.artist.contains(normalizedQuery, ignoreCase = true) ||
                    song.album.contains(normalizedQuery, ignoreCase = true)
        }

        val albums = groupedSongs
            .groupBy { it.album to it.artist }
            .map { (key, groupedSongs) ->
                AlbumUiModel(
                    name = key.first,
                    artist = key.second,
                    songs = sortSongsAlphabetically(groupedSongs, descending)
                )
            }
            .filter { album ->
                normalizedQuery.isBlank() ||
                        album.name.contains(normalizedQuery, ignoreCase = true) ||
                        album.artist.contains(normalizedQuery, ignoreCase = true)
            }
            .sortedWith(
                compareBy<AlbumUiModel> { it.name.lowercase() }
                    .thenBy { it.artist.lowercase() }
                    .let { if (descending) it.reversed() else it }
            )

        val artists = groupedSongs
            .groupBy { it.artist }
            .map { (artistName, groupedSongs) ->
                ArtistUiModel(
                    name = artistName,
                    songs = sortSongsAlphabetically(groupedSongs, descending)
                )
            }
            .filter { artist ->
                normalizedQuery.isBlank() ||
                        artist.name.contains(normalizedQuery, ignoreCase = true)
            }
            .sortedWith(
                compareBy<ArtistUiModel> { it.name.lowercase() }
                    .let { if (descending) it.reversed() else it }
            )

        val playlists = preferences.playlists
            .map { (name, songIds) ->
                PlaylistUiModel(
                    name = name,
                    songs = groupedSongs.filter { it.id in songIds }
                )
            }
            .filter { playlist ->
                normalizedQuery.isBlank() ||
                        playlist.name.contains(normalizedQuery, ignoreCase = true)
            }
            .sortedWith(
                compareBy<PlaylistUiModel> { it.name.lowercase() }
                    .let { if (descending) it.reversed() else it }
            )

        LibrarySnapshot(
            songs = sortedSongs,
            visibleSongs = visibleSongs,
            albums = albums,
            artists = artists,
            playlists = playlists,
            favorites = preferences.favorites,
            themeMode = preferences.themeMode,
            customTheme = preferences.customTheme,
            bitPerfectEnabled = preferences.bitPerfectEnabled,
            searchQuery = controls.searchQuery,
            libraryFilter = controls.libraryFilter,
            sortDescending = controls.sortDescending,
            isLoadingLibrary = loadingValue
        )
    }

    val uiState: StateFlow<PlayerUiState> = combine(
        librarySnapshot,
        playbackConnection.state
    ) { library, playback ->
        PlayerUiState(
            songs = library.songs,
            visibleSongs = library.visibleSongs,
            albums = library.albums,
            artists = library.artists,
            playlists = library.playlists,
            queue = playback.queue,
            currentSong = playback.currentSong,
            currentIndex = playback.currentIndex,
            isPlaying = playback.isPlaying,
            playbackState = playback.playbackState,
            positionMs = playback.currentPositionMs,
            durationMs = playback.durationMs,
            bufferedPositionMs = playback.bufferedPositionMs,
            shuffleEnabled = playback.shuffleEnabled,
            repeatMode = playback.repeatMode,
            favorites = library.favorites,
            themeMode = library.themeMode,
            customTheme = library.customTheme,
            bitPerfectEnabled = library.bitPerfectEnabled,
            searchQuery = library.searchQuery,
            libraryFilter = library.libraryFilter,
            sortDescending = library.sortDescending,
            isConnected = playback.isConnected,
            isLoadingLibrary = library.isLoadingLibrary
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlayerUiState(
            favorites = appPreferences.getFavoriteIds(),
            themeMode = appPreferences.getThemeMode(),
            customTheme = appPreferences.getCustomTheme()
        )
    )

    init {
        startPositionUpdates()
    }

    fun refreshLibrary() {
        viewModelScope.launch {
            isLoadingLibrary.value = true
            songs.value = musicRepository.loadSongs()
            isLoadingLibrary.value = false
        }
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setLibraryFilter(filter: LibraryFilter) {
        libraryFilter.value = filter
    }

    fun toggleSortOrder() {
        sortDescending.value = !sortDescending.value
    }

    fun playSong(song: Song) {
        val queue = uiState.value.visibleSongs.ifEmpty { uiState.value.songs }
        val index = queue.indexOfFirst { it.id == song.id }
        if (index >= 0) {
            playbackManager.playSongs(queue, index)
        } else {
            playbackManager.playSong(song, uiState.value.songs)
        }
    }

    fun playAll(startIndex: Int = 0) {
        val queue = uiState.value.visibleSongs.ifEmpty { uiState.value.songs }
        if (queue.isNotEmpty()) {
            playbackManager.playSongs(queue, startIndex.coerceIn(0, queue.lastIndex))
        }
    }

    fun playAlbum(album: AlbumUiModel) {
        if (album.songs.isNotEmpty()) {
            playbackManager.playSongs(album.songs, 0)
        }
    }

    fun playArtist(artist: ArtistUiModel) {
        if (artist.songs.isNotEmpty()) {
            playbackManager.playSongs(artist.songs, 0)
        }
    }

    fun playPlaylist(playlistName: String) {
        val playlist = uiState.value.playlists.firstOrNull { it.name == playlistName } ?: return
        if (playlist.songs.isNotEmpty()) {
            playbackManager.playSongs(playlist.songs, 0)
        }
    }

    fun playQueueItem(index: Int) {
        playbackManager.playQueueFromIndex(index)
    }

    fun togglePlayPause() = playbackManager.togglePlayPause()

    fun play() = playbackManager.play()

    fun pause() = playbackManager.pause()

    fun next() = playbackManager.next()

    fun previous() = playbackManager.previous()

    fun seekTo(positionMs: Long) = playbackManager.seekTo(positionMs)

    fun toggleShuffle() {
        playbackManager.setShuffleEnabled(!uiState.value.shuffleEnabled)
    }

    fun cycleRepeatMode() = playbackManager.cycleRepeatMode()

    fun toggleFavorite(songId: Long) {
        appPreferences.toggleFavoriteId(songId)
    }

    fun isFavorite(songId: Long): Boolean = appPreferences.isFavorite(songId)

    fun setThemeMode(mode: ThemeMode) {
        appPreferences.setThemeMode(mode)
    }

    fun setCustomAccentColor(color: Int) {
        appPreferences.setCustomAccentColor(color)
    }

    fun setBitPerfectEnabled(enabled: Boolean) {
        appPreferences.setBitPerfectEnabled(enabled)
    }

    fun setCustomBackgroundUri(uri: String?) {
        appPreferences.setCustomBackgroundUri(uri)
    }

    fun createPlaylist(name: String) {
        appPreferences.createPlaylist(name)
    }

    fun deletePlaylist(name: String) {
        appPreferences.deletePlaylist(name)
    }

    fun addSongToPlaylist(playlistName: String, songId: Long) {
        appPreferences.addSongToPlaylist(playlistName, songId)
    }

    fun addSongsToPlaylist(playlistName: String, songIds: Set<Long>) {
        songIds.forEach { songId ->
            appPreferences.addSongToPlaylist(playlistName, songId)
        }
    }

    fun removeSongFromPlaylist(playlistName: String, songId: Long) {
        appPreferences.removeSongFromPlaylist(playlistName, songId)
    }

    fun hasAudioPermission(): Boolean = musicRepository.hasRequiredAudioPermission()

    fun stopPlaybackAndClose() {
        playbackManager.stopPlaybackAndClose()
    }

    private fun startPositionUpdates() {
        viewModelScope.launch {
            while (isActive) {
                playbackConnection.refreshPosition()
                delay(500L)
            }
        }
    }

    private fun sortTracksByRecent(list: List<Song>, descending: Boolean): List<Song> {
        val comparator = compareByDescending<Song> { it.dateAdded }
            .thenBy { it.title.lowercase() }
            .thenBy { it.artist.lowercase() }

        return if (descending) {
            list.sortedWith(comparator.reversed())
        } else {
            list.sortedWith(comparator)
        }
    }

    private fun sortSongsAlphabetically(list: List<Song>, descending: Boolean): List<Song> {
        val comparator = compareBy<Song> { it.title.lowercase() }
            .thenBy { it.artist.lowercase() }
            .thenBy { it.album.lowercase() }

        return if (descending) {
            list.sortedWith(comparator.reversed())
        } else {
            list.sortedWith(comparator)
        }
    }

    companion object {
        fun factory(app: AppReference): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PlayerViewModel(
                        musicRepository = app.musicRepository,
                        appPreferences = app.appPreferences,
                        playbackConnection = app.playbackConnection,
                        playbackManager = app.playbackManager
                    ) as T
                }
            }
        }
    }
}
