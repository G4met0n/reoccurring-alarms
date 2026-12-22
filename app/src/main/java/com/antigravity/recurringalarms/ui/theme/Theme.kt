package com.antigravity.recurringalarms.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.antigravity.recurringalarms.data.local.AppThemeMode

private val WhiteColors = lightColorScheme(
    primary = Color(0xFF2A52BE),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE4FF),
    onPrimaryContainer = Color(0xFF00194A),
    secondary = Color(0xFF535D73),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE3F6),
    onSecondaryContainer = Color(0xFF101A2D),
    background = Color(0xFFF6F7FB),
    onBackground = Color(0xFF171A21),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF171A21),
    surfaceVariant = Color(0xFFE7EBF3),
    onSurfaceVariant = Color(0xFF474E5E),
    outlineVariant = Color(0xFFD4D9E5)
)

private val BlackColors = darkColorScheme(
    primary = Color(0xFF9BB6FF),
    onPrimary = Color(0xFF002A78),
    primaryContainer = Color(0xFF1D3E8F),
    onPrimaryContainer = Color(0xFFDCE4FF),
    secondary = Color(0xFFBAC3DC),
    onSecondary = Color(0xFF252E42),
    secondaryContainer = Color(0xFF2D3445),
    onSecondaryContainer = Color(0xFFD6E0F9),
    background = Color(0xFF12141A),
    onBackground = Color(0xFFE6E9F0),
    surface = Color(0xFF1B1F2A),
    onSurface = Color(0xFFE6E9F0),
    surfaceVariant = Color(0xFF262C3B),
    onSurfaceVariant = Color(0xFFB4BCCB),
    outlineVariant = Color(0xFF333A4D),
    error = Color(0xFFFFB4AB)
)

private val AmoledColors = darkColorScheme(
    primary = Color(0xFF9BB6FF),
    onPrimary = Color(0xFF002A78),
    primaryContainer = Color(0xFF162F6E),
    onPrimaryContainer = Color(0xFFDCE4FF),
    secondary = Color(0xFFB4BDD4),
    onSecondary = Color(0xFF1D2434),
    secondaryContainer = Color(0xFF1A1E29),
    onSecondaryContainer = Color(0xFFD6E0F9),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF0A0A0A),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF161616),
    onSurfaceVariant = Color(0xFFA8B0BF),
    outlineVariant = Color(0xFF262626),
    error = Color(0xFFFFB4AB)
)

@Composable
fun PulseAlarmTheme(
    themeMode: AppThemeMode = AppThemeMode.BLACK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.WHITE -> WhiteColors
        AppThemeMode.BLACK -> BlackColors
        AppThemeMode.AMOLED -> AmoledColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
