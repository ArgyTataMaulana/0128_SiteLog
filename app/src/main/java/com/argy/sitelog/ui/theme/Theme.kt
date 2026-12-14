package com.argy.sitelog.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SiteLogLightColorScheme = lightColorScheme(
    primary = SiteLogNavy,
    onPrimary = Color.White,
    primaryContainer = SiteLogInfoBg,
    onPrimaryContainer = SiteLogNavyDark,
    secondary = SiteLogOrange,
    onSecondary = Color.White,
    secondaryContainer = StatusPendingBg,
    onSecondaryContainer = StatusPendingText,
    tertiary = SiteLogNavyLight,
    onTertiary = Color.White,
    background = SiteLogBackground,
    onBackground = SiteLogTextPrimary,
    surface = SiteLogSurface,
    onSurface = SiteLogTextPrimary,
    surfaceVariant = SiteLogInfoBg,
    onSurfaceVariant = SiteLogTextSecondary,
    outline = SiteLogBorder,
    error = StatusRejectedText,
    onError = Color.White,
    errorContainer = StatusRejectedBg,
    onErrorContainer = StatusRejectedText
)

@Composable
fun SiteLogTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // Palet brand SiteLog dikunci agar konsisten dengan prototype SRS pada seluruh perangkat
    MaterialTheme(
        colorScheme = SiteLogLightColorScheme,
        typography = Typography,
        content = content
    )
}
