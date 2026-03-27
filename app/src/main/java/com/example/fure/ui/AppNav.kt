package com.example.fure.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fure.playback.PlayerViewModel

private sealed class NavItem(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit
) {
    data object Library : NavItem(
        route = "library",
        label = "Library",
        icon = { Icon(Icons.Default.LibraryMusic, contentDescription = null) }
    )

    data object NowPlaying : NavItem(
        route = "now_playing",
        label = "Now Playing",
        icon = { Icon(Icons.Default.Subscriptions, contentDescription = null) }
    )

    data object Settings : NavItem(
        route = "settings",
        label = "Settings",
        icon = { Icon(Icons.Default.Settings, contentDescription = null) }
    )
}

@Composable
fun AppNav(
    viewModel: PlayerViewModel,
    openRoute: String? = null,
    onRouteHandled: () -> Unit = {}
) {
    val navController = rememberNavController()
    val items = listOf(NavItem.Library, NavItem.NowPlaying, NavItem.Settings)
    val backStackEntry by navController.currentBackStackEntryAsState()

    LaunchedEffect(openRoute) {
        if (!openRoute.isNullOrBlank()) {
            navController.navigate(openRoute) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
            onRouteHandled()
        }
    }

    Box {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            androidx.compose.material3.MaterialTheme.colorScheme.background,
                            androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f),
                            androidx.compose.material3.MaterialTheme.colorScheme.background
                        )
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                NavigationBar(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    tonalElevation = 0.dp
                ) {
                    items.forEach { item ->
                        val selected = backStackEntry?.destination
                            ?.hierarchy
                            ?.any { it.route == item.route } == true

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = item.icon,
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                                indicatorColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = NavItem.Library.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(NavItem.Library.route) {
                    LibraryScreen(viewModel = viewModel)
                }
                composable(NavItem.NowPlaying.route) {
                    NowPlayingScreen(viewModel = viewModel)
                }
                composable(NavItem.Settings.route) {
                    SettingsScreen(viewModel = viewModel)
                }
            }
        }
    }
}
