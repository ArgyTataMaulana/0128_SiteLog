package com.argy.sitelog.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.argy.sitelog.R

@Composable
fun SiteLogTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val siteLogColorScheme = lightColorScheme(
        primary = colorResource(R.color.sitelog_navy),
        onPrimary = colorResource(R.color.white),
        primaryContainer = colorResource(R.color.sitelog_info_bg),
        onPrimaryContainer = colorResource(R.color.sitelog_navy_dark),
        secondary = colorResource(R.color.sitelog_orange),
        onSecondary = colorResource(R.color.white),
        secondaryContainer = colorResource(R.color.status_pending_bg),
        onSecondaryContainer = colorResource(R.color.status_pending_text),
        tertiary = colorResource(R.color.sitelog_navy_light),
        onTertiary = colorResource(R.color.white),
        background = colorResource(R.color.sitelog_background),
        onBackground = colorResource(R.color.sitelog_text_primary),
        surface = colorResource(R.color.sitelog_surface),
        onSurface = colorResource(R.color.sitelog_text_primary),
        surfaceVariant = colorResource(R.color.sitelog_info_bg),
        onSurfaceVariant = colorResource(R.color.sitelog_text_secondary),
        outline = colorResource(R.color.sitelog_border),
        error = colorResource(R.color.status_rejected_text),
        onError = colorResource(R.color.white),
        errorContainer = colorResource(R.color.status_rejected_bg),
        onErrorContainer = colorResource(R.color.status_rejected_text)
    )

    MaterialTheme(
        colorScheme = siteLogColorScheme,
        typography = Typography,
        content = content
    )
}
