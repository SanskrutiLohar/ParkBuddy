package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ParkBlueLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = ParkEmeraldSuccess,
    onSecondary = Color.Black,
    secondaryContainer = ParkEmeraldDark,
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = ParkCyanAccent,
    background = ParkNavyDarkBg,
    onBackground = ParkTextPrimaryDark,
    surface = ParkNavySurface,
    onSurface = ParkTextPrimaryDark,
    surfaceVariant = ParkNavySurfaceVariant,
    onSurfaceVariant = ParkTextSecondaryDark,
    outline = ParkNavyCardBorder,
    error = ParkRoseOccupied
)

private val LightColorScheme = lightColorScheme(
    primary = ParkBluePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = ParkEmeraldDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = ParkCyanAccent,
    background = ParkLightBg,
    onBackground = ParkTextPrimaryLight,
    surface = ParkLightSurface,
    onSurface = ParkTextPrimaryLight,
    surfaceVariant = ParkLightSurfaceVariant,
    onSurfaceVariant = ParkTextSecondaryLight,
    outline = ParkLightCardBorder,
    error = ParkRoseOccupied
)

@Composable
fun ParkBuddyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use our sleek brand colors by default
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) = ParkBuddyTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
