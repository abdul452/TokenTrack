package com.abdul.tokentrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TokenTrackLightColors = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    secondary = SecondaryBlue,
    onSecondary = Color.White,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SoftBlue,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed
)

@Composable
fun TokenTrackTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TokenTrackLightColors,
        typography = MaterialTheme.typography,
        content = content
    )
}
