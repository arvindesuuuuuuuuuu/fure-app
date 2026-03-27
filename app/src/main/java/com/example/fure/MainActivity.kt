package com.example.fure.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.example.fure.AppReference
import com.example.fure.playback.PlayerViewModel
import com.example.fure.ui.theme.FureTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    private val viewModel: PlayerViewModel by viewModels {
        PlayerViewModel.factory(application as AppReference)
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        if (hasRequiredAudioPermission()) {
            viewModel.refreshLibrary()
        }
    }

    private val launchRoute = MutableStateFlow(readLaunchRoute(intent))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        requestMissingPermissions()

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val pendingRoute by launchRoute.collectAsState()
            var showStartup by remember { mutableStateOf(true) }

            FureTheme(
                themeMode = uiState.themeMode,
                customTheme = uiState.customTheme
            ) {
                LaunchedEffect(Unit) {
                    if (hasRequiredAudioPermission()) {
                        viewModel.refreshLibrary()
                    }

                    delay(1400L)
                    showStartup = false
                }

                Crossfade(
                    targetState = showStartup,
                    label = "startup-crossfade"
                ) { isStarting ->
                    if (isStarting) {
                        StartupAnimation()
                    } else {
                        AppNav(
                            viewModel = viewModel,
                            openRoute = pendingRoute,
                            onRouteHandled = { launchRoute.value = null }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        launchRoute.value = readLaunchRoute(intent)
    }

    override fun onDestroy() {
        if (isFinishing) {
            viewModel.stopPlaybackAndClose()
        }
        super.onDestroy()
    }

    private fun requestMissingPermissions() {
        val permissions = buildList {
            if (!hasRequiredAudioPermission()) {
                add(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Manifest.permission.READ_MEDIA_AUDIO
                    } else {
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    }
                )
            }

            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    this@MainActivity,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (permissions.isNotEmpty()) {
            permissionLauncher.launch(permissions.toTypedArray())
        }
    }

    private fun hasRequiredAudioPermission(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        return ContextCompat.checkSelfPermission(
            this,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun readLaunchRoute(intent: Intent?): String? {
        return intent?.getStringExtra(EXTRA_OPEN_ROUTE)
    }

    companion object {
        const val EXTRA_OPEN_ROUTE = "extra_open_route"
        const val ROUTE_NOW_PLAYING = "now_playing"
    }
}
