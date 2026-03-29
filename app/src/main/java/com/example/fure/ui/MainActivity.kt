package com.example.fure.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color.TRANSPARENT
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
            viewModel.refreshLibrary(showResult = true)
        }
    }

    private val launchRoute = MutableStateFlow(readLaunchRoute(intent))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(TRANSPARENT)
        )

        requestMissingPermissions()

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val pendingRoute by launchRoute.collectAsState()
            var startupMinimumElapsed by remember { mutableStateOf(false) }

            FureTheme(
                themeMode = uiState.themeMode,
                customTheme = uiState.customTheme
            ) {
                LaunchedEffect(Unit) {
                    delay(900L)
                    startupMinimumElapsed = true
                }
                val showStartup = !startupMinimumElapsed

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

                if (uiState.isLoadingLibrary) {
                    AlertDialog(
                        onDismissRequest = {},
                        confirmButton = {},
                        title = {
                            Text(
                                text = "Scanning local songs",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.5.dp
                                )
                                Text(
                                    text = "Fure is reading music from your device right now.",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    )
                }

                if (!uiState.isLoadingLibrary && !uiState.scanMessage.isNullOrBlank()) {
                    AlertDialog(
                        onDismissRequest = viewModel::clearScanMessage,
                        confirmButton = {
                            TextButton(onClick = viewModel::clearScanMessage) {
                                Text("OK")
                            }
                        },
                        title = {
                            Text(
                                text = "Local scan finished",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Your local library was updated.",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = uiState.scanMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        launchRoute.value = readLaunchRoute(intent)
    }

    override fun onStart() {
        super.onStart()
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
