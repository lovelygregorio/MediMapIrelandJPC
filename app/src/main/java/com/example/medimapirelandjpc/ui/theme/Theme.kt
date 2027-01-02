package com.example.medimapirelandjpc.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

// MediMap Ireland dark theme
private val DarkColorScheme = darkColorScheme(
    primary = Teal80,
    secondary = TealGrey80,
    tertiary = Green80,
    background = Color(0xFF101614),
    surface = Color(0xFF101614),
    surfaceVariant = Color(0xFF212D2A),
    surfaceContainer = Color(0xFF212D2A),
    surfaceContainerHighest = Color(0xFF293B36),
    onPrimary = Color(0xFF00382F),
    onSecondary = Color(0xFF00382F),
    onTertiary = Color(0xFF00382F),
    onBackground = Color(0xFFEEF6F4),
    onSurface = Color(0xFFEEF6F4),
    onSurfaceVariant = Color(0xFFB2DFDB)
)

// MediMap Ireland light theme
private val LightColorScheme = lightColorScheme(
    primary = Teal40,
    secondary = TealGrey40,
    tertiary = Green40,
    background = Color.White,
    surface = Color.White,
    surfaceVariant = Color(0xFFEDF5F2),
    surfaceContainer = Color(0xFFEDF5F2),
    surfaceContainerHighest = Color(0xFFEDF5F2),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF17211E),
    onSurface = Color(0xFF17211E),
    onSurfaceVariant = Color(0xFF455A64)
)


@Composable
fun MediMapIrelandJPCTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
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