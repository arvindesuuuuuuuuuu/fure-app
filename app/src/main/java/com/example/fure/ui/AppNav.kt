package com.example.fure.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.BluetoothSearching
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fure.model.Song
import com.example.fure.playback.PlayerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private sealed class NavItem(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit
) {
    data object DesignLab : NavItem(
        route = "design_lab",
        label = "Design Lab",
        icon = { Icon(Icons.Default.Subscriptions, contentDescription = null) }
    )

    data object Home : NavItem(
        route = "home",
        label = "Home",
        icon = { Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(28.dp)) }
    )

    data object Search : NavItem(
        route = "search",
        label = "Search",
        icon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(28.dp)) }
    )

    data object YourLibrary : NavItem(
        route = "your_library",
        label = "Your Library",
        icon = { Icon(Icons.Default.LibraryMusic, contentDescription = null, modifier = Modifier.size(28.dp)) }
    )

    data object Create : NavItem(
        route = "create",
        label = "Create",
        icon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(28.dp)) }
    )

    data object NowPlaying : NavItem(
        route = "now_playing",
        label = "Playing",
        icon = { Icon(Icons.Default.PlayArrow, contentDescription = null) }
    )

    data object Settings : NavItem(
        route = "settings",
        label = "Settings",
        icon = { Icon(Icons.Default.Settings, contentDescription = null) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNav(
    viewModel: PlayerViewModel,
    openRoute: String? = null,
    onRouteHandled: () -> Unit = {}
) {
    val navController = rememberNavController()
    val items = listOf(NavItem.Home, NavItem.Search, NavItem.YourLibrary, NavItem.Create)
    val backStackEntry by navController.currentBackStackEntryAsState()
    val uiState by viewModel.uiState.collectAsState()
    val currentRoute = backStackEntry?.destination?.route
    var homeScrollToTopSignal by remember { mutableStateOf(0) }
    val currentSongSaved = uiState.currentSong?.let { song ->
        song.id in uiState.favorites || uiState.playlists.any { playlist ->
            playlist.songs.any { it.id == song.id }
        }
    } == true
    var showNowPlayingSheet by remember { mutableStateOf(false) }
    var showConnectSheet by remember { mutableStateOf(false) }
    var showAddSheet by remember { mutableStateOf(false) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    LaunchedEffect(openRoute) {
        if (!openRoute.isNullOrBlank()) {
            if (openRoute == NavItem.NowPlaying.route) {
                showNowPlayingSheet = true
            } else if (openRoute == NavItem.Create.route) {
                showCreateSheet = true
            } else {
                navController.navigate(openRoute) {
                    popUpTo(navController.graph.startDestinationId)
                    launchSingleTop = true
                }
            }
            onRouteHandled()
        }
    }

    if (showConnectSheet) {
        ModalBottomSheet(
            onDismissRequest = { showConnectSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF181818)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Connect to a device",
                    color = Color.White,
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(10.dp))
                ListItem(
                    headlineContent = { Text("This phone", color = Color.White) },
                    supportingContent = { Text("Current playback device", color = Color.White.copy(alpha = 0.7f)) },
                    leadingContent = {
                        Icon(Icons.Default.Devices, contentDescription = null, tint = Color.White)
                    },
                    trailingContent = {
                        Icon(Icons.Default.Check, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                    }
                )
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 18.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.BluetoothSearching, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Find bluetooth devices")
                }
            }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF181818)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Save or add",
                    color = Color.White,
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(10.dp))
                ListItem(
                    modifier = Modifier.clickable {
                        uiState.currentSong?.let { song ->
                            viewModel.toggleFavorite(song.id)
                        }
                        showAddSheet = false
                    },
                    headlineContent = { Text("Liked Songs", color = Color.White) },
                    supportingContent = { Text("${uiState.favorites.size} saved", color = Color.White.copy(alpha = 0.7f)) },
                    leadingContent = { Icon(Icons.Default.Favorite, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary) }
                )
                ListItem(
                    modifier = Modifier.clickable {
                        showAddSheet = false
                        showCreatePlaylistDialog = true
                    },
                    headlineContent = { Text("New Playlist", color = Color.White) },
                    leadingContent = { Icon(Icons.Default.Add, contentDescription = null, tint = Color.White) }
                )
                uiState.playlists.forEach { playlist ->
                    ListItem(
                        modifier = Modifier.clickable {
                            uiState.currentSong?.let { song ->
                                viewModel.addSongToPlaylist(playlist.name, song.id)
                            }
                            showAddSheet = false
                        },
                        headlineContent = { Text(playlist.name, color = Color.White) },
                        supportingContent = {
                            Text("${playlist.songs.size} tracks", color = Color.White.copy(alpha = 0.7f))
                        },
                        leadingContent = {
                            Icon(Icons.AutoMirrored.Filled.PlaylistPlay, contentDescription = null, tint = Color.White)
                        }
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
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
                TextButton(
                    onClick = {
                        val trimmed = newPlaylistName.trim()
                        if (trimmed.isNotEmpty()) {
                            viewModel.createPlaylist(trimmed)
                            uiState.currentSong?.let { song ->
                                viewModel.addSongToPlaylist(trimmed, song.id)
                            }
                        }
                        newPlaylistName = ""
                        showCreatePlaylistDialog = false
                    }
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

    Box {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF050505),
                            androidx.compose.material3.MaterialTheme.colorScheme.background,
                            androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                            Color(0xFF050505)
                        )
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                if (currentRoute != NavItem.NowPlaying.route) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0x66000000),
                                        Color(0xCC000000)
                                    )
                                )
                            )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (uiState.currentSong != null) {
                                MiniPlayerBar(
                                    song = uiState.currentSong,
                                    isPlaying = uiState.isPlaying,
                                    isAdded = currentSongSaved,
                                    positionMs = uiState.positionMs,
                                    durationMs = uiState.durationMs,
                                    onOpenPlayer = { showNowPlayingSheet = true },
                                    onTogglePlayPause = viewModel::togglePlayPause,
                                    onShowConnect = { showConnectSheet = true },
                                    onShowAdd = { showAddSheet = true }
                                )
                            }
                            NavigationBar(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .offset(y = 12.dp),
                                containerColor = Color.Transparent,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets(0, 0, 0, 0)
                            ) {
                                items.forEach { item ->
                                    val selected = backStackEntry?.destination
                                        ?.hierarchy
                                        ?.any { it.route == item.route } == true || (item.route == NavItem.Create.route && showCreateSheet)
                                    val createItemOpen = item.route == NavItem.Create.route && showCreateSheet

                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (item.route == NavItem.Create.route) {
                                                showCreateSheet = !showCreateSheet
                                            } else if (item.route == NavItem.Home.route && selected) {
                                                showCreateSheet = false
                                                homeScrollToTopSignal += 1
                                            } else {
                                                showCreateSheet = false
                                                navController.navigate(item.route) {
                                                    popUpTo(navController.graph.startDestinationId)
                                                    launchSingleTop = true
                                                }
                                            }
                                        },
                                        icon = {
                                            if (createItemOpen) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            } else {
                                                item.icon()
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = if (createItemOpen) "Close" else item.label,
                                                style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color.White,
                                            selectedTextColor = Color.White,
                                            indicatorColor = Color.Transparent,
                                            unselectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                            unselectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = NavItem.Home.route,
                modifier = Modifier.padding(top = innerPadding.calculateTopPadding())
            ) {
                composable(NavItem.Home.route) {
                    LibraryScreen(
                        viewModel = viewModel,
                        preferredFilter = null,
                        homeLayout = true,
                        hasMiniPlayer = uiState.currentSong != null,
                        scrollToTopSignal = homeScrollToTopSignal
                    )
                }
                composable(NavItem.Search.route) {
                    LibraryScreen(
                        viewModel = viewModel,
                        preferredFilter = null,
                        hasMiniPlayer = uiState.currentSong != null,
                        searchLayout = true
                    )
                }
                composable(NavItem.YourLibrary.route) {
                    LibraryScreen(
                        viewModel = viewModel,
                        preferredFilter = com.example.fure.playback.LibraryFilter.PLAYLISTS,
                        hasMiniPlayer = uiState.currentSong != null
                    )
                }
                composable(NavItem.Create.route) {
                    LibraryScreen(
                        viewModel = viewModel,
                        preferredFilter = com.example.fure.playback.LibraryFilter.PLAYLISTS,
                        autoOpenCreatePlaylist = true,
                        hasMiniPlayer = uiState.currentSong != null
                    )
                }
                composable(NavItem.Settings.route) {
                    SettingsScreen(
                        viewModel = viewModel,
                        onOpenDesignLab = { navController.navigate(NavItem.DesignLab.route) }
                    )
                }
                composable(NavItem.DesignLab.route) {
                    DesignLabScreen()
                }
            }
        }

        if (showCreateSheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable { showCreateSheet = false }
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = 116.dp)
                    .navigationBarsPadding()
            ) {
                CreatePlaylistSheet(
                    onCreatePlaylist = {
                        showCreateSheet = false
                        showCreatePlaylistDialog = true
                    }
                )
            }
        }

        if (showNowPlayingSheet && uiState.currentSong != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { }
                ) {
                    NowPlayingScreen(
                        viewModel = viewModel,
                        onClose = { showNowPlayingSheet = false },
                        presentedInModalSheet = true,
                        enableSwipeToDismiss = true
                    )
                }
            }
        }
    }
}

@Composable
private fun CreatePlaylistSheet(
    onCreatePlaylist: () -> Unit
) {
    Card(
        onClick = onCreatePlaylist,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF242424))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4A4A4A)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.PlaylistPlay,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Playlist",
                    color = Color.White,
                    style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Create a playlist from your local songs",
                    color = Color.White.copy(alpha = 0.76f),
                    style = androidx.compose.material3.MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun MiniPlayerBar(
    song: Song?,
    isPlaying: Boolean,
    isAdded: Boolean,
    positionMs: Long,
    durationMs: Long,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onShowConnect: () -> Unit,
    onShowAdd: () -> Unit
) {
    if (song == null) return
    val miniPlayerColor = rememberMiniPlayerColor(song.albumArtUri, song.contentUri)
    val progress = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Card(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .offset(y = 20.dp)
            .fillMaxWidth()
            .clickable(onClick = onOpenPlayer),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = miniPlayerColor
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                MiniPlayerArtwork(
                    albumArtUri = song.albumArtUri,
                    mediaUri = song.contentUri,
                    modifier = Modifier.size(46.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        color = Color.White,
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artist,
                        color = Color.White.copy(alpha = 0.82f),
                        style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onShowConnect,
                        modifier = Modifier.size(38.dp),
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Devices,
                            contentDescription = "Connect",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onShowAdd,
                        modifier = Modifier.size(38.dp),
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
                    ) {
                        Icon(
                            imageVector = if (isAdded) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = if (isAdded) "Added" else "Add",
                            tint = if (isAdded) Color.Black else Color.White,
                            modifier = Modifier
                                .background(
                                    color = if (isAdded) Color.White.copy(alpha = 0.78f) else Color.Transparent,
                                    shape = CircleShape
                                )
                                .padding(4.dp)
                                .size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(topStart = 999.dp, topEnd = 999.dp))
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(2.dp)
                        .clip(RoundedCornerShape(topStart = 999.dp, topEnd = 999.dp))
                        .background(Color.White.copy(alpha = 0.96f))
                )
            }
        }
    }
}

@Composable
private fun rememberMiniPlayerColor(
    albumArtUri: String?,
    mediaUri: String?,
    fallback: Color = Color(0xFF2F2F2F)
): Color {
    val context = LocalContext.current
    val color by produceState(initialValue = fallback, key1 = albumArtUri, key2 = mediaUri) {
        value = withContext(Dispatchers.IO) {
            loadArtworkColor(context, albumArtUri, mediaUri, fallback, ::extractMiniPlayerColor)
        }
    }
    return color
}

private fun extractMiniPlayerColor(bitmap: android.graphics.Bitmap): Color {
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

    if (count == 0L) return Color(0xFF2F2F2F)

    val average = Color(
        red = (red / count).toInt(),
        green = (green / count).toInt(),
        blue = (blue / count).toInt()
    )
    return mixColors(Color(0xFF1B1B1B), average, 0.68f)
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
private fun MiniPlayerArtwork(
    albumArtUri: String?,
    mediaUri: String?,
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
        shape = RoundedCornerShape(10.dp),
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
                    .background(Color(0xFF1A1A1A)),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LibraryMusic,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    }
}
