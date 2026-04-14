package com.filip.hairstudio.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SpotifyGreen,
    onPrimary = SpotifyWhite,
    primaryContainer = SpotifyDarkGray,
    onPrimaryContainer = SpotifyWhite,
    secondary = SpotifyGreen,
    onSecondary = SpotifyWhite,
    secondaryContainer = SpotifyLightGray,
    onSecondaryContainer = SpotifyWhite,
    tertiary = SpotifyGrayText,
    onTertiary = SpotifyBlack,
    tertiaryContainer = SpotifyLightGray,
    onTertiaryContainer = SpotifyWhite,
    error = SpotifyGreen,
    onError = SpotifyWhite,
    errorContainer = SpotifyDarkGray,
    onErrorContainer = SpotifyWhite,
    background = SpotifyBackground,
    onBackground = SpotifyWhite,
    surface = SpotifyDarkGray,
    onSurface = SpotifyWhite,
    surfaceVariant = SpotifyLightGray,
    onSurfaceVariant = SpotifyGrayText,
    outline = SpotifyGrayText
)

@Composable
fun HairStudioTheme(
    darkTheme: Boolean = true, // Force dark theme like Spotify
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Disable dynamic color to use custom scheme
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> lightColorScheme() // Default light scheme if needed
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}