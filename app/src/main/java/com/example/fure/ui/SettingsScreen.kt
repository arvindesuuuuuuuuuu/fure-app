package com.example.fure.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.fure.data.ThemeMode
import com.example.fure.playback.PlayerViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: PlayerViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    var red by remember { mutableFloatStateOf(0f) }
    var green by remember { mutableFloatStateOf(0f) }
    var blue by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(uiState.customTheme.accentColor) {
        val color = Color(uiState.customTheme.accentColor)
        red = color.red
        green = color.green
        blue = color.blue
    }

    val previewColor = Color(red = red, green = green, blue = blue, alpha = 1f)
    val headerColor = MaterialTheme.colorScheme.onBackground
    val subheaderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineSmall,
            color = headerColor
        )
        Text(
            text = "Tune the mood of Fure and keep everything clearer and more personal.",
            style = MaterialTheme.typography.bodyMedium,
            color = subheaderColor
        )

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))) {
            ListItem(
                headlineContent = { Text("Theme") },
                supportingContent = { Text("Choose a built-in look, or switch to Custom and build your own accent style.") }
            )

            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = uiState.themeMode == mode,
                        onClick = { viewModel.setThemeMode(mode) },
                        label = { Text(mode.label()) },
                        leadingIcon = if (uiState.themeMode == mode) {
                            { Icon(Icons.Default.Check, contentDescription = null) }
                        } else null
                    )
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))) {
            ListItem(
                headlineContent = { Text("Custom theme") },
                supportingContent = { Text("Mix your own accent color with clearer contrast.") }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .background(
                            color = previewColor.copy(alpha = 0.22f),
                            shape = MaterialTheme.shapes.large
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 16.dp)
                            .size(46.dp)
                            .background(previewColor, shape = MaterialTheme.shapes.extraLarge)
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Fure Preview", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Accent ${previewColor.toHexColor()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                ColorSlider(
                    label = "Red",
                    value = red,
                    activeColor = Color(0xFFE75B5B)
                ) { value ->
                    red = value
                    applyCustomColor(viewModel, uiState.themeMode, red, green, blue)
                }

                ColorSlider(
                    label = "Green",
                    value = green,
                    activeColor = Color(0xFF53C77B)
                ) { value ->
                    green = value
                    applyCustomColor(viewModel, uiState.themeMode, red, green, blue)
                }

                ColorSlider(
                    label = "Blue",
                    value = blue,
                    activeColor = Color(0xFF4B93FF)
                ) { value ->
                    blue = value
                    applyCustomColor(viewModel, uiState.themeMode, red, green, blue)
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Audio services", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Prefer the cleanest local playback path Fure can get on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                SettingCheckboxRow(
                    title = "Bit-perfect audio",
                    subtitle = "Best effort. Fure prefers direct/offloaded audio playback and keeps playback at normal speed when the device, codec, and output path allow it.",
                    checked = uiState.bitPerfectEnabled,
                    onCheckedChange = viewModel::setBitPerfectEnabled
                )
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Local songs", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (viewModel.hasAudioPermission()) {
                        "Found ${uiState.songs.size} local songs. FLAC files are included when MediaStore exposes them."
                    } else {
                        "Grant audio permission to search your local songs."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { viewModel.refreshLibrary() },
                    enabled = viewModel.hasAudioPermission(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Text(text = "Scan tracks", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))) {
            ListItem(
                headlineContent = { Text("Favorites") },
                supportingContent = { Text("Favorite songs: ${uiState.favorites.size}") }
            )
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))) {
            ListItem(
                headlineContent = { Text("Playback architecture") },
                supportingContent = { Text("Playback is owned by MediaSessionService and controlled via MediaController.") }
            )
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))) {
            ListItem(
                headlineContent = { Text("Connection") },
                supportingContent = {
                    Text(if (uiState.isConnected) "Connected to playback service" else "Playback service is not connected yet")
                },
                trailingContent = {
                    Text(
                        text = if (uiState.isConnected) "Ready" else "Waiting",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.wrapContentWidth(Alignment.End)
                    )
                }
            )
        }
    }
}

@Composable
private fun ColorSlider(
    label: String,
    value: Float,
    activeColor: Color,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text((value * 255f).roundToInt().toString(), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = activeColor,
                activeTrackColor = activeColor
            )
        )
    }
}

private fun applyCustomColor(
    viewModel: PlayerViewModel,
    currentThemeMode: ThemeMode,
    red: Float,
    green: Float,
    blue: Float
) {
    viewModel.setCustomAccentColor(
        Color(red = red, green = green, blue = blue, alpha = 1f).toArgb()
    )
    if (currentThemeMode != ThemeMode.CUSTOM) {
        viewModel.setThemeMode(ThemeMode.CUSTOM)
    }
}

private fun Color.toHexColor(): String {
    return "#%06X".format(0xFFFFFF and toArgb())
}

private fun ThemeMode.label(): String = when (this) {
    ThemeMode.SYSTEM -> "System"
    ThemeMode.LIGHT -> "Light"
    ThemeMode.DARK -> "Dark"
    ThemeMode.SUNSET -> "Sunset"
    ThemeMode.FOREST -> "Forest"
    ThemeMode.OCEAN -> "Ocean"
    ThemeMode.ROSE -> "Rose"
    ThemeMode.MIDNIGHT -> "Midnight"
    ThemeMode.CUSTOM -> "Custom"
}

@Composable
private fun SettingCheckboxRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
    }
}
