package com.example.fure.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.fure.playback.PlayerViewModel
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    viewModel: PlayerViewModel,
    onOpenDesignLab: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    SettingsScreenContent(
        uiState = uiState,
        hasAudioPermission = viewModel.hasAudioPermission(),
        onClearScanMessage = viewModel::clearScanMessage,
        onSetBitPerfectEnabled = viewModel::setBitPerfectEnabled,
        onSetLosslessOnlyEnabled = viewModel::setLosslessOnlyEnabled,
        onSetCrossfadeDurationMs = viewModel::setCrossfadeDurationMs,
        onRefreshLibrary = { viewModel.refreshLibrary(showResult = true) },
        onOpenDesignLab = onOpenDesignLab
    )
}

@Composable
internal fun SettingsScreenContent(
    uiState: com.example.fure.playback.PlayerUiState,
    hasAudioPermission: Boolean,
    onClearScanMessage: () -> Unit,
    onSetBitPerfectEnabled: (Boolean) -> Unit,
    onSetLosslessOnlyEnabled: (Boolean) -> Unit,
    onSetCrossfadeDurationMs: (Int) -> Unit,
    onRefreshLibrary: () -> Unit,
    onOpenDesignLab: (() -> Unit)? = null
) {
    val headerColor = MaterialTheme.colorScheme.onBackground
    val subheaderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)
    val cardTitleColor = MaterialTheme.colorScheme.onSurface
    val cardBodyColor = MaterialTheme.colorScheme.onSurfaceVariant

    uiState.scanMessage?.let { message ->
        AlertDialog(
            onDismissRequest = onClearScanMessage,
            title = { Text("Scan complete") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = onClearScanMessage) {
                    Text("Close")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsHeroCard(
            title = "Settings",
            subtitle = "Tune the app for local playback, clearer reading, and a consistent dark interface.",
            headerColor = headerColor,
            subheaderColor = subheaderColor
        )

        SettingsSectionCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Audio path",
                    style = MaterialTheme.typography.titleMedium,
                    color = cardTitleColor
                )
                Text(
                    text = "Keep the app local-only and decide how strict you want the playback chain to be.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cardBodyColor
                )

                SettingCheckboxRow(
                    title = "Bit-perfect audio",
                    subtitle = "Best effort. Fure prefers direct or offloaded playback when the device, codec, and output path allow it.",
                    checked = uiState.bitPerfectEnabled,
                    onCheckedChange = onSetBitPerfectEnabled
                )

                SettingCheckboxRow(
                    title = "Lossless-only library",
                    subtitle = "Show and play only lossless local formats such as FLAC, WAV, AIFF, ALAC, APE, DSF, DFF, and WavPack.",
                    checked = uiState.losslessOnlyEnabled,
                    onCheckedChange = onSetLosslessOnlyEnabled
                )

                CrossfadeSetting(
                    durationMs = uiState.crossfadeDurationMs,
                    onDurationChange = onSetCrossfadeDurationMs
                )

                Text(
                    text = if (uiState.crossfadeDurationMs > 0) {
                        "Crossfade softens transitions, but it is not the strictest bit-perfect path."
                    } else {
                        "Crossfade is off. This keeps the cleanest path for strict local playback."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = cardBodyColor
                )
            }
        }

        SettingsSectionCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Next for better sound",
                    style = MaterialTheme.typography.titleMedium,
                    color = cardTitleColor
                )
                Text(
                    text = "If sound quality is the main goal, these upgrades matter more than any theme tweak.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cardBodyColor
                )
                SettingNote(
                    title = "Use wired output first",
                    body = "A USB DAC, dongle, or wired headphones usually gives a cleaner and more predictable path than Bluetooth."
                )
                SettingNote(
                    title = "Feed it lossless files",
                    body = "Keep FLAC, WAV, AIFF, ALAC, or DSF copies of your best albums so the app can actually use the cleaner chain."
                )
                SettingNote(
                    title = "Disable extra sound effects",
                    body = "Turn off Dolby, EQ, normalization, and vendor sound enhancers when you want the most honest playback."
                )
                SettingNote(
                    title = "Add next",
                    body = "My recommendation is output-route detection and a real quality panel next, so the app can tell you whether you are actually on a wired, Bluetooth, or offloaded path."
                )
            }
        }

        SettingsSectionCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Local songs",
                    style = MaterialTheme.typography.titleMedium,
                    color = cardTitleColor
                )
                Text(
                    text = if (hasAudioPermission) {
                        buildString {
                            append("Found ${uiState.songs.size} local songs. ")
                            append("Fure stays fully offline and scans only music already stored on this device. ")
                            if (uiState.losslessOnlyEnabled) {
                                append("Lossless-only mode is active.")
                            } else {
                                append("All supported local formats are included.")
                            }
                        }
                    } else {
                        "Grant audio permission to search your local songs."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = cardBodyColor
                )
                Button(
                    onClick = onRefreshLibrary,
                    enabled = hasAudioPermission,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Text(text = "Scan tracks", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }

        if (onOpenDesignLab != null) {
            SettingsSectionCard {
                ListItem(
                    headlineContent = { Text("Design Lab", color = cardTitleColor) },
                    supportingContent = {
                        Text(
                            "Open sample screens and UI states for quick design iteration without relying on your live library.",
                            color = cardBodyColor
                        )
                    }
                )
                Button(
                    onClick = onOpenDesignLab,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text("Open design lab")
                }
                Box(modifier = Modifier.height(16.dp))
            }
        }

        SettingsSectionCard {
            ListItem(
                headlineContent = { Text("Favorites", color = cardTitleColor) },
                supportingContent = { Text("Favorite songs: ${uiState.favorites.size}", color = cardBodyColor) }
            )
        }

        SettingsSectionCard {
            ListItem(
                headlineContent = { Text("Playback architecture", color = cardTitleColor) },
                supportingContent = {
                    Text(
                        "Playback is owned by MediaSessionService and controlled via MediaController.",
                        color = cardBodyColor
                    )
                }
            )
        }

        SettingsSectionCard {
            ListItem(
                headlineContent = { Text("Connection", color = cardTitleColor) },
                supportingContent = {
                    Text(
                        if (uiState.isConnected) "Connected to playback service" else "Playback service is not connected yet",
                        color = cardBodyColor
                    )
                },
                trailingContent = {
                    Text(
                        text = if (uiState.isConnected) "Ready" else "Waiting",
                        style = MaterialTheme.typography.labelLarge,
                        color = cardTitleColor,
                        modifier = Modifier.wrapContentWidth(Alignment.End)
                    )
                }
            )
        }
    }
}

@Composable
private fun SettingsHeroCard(
    title: String,
    subtitle: String,
    headerColor: Color,
    subheaderColor: Color
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                        )
                    )
                )
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                        MaterialTheme.shapes.medium
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = headerColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = subheaderColor
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(content = content)
    }
}

@Composable
private fun SettingNote(
    title: String,
    body: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CrossfadeSetting(
    durationMs: Int,
    onDurationChange: (Int) -> Unit
) {
    val seconds = durationMs / 1000f
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Crossfade",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    if (durationMs == 0) {
                        "Off"
                    } else {
                        "Blend transitions for ${"%.1f".format(seconds)}s"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                if (durationMs == 0) "0.0s" else "${"%.1f".format(seconds)}s",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Slider(
            value = durationMs.toFloat(),
            onValueChange = { onDurationChange((it / 250f).roundToInt() * 250) },
            valueRange = 0f..8000f,
            steps = 31
        )
    }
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
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
    }
}
