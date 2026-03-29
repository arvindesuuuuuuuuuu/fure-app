package com.example.fure.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Waves
import com.example.fure.data.CustomThemeConfig
import com.example.fure.data.ThemeMode
import com.example.fure.model.Song
import com.example.fure.playback.AlbumUiModel
import com.example.fure.playback.ArtistUiModel
import com.example.fure.playback.LibraryFilter
import com.example.fure.playback.LibrarySortMode
import com.example.fure.playback.PlayerUiState
import com.example.fure.playback.PlaylistUiModel
import com.example.fure.ui.theme.FureTheme

private enum class LabSurface(val label: String) {
    LIBRARY("Library"),
    PLAYLISTS("Playlists"),
    NOW_PLAYING("Now Playing"),
    SETTINGS("Settings")
}

private data class LabScenario(
    val label: String,
    val state: PlayerUiState,
    val preferredFilter: LibraryFilter? = null
)

private enum class DesignDirection(
    val label: String,
    val shortLabel: String,
    val description: String,
    val icon: ImageVector,
    val themeMode: ThemeMode,
    val customTheme: CustomThemeConfig,
    val accentGradient: List<Color>
) {
    MIDNIGHT_GLASS(
        label = "Midnight Glass",
        shortLabel = "Glass",
        description = "Glossy dark surfaces, lilac highlights, stronger depth. Best for a premium player look.",
        icon = Icons.Default.Bedtime,
        themeMode = ThemeMode.MIDNIGHT,
        customTheme = CustomThemeConfig(accentColor = 0xFFC4A1FF.toInt(), backgroundUri = null),
        accentGradient = listOf(Color(0xFFB895FF), Color(0xFF6EDAFF))
    ),
    OCEAN_STUDIO(
        label = "Ocean Studio",
        shortLabel = "Studio",
        description = "Cool blue contrast with cleaner chrome and a more technical, audio-tool feel.",
        icon = Icons.Default.Waves,
        themeMode = ThemeMode.OCEAN,
        customTheme = CustomThemeConfig(accentColor = 0xFF56A6FF.toInt(), backgroundUri = null),
        accentGradient = listOf(Color(0xFF5CC8FF), Color(0xFF7CE0D3))
    ),
    SUNSET_PULSE(
        label = "Sunset Pulse",
        shortLabel = "Pulse",
        description = "Warmer orange-coral mood with stronger energy. Better if you want the app to feel more expressive.",
        icon = Icons.Default.Bolt,
        themeMode = ThemeMode.SUNSET,
        customTheme = CustomThemeConfig(accentColor = 0xFFE1533C.toInt(), backgroundUri = null),
        accentGradient = listOf(Color(0xFFE1533C), Color(0xFFFF9A47))
    )
}

@Composable
fun DesignLabScreen() {
    var selectedDirection by remember { mutableStateOf(DesignDirection.MIDNIGHT_GLASS) }
    var selectedSurface by remember { mutableStateOf(LabSurface.LIBRARY) }
    val scenarios = remember(selectedSurface, selectedDirection) { labScenarios(selectedSurface, selectedDirection) }
    var selectedScenario by remember(selectedSurface, selectedDirection) { mutableStateOf(scenarios.first().label) }
    val scenario = scenarios.firstOrNull { it.label == selectedScenario } ?: scenarios.first()

    FureTheme(
        themeMode = selectedDirection.themeMode,
        customTheme = selectedDirection.customTheme
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = MaterialTheme.shapes.large,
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
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                                )
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Design Lab",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Three curated directions for the app. Compare them in real screens, then pick one direction to push across the product.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.76f)
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(DesignDirection.entries) { direction ->
                    DesignDirectionCard(
                        direction = direction,
                        selected = selectedDirection == direction,
                        onClick = {
                            selectedDirection = direction
                            selectedScenario = labScenarios(selectedSurface, direction).first().label
                        }
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LabSurface.entries) { surface ->
                    FilterChip(
                        selected = selectedSurface == surface,
                        onClick = {
                            selectedSurface = surface
                            selectedScenario = labScenarios(surface, selectedDirection).first().label
                        },
                        label = { Text(surface.label) }
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(scenarios, key = { it.label }) { item ->
                    FilterChip(
                        selected = selectedScenario == item.label,
                        onClick = { selectedScenario = item.label },
                        label = { Text(item.label) }
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedSurface) {
                    LabSurface.LIBRARY, LabSurface.PLAYLISTS -> LibraryScreenContent(
                        uiState = scenario.state,
                        preferredFilter = scenario.preferredFilter,
                        onSetSearchQuery = {},
                        onSetLibraryFilter = {},
                        onSetSortMode = {},
                        onToggleSortOrder = {},
                        onCreatePlaylist = {},
                        onAddSongsToPlaylist = { _, _ -> },
                        onPlaySong = { _, _ -> },
                        onPlayAlbum = {},
                        onPlayArtist = {},
                        onPlayPlaylist = {},
                        onPlayAllFromList = { _, _ -> },
                        onToggleFavorite = {},
                        onDeletePlaylist = {},
                        onRemoveSongFromPlaylist = { _, _ -> }
                    )

                    LabSurface.NOW_PLAYING -> NowPlayingScreenContent(
                        uiState = scenario.state,
                        onPlayQueueItem = {},
                        onToggleFavorite = {},
                        onSetBitPerfectEnabled = {},
                        onSetLosslessOnlyEnabled = {},
                        onSeekTo = {},
                        onToggleShuffle = {},
                        onPrevious = {},
                        onTogglePlayPause = {},
                        onNext = {},
                        onCycleRepeatMode = {}
                    )

                    LabSurface.SETTINGS -> SettingsScreenContent(
                        uiState = scenario.state,
                        hasAudioPermission = true,
                        onClearScanMessage = {},
                        onSetBitPerfectEnabled = {},
                        onSetLosslessOnlyEnabled = {},
                        onSetCrossfadeDurationMs = {},
                        onRefreshLibrary = {}
                    )
                }
            }
        }
    }
}

@Composable
private fun DesignDirectionCard(
    direction: DesignDirection,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
            } else {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
            }
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.26f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.medium)
                        .background(
                            Brush.linearGradient(direction.accentGradient)
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = direction.icon,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                Text(
                    text = direction.shortLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = direction.label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = direction.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(Brush.horizontalGradient(direction.accentGradient))
            )
        }
    }
}

private fun labScenarios(surface: LabSurface, direction: DesignDirection): List<LabScenario> {
    return when (surface) {
        LabSurface.LIBRARY -> listOf(
            LabScenario("Full library", DesignPreviewData.libraryState(themeMode = direction.themeMode, customTheme = direction.customTheme)),
            LabScenario("Empty library", DesignPreviewData.emptyLibraryState(themeMode = direction.themeMode, customTheme = direction.customTheme)),
            LabScenario("Albums", DesignPreviewData.libraryState(filter = LibraryFilter.ALBUMS, themeMode = direction.themeMode, customTheme = direction.customTheme)),
            LabScenario("Artists", DesignPreviewData.libraryState(filter = LibraryFilter.ARTISTS, themeMode = direction.themeMode, customTheme = direction.customTheme))
        )

        LabSurface.PLAYLISTS -> listOf(
            LabScenario("Playlists", DesignPreviewData.playlistsState(themeMode = direction.themeMode, customTheme = direction.customTheme), LibraryFilter.PLAYLISTS),
            LabScenario("Empty playlists", DesignPreviewData.emptyPlaylistsState(themeMode = direction.themeMode, customTheme = direction.customTheme), LibraryFilter.PLAYLISTS)
        )

        LabSurface.NOW_PLAYING -> listOf(
            LabScenario("Playing", DesignPreviewData.nowPlayingState(themeMode = direction.themeMode, customTheme = direction.customTheme)),
            LabScenario("Paused", DesignPreviewData.nowPlayingState(themeMode = direction.themeMode, customTheme = direction.customTheme, isPlaying = false)),
            LabScenario("Empty", DesignPreviewData.emptyNowPlayingState(themeMode = direction.themeMode, customTheme = direction.customTheme))
        )

        LabSurface.SETTINGS -> listOf(
            LabScenario(direction.label, DesignPreviewData.settingsState(themeMode = direction.themeMode, customTheme = direction.customTheme)),
            LabScenario("Contrast check", DesignPreviewData.settingsState(themeMode = direction.themeMode, customTheme = direction.customTheme).copy(losslessOnlyEnabled = true, crossfadeDurationMs = 0))
        )
    }
}

private object DesignPreviewData {
    private val songs = listOf(
        previewSong(1L, "Something Serious", "Bruno Mars", "The Romantic", 203_000L, 6, "audio/flac"),
        previewSong(2L, "Nothing Left", "Bruno Mars", "The Romantic", 186_000L, 5, "audio/flac"),
        previewSong(3L, "Cha Cha Cha", "Bruno Mars", "The Romantic", 236_000L, 4, "audio/flac"),
        previewSong(4L, "Yasashii Koibito", "shimamo", "Yasashii Koibito", 241_000L, 3, "audio/mp4"),
        previewSong(5L, "Sincerely", "shimamo", "Sincerely", 217_000L, 2, "audio/mp4"),
        previewSong(6L, "Dance With Me", "Tyga", "Brand New", 182_000L, 1, "audio/mpeg")
    )

    private val defaultFavorites = setOf(1L, 3L, 5L)
    private val defaultCustomTheme = CustomThemeConfig(
        accentColor = 0xFF56A6FF.toInt(),
        backgroundUri = null
    )

    fun libraryState(
        filter: LibraryFilter = LibraryFilter.TRACKS,
        themeMode: ThemeMode = ThemeMode.MIDNIGHT,
        customTheme: CustomThemeConfig = defaultCustomTheme
    ): PlayerUiState {
        val librarySongs = songs.sortedByDescending(Song::dateAdded)
        return PlayerUiState(
            songs = librarySongs,
            visibleSongs = librarySongs,
            albums = albums(librarySongs),
            artists = artists(librarySongs),
            playlists = playlists(librarySongs),
            currentSong = librarySongs[2],
            queue = librarySongs,
            currentIndex = 2,
            isPlaying = true,
            playbackState = Player.STATE_READY,
            positionMs = 125_000L,
            durationMs = librarySongs[2].duration,
            bufferedPositionMs = 190_000L,
            shuffleEnabled = true,
            repeatMode = Player.REPEAT_MODE_ALL,
            favorites = defaultFavorites,
            themeMode = themeMode,
            customTheme = customTheme,
            bitPerfectEnabled = true,
            crossfadeDurationMs = 2_000,
            libraryFilter = filter,
            sortMode = LibrarySortMode.RECENTLY_ADDED,
            sortDescending = true,
            isConnected = true
        )
    }

    fun playlistsState(
        themeMode: ThemeMode = ThemeMode.MIDNIGHT,
        customTheme: CustomThemeConfig = defaultCustomTheme
    ): PlayerUiState {
        return libraryState(filter = LibraryFilter.PLAYLISTS, themeMode = themeMode, customTheme = customTheme)
    }

    fun emptyLibraryState(
        themeMode: ThemeMode = ThemeMode.MIDNIGHT,
        customTheme: CustomThemeConfig = defaultCustomTheme
    ): PlayerUiState {
        return PlayerUiState(
            themeMode = themeMode,
            customTheme = customTheme,
            isConnected = true
        )
    }

    fun emptyPlaylistsState(
        themeMode: ThemeMode = ThemeMode.MIDNIGHT,
        customTheme: CustomThemeConfig = defaultCustomTheme
    ): PlayerUiState {
        val populated = libraryState(filter = LibraryFilter.PLAYLISTS, themeMode = themeMode, customTheme = customTheme)
        return populated.copy(playlists = emptyList())
    }

    fun nowPlayingState(
        themeMode: ThemeMode = ThemeMode.MIDNIGHT,
        customTheme: CustomThemeConfig = defaultCustomTheme,
        isPlaying: Boolean = true
    ): PlayerUiState {
        val queue = songs
        val currentSong = queue[2]
        return PlayerUiState(
            songs = queue,
            visibleSongs = queue,
            albums = albums(queue),
            artists = artists(queue),
            playlists = playlists(queue),
            queue = queue,
            currentSong = currentSong,
            currentIndex = 2,
            isPlaying = isPlaying,
            playbackState = Player.STATE_READY,
            positionMs = 127_000L,
            durationMs = currentSong.duration,
            bufferedPositionMs = 210_000L,
            shuffleEnabled = true,
            repeatMode = Player.REPEAT_MODE_ALL,
            favorites = defaultFavorites,
            themeMode = themeMode,
            customTheme = customTheme,
            bitPerfectEnabled = true,
            losslessOnlyEnabled = false,
            crossfadeDurationMs = 2_000,
            isConnected = true
        )
    }

    fun emptyNowPlayingState(
        themeMode: ThemeMode = ThemeMode.MIDNIGHT,
        customTheme: CustomThemeConfig = defaultCustomTheme
    ): PlayerUiState {
        return libraryState(themeMode = themeMode, customTheme = customTheme).copy(
            currentSong = null,
            queue = emptyList(),
            currentIndex = -1,
            isPlaying = false,
            positionMs = 0L,
            durationMs = 0L,
            bufferedPositionMs = 0L
        )
    }

    fun settingsState(
        themeMode: ThemeMode,
        customTheme: CustomThemeConfig = defaultCustomTheme
    ): PlayerUiState {
        return libraryState(themeMode = themeMode, customTheme = customTheme).copy(
            scanMessage = null,
            bitPerfectEnabled = true,
            losslessOnlyEnabled = false,
            crossfadeDurationMs = 1_500
        )
    }

    private fun albums(songs: List<Song>): List<AlbumUiModel> {
        return songs.groupBy { it.album to it.artist }
            .map { (key, groupedSongs) ->
                AlbumUiModel(name = key.first, artist = key.second, songs = groupedSongs)
            }
    }

    private fun artists(songs: List<Song>): List<ArtistUiModel> {
        return songs.groupBy(Song::artist)
            .map { (name, groupedSongs) -> ArtistUiModel(name = name, songs = groupedSongs) }
    }

    private fun playlists(songs: List<Song>): List<PlaylistUiModel> {
        return listOf(
            PlaylistUiModel(name = "Late drive", songs = songs.take(4)),
            PlaylistUiModel(name = "JP", songs = songs.drop(1))
        )
    }

    private fun previewSong(
        id: Long,
        title: String,
        artist: String,
        album: String,
        duration: Long,
        daysAgo: Int,
        mimeType: String
    ): Song {
        return Song(
            id = id,
            title = title,
            artist = artist,
            album = album,
            duration = duration,
            dateAdded = System.currentTimeMillis() - (daysAgo * 86_400_000L),
            contentUri = "content://preview/song/$id",
            albumArtUri = null,
            trackNumber = id.toInt(),
            mimeType = mimeType,
            displayName = "$title.${if ("flac" in mimeType) "flac" else if ("mpeg" in mimeType) "mp3" else "m4a"}"
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun DesignLabPreview() {
    FureTheme(themeMode = ThemeMode.MIDNIGHT) {
        DesignLabScreen()
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun LibraryScreenPreview() {
    val state = DesignPreviewData.libraryState()
    FureTheme(themeMode = state.themeMode, customTheme = state.customTheme) {
        LibraryScreenContent(
            uiState = state,
            preferredFilter = null,
            onSetSearchQuery = {},
            onSetLibraryFilter = {},
            onSetSortMode = {},
            onToggleSortOrder = {},
            onCreatePlaylist = {},
            onAddSongsToPlaylist = { _, _ -> },
            onPlaySong = { _, _ -> },
            onPlayAlbum = {},
            onPlayArtist = {},
            onPlayPlaylist = {},
            onPlayAllFromList = { _, _ -> },
            onToggleFavorite = {},
            onDeletePlaylist = {},
            onRemoveSongFromPlaylist = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun NowPlayingScreenPreview() {
    val state = DesignPreviewData.nowPlayingState()
    FureTheme(themeMode = state.themeMode, customTheme = state.customTheme) {
        NowPlayingScreenContent(
            uiState = state,
            onPlayQueueItem = {},
            onToggleFavorite = {},
            onSetBitPerfectEnabled = {},
            onSetLosslessOnlyEnabled = {},
            onSeekTo = {},
            onToggleShuffle = {},
            onPrevious = {},
            onTogglePlayPause = {},
            onNext = {},
            onCycleRepeatMode = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun SettingsScreenPreview() {
    val state = DesignPreviewData.settingsState(themeMode = ThemeMode.MIDNIGHT)
    FureTheme(themeMode = state.themeMode, customTheme = state.customTheme) {
        SettingsScreenContent(
            uiState = state,
            hasAudioPermission = true,
            onClearScanMessage = {},
            onSetBitPerfectEnabled = {},
            onSetLosslessOnlyEnabled = {},
            onSetCrossfadeDurationMs = {},
            onRefreshLibrary = {}
        )
    }
}
