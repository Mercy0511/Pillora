package dev.ell.pillora.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.ell.pillora.preferences.PilloraPreferences

private val DarkColorScheme = darkColorScheme(
    primary = MintLight,
    secondary = MintLight,
    background = BackgroundDark,
    surface = SurfaceDark,
    onBackground = Color.White,
    onSurface = Color.White,
)

private val LightColorScheme = lightColorScheme(
    primary = DeepGreen,
    secondary = MintLight,
    background = BackgroundLight,
    surface = SurfaceLight,
    onBackground = TextPrimaryLight,
    onSurface = TextPrimaryLight,
)

@Composable
fun PilloraTheme(
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val themeMode by PilloraPreferences.getThemeModeFlow(context)
        .collectAsStateWithLifecycle(initialValue = PilloraPreferences.getThemeMode(context))

    val isDark = when (themeMode) {
        PilloraPreferences.THEME_LIGHT -> false
        PilloraPreferences.THEME_DARK -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
