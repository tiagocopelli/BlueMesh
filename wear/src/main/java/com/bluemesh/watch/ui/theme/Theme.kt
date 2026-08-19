package com.bluemesh.watch.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme

val BitchatWearColorScheme = ColorScheme(
    primary = Color(0xFF0A84FF),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF003366),
    onPrimaryContainer = Color(0xFFC2E0FF),
    secondary = Color(0xFF5E5CE6),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF1C1C45),
    onSecondaryContainer = Color(0xFFD6D6FF),
    tertiary = Color(0xFFFF9F0A),
    onTertiary = Color.Black,
    background = Color(0xFF000000),
    onBackground = Color(0xFFF5F5F5),
    surfaceContainer = Color(0xFF0A0C10),
    surfaceContainerLow = Color(0xFF0B0B0B),
    surfaceContainerHigh = Color(0xFF14171F),
    onSurface = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFF9EA4B0),
    outline = Color(0xFF282C35),
    outlineVariant = Color(0xFF1C1F26),
    error = Color(0xFFFF453A),
    onError = Color.Black,
)

@Composable
fun BitchatWearTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalBitchatPalette provides DarkBitchatPalette) {
        MaterialTheme(
            colorScheme = BitchatWearColorScheme,
            typography = BitchatWearTypography,
            content = content
        )
    }
}
