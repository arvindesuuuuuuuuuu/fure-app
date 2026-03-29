package com.example.fure.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fure.data.CustomThemeConfig
import com.example.fure.data.ThemeMode

private val FureDarkScheme = darkColorScheme(
    primary = Color(0xFF1ED760),
    onPrimary = Color(0xFF04140A),
    primaryContainer = Color(0xFF123F22),
    onPrimaryContainer = Color(0xFFB8F8CF),
    secondary = Color(0xFF7BE495),
    onSecondary = Color(0xFF0B1A10),
    secondaryContainer = Color(0xFF173324),
    onSecondaryContainer = Color(0xFFD1F8DA),
    tertiary = Color(0xFF9FE870),
    onTertiary = Color(0xFF13210B),
    tertiaryContainer = Color(0xFF243C15),
    onTertiaryContainer = Color(0xFFD9F7C1),
    background = Color(0xFF0F141B),
    onBackground = Color(0xFFF7F9FC),
    surface = Color(0xFF171D26),
    onSurface = Color(0xFFF7F9FC),
    surfaceVariant = Color(0xFF202A34),
    onSurfaceVariant = Color(0xFFDDE4EC),
    outline = Color(0xFF6A7785),
    surfaceTint = Color(0xFF1ED760)
)

private val FureLightScheme = lightColorScheme(
    primary = Color(0xFF179C46),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD4F6DF),
    onPrimaryContainer = Color(0xFF063918),
    secondary = Color(0xFF2E7D4F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6F0DD),
    onSecondaryContainer = Color(0xFF0D2B18),
    tertiary = Color(0xFF5A8E2C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2CF),
    onTertiaryContainer = Color(0xFF172A08),
    background = Color(0xFFF7FAF7),
    onBackground = Color(0xFF111111),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFE9F1EA),
    onSurfaceVariant = Color(0xFF364238),
    outline = Color(0xFF7A877C),
    surfaceTint = Color(0xFF179C46)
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
    onSurfaceVariant = Color(0xFF5E3E38),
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
    onSurfaceVariant = Color(0xFFD0DED1),
    outline = Color(0xFF92AA96),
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
    onSurfaceVariant = Color(0xFFD5E1E8),
    outline = Color(0xFF90A8B6),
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
    onSurfaceVariant = Color(0xFF65424E),
    outline = Color(0xFFA45C73),
    surfaceTint = Color(0xFFDA3E78)
)

private val MidnightScheme = darkColorScheme(
    primary = Color(0xFF1ED760),
    onPrimary = Color(0xFF041109),
    primaryContainer = Color(0xFF123C22),
    onPrimaryContainer = Color(0xFFC7F8D6),
    secondary = Color(0xFF74E390),
    onSecondary = Color(0xFF08140D),
    secondaryContainer = Color(0xFF173324),
    onSecondaryContainer = Color(0xFFD0F8D9),
    tertiary = Color(0xFF9BEA69),
    onTertiary = Color(0xFF101E08),
    tertiaryContainer = Color(0xFF243816),
    onTertiaryContainer = Color(0xFFDDF7C8),
    background = Color(0xFF050505),
    onBackground = Color(0xFFF3F3F3),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFF3F3F3),
    surfaceVariant = Color(0xFF1B1B1B),
    onSurfaceVariant = Color(0xFFCACACA),
    outline = Color(0xFF2F2F2F),
    surfaceTint = Color(0xFF1ED760)
)

private val FureTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Black,
        fontSize = 44.sp,
        lineHeight = 48.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 34.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.15).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.1).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.1.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.35.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.35.sp
    )
)

private val FureShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(36.dp)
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
    val colorScheme = MidnightScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FureTypography,
        shapes = FureShapes,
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
            background = Color(0xFF10151C),
            onBackground = Color(0xFFF7F9FC),
            surface = Color(0xFF171D26),
            onSurface = Color(0xFFF7F9FC),
            surfaceVariant = normalizedAccent.mix(Color(0xFF212A34), 0.84f),
            onSurfaceVariant = Color(0xFFDFE5EC),
            outline = normalizedAccent.mix(Color(0xFF8993A1), 0.48f),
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
            background = Color(0xFFF7FAF7),
            onBackground = Color(0xFF151515),
            surface = normalizedAccent.mix(Color(0xFFFBFBFF), 0.9f),
            onSurface = Color(0xFF181A22),
            surfaceVariant = normalizedAccent.mix(Color(0xFFE7ECF7), 0.9f),
            onSurfaceVariant = Color(0xFF333B4A),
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
