package com.example.fure.playback

import androidx.media3.common.Player
import com.example.fure.data.CustomThemeConfig
import com.example.fure.data.ThemeMode
import com.example.fure.model.Song

enum class LibraryFilter {
    TRACKS,
    ALBUMS,
    ARTISTS,
    PLAYLISTS
}

enum class LibrarySortMode {
    RECENTLY_ADDED,
    TITLE,
    ARTIST,
    ALBUM
}

data class AlbumUiModel(
    val name: String,
    val artist: String,
    val songs: List<Song>
)

data class ArtistUiModel(
    val name: String,
    val songs: List<Song>
)

data class PlaylistUiModel(
    val name: String,
    val songs: List<Song>
)

data class PlayerUiState(
    val songs: List<Song> = emptyList(),
    val visibleSongs: List<Song> = emptyList(),
    val albums: List<AlbumUiModel> = emptyList(),
    val artists: List<ArtistUiModel> = emptyList(),
    val playlists: List<PlaylistUiModel> = emptyList(),
    val queue: List<Song> = emptyList(),
    val currentSong: Song? = null,
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val playbackState: Int = Player.STATE_IDLE,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val favorites: Set<Long> = emptySet(),
    val recentSongIds: List<Long> = emptyList(),
    val themeMode: ThemeMode = ThemeMode.DARK,
    val customTheme: CustomThemeConfig = CustomThemeConfig(
        accentColor = -10793473,
        backgroundUri = null
    ),
    val bitPerfectEnabled: Boolean = false,
    val losslessOnlyEnabled: Boolean = false,
    val crossfadeDurationMs: Int = 0,
    val searchQuery: String = "",
    val libraryFilter: LibraryFilter = LibraryFilter.TRACKS,
    val sortMode: LibrarySortMode = LibrarySortMode.RECENTLY_ADDED,
    val sortDescending: Boolean = true,
    val isConnected: Boolean = false,
    val isLoadingLibrary: Boolean = false,
    val scanMessage: String? = null
)
