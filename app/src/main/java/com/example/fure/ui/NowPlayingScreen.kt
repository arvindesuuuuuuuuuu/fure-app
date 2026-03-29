package com.example.fure.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.media3.common.Player
import com.example.fure.model.Song
import com.example.fure.playback.AlbumUiModel
import com.example.fure.playback.ArtistUiModel
import com.example.fure.playback.PlayerUiState
import com.example.fure.playback.PlayerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    viewModel: PlayerViewModel,
    onClose: () -> Unit = {},
    presentedInModalSheet: Boolean = false,
    enableSwipeToDismiss: Boolean = false
) {
    val uiState by viewModel.uiState.collectAsState()
    NowPlayingScreenContent(
        uiState = uiState,
        onClose = onClose,
        presentedInModalSheet = presentedInModalSheet,
        enableSwipeToDismiss = enableSwipeToDismiss,
        onPlayQueueItem = viewModel::playQueueItem,
        onMoveQueueItem = viewModel::moveQueueItem,
        onToggleFavorite = viewModel::toggleFavorite,
        onCreatePlaylist = viewModel::createPlaylist,
        onAddSongToPlaylist = viewModel::addSongToPlaylist,
        onPlaySong = viewModel::playSong,
        onPlayAlbum = viewModel::playAlbum,
        onPlayArtist = viewModel::playArtist,
        onSetBitPerfectEnabled = viewModel::setBitPerfectEnabled,
        onSetLosslessOnlyEnabled = viewModel::setLosslessOnlyEnabled,
        onSeekTo = viewModel::seekTo,
        onToggleShuffle = viewModel::toggleShuffle,
        onPrevious = viewModel::previous,
        onTogglePlayPause = viewModel::togglePlayPause,
        onNext = viewModel::next,
        onCycleRepeatMode = viewModel::cycleRepeatMode
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NowPlayingScreenContent(
    uiState: PlayerUiState,
    onClose: () -> Unit = {},
    presentedInModalSheet: Boolean = false,
    enableSwipeToDismiss: Boolean = false,
    onPlayQueueItem: (Int) -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit = { _, _ -> },
    onToggleFavorite: (Long) -> Unit,
    onCreatePlaylist: (String) -> Unit = {},
    onAddSongToPlaylist: (String, Long) -> Unit = { _, _ -> },
    onPlaySong: (Song, List<Song>?) -> Unit = { _, _ -> },
    onPlayAlbum: (AlbumUiModel) -> Unit = {},
    onPlayArtist: (ArtistUiModel) -> Unit = {},
    onSetBitPerfectEnabled: (Boolean) -> Unit = {},
    onSetLosslessOnlyEnabled: (Boolean) -> Unit = {},
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeatMode: () -> Unit
) {
    val currentSong = uiState.currentSong
    val albumBitmap = rememberAlbumArtBitmap(currentSong?.albumArtUri, currentSong?.contentUri)
    val playerSurfaceColor = rememberPlayerSurfaceColor(currentSong?.albumArtUri, currentSong?.contentUri)
    val titleColor = Color(0xFFF4F4F4)
    val subtitleColor = Color(0xFFB9B9B9)
    val currentAlbum = remember(uiState.albums, currentSong?.id) {
        val songId = currentSong?.id ?: return@remember null
        uiState.albums.firstOrNull { album -> album.songs.any { it.id == songId } }
    }
    val currentArtist = remember(uiState.artists, currentSong?.id) {
        val songId = currentSong?.id ?: return@remember null
        uiState.artists.firstOrNull { artist -> artist.songs.any { it.id == songId } }
    }
    val moreByArtistSongs = remember(currentArtist, currentSong?.id) {
        currentArtist?.songs.orEmpty().filterNot { it.id == currentSong?.id }.take(6)
    }
    val youMayAlsoLikeSongs = remember(uiState.songs, currentSong?.id, currentArtist?.name) {
        uiState.songs
            .filterNot { it.id == currentSong?.id }
            .filterNot { it.artist == currentArtist?.name }
            .take(8)
    }

    var showQueue by remember { mutableStateOf(false) }
    var showConnectSheet by remember { mutableStateOf(false) }
    var showAddSheet by remember { mutableStateOf(false) }
    var showPlayerMenu by remember { mutableStateOf(false) }
    var showSleepTimerSheet by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var showAlbumDetail by remember { mutableStateOf(false) }
    var showArtistDetail by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var selectedSleepTimer by remember { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (currentSong == null) {
        EmptyNowPlaying()
        return
    }

    if (showAlbumDetail && currentAlbum != null) {
        AlbumDetailScreen(
            album = currentAlbum,
            currentSongId = currentSong.id,
            favorites = uiState.favorites,
            onBack = { showAlbumDetail = false },
            onPlayAlbum = { onPlayAlbum(currentAlbum) },
            onPlaySong = { song -> onPlaySong(song, currentAlbum.songs) },
            onToggleFavorite = onToggleFavorite
        )
        return
    }

    if (showArtistDetail && currentArtist != null) {
        ArtistDetailScreen(
            artist = currentArtist,
            currentSongId = currentSong.id,
            favorites = uiState.favorites,
            onBack = { showArtistDetail = false },
            onPlayArtist = { onPlayArtist(currentArtist) },
            onPlaySong = { song -> onPlaySong(song, currentArtist.songs) },
            onToggleFavorite = onToggleFavorite,
            relatedSongs = youMayAlsoLikeSongs
        )
        return
    }

    val duration = uiState.durationMs.coerceAtLeast(1L)
    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    val isFavorite = currentSong.id in uiState.favorites

    if (!isDragging) {
        sliderPosition = uiState.positionMs.coerceIn(0L, duration).toFloat()
    }

    if (showQueue) {
        ModalBottomSheet(
            onDismissRequest = { showQueue = false },
            sheetState = sheetState,
            containerColor = Color(0xFF1D1D1D)
        ) {
            QueueSheet(
                uiState = uiState,
                selectedSleepTimer = selectedSleepTimer,
                onToggleShuffle = onToggleShuffle,
                onShowSleepTimer = {
                    showQueue = false
                    showSleepTimerSheet = true
                },
                onMoveItem = onMoveQueueItem,
                onClickItem = { index ->
                    onPlayQueueItem(index)
                    showQueue = false
                }
            )
        }
    }

    if (showConnectSheet) {
        ModalBottomSheet(
            onDismissRequest = { showConnectSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF181818)
        ) {
            ConnectDeviceSheet(
                onDismiss = { showConnectSheet = false }
            )
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF181818)
        ) {
            AddToPlaylistSheet(
                currentSong = currentSong,
                uiState = uiState,
                onDismiss = { showAddSheet = false },
                onCreateNewPlaylist = {
                    showAddSheet = false
                    showCreatePlaylistDialog = true
                },
                onToggleLiked = {
                    onToggleFavorite(currentSong.id)
                    showAddSheet = false
                },
                onAddToPlaylist = { playlistName ->
                    onAddSongToPlaylist(playlistName, currentSong.id)
                    showAddSheet = false
                }
            )
        }
    }

    if (showPlayerMenu) {
        ModalBottomSheet(
            onDismissRequest = { showPlayerMenu = false },
            sheetState = sheetState,
            containerColor = Color(0xFF1D1D1D)
        ) {
            PlayerOptionsSheet(
                currentSong = currentSong,
                onDismiss = { showPlayerMenu = false },
                onAddToPlaylist = {
                    showPlayerMenu = false
                    showAddSheet = true
                },
                onAddToFavoriteSongs = {
                    showPlayerMenu = false
                    onToggleFavorite(currentSong.id)
                },
                onGoToQueue = {
                    showPlayerMenu = false
                    showQueue = true
                },
                onGoToAlbum = {
                    showPlayerMenu = false
                    if (currentAlbum != null) showAlbumDetail = true
                },
                onGoToArtist = {
                    showPlayerMenu = false
                    if (currentArtist != null) showArtistDetail = true
                },
                onShowSleepTimer = {
                    showPlayerMenu = false
                    showSleepTimerSheet = true
                }
            )
        }
    }

    if (showSleepTimerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSleepTimerSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF1D1D1D)
        ) {
            SleepTimerSheet(
                selectedOption = selectedSleepTimer,
                onSelectOption = { option ->
                    selectedSleepTimer = option
                    showSleepTimerSheet = false
                }
            )
        }
    }

    if (showCreatePlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = { Text("New playlist") },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    singleLine = true,
                    placeholder = { Text("Playlist name") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = newPlaylistName.trim()
                        if (name.isNotEmpty()) {
                            onCreatePlaylist(name)
                            onAddSongToPlaylist(name, currentSong.id)
                            newPlaylistName = ""
                            showCreatePlaylistDialog = false
                        }
                    }
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    SpotifyNowPlayingLayout(
        uiState = uiState,
        currentSong = currentSong,
        titleColor = titleColor,
        subtitleColor = subtitleColor,
        surfaceColor = playerSurfaceColor,
        albumBitmap = albumBitmap,
        sliderPosition = sliderPosition,
        duration = duration,
        isDragging = isDragging,
        isFavorite = isFavorite,
        currentArtist = currentArtist,
        moreByArtistSongs = moreByArtistSongs,
        youMayAlsoLikeSongs = youMayAlsoLikeSongs,
        selectedSleepTimer = selectedSleepTimer,
        presentedInModalSheet = presentedInModalSheet,
        enableSwipeToDismiss = enableSwipeToDismiss,
        onClose = onClose,
        onToggleFavorite = onToggleFavorite,
        onSeekChange = {
            isDragging = true
            sliderPosition = it
        },
        onSeekFinished = {
            onSeekTo(sliderPosition.roundToLong())
            isDragging = false
        },
        onToggleShuffle = onToggleShuffle,
        onPrevious = onPrevious,
        onTogglePlayPause = onTogglePlayPause,
        onNext = onNext,
        onCycleRepeatMode = onCycleRepeatMode,
        onPlaySong = onPlaySong,
        onShowQueue = { showQueue = true },
        onShowConnect = { showConnectSheet = true },
        onShowAddSheet = { showAddSheet = true },
        onShowMenu = { showPlayerMenu = true },
        onShowSleepTimer = { showSleepTimerSheet = true }
    )
    return
}

@Composable
private fun SpotifyNowPlayingLayout(
    uiState: PlayerUiState,
    currentSong: Song,
    titleColor: Color,
    subtitleColor: Color,
    surfaceColor: Color,
    albumBitmap: ImageBitmap?,
    sliderPosition: Float,
    duration: Long,
    isDragging: Boolean,
    isFavorite: Boolean,
    currentArtist: ArtistUiModel?,
    moreByArtistSongs: List<Song>,
    youMayAlsoLikeSongs: List<Song>,
    selectedSleepTimer: String?,
    presentedInModalSheet: Boolean,
    enableSwipeToDismiss: Boolean,
    onClose: () -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onSeekChange: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    onToggleShuffle: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeatMode: () -> Unit,
    onPlaySong: (Song, List<Song>?) -> Unit,
    onShowQueue: () -> Unit,
    onShowConnect: () -> Unit,
    onShowAddSheet: () -> Unit,
    onShowMenu: () -> Unit,
    onShowSleepTimer: () -> Unit
) {
    val isSaved = isFavorite || uiState.playlists.any { playlist -> playlist.songs.any { it.id == currentSong.id } }
    val sourceLabel = if (uiState.queue.isNotEmpty()) "SONG RADIO BASED ON" else "PLAYING FROM YOUR LIBRARY"
    val heroContextLabel = currentSong.album
        .takeIf { it.isNotBlank() && !it.equals(currentSong.title, ignoreCase = true) }
        ?: sourceLabel
    val topColor = mixColors(surfaceColor, Color.Black, 0.34f)
    val centerColor = mixColors(surfaceColor, Color.Black, 0.48f)
    val bottomColor = mixColors(surfaceColor, Color.Black, 0.66f)
    val contentScroll = rememberScrollState()
    var modalSwipeOffset by remember(currentSong.id) { mutableFloatStateOf(0f) }
    var isDraggingSheet by remember(currentSong.id) { mutableStateOf(false) }
    val animatedModalSwipeOffset by animateFloatAsState(
        targetValue = modalSwipeOffset,
        label = "nowPlayingModalSwipeOffset"
    )
    val displayedModalSwipeOffset = if (isDraggingSheet) modalSwipeOffset else animatedModalSwipeOffset

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (!enableSwipeToDismiss) {
                    Modifier
                } else {
                    Modifier.offset { IntOffset(0, displayedModalSwipeOffset.roundToInt()) }
                }
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        topColor,
                        centerColor,
                        bottomColor
                    )
                )
            )
    ) {
        if (albumBitmap != null) {
            Image(
                bitmap = albumBitmap,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(88.dp),
                contentScale = ContentScale.Crop,
                alpha = 0.16f
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.18f),
                            Color.Black.copy(alpha = 0.06f),
                            Color.Black.copy(alpha = 0.18f),
                            Color.Black.copy(alpha = 0.42f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(180.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.24f),
                            Color.Black.copy(alpha = 0.54f)
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .then(if (presentedInModalSheet) Modifier else Modifier.navigationBarsPadding())
                .padding(horizontal = if (presentedInModalSheet) 16.dp else 20.dp)
        ) {
            val compactLayout = maxHeight < 820.dp
            val artworkSize = minOf(maxWidth * if (compactLayout) 0.94f else 0.91f, maxHeight * if (compactLayout) 0.4f else 0.46f)
            val primaryButtonSize = if (compactLayout) 84.dp else 92.dp
            val transportButtonSize = if (compactLayout) 54.dp else 60.dp
            val utilityButtonSize = if (compactLayout) 40.dp else 44.dp
            val artworkShape = RoundedCornerShape(18.dp)
            val artworkInnerShape = RoundedCornerShape(12.dp)
            val artworkFramePadding = 7.dp
            val heroBlockSize = artworkSize + (artworkFramePadding * 2)
            val heroTextWidth = heroBlockSize - if (compactLayout) 92.dp else 100.dp
            val closeThreshold = if (compactLayout) 140f else 176f

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(contentScroll),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = if (!enableSwipeToDismiss) {
                        Modifier
                    } else {
                        Modifier.pointerInput(currentSong.id, contentScroll.value) {
                            detectVerticalDragGestures(
                                onDragStart = {
                                    if (contentScroll.value == 0) {
                                        isDraggingSheet = true
                                        modalSwipeOffset = 0f
                                    }
                                },
                                onVerticalDrag = { _, dragAmount ->
                                    val canSwipeDown = contentScroll.value == 0 || modalSwipeOffset > 0f
                                    if (canSwipeDown) {
                                        val adjustedDrag = if (modalSwipeOffset < closeThreshold) {
                                            dragAmount
                                        } else {
                                            dragAmount * 0.42f
                                        }
                                        modalSwipeOffset = (modalSwipeOffset + adjustedDrag)
                                            .coerceAtLeast(0f)
                                            .coerceAtMost(closeThreshold + 120f)
                                    }
                                },
                                onDragEnd = {
                                    if (modalSwipeOffset >= closeThreshold) {
                                        onClose()
                                    }
                                    isDraggingSheet = false
                                    modalSwipeOffset = 0f
                                },
                                onDragCancel = {
                                    isDraggingSheet = false
                                    modalSwipeOffset = 0f
                                }
                            )
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = if (presentedInModalSheet) 14.dp else 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onClose, modifier = Modifier.size(42.dp)) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Collapse player",
                                tint = titleColor,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Text(
                            text = sourceLabel,
                            color = titleColor,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                        IconButton(onClick = onShowMenu, modifier = Modifier.size(42.dp)) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Player options",
                                tint = titleColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(if (compactLayout) 4.dp else 6.dp))

                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .shadow(26.dp, artworkShape, clip = false)
                            .size(heroBlockSize)
                            .background(Color(0xFFF6F6F6), artworkShape)
                            .padding(artworkFramePadding),
                        contentAlignment = Alignment.Center
                    ) {
                        AlbumArt(
                            albumArtUri = currentSong.albumArtUri,
                            mediaUri = currentSong.contentUri,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(artworkInnerShape)
                                .pointerInput(currentSong.id) {
                                    var totalDrag = 0f
                                    var handled = false
                                    detectHorizontalDragGestures(
                                        onDragStart = {
                                            totalDrag = 0f
                                            handled = false
                                        },
                                        onHorizontalDrag = { _, dragAmount ->
                                            totalDrag += dragAmount
                                            if (!handled && totalDrag <= -80f) {
                                                handled = true
                                                onNext()
                                            } else if (!handled && totalDrag >= 80f) {
                                                handled = true
                                                onPrevious()
                                            }
                                        }
                                    )
                                }
                        )
                    }

                    Spacer(modifier = Modifier.height(if (compactLayout) 8.dp else 10.dp))

                    Box(
                        modifier = Modifier
                            .width(heroBlockSize)
                            .align(Alignment.CenterHorizontally)
                    ) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .width(heroTextWidth),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = heroContextLabel,
                                style = if (compactLayout) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall,
                                color = titleColor.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .basicMarquee(iterations = Int.MAX_VALUE),
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Start
                            )
                            Text(
                                text = currentSong.title,
                                style = if (compactLayout) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayLarge,
                                color = titleColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .basicMarquee(iterations = Int.MAX_VALUE),
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Start
                            )
                            Text(
                                text = currentSong.artist,
                                style = if (compactLayout) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                                color = subtitleColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .basicMarquee(iterations = Int.MAX_VALUE),
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Start
                            )
                        }
                        FilledIconButton(
                            onClick = onShowAddSheet,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(60.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = Color.Transparent,
                                contentColor = titleColor
                            )
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Check else Icons.Default.Add,
                                contentDescription = if (isSaved) "Saved" else "Add to playlist",
                                tint = titleColor,
                                modifier = Modifier
                                    .size(30.dp)
                                    .border(2.dp, titleColor, CircleShape)
                                    .padding(4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier
                            .width(heroBlockSize)
                            .align(Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SpotifySeekBar(
                            value = sliderPosition,
                            duration = duration.toFloat(),
                            titleColor = titleColor,
                            subtitleColor = subtitleColor,
                            onValueChange = onSeekChange,
                            onValueChangeFinished = onSeekFinished,
                            compact = compactLayout
                        )
                    }

                    Spacer(modifier = Modifier.height(if (compactLayout) 6.dp else 10.dp))

                    Row(
                        modifier = Modifier
                            .width(heroBlockSize)
                            .align(Alignment.CenterHorizontally),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onToggleShuffle, modifier = Modifier.size(transportButtonSize)) {
                            Icon(
                                imageVector = Icons.Default.Shuffle,
                                contentDescription = "Shuffle",
                                tint = if (uiState.shuffleEnabled) Color(0xFF1ED760) else subtitleColor,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        IconButton(onClick = onPrevious, modifier = Modifier.size(transportButtonSize)) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "Previous",
                                tint = titleColor,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                        FilledIconButton(
                            onClick = onTogglePlayPause,
                            modifier = Modifier.size(primaryButtonSize),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            )
                        ) {
                            Icon(
                                imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (uiState.isPlaying) "Pause" else "Play",
                                modifier = Modifier.size(48.dp)
                            )
                        }
                        IconButton(onClick = onNext, modifier = Modifier.size(transportButtonSize)) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Next",
                                tint = titleColor,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                        IconButton(onClick = onShowSleepTimer, modifier = Modifier.size(transportButtonSize)) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = "Sleep timer",
                                tint = if (selectedSleepTimer == null) titleColor else Color(0xFF1ED760),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(if (compactLayout) 6.dp else 8.dp))

                    Row(
                        modifier = Modifier
                            .width(heroBlockSize)
                            .align(Alignment.CenterHorizontally),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onShowConnect, modifier = Modifier.size(utilityButtonSize + 14.dp)) {
                            Icon(
                                imageVector = Icons.Default.Devices,
                                contentDescription = "Connect",
                                tint = titleColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        IconButton(onClick = onShowQueue, modifier = Modifier.size(utilityButtonSize + 14.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                contentDescription = "Queue",
                                tint = titleColor,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                if (moreByArtistSongs.isNotEmpty()) {
                    PlayerSongSection(
                        title = "More by ${currentArtist?.name ?: currentSong.artist}",
                        songs = moreByArtistSongs,
                        onPlaySong = { song -> onPlaySong(song, currentArtist?.songs ?: moreByArtistSongs) },
                        onToggleFavorite = onToggleFavorite,
                        favorites = uiState.favorites,
                        textColor = titleColor,
                        subtitleColor = subtitleColor
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                }

                if (youMayAlsoLikeSongs.isNotEmpty()) {
                    PlayerSongSection(
                        title = "You may also like",
                        songs = youMayAlsoLikeSongs,
                        onPlaySong = { song -> onPlaySong(song, youMayAlsoLikeSongs) },
                        onToggleFavorite = onToggleFavorite,
                        favorites = uiState.favorites,
                        textColor = titleColor,
                        subtitleColor = subtitleColor
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun SpotifySeekBar(
    value: Float,
    duration: Float,
    titleColor: Color,
    subtitleColor: Color,
    compact: Boolean,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit
) {
    val safeDuration = duration.coerceAtLeast(1f)
    val progressFraction = (value / safeDuration).coerceIn(0f, 1f)
    val thumbRadius = if (compact) 6.dp else 7.dp
    val trackThickness = if (compact) 4.dp else 5.dp

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackThickness)
            ) {
                val trackHeight = size.height
                val progressWidth = size.width * progressFraction
                val corner = trackHeight / 2f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.28f),
                    size = androidx.compose.ui.geometry.Size(size.width, trackHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner)
                )
                drawRoundRect(
                    color = Color.White,
                    size = androidx.compose.ui.geometry.Size(progressWidth, trackHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner)
                )
                drawCircle(
                    color = Color.White,
                    radius = thumbRadius.toPx(),
                    center = androidx.compose.ui.geometry.Offset(progressWidth.coerceIn(thumbRadius.toPx(), size.width - thumbRadius.toPx()), size.height / 2f)
                )
            }
            Slider(
                value = value.coerceIn(0f, safeDuration),
                onValueChange = { onValueChange(it.coerceIn(0f, safeDuration)) },
                onValueChangeFinished = onValueChangeFinished,
                valueRange = 0f..safeDuration,
                colors = SliderDefaults.colors(
                    thumbColor = Color.Transparent,
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent,
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatTime(value.roundToLong()),
                style = MaterialTheme.typography.titleMedium,
                color = subtitleColor
            )
            Text(
                text = formatTime(duration.roundToLong()),
                style = MaterialTheme.typography.titleMedium,
                color = subtitleColor
            )
        }
    }
}

@Composable
private fun PlayerSongSection(
    title: String,
    songs: List<Song>,
    onPlaySong: (Song) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    favorites: Set<Long>,
    textColor: Color,
    subtitleColor: Color
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
        songs.take(5).forEachIndexed { index, song ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPlaySong(song) },
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    color = subtitleColor,
                    modifier = Modifier.width(18.dp)
                )
                AlbumArt(
                    albumArtUri = song.albumArtUri,
                    mediaUri = song.contentUri,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.titleMedium,
                        color = subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = { onToggleFavorite(song.id) }) {
                    Icon(
                        imageVector = if (song.id in favorites) Icons.Default.Favorite else Icons.Default.MoreVert,
                        contentDescription = null,
                        tint = if (song.id in favorites) Color(0xFF1ED760) else subtitleColor
                    )
                }
            }
        }
    }
}

@Composable
private fun AlbumDetailScreen(
    album: AlbumUiModel,
    currentSongId: Long?,
    favorites: Set<Long>,
    onBack: () -> Unit,
    onPlayAlbum: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onToggleFavorite: (Long) -> Unit
) {
    val albumHeroSong = album.songs.firstOrNull()
    val surfaceColor = rememberPlayerSurfaceColor(albumHeroSong?.albumArtUri, albumHeroSong?.contentUri, Color(0xFF121212))
    val titleColor = Color.White
    val subtitleColor = Color.White.copy(alpha = 0.72f)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(mixColors(surfaceColor, Color.White, 0.2f), surfaceColor, Color(0xFF0B0B0B))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = titleColor, modifier = Modifier.size(30.dp))
        }
        AlbumArt(
            albumArtUri = albumHeroSong?.albumArtUri,
            mediaUri = albumHeroSong?.contentUri,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(18.dp))
        )
        Text(text = album.name, style = MaterialTheme.typography.displayMedium, color = titleColor, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = titleColor)
            }
            Text(text = album.artist, style = MaterialTheme.typography.headlineSmall, color = titleColor, fontWeight = FontWeight.Bold)
        }
        Text(
            text = "Album • ${album.songs.size} tracks",
            style = MaterialTheme.typography.headlineSmall,
            color = subtitleColor
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                AlbumArt(
                    albumArtUri = albumHeroSong?.albumArtUri,
                    mediaUri = albumHeroSong?.contentUri,
                    modifier = Modifier.size(54.dp).clip(RoundedCornerShape(10.dp))
                )
                Icon(Icons.Default.Add, contentDescription = null, tint = titleColor, modifier = Modifier.size(32.dp))
                Icon(Icons.Default.MoreVert, contentDescription = null, tint = subtitleColor, modifier = Modifier.size(30.dp))
                Icon(Icons.Default.Shuffle, contentDescription = null, tint = Color(0xFF1ED760), modifier = Modifier.size(34.dp))
            }
            FilledIconButton(
                onClick = onPlayAlbum,
                modifier = Modifier.size(86.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF1ED760), contentColor = Color.Black)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Play album", modifier = Modifier.size(42.dp))
            }
        }
        album.songs.forEach { song ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onPlaySong(song) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(song.title, style = MaterialTheme.typography.headlineSmall, color = if (song.id == currentSongId) Color(0xFF1ED760) else titleColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(song.artist, style = MaterialTheme.typography.titleMedium, color = subtitleColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { onToggleFavorite(song.id) }) {
                    Icon(if (song.id in favorites) Icons.Default.Favorite else Icons.Default.MoreVert, contentDescription = null, tint = if (song.id in favorites) Color(0xFF1ED760) else subtitleColor)
                }
            }
        }
    }
}

@Composable
private fun ArtistDetailScreen(
    artist: ArtistUiModel,
    currentSongId: Long?,
    favorites: Set<Long>,
    onBack: () -> Unit,
    onPlayArtist: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    relatedSongs: List<Song>
) {
    val heroSong = artist.songs.firstOrNull()
    val surfaceColor = rememberPlayerSurfaceColor(heroSong?.albumArtUri, heroSong?.contentUri, Color(0xFF121212))
    val titleColor = Color.White
    val subtitleColor = Color.White.copy(alpha = 0.72f)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E0E0E))
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(mixColors(surfaceColor, Color.White, 0.18f), surfaceColor, Color(0xFF111111))
                    )
                )
        ) {
            if (heroSong != null) {
                AlbumArt(
                    albumArtUri = heroSong.albumArtUri,
                    mediaUri = heroSong.contentUri,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xDD0E0E0E))
                        )
                    )
            )
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(24.dp)
                    .size(48.dp)
                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = titleColor, modifier = Modifier.size(30.dp))
            }
            Text(
                text = artist.name,
                style = MaterialTheme.typography.displayLarge,
                color = titleColor,
                fontWeight = FontWeight.Black,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "${artist.songs.size} local tracks",
                style = MaterialTheme.typography.headlineSmall,
                color = subtitleColor
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    AlbumArt(
                        albumArtUri = heroSong?.albumArtUri,
                        mediaUri = heroSong?.contentUri,
                        modifier = Modifier.size(54.dp).clip(RoundedCornerShape(10.dp))
                    )
                    OutlinedIconButton(onClick = {}, modifier = Modifier.size(64.dp)) {
                        Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = titleColor)
                    }
                    Icon(Icons.Default.MoreVert, contentDescription = null, tint = subtitleColor, modifier = Modifier.size(30.dp))
                    Icon(Icons.Default.Shuffle, contentDescription = null, tint = Color(0xFF1ED760), modifier = Modifier.size(34.dp))
                }
                FilledIconButton(
                    onClick = onPlayArtist,
                    modifier = Modifier.size(86.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF1ED760), contentColor = Color.Black)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Play artist", modifier = Modifier.size(42.dp))
                }
            }
            Text("Popular", style = MaterialTheme.typography.displayMedium, color = titleColor, fontWeight = FontWeight.Black)
            artist.songs.take(5).forEachIndexed { index, song ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onPlaySong(song) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("${index + 1}", style = MaterialTheme.typography.headlineSmall, color = subtitleColor, modifier = Modifier.width(22.dp))
                    AlbumArt(
                        albumArtUri = song.albumArtUri,
                        mediaUri = song.contentUri,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(song.title, style = MaterialTheme.typography.headlineSmall, color = if (song.id == currentSongId) Color(0xFF1ED760) else titleColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(song.artist, style = MaterialTheme.typography.titleMedium, color = subtitleColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { onToggleFavorite(song.id) }) {
                        Icon(if (song.id in favorites) Icons.Default.Favorite else Icons.Default.MoreVert, contentDescription = null, tint = if (song.id in favorites) Color(0xFF1ED760) else subtitleColor)
                    }
                }
            }
            if (relatedSongs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                PlayerSongSection(
                    title = "You may also like",
                    songs = relatedSongs,
                    onPlaySong = onPlaySong,
                    onToggleFavorite = onToggleFavorite,
                    favorites = favorites,
                    textColor = titleColor,
                    subtitleColor = subtitleColor
                )
            }
        }
    }
}

@Composable
private fun ConnectDeviceSheet(
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        SheetHandle()
        Text(
            text = "Connect to a device",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
        )
        NowPlayingSheetRow(
            icon = Icons.Default.Devices,
            title = "This phone",
            subtitle = "Current playback device",
            trailing = {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color(0xFF1ED760)
                )
            },
            onClick = onDismiss
        )
        Button(
            onClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2A2A2A),
                contentColor = Color.White
            )
        ) {
            Icon(Icons.Default.Devices, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Find bluetooth devices")
        }
    }
}

@Composable
private fun AddToPlaylistSheet(
    currentSong: Song,
    uiState: PlayerUiState,
    onDismiss: () -> Unit,
    onCreateNewPlaylist: () -> Unit,
    onToggleLiked: () -> Unit,
    onAddToPlaylist: (String) -> Unit
) {
    val isLiked = currentSong.id in uiState.favorites
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding()
    ) {
        SheetHandle()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.size(48.dp))
            Text(
                text = "Add to playlist",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White.copy(alpha = 0.92f)
                )
            }
        }
        Button(
            onClick = onCreateNewPlaylist,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 22.dp, bottom = 24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            ),
            contentPadding = PaddingValues(horizontal = 34.dp, vertical = 14.dp)
        ) {
            Text(
                text = "New playlist",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = "Recently updated",
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 14.dp)
        )
        NowPlayingSheetRow(
            icon = Icons.Default.Favorite,
            title = "Liked Songs",
            subtitle = "${uiState.favorites.size} saved",
            trailing = {
                SelectionCircle(selected = isLiked)
            },
            onClick = onToggleLiked
        )
        uiState.playlists.forEach { playlist ->
            val playlistHasSong = playlist.songs.any { it.id == currentSong.id }
            NowPlayingSheetRow(
                icon = Icons.AutoMirrored.Filled.QueueMusic,
                title = playlist.name,
                subtitle = "${playlist.songs.size} tracks",
                trailing = {
                    SelectionCircle(selected = playlistHasSong)
                },
                onClick = { onAddToPlaylist(playlist.name) }
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1ED760),
                contentColor = Color.Black
            ),
            contentPadding = PaddingValues(horizontal = 44.dp, vertical = 14.dp)
        ) {
            Text(
                text = "Done",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PlayerOptionsSheet(
    currentSong: Song,
    onDismiss: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onAddToFavoriteSongs: () -> Unit,
    onGoToQueue: () -> Unit,
    onGoToAlbum: () -> Unit,
    onGoToArtist: () -> Unit,
    onShowSleepTimer: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding()
    ) {
        SheetHandle()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArt(
                albumArtUri = currentSong.albumArtUri,
                mediaUri = currentSong.contentUri,
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = currentSong.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${currentSong.artist} • ${currentSong.album}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.68f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Column {
            PlayerOptionRow(Icons.Default.Add, "Add to playlist", onClick = onAddToPlaylist)
            PlayerOptionRow(Icons.Default.Favorite, "Add to favorite songs", onClick = onAddToFavoriteSongs)
            PlayerOptionRow(Icons.AutoMirrored.Filled.QueueMusic, "Go to queue", onClick = onGoToQueue)
            PlayerOptionRow(Icons.Default.Album, "Go to album", onClick = onGoToAlbum)
            PlayerOptionRow(Icons.Default.Person, "Go to artist", onClick = onGoToArtist)
            PlayerOptionRow(Icons.Default.AccessTime, "Sleep timer", onClick = onShowSleepTimer)
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SleepTimerSheet(
    selectedOption: String?,
    onSelectOption: (String) -> Unit
) {
    val options = listOf(
        "5 minutes",
        "10 minutes",
        "15 minutes",
        "30 minutes",
        "45 minutes",
        "1 hour",
        "End of track"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding()
    ) {
        SheetHandle()
        Text(
            text = "Sleep timer",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 20.dp, bottom = 18.dp)
        )
        Column {
            options.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectOption(option) }
                        .padding(vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    if (selectedOption == option) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF1ED760)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SheetHandle() {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(width = 92.dp, height = 8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.34f))
        )
    }
}

@Composable
private fun PlayerOptionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.size(30.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )
    }
}

@Composable
private fun NowPlayingSheetRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailing: @Composable () -> Unit = {},
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF2A2A2A)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.68f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing()
    }
}

@Composable
private fun SelectionCircle(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .border(
                width = 2.dp,
                color = if (selected) Color(0xFF1ED760) else Color.White.copy(alpha = 0.7f),
                shape = CircleShape
            )
            .background(if (selected) Color(0xFF1ED760) else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun EmptyNowPlaying() {
    val emptyTitleColor = MaterialTheme.colorScheme.onBackground
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Album,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = emptyTitleColor
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Nothing is playing",
            style = MaterialTheme.typography.headlineSmall,
            color = emptyTitleColor
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Pick a song from your library.",
            style = MaterialTheme.typography.bodyMedium,
            color = emptyTitleColor.copy(alpha = 0.82f)
        )
    }
}

@Composable
private fun SongInfoLine(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PlayerBadge(text: String) {
    Box(
        modifier = Modifier
            .background(
                color = Color(0xFF151515),
                shape = RoundedCornerShape(999.dp)
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
                shape = RoundedCornerShape(999.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun NowPlayingStatChip(
    label: String,
    value: String,
    compact: Boolean = false
) {
    Card(
        shape = RoundedCornerShape(if (compact) 16.dp else 18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF141414)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Color(0xFF242424)
        )
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 6.dp else 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = value,
                style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ModeCapsule(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeContainerColor: Color,
    activeContentColor: Color,
    inactiveContainerColor: Color,
    inactiveContentColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .shadow(if (active) 10.dp else 4.dp, shape, clip = false)
            .clip(shape)
            .background(
                if (active) activeContainerColor else inactiveContainerColor,
                shape
            )
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) activeContentColor else inactiveContentColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) activeContentColor else inactiveContentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun MiniModeButton(
    icon: ImageVector,
    active: Boolean,
    contentDescription: String,
    activeContainerColor: Color,
    activeContentColor: Color,
    inactiveContainerColor: Color,
    inactiveContentColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .shadow(if (active) 8.dp else 0.dp, CircleShape, clip = false)
            .clip(CircleShape)
            .background(if (active) activeContainerColor else inactiveContainerColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) activeContentColor else inactiveContentColor,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
private fun ModernTransportControl(
    label: String,
    icon: ImageVector,
    size: Dp,
    onClick: () -> Unit,
    activeBrush: Brush?,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    emphasized: Boolean
) {
    val shape = CircleShape
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .shadow(
                    elevation = if (emphasized) 16.dp else 0.dp,
                    shape = shape,
                    clip = false
                )
                .clip(shape)
                .background(
                    brush = activeBrush ?: Brush.linearGradient(
                        colors = listOf(containerColor, containerColor)
                    )
                )
                .border(1.dp, borderColor, shape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(if (emphasized) size * 0.46f else size * 0.86f)
            )
        }
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SignatureSeekBar(
    value: Float,
    bufferedValue: Float,
    duration: Float,
    isPlaying: Boolean,
    titleColor: Color,
    subtitleColor: Color,
    compact: Boolean,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit
) {
    val safeDuration = duration.coerceAtLeast(1f)
    val progressFraction = (value / safeDuration).coerceIn(0f, 1f)
    val bufferedFraction = (bufferedValue / safeDuration).coerceIn(progressFraction, 1f)
    val activeSeekColor = MaterialTheme.colorScheme.primary
    val bufferedSeekColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.34f)
    val inactiveSeekColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val seekCenterColor = MaterialTheme.colorScheme.surface
    val seekAccentColor = MaterialTheme.colorScheme.primary

    val sliderHeight = if (compact) 32.dp else 36.dp
    val canvasHeight = if (compact) 12.dp else 14.dp
    val trackThickness = if (compact) 4.dp else 5.dp

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
    ) {
        Text(
            text = formatTime(value.roundToLong()),
            style = MaterialTheme.typography.labelMedium,
            color = titleColor.copy(alpha = 0.92f)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .height(sliderHeight),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(canvasHeight)
            ) {
                val trackHeight = trackThickness.toPx()
                val corner = trackHeight / 2f
                val centerY = size.height / 2f
                val top = centerY - (trackHeight / 2f)
                val progressWidth = size.width * progressFraction
                val bufferedWidth = size.width * bufferedFraction

                drawRoundRect(
                    color = inactiveSeekColor,
                    topLeft = androidx.compose.ui.geometry.Offset(0f, top),
                    size = androidx.compose.ui.geometry.Size(size.width, trackHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner)
                )
                drawRoundRect(
                    color = bufferedSeekColor,
                    topLeft = androidx.compose.ui.geometry.Offset(0f, top),
                    size = androidx.compose.ui.geometry.Size(bufferedWidth, trackHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner)
                )
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(activeSeekColor, seekAccentColor)
                    ),
                    topLeft = androidx.compose.ui.geometry.Offset(0f, top),
                    size = androidx.compose.ui.geometry.Size(progressWidth, trackHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner)
                )

                val progressX = progressWidth
                drawCircle(
                    color = activeSeekColor.copy(alpha = if (isPlaying) 0.18f else 0.12f),
                    radius = if (compact) 8.dp.toPx() else 10.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(progressX, centerY)
                )
                drawCircle(
                    color = seekCenterColor,
                    radius = if (compact) 4.dp.toPx() else 5.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(progressX, centerY)
                )
                drawCircle(
                    color = seekAccentColor,
                    radius = if (compact) 2.dp.toPx() else 2.5.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(progressX, centerY)
                )
            }

            Slider(
                value = value.coerceIn(0f, safeDuration),
                onValueChange = { onValueChange(it.coerceIn(0f, safeDuration)) },
                onValueChangeFinished = onValueChangeFinished,
                valueRange = 0f..safeDuration,
                colors = SliderDefaults.colors(
                    thumbColor = Color.Transparent,
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent,
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(sliderHeight)
            )
        }

        Text(
            text = formatRemainingTime((safeDuration - value.coerceIn(0f, safeDuration)).roundToLong()),
            style = MaterialTheme.typography.labelMedium,
            color = subtitleColor
        )
    }
}

@Composable
private fun SeekTimePill(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color,
    compact: Boolean,
    minWidth: Dp = if (compact) 70.dp else 80.dp
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
        )
    ) {
        Column(
            modifier = Modifier
                .width(minWidth)
                .padding(
                    horizontal = if (compact) 8.dp else 10.dp,
                    vertical = if (compact) 5.dp else 6.dp
                ),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = labelColor
            )
            Text(
                text = value,
                style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = valueColor
            )
        }
    }
}

@Composable
private fun QueueSheet(
    uiState: PlayerUiState,
    selectedSleepTimer: String?,
    onToggleShuffle: () -> Unit,
    onShowSleepTimer: () -> Unit,
    onMoveItem: (Int, Int) -> Unit,
    onClickItem: (Int) -> Unit
) {
    val queue = uiState.queue
    val currentIndex = uiState.currentIndex.coerceAtLeast(0)
    val currentSong = queue.getOrNull(currentIndex) ?: uiState.currentSong
    val queuedSongs = if (queue.isEmpty()) emptyList() else queue.filterIndexed { index, _ -> index != currentIndex }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        SheetHandle()
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Queue",
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (queue.isNotEmpty()) "Song radio based on" else "Up next",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White.copy(alpha = 0.66f),
            modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
        )

        if (currentSong == null) {
            Text(
                text = "Queue is empty.",
                color = Color.White.copy(alpha = 0.78f),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 18.dp)
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClickItem(currentIndex) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AlbumArt(
                    albumArtUri = currentSong.albumArtUri,
                    mediaUri = currentSong.contentUri,
                    modifier = Modifier
                        .size(78.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "... ${currentSong.title}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF1ED760),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = currentSong.artist,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FilledIconButton(
                    onClick = { onClickItem(currentIndex) },
                    modifier = Modifier.size(56.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play current song",
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        if (queuedSongs.isNotEmpty()) {
            Text(
                text = "Shuffling from:",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White.copy(alpha = 0.66f),
                modifier = Modifier.padding(top = 22.dp, bottom = 14.dp)
            )
            LazyColumn(
                modifier = Modifier.height(292.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                itemsIndexed(queuedSongs, key = { _, song -> song.contentUri }) { _, song ->
                    val actualIndex = queue.indexOfFirst { it.id == song.id }
                    QueueListRow(
                        song = song,
                        canMoveUp = actualIndex > 0,
                        canMoveDown = actualIndex >= 0 && actualIndex < queue.lastIndex,
                        onMoveUp = {
                            if (actualIndex > 0) onMoveItem(actualIndex, actualIndex - 1)
                        },
                        onMoveDown = {
                            if (actualIndex >= 0 && actualIndex < queue.lastIndex) {
                                onMoveItem(actualIndex, actualIndex + 1)
                            }
                        },
                        onClick = {
                            if (actualIndex >= 0) onClickItem(actualIndex)
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            QueueActionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Shuffle,
                title = "Shuffle",
                active = uiState.shuffleEnabled,
                onClick = onToggleShuffle
            )
            QueueActionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.AccessTime,
                title = if (selectedSleepTimer == null) "Timer" else "Timer on",
                active = selectedSleepTimer != null,
                onClick = onShowSleepTimer
            )
        }
    }
}

@Composable
private fun AlbumArt(
    albumArtUri: String?,
    mediaUri: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = albumArtUri, key2 = mediaUri) {
        value = withContext(Dispatchers.IO) {
            loadArtworkImageBitmap(context, albumArtUri, mediaUri)
        }
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (bitmap != null) {
            Image(bitmap = bitmap!!, contentDescription = "Album art", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Album, contentDescription = null, modifier = Modifier.size(96.dp))
            }
        }
    }
}

@Composable
private fun rememberAlbumArtBitmap(albumArtUri: String?, mediaUri: String?): ImageBitmap? {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = albumArtUri, key2 = mediaUri) {
        value = withContext(Dispatchers.IO) {
            loadArtworkImageBitmap(context, albumArtUri, mediaUri)
        }
    }
    return bitmap
}

@Composable
private fun rememberPlayerSurfaceColor(
    albumArtUri: String?,
    mediaUri: String?,
    fallback: Color = Color(0xFF3A1712)
): Color {
    val context = LocalContext.current
    val color by produceState(initialValue = fallback, key1 = albumArtUri, key2 = mediaUri) {
        value = withContext(Dispatchers.IO) {
            loadArtworkColor(context, albumArtUri, mediaUri, fallback, ::extractPlayerSurfaceColor)
        }
    }
    return color
}

private fun extractPlayerSurfaceColor(bitmap: android.graphics.Bitmap): Color {
    val sampleX = (bitmap.width / 18).coerceAtLeast(1)
    val sampleY = (bitmap.height / 18).coerceAtLeast(1)
    var red = 0L
    var green = 0L
    var blue = 0L
    var count = 0L

    var y = 0
    while (y < bitmap.height) {
        var x = 0
        while (x < bitmap.width) {
            val pixel = bitmap.getPixel(x, y)
            red += android.graphics.Color.red(pixel)
            green += android.graphics.Color.green(pixel)
            blue += android.graphics.Color.blue(pixel)
            count++
            x += sampleX
        }
        y += sampleY
    }

    if (count == 0L) return Color(0xFF3A1712)

    val average = Color(
        red = (red / count).toInt(),
        green = (green / count).toInt(),
        blue = (blue / count).toInt()
    )
    return mixColors(Color(0xFF1B0F0E), average, 0.84f)
}

private fun mixColors(base: Color, accent: Color, amount: Float): Color {
    val clamped = amount.coerceIn(0f, 1f)
    return Color(
        red = base.red + (accent.red - base.red) * clamped,
        green = base.green + (accent.green - base.green) * clamped,
        blue = base.blue + (accent.blue - base.blue) * clamped,
        alpha = 1f
    )
}

@Composable
private fun QueueListRow(
    song: Song,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onClick: () -> Unit
) {
    var dragDistance by remember(song.id) { mutableFloatStateOf(0f) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AlbumArt(
            albumArtUri = song.albumArtUri,
            mediaUri = song.contentUri,
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(10.dp))
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artist,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.66f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.Default.DragHandle,
            contentDescription = "Drag to reorder",
            tint = Color.White.copy(alpha = 0.28f),
            modifier = Modifier
                .size(26.dp)
                .pointerInput(canMoveUp, canMoveDown, song.id) {
                    detectVerticalDragGestures(
                        onDragStart = { dragDistance = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            dragDistance += dragAmount
                        },
                        onDragEnd = {
                            when {
                                dragDistance <= -28f && canMoveUp -> onMoveUp()
                                dragDistance >= 28f && canMoveDown -> onMoveDown()
                            }
                            dragDistance = 0f
                        },
                        onDragCancel = { dragDistance = 0f }
                    )
                }
        )
    }
}

@Composable
private fun QueueActionCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(112.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF3A3A3A))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (active) Color(0xFF1ED760) else Color.White,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = if (active) Color(0xFF1ED760) else Color.White
            )
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}

private fun formatRemainingTime(ms: Long): String {
    return "-${formatTime(ms)}"
}

