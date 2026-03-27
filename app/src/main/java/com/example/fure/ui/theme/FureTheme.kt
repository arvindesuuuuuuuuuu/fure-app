package com.example.fure.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.fure.data.CustomThemeConfig
import com.example.fure.data.ThemeMode

private val FureDarkScheme = darkColorScheme(
    primary = Color(0xFFB2A3FF),
    onPrimary = Color(0xFF1B1435),
    primaryContainer = Color(0xFF32245F),
    onPrimaryContainer = Color(0xFFE6DFFF),
    secondary = Color(0xFF8DE1FF),
    onSecondary = Color(0xFF082433),
    secondaryContainer = Color(0xFF173747),
    onSecondaryContainer = Color(0xFFD1F4FF),
    tertiary = Color(0xFFFFB38F),
    onTertiary = Color(0xFF3A190D),
    tertiaryContainer = Color(0xFF5A2D1D),
    onTertiaryContainer = Color(0xFFFFDBCC),
    background = Color(0xFF090B12),
    onBackground = Color(0xFFF4F3FB),
    surface = Color(0xFF11141D),
    onSurface = Color(0xFFF4F3FB),
    surfaceVariant = Color(0xFF1B2230),
    onSurfaceVariant = Color(0xFFD7DCE7),
    outline = Color(0xFF8791A6),
    surfaceTint = Color(0xFFB2A3FF)
)

private val FureLightScheme = lightColorScheme(
    primary = Color(0xFF5C4DFF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5E0FF),
    onPrimaryContainer = Color(0xFF22175F),
    secondary = Color(0xFF0F8DB5),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6F3FC),
    onSecondaryContainer = Color(0xFF002A38),
    tertiary = Color(0xFFDE6D3C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDDCF),
    onTertiaryContainer = Color(0xFF4D1702),
    background = Color(0xFFF4F6FC),
    onBackground = Color(0xFF12141B),
    surface = Color(0xFFFCFCFF),
    onSurface = Color(0xFF12141B),
    surfaceVariant = Color(0xFFE7EBF8),
    onSurfaceVariant = Color(0xFF444B5D),
    outline = Color(0xFF6A7285),
    surfaceTint = Color(0xFF5C4DFF)
)

private val SunsetScheme = lightColorScheme(
    primary = Color(0xFFE1533C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBD2),
    onPrimaryContainer = Color(0xFF4A1108),
    secondary = Color(0xFFFF9A47),
    onSecondary = Color(0xFF3D1F00),
    secondaryContainer = Color(0xFFFFDDBD),
    onSecondaryContainer = Color(0xFF4B2800),
    tertiary = Color(0xFFB554A0),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF9D8F2),
    onTertiaryContainer = Color(0xFF3F0E38),
    background = Color(0xFFFFEFE6),
    onBackground = Color(0xFF2E1A16),
    surface = Color(0xFFFFF8F3),
    onSurface = Color(0xFF2E1A16),
    surfaceVariant = Color(0xFFFFD3C1),
    onSurfaceVariant = Color(0xFF6D4A42),
    outline = Color(0xFFA35B4D),
    surfaceTint = Color(0xFFE1533C)
)

private val ForestScheme = darkColorScheme(
    primary = Color(0xFF6BC17A),
    onPrimary = Color(0xFF0E2413),
    primaryContainer = Color(0xFF1F4C29),
    onPrimaryContainer = Color(0xFFC5F4CA),
    secondary = Color(0xFFB6E388),
    onSecondary = Color(0xFF20360A),
    secondaryContainer = Color(0xFF334D17),
    onSecondaryContainer = Color(0xFFD3F2AD),
    tertiary = Color(0xFF7DE0C3),
    onTertiary = Color(0xFF00382A),
    tertiaryContainer = Color(0xFF00513E),
    onTertiaryContainer = Color(0xFFA0F8DE),
    background = Color(0xFF0D1510),
    onBackground = Color(0xFFEAF6EA),
    surface = Color(0xFF132019),
    onSurface = Color(0xFFEAF6EA),
    surfaceVariant = Color(0xFF1D3125),
    onSurfaceVariant = Color(0xFFC0D2C1),
    outline = Color(0xFF7E9A84),
    surfaceTint = Color(0xFF6BC17A)
)

private val OceanScheme = darkColorScheme(
    primary = Color(0xFF5CC8FF),
    onPrimary = Color(0xFF062030),
    primaryContainer = Color(0xFF0F4259),
    onPrimaryContainer = Color(0xFFC6EEFF),
    secondary = Color(0xFF7CE0D3),
    onSecondary = Color(0xFF003731),
    secondaryContainer = Color(0xFF004F47),
    onSecondaryContainer = Color(0xFF9FFBF0),
    tertiary = Color(0xFF9FB3FF),
    onTertiary = Color(0xFF17205D),
    tertiaryContainer = Color(0xFF30397B),
    onTertiaryContainer = Color(0xFFDFE1FF),
    background = Color(0xFF08141C),
    onBackground = Color(0xFFEAF7FF),
    surface = Color(0xFF10212D),
    onSurface = Color(0xFFEAF7FF),
    surfaceVariant = Color(0xFF193140),
    onSurfaceVariant = Color(0xFFC5D4DF),
    outline = Color(0xFF7D97A6),
    surfaceTint = Color(0xFF5CC8FF)
)

private val RoseScheme = lightColorScheme(
    primary = Color(0xFFDA3E78),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD8E5),
    onPrimaryContainer = Color(0xFF4D0724),
    secondary = Color(0xFFFF88AF),
    onSecondary = Color(0xFF4B1027),
    secondaryContainer = Color(0xFFFFD9E5),
    onSecondaryContainer = Color(0xFF5F0F2E),
    tertiary = Color(0xFF8C6BFF),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE5DEFF),
    onTertiaryContainer = Color(0xFF28145D),
    background = Color(0xFFFFEDF3),
    onBackground = Color(0xFF30131E),
    surface = Color(0xFFFFF8FA),
    onSurface = Color(0xFF30131E),
    surfaceVariant = Color(0xFFFFCADB),
    onSurfaceVariant = Color(0xFF714B58),
    outline = Color(0xFFA45C73),
    surfaceTint = Color(0xFFDA3E78)
)

private val MidnightScheme = darkColorScheme(
    primary = Color(0xFFC4A1FF),
    onPrimary = Color(0xFF1C1230),
    primaryContainer = Color(0xFF392456),
    onPrimaryContainer = Color(0xFFE9DEFF),
    secondary = Color(0xFFFFC86B),
    onSecondary = Color(0xFF402C00),
    secondaryContainer = Color(0xFF5C4100),
    onSecondaryContainer = Color(0xFFFFE1AC),
    tertiary = Color(0xFF7FDBFF),
    onTertiary = Color(0xFF003547),
    tertiaryContainer = Color(0xFF004D65),
    onTertiaryContainer = Color(0xFFB7ECFF),
    background = Color(0xFF07070F),
    onBackground = Color(0xFFF2F0FF),
    surface = Color(0xFF121222),
    onSurface = Color(0xFFF2F0FF),
    surfaceVariant = Color(0xFF1D1D32),
    onSurfaceVariant = Color(0xFFCAC6E3),
    outline = Color(0xFF8D8AA6),
    surfaceTint = Color(0xFFC4A1FF)
)

@Composable
fun FureTheme(
    themeMode: ThemeMode,
    customTheme: CustomThemeConfig = CustomThemeConfig(
        accentColor = -10793473,
        backgroundUri = null
    ),
    content: @Composable () -> Unit
) {
    val followSystemDark = isSystemInDarkTheme()
    val colorScheme = when (themeMode) {
        ThemeMode.SYSTEM -> if (followSystemDark) FureDarkScheme else FureLightScheme
        ThemeMode.LIGHT -> FureLightScheme
        ThemeMode.DARK -> FureDarkScheme
        ThemeMode.SUNSET -> SunsetScheme
        ThemeMode.FOREST -> ForestScheme
        ThemeMode.OCEAN -> OceanScheme
        ThemeMode.ROSE -> RoseScheme
        ThemeMode.MIDNIGHT -> MidnightScheme
        ThemeMode.CUSTOM -> customColorScheme(
            accent = Color(customTheme.accentColor),
            darkTheme = followSystemDark
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

private fun customColorScheme(
    accent: Color,
    darkTheme: Boolean
): ColorScheme {
    val normalizedAccent = if (darkTheme) {
        accent.mix(Color.White, 0.18f)
    } else {
        accent.mix(Color(0xFF4F46FF), 0.12f)
    }
    val onAccent = if (normalizedAccent.luminance() > 0.72f) Color(0xFF10131A) else Color.White
    return if (darkTheme) {
        darkColorScheme(
            primary = normalizedAccent,
            onPrimary = onAccent,
            primaryContainer = normalizedAccent.mix(Color.Black, 0.62f),
            onPrimaryContainer = normalizedAccent.mix(Color.White, 0.84f),
            secondary = normalizedAccent.mix(Color(0xFF72D6FF), 0.34f),
            onSecondary = Color(0xFF0A1820),
            secondaryContainer = normalizedAccent.mix(Color(0xFF102B39), 0.74f),
            onSecondaryContainer = Color(0xFFD8F5FF),
            tertiary = normalizedAccent.mix(Color(0xFFFFA37A), 0.32f),
            onTertiary = Color(0xFF26140D),
            tertiaryContainer = normalizedAccent.mix(Color(0xFF3F251E), 0.64f),
            onTertiaryContainer = Color(0xFFFFDDD2),
            background = Color(0xFF080A11),
            onBackground = Color(0xFFF3F2FA),
            surface = Color(0xFF10131B),
            onSurface = Color(0xFFF3F2FA),
            surfaceVariant = normalizedAccent.mix(Color(0xFF1A2230), 0.86f),
            onSurfaceVariant = Color(0xFFE0E5EF),
            outline = normalizedAccent.mix(Color(0xFF97A0B3), 0.48f),
            surfaceTint = normalizedAccent
        )
    } else {
        lightColorScheme(
            primary = normalizedAccent,
            onPrimary = onAccent,
            primaryContainer = normalizedAccent.mix(Color.White, 0.8f),
            onPrimaryContainer = Color(0xFF251B47),
            secondary = normalizedAccent.mix(Color(0xFF1BA5CC), 0.3f),
            onSecondary = Color.White,
            secondaryContainer = normalizedAccent.mix(Color(0xFFD9F5FD), 0.86f),
            onSecondaryContainer = Color(0xFF08222E),
            tertiary = normalizedAccent.mix(Color(0xFFFF8B5C), 0.3f),
            onTertiary = Color.White,
            tertiaryContainer = normalizedAccent.mix(Color(0xFFFFE1D7), 0.84f),
            onTertiaryContainer = Color(0xFF451405),
            background = Color(0xFF0E1017),
            onBackground = Color.White,
            surface = normalizedAccent.mix(Color(0xFFFBFBFF), 0.9f),
            onSurface = Color(0xFF181A22),
            surfaceVariant = normalizedAccent.mix(Color(0xFFE7ECF7), 0.9f),
            onSurfaceVariant = Color(0xFF3E4658),
            outline = normalizedAccent.mix(Color(0xFF70798C), 0.5f),
            surfaceTint = normalizedAccent
        )
    }
}

private fun Color.mix(other: Color, ratio: Float): Color {
    val clamped = ratio.coerceIn(0f, 1f)
    return Color(
        red = red * (1f - clamped) + other.red * clamped,
        green = green * (1f - clamped) + other.green * clamped,
        blue = blue * (1f - clamped) + other.blue * clamped,
        alpha = alpha * (1f - clamped) + other.alpha * clamped
    )
}
