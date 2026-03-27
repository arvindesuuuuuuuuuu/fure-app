package com.example.fure.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.example.fure.model.Song
import com.example.fure.playback.PlayerUiState
import com.example.fure.playback.PlayerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    viewModel: PlayerViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val currentSong = uiState.currentSong
    val albumBitmap = rememberAlbumArtBitmap(currentSong?.albumArtUri)
    val titleColor = MaterialTheme.colorScheme.onBackground
    val subtitleColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.82f)

    var showQueue by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (currentSong == null) {
        EmptyNowPlaying()
        return
    }

    val duration = uiState.durationMs.coerceAtLeast(1L)
    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    val sideControlActiveColor = MaterialTheme.colorScheme.tertiary
    val sideControlContentColor = MaterialTheme.colorScheme.onTertiary
    val sideControlInactiveColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f)
    val sideControlBorderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)

    if (!isDragging) {
        sliderPosition = uiState.positionMs.coerceIn(0L, duration).toFloat()
    }

    if (showQueue) {
        ModalBottomSheet(onDismissRequest = { showQueue = false }, sheetState = sheetState) {
            QueueSheet(
                uiState = uiState,
                onClickItem = { index ->
                    viewModel.playQueueItem(index)
                    showQueue = false
                }
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (albumBitmap != null) {
            Image(
                bitmap = albumBitmap,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(64.dp),
                contentScale = ContentScale.Crop,
                alpha = 0.28f
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AlbumArt(
                albumArtUri = currentSong.albumArtUri,
                modifier = Modifier
                    .fillMaxWidth(0.93f)
                    .aspectRatio(1f)
                    .pointerInput(currentSong.id) {
                    var totalDrag = 0f
                    var handled = false
                    detectHorizontalDragGestures(
                        onDragStart = { _ ->
                            totalDrag = 0f
                            handled = false
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            totalDrag += dragAmount
                            if (!handled && totalDrag <= -80f) {
                                handled = true
                                viewModel.next()
                            } else if (!handled && totalDrag >= 80f) {
                                handled = true
                                viewModel.previous()
                            }
                        }
                    )
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currentSong.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = buildString {
                            append(currentSong.artist)
                            if (currentSong.album.isNotBlank() && currentSong.album != currentSong.artist) {
                                append("  -  ")
                                append(currentSong.album)
                            }
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.42f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                Slider(
                    value = sliderPosition,
                    onValueChange = {
                        isDragging = true
                        sliderPosition = it
                    },
                    onValueChangeFinished = {
                        viewModel.seekTo(sliderPosition.roundToLong())
                        isDragging = false
                    },
                    valueRange = 0f..duration.toFloat()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatTime(uiState.positionMs),
                        style = MaterialTheme.typography.bodyMedium,
                        color = titleColor.copy(alpha = 0.9f)
                    )
                    Text(
                        text = formatTime(duration),
                        style = MaterialTheme.typography.bodyMedium,
                        color = titleColor.copy(alpha = 0.9f)
                    )
                }
            }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.32f)
                )
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 12.dp)
                ) {
                    ControlSlot {
                        FilledIconButton(
                            onClick = { viewModel.toggleShuffle() },
                            modifier = Modifier.size(44.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (uiState.shuffleEnabled) {
                                    sideControlActiveColor
                                } else {
                                    sideControlInactiveColor
                                },
                                contentColor = if (uiState.shuffleEnabled) {
                                    sideControlContentColor
                                } else {
                                    sideControlActiveColor
                                }
                            )
                        ) {
                            Icon(Icons.Default.Shuffle, contentDescription = "Shuffle", modifier = Modifier.size(18.dp))
                        }
                    }
                    ControlSlot {
                        OutlinedIconButton(
                            onClick = { viewModel.previous() },
                            modifier = Modifier.size(58.dp),
                            colors = IconButtonDefaults.outlinedIconButtonColors(
                                containerColor = sideControlInactiveColor,
                                contentColor = sideControlActiveColor
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                width = 1.dp,
                                color = sideControlBorderColor
                            )
                        ) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(24.dp))
                        }
                    }
                    ControlSlot {
                        FilledIconButton(
                            onClick = { viewModel.togglePlayPause() },
                            modifier = Modifier.size(82.dp)
                        ) {
                            Icon(
                                imageVector = if (uiState.isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                                contentDescription = if (uiState.isPlaying) "Pause" else "Play",
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }
                    ControlSlot {
                        OutlinedIconButton(
                            onClick = { viewModel.next() },
                            modifier = Modifier.size(58.dp),
                            colors = IconButtonDefaults.outlinedIconButtonColors(
                                containerColor = sideControlInactiveColor,
                                contentColor = sideControlActiveColor
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                width = 1.dp,
                                color = sideControlBorderColor
                            )
                        ) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Next", modifier = Modifier.size(24.dp))
                        }
                    }
                    ControlSlot {
                        FilledIconButton(
                            onClick = { viewModel.cycleRepeatMode() },
                            modifier = Modifier.size(44.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (uiState.repeatMode == Player.REPEAT_MODE_OFF) {
                                    sideControlInactiveColor
                                } else {
                                    sideControlActiveColor
                                },
                                contentColor = if (uiState.repeatMode == Player.REPEAT_MODE_OFF) {
                                    sideControlActiveColor
                                } else {
                                    sideControlContentColor
                                }
                            )
                        ) {
                            when (uiState.repeatMode) {
                                Player.REPEAT_MODE_ONE -> Icon(
                                    Icons.Default.RepeatOne,
                                    contentDescription = "Repeat one",
                                    modifier = Modifier.size(22.dp)
                                )
                                Player.REPEAT_MODE_ALL -> Icon(
                                    Icons.Default.Repeat,
                                    contentDescription = "Repeat all",
                                    modifier = Modifier.size(22.dp)
                                )
                                else -> Icon(
                                    Icons.Default.Repeat,
                                    contentDescription = "Repeat off",
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            FilledTonalButton(
                onClick = { showQueue = true },
                enabled = uiState.queue.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.36f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Icon(Icons.Default.QueueMusic, contentDescription = null)
                Text(text = "Queue (${uiState.queue.size})", modifier = Modifier.padding(start = 8.dp))
            }
        }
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
        Text(text = "🐱", style = MaterialTheme.typography.displaySmall, color = emptyTitleColor)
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
private fun QueueSheet(
    uiState: PlayerUiState,
    onClickItem: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val queueColor = MaterialTheme.colorScheme.onBackground
        Text(text = "Queue", style = MaterialTheme.typography.headlineSmall, color = queueColor)
        if (uiState.queue.isEmpty()) {
            Text("Queue is empty.", color = queueColor.copy(alpha = 0.8f))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(uiState.queue, key = { _, song -> song.id }) { index, song ->
                    QueueRow(song = song, isCurrent = index == uiState.currentIndex, onClick = { onClickItem(index) })
                }
            }
        }
    }
}

@Composable
private fun AlbumArt(
    albumArtUri: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = albumArtUri) {
        value = withContext(Dispatchers.IO) {
            if (albumArtUri.isNullOrBlank()) {
                null
            } else {
                runCatching {
                    context.contentResolver.openInputStream(Uri.parse(albumArtUri))
                        ?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                }.getOrNull()
            }
        }
    }

    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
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
private fun rememberAlbumArtBitmap(albumArtUri: String?): ImageBitmap? {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = albumArtUri) {
        value = withContext(Dispatchers.IO) {
            if (albumArtUri.isNullOrBlank()) {
                null
            } else {
                runCatching {
                    context.contentResolver.openInputStream(Uri.parse(albumArtUri))
                        ?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                }.getOrNull()
            }
        }
    }
    return bitmap
}

@Composable
private fun QueueRow(
    song: Song,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = if (isCurrent) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer) else CardDefaults.cardColors()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = song.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = song.artist, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ControlSlot(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier,
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}
