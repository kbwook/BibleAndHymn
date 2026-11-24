package com.biblehymn.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.biblehymn.app.data.model.AppThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFF6B3E26),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF4DFD0),
    onPrimaryContainer = Color(0xFF2B1408),
    secondary = Color(0xFF7B5E4B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF3E4D8),
    onSecondaryContainer = Color(0xFF2E1D12),
    background = Color(0xFFFCFBF8),
    onBackground = Color(0xFF1F1B18),
    surface = Color(0xFFFCFBF8),
    onSurface = Color(0xFF1F1B18),
    surfaceVariant = Color(0xFFF1ECE4),
    onSurfaceVariant = Color(0xFF53483F),
    outline = Color(0xFFD5C9BC)
)

private val SepiaColors = lightColorScheme(
    primary = Color(0xFF5D3A1A),
    onPrimary = Color(0xFFFFF8EC),
    primaryContainer = Color(0xFFE9D8BC),
    onPrimaryContainer = Color(0xFF2D1906),
    secondary = Color(0xFF7A5A3A),
    onSecondary = Color(0xFFFFF8EC),
    secondaryContainer = Color(0xFFEBE0CC),
    onSecondaryContainer = Color(0xFF31200E),
    background = Color(0xFFF6EFE2),
    onBackground = Color(0xFF2E2216),
    surface = Color(0xFFF6EFE2),
    onSurface = Color(0xFF2E2216),
    surfaceVariant = Color(0xFFEBE1CE),
    onSurfaceVariant = Color(0xFF5B4A38),
    outline = Color(0xFFCABAA0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE0B48C),
    onPrimary = Color(0xFF3E220D),
    primaryContainer = Color(0xFF57351C),
    onPrimaryContainer = Color(0xFFFDE3CE),
    secondary = Color(0xFFCBB199),
    onSecondary = Color(0xFF332315),
    secondaryContainer = Color(0xFF4A3828),
    onSecondaryContainer = Color(0xFFEFE0D2),
    background = Color(0xFF141210),
    onBackground = Color(0xFFECE6DF),
    surface = Color(0xFF141210),
    onSurface = Color(0xFFECE6DF),
    surfaceVariant = Color(0xFF25211D),
    onSurfaceVariant = Color(0xFFC9BEB2),
    outline = Color(0xFF473E36)
)

val HighlightColorsLight = listOf(
    Color(0xFFFFF3A0), // Yellow
    Color(0xFFC8F5C8), // Green
    Color(0xFFC4E4FF), // Blue
    Color(0xFFFFD0DC), // Pink
    Color(0xFFE2D0FF)  // Purple
)

val HighlightColorsDark = listOf(
    Color(0xFF5A5018), // Yellow dark
    Color(0xFF1E4A24), // Green dark
    Color(0xFF1B3E5E), // Blue dark
    Color(0xFF5C2434), // Pink dark
    Color(0xFF3D285E)  // Purple dark
)

@Composable
fun BibleHymnTheme(
    themeMode: AppThemeMode,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.LIGHT -> LightColors
        AppThemeMode.SEPIA -> SepiaColors
        AppThemeMode.DARK -> DarkColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
