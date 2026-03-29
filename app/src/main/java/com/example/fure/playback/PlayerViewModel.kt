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
import kotlinx.coroutines.flow.collectLatest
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
    private val scanMessage = MutableStateFlow<String?>(null)
    private val searchQuery = MutableStateFlow("")
    private val libraryFilter = MutableStateFlow(LibraryFilter.TRACKS)
    private val sortMode = MutableStateFlow(LibrarySortMode.RECENTLY_ADDED)
    private val sortDescending = MutableStateFlow(true)

    private data class PreferencesSnapshot(
        val favorites: Set<Long>,
        val recentSongIds: List<Long>,
        val themeMode: ThemeMode,
        val customTheme: CustomThemeConfig,
        val bitPerfectEnabled: Boolean,
        val losslessOnlyEnabled: Boolean,
        val crossfadeDurationMs: Int,
        val playlists: Map<String, Set<Long>>
    )

    private data class ControlsSnapshot(
        val searchQuery: String,
        val libraryFilter: LibraryFilter,
        val sortMode: LibrarySortMode,
        val sortDescending: Boolean
    )

    private data class LibrarySnapshot(
        val songs: List<Song>,
        val visibleSongs: List<Song>,
        val albums: List<AlbumUiModel>,
        val artists: List<ArtistUiModel>,
        val playlists: List<PlaylistUiModel>,
        val favorites: Set<Long>,
        val recentSongIds: List<Long>,
        val themeMode: ThemeMode,
        val customTheme: CustomThemeConfig,
        val bitPerfectEnabled: Boolean,
        val losslessOnlyEnabled: Boolean,
        val crossfadeDurationMs: Int,
        val searchQuery: String,
        val libraryFilter: LibraryFilter,
        val sortMode: LibrarySortMode,
        val sortDescending: Boolean,
        val isLoadingLibrary: Boolean,
        val scanMessage: String?
    )

    private val identityPreferences = combine(
        appPreferences.favoriteIds,
        appPreferences.themeMode,
        appPreferences.customTheme
    ) { favorites, themeMode, customTheme ->
        Triple(favorites, themeMode, customTheme)
    }

    private val playbackPreferences = combine(
        appPreferences.bitPerfectEnabled,
        combine(
            appPreferences.losslessOnlyEnabled,
            appPreferences.crossfadeDurationMs
        ) { losslessOnlyEnabled, crossfadeDurationMs ->
            losslessOnlyEnabled to crossfadeDurationMs
        }
    ) { bitPerfectEnabled, losslessAndCrossfade ->
        Triple(bitPerfectEnabled, losslessAndCrossfade.first, losslessAndCrossfade.second)
    }

    private val preferencesSnapshot = combine(
        identityPreferences,
        playbackPreferences,
        appPreferences.playlists,
        appPreferences.recentSongIds
    ) { identity, playbackPrefs, playlists, recentSongIds ->
        PreferencesSnapshot(
            favorites = identity.first,
            recentSongIds = recentSongIds,
            themeMode = identity.second,
            customTheme = identity.third,
            bitPerfectEnabled = playbackPrefs.first,
            losslessOnlyEnabled = playbackPrefs.second,
            crossfadeDurationMs = playbackPrefs.third,
            playlists = playlists
        )
    }

    private val controlsSnapshot = combine(
        searchQuery,
        libraryFilter,
        sortMode,
        sortDescending
    ) { query, filter, mode, descending ->
        ControlsSnapshot(
            searchQuery = query,
            libraryFilter = filter,
            sortMode = mode,
            sortDescending = descending
        )
    }

    private val baseSnapshot = combine(
        songs,
        isLoadingLibrary,
        scanMessage
    ) { songsValue, loading, scanResult ->
        Triple(songsValue, loading, scanResult)
    }

    private val librarySnapshot = combine(
        baseSnapshot,
        preferencesSnapshot
    ) { base, preferences ->
        base to preferences
    }.combine(controlsSnapshot) { combined, controls ->
        val songsValue = combined.first.first
        val loadingValue = combined.first.second
        val scanResult = combined.first.third
        val preferences = combined.second

        val descending = controls.sortDescending
        val normalizedQuery = controls.searchQuery.trim()
        val sourceSongs = if (preferences.losslessOnlyEnabled) {
            songsValue.filter(Song::isLosslessSource)
        } else {
            songsValue
        }
        val filteredSongs = sourceSongs.filter { song ->
            normalizedQuery.isBlank() ||
                    song.title.contains(normalizedQuery, ignoreCase = true) ||
                    song.artist.contains(normalizedQuery, ignoreCase = true) ||
                    song.album.contains(normalizedQuery, ignoreCase = true)
        }
        val sortedSongs = sortSongs(
            sourceSongs,
            controls.sortMode,
            descending
        )
        val visibleSongs = sortSongs(
            filteredSongs,
            controls.sortMode,
            descending
        )

        val albums = sourceSongs
            .groupBy { it.album to it.artist }
            .map { (key, groupedSongs) ->
                AlbumUiModel(
                    name = key.first,
                    artist = key.second,
                    songs = sortSongs(groupedSongs, controls.sortMode, descending)
                )
            }
            .filter { album ->
                normalizedQuery.isBlank() ||
                        album.name.contains(normalizedQuery, ignoreCase = true) ||
                        album.artist.contains(normalizedQuery, ignoreCase = true) ||
                        album.songs.any { it.title.contains(normalizedQuery, ignoreCase = true) }
            }
            .let { sortAlbums(it, controls.sortMode, descending) }

        val artists = sourceSongs
            .groupBy { it.artist }
            .map { (artistName, groupedSongs) ->
                ArtistUiModel(
                    name = artistName,
                    songs = sortSongs(groupedSongs, controls.sortMode, descending)
                )
            }
            .filter { artist ->
                normalizedQuery.isBlank() ||
                        artist.name.contains(normalizedQuery, ignoreCase = true) ||
                        artist.songs.any {
                            it.title.contains(normalizedQuery, ignoreCase = true) ||
                                it.album.contains(normalizedQuery, ignoreCase = true)
                        }
            }
            .let { sortArtists(it, controls.sortMode, descending) }

        val playlists = preferences.playlists
            .map { (name, songIds) ->
                val playlistSongs = sourceSongs.filter { it.id in songIds }
                PlaylistUiModel(
                    name = name,
                    songs = sortSongs(playlistSongs, controls.sortMode, descending)
                )
            }
            .filter { playlist ->
                normalizedQuery.isBlank() ||
                        playlist.name.contains(normalizedQuery, ignoreCase = true) ||
                        playlist.songs.any {
                            it.title.contains(normalizedQuery, ignoreCase = true) ||
                                it.artist.contains(normalizedQuery, ignoreCase = true)
                        }
            }
            .let { sortPlaylists(it, controls.sortMode, descending) }

        LibrarySnapshot(
            songs = sortedSongs,
            visibleSongs = visibleSongs,
            albums = albums,
            artists = artists,
            playlists = playlists,
            favorites = preferences.favorites,
            recentSongIds = preferences.recentSongIds,
            themeMode = preferences.themeMode,
            customTheme = preferences.customTheme,
            bitPerfectEnabled = preferences.bitPerfectEnabled,
            losslessOnlyEnabled = preferences.losslessOnlyEnabled,
            crossfadeDurationMs = preferences.crossfadeDurationMs,
            searchQuery = controls.searchQuery,
            libraryFilter = controls.libraryFilter,
            sortMode = controls.sortMode,
            sortDescending = controls.sortDescending,
            isLoadingLibrary = loadingValue,
            scanMessage = scanResult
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
            recentSongIds = library.recentSongIds,
            themeMode = library.themeMode,
            customTheme = library.customTheme,
            bitPerfectEnabled = library.bitPerfectEnabled,
            losslessOnlyEnabled = library.losslessOnlyEnabled,
            crossfadeDurationMs = library.crossfadeDurationMs,
            searchQuery = library.searchQuery,
            libraryFilter = library.libraryFilter,
            sortMode = library.sortMode,
            sortDescending = library.sortDescending,
            isConnected = playback.isConnected,
            isLoadingLibrary = library.isLoadingLibrary,
            scanMessage = library.scanMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlayerUiState(
            favorites = appPreferences.getFavoriteIds(),
            recentSongIds = appPreferences.getRecentSongIds(),
            themeMode = appPreferences.getThemeMode(),
            customTheme = appPreferences.getCustomTheme()
        )
    )

    init {
        songs.value = appPreferences.getCachedSongs()
        viewModelScope.launch {
            var lastRecordedSongId: Long? = null
            playbackConnection.state.collectLatest { playback ->
                val songId = playback.currentSong?.id
                if (songId != null && songId != lastRecordedSongId) {
                    lastRecordedSongId = songId
                    appPreferences.recordRecentSong(songId)
                }
            }
        }
        startPositionUpdates()
    }

    fun refreshLibrary(showResult: Boolean = false) {
        viewModelScope.launch {
            isLoadingLibrary.value = true
            val existingSongs = songs.value
            val refreshedSongs = runCatching { musicRepository.loadSongs() }
                .getOrElse { error ->
                    scanMessage.value = "Library scan failed: ${error.javaClass.simpleName}"
                    emptyList()
                }
            val shouldReplaceLibrary = refreshedSongs.isNotEmpty() || existingSongs.isEmpty()
            if (shouldReplaceLibrary) {
                songs.value = refreshedSongs
                appPreferences.setCachedSongs(refreshedSongs)
            }
            isLoadingLibrary.value = false
            if (showResult) {
                scanMessage.value = buildScanSummary(
                    refreshedSongs = refreshedSongs,
                    activeSongs = songs.value,
                    replacedLibrary = shouldReplaceLibrary
                )
            }
        }
    }

    fun clearScanMessage() {
        scanMessage.value = null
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

    fun setSortMode(mode: LibrarySortMode) {
        sortMode.value = mode
    }

    fun playSong(song: Song, queueOverride: List<Song>? = null) {
        val queue = queueOverride ?: uiState.value.visibleSongs.ifEmpty { uiState.value.songs }
        val index = queue.indexOfFirst { it.contentUri == song.contentUri }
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

    fun playAllFromList(songs: List<Song>, startIndex: Int = 0) {
        if (songs.isNotEmpty()) {
            playbackManager.playSongs(songs, startIndex.coerceIn(0, songs.lastIndex))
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

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        playbackManager.moveQueueItem(fromIndex, toIndex)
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

    fun setLosslessOnlyEnabled(enabled: Boolean) {
        appPreferences.setLosslessOnlyEnabled(enabled)
    }

    fun setCrossfadeDurationMs(durationMs: Int) {
        appPreferences.setCrossfadeDurationMs(durationMs)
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

    private fun sortSongs(
        list: List<Song>,
        mode: LibrarySortMode,
        descending: Boolean
    ): List<Song> {
        val comparator = when (mode) {
            LibrarySortMode.RECENTLY_ADDED -> compareBy<Song> { it.dateAdded }
                .thenBy { it.title.lowercase() }
                .thenBy { it.artist.lowercase() }

            LibrarySortMode.TITLE -> compareBy<Song> { it.title.lowercase() }
                .thenBy { it.artist.lowercase() }
                .thenBy { it.album.lowercase() }

            LibrarySortMode.ARTIST -> compareBy<Song> { it.artist.lowercase() }
                .thenBy { it.album.lowercase() }
                .thenBy { it.title.lowercase() }

            LibrarySortMode.ALBUM -> compareBy<Song> { it.album.lowercase() }
                .thenBy { it.trackNumber }
                .thenBy { it.title.lowercase() }
        }

        return list.sortedWith(if (descending) comparator.reversed() else comparator)
    }

    private fun sortAlbums(
        albums: List<AlbumUiModel>,
        mode: LibrarySortMode,
        descending: Boolean
    ): List<AlbumUiModel> {
        val comparator = when (mode) {
            LibrarySortMode.RECENTLY_ADDED -> compareBy<AlbumUiModel> { album ->
                album.songs.maxOfOrNull(Song::dateAdded) ?: 0L
            }.thenBy { it.name.lowercase() }

            LibrarySortMode.TITLE, LibrarySortMode.ALBUM -> compareBy<AlbumUiModel> { it.name.lowercase() }
                .thenBy { it.artist.lowercase() }

            LibrarySortMode.ARTIST -> compareBy<AlbumUiModel> { it.artist.lowercase() }
                .thenBy { it.name.lowercase() }
        }

        return albums.sortedWith(if (descending) comparator.reversed() else comparator)
    }

    private fun sortArtists(
        artists: List<ArtistUiModel>,
        mode: LibrarySortMode,
        descending: Boolean
    ): List<ArtistUiModel> {
        val comparator = when (mode) {
            LibrarySortMode.RECENTLY_ADDED -> compareBy<ArtistUiModel> { artist ->
                artist.songs.maxOfOrNull(Song::dateAdded) ?: 0L
            }.thenBy { it.name.lowercase() }

            else -> compareBy<ArtistUiModel> { it.name.lowercase() }
        }

        return artists.sortedWith(if (descending) comparator.reversed() else comparator)
    }

    private fun sortPlaylists(
        playlists: List<PlaylistUiModel>,
        mode: LibrarySortMode,
        descending: Boolean
    ): List<PlaylistUiModel> {
        val comparator = when (mode) {
            LibrarySortMode.RECENTLY_ADDED -> compareBy<PlaylistUiModel> { playlist ->
                playlist.songs.maxOfOrNull(Song::dateAdded) ?: 0L
            }.thenBy { it.name.lowercase() }

            LibrarySortMode.TITLE -> compareBy<PlaylistUiModel> { it.name.lowercase() }
                .thenBy { it.songs.size }

            LibrarySortMode.ARTIST -> compareBy<PlaylistUiModel> {
                it.songs.firstOrNull()?.artist?.lowercase().orEmpty()
            }.thenBy { it.name.lowercase() }

            LibrarySortMode.ALBUM -> compareBy<PlaylistUiModel> {
                it.songs.firstOrNull()?.album?.lowercase().orEmpty()
            }.thenBy { it.name.lowercase() }
        }

        return playlists.sortedWith(if (descending) comparator.reversed() else comparator)
    }

    private fun buildScanSummary(
        refreshedSongs: List<Song>,
        activeSongs: List<Song>,
        replacedLibrary: Boolean
    ): String {
        if (activeSongs.isEmpty()) {
            return "No local tracks were found.\nSongs: 0\nAlbums: 0\nArtists: 0\nLossless: 0"
        }

        val albumCount = activeSongs
            .map { "${it.album}::${it.artist}" }
            .distinct()
            .size
        val artistCount = activeSongs
            .map(Song::artist)
            .distinct()
            .size
        val losslessCount = activeSongs.count(Song::isLosslessSource)

        return buildString {
            appendLine(
                when {
                    refreshedSongs.isEmpty() && !replacedLibrary -> "Scan complete. Keeping your last saved library."
                    else -> "Scan complete."
                }
            )
            appendLine("Songs: ${activeSongs.size}")
            appendLine("Albums: $albumCount")
            appendLine("Artists: $artistCount")
            append("Lossless: $losslessCount")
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
