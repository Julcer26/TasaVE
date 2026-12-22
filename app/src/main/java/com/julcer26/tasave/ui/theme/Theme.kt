package com.julcer26.tasave.ui.theme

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

private val DarkColorScheme =
    darkColorScheme(
        primary = EmeraldPrimaryDark,
        onPrimary = Color(0xFF041C14),
        primaryContainer = EmeraldContainerDark,
        onPrimaryContainer = Color(0xFFA7F3D0),
        secondary = EmeraldSecondaryDark,
        onSecondary = Color(0xFF041C14),
        secondaryContainer = Color(0xFF12332A),
        onSecondaryContainer = EmeraldPrimaryDark,
        tertiary = AmberAccentDark,
        onTertiary = Color(0xFF1C1004),
        background = Color(0xFF090B0E),
        onBackground = Color(0xFFF8FAFC),
        surface = Color(0xFF11151C),
        onSurface = Color(0xFFF8FAFC),
        surfaceVariant = Color(0xFF161B24),
        onSurfaceVariant = Color(0xFF94A3B8),
        outline = Color(0xFF262E3D),
    )

// Warm Daylight 2.0 (WCAG AA/AAA verified for bright outdoor sunlight)
private val LightColorScheme =
    lightColorScheme(
        primary = Color(0xFF047857),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD1FAE5),
        onPrimaryContainer = Color(0xFF064E3B),
        secondary = Color(0xFF059669),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE3EDE8),
        onSecondaryContainer = Color(0xFF065F46),
        tertiary = Color(0xFFB45309),
        onTertiary = Color.White,
        background = Color(0xFFF3F5F4),
        onBackground = Color(0xFF0B1220),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF0B1220),
        surfaceVariant = Color(0xFFF8FAFC),
        onSurfaceVariant = Color(0xFF475569),
        outline = Color(0xFFCBD5E1),
    )

@Composable
fun TasaVeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
