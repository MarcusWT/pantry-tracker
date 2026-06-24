package com.example.pantry.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = PantryGreen40,
    onPrimary = PantryNeutral99,
    primaryContainer = PantryGreen90,
    onPrimaryContainer = PantryGreen10,
    secondary = PantryAmber40,
    onSecondary = PantryNeutral99,
    secondaryContainer = PantryAmber90,
    onSecondaryContainer = PantryAmber10,
    tertiary = PantryClay40,
    onTertiary = PantryNeutral99,
    tertiaryContainer = PantryClay90,
    onTertiaryContainer = PantryAmber10,
    error = PantryRed40,
    onError = PantryNeutral99,
    errorContainer = PantryRed90,
    onErrorContainer = PantryRed10,
    background = PantryNeutral99,
    onBackground = PantryNeutral10,
    surface = PantryNeutral99,
    onSurface = PantryNeutral10,
    surfaceVariant = PantryNeutral95,
    onSurfaceVariant = PantryNeutral10,
)

private val DarkColorScheme = darkColorScheme(
    primary = PantryGreen80,
    onPrimary = PantryGreen20,
    primaryContainer = PantryGreen30,
    onPrimaryContainer = PantryGreen90,
    secondary = PantryAmber80,
    onSecondary = PantryAmber20,
    secondaryContainer = PantryAmber30,
    onSecondaryContainer = PantryAmber90,
    tertiary = PantryClay80,
    onTertiary = PantryAmber10,
    tertiaryContainer = PantryAmber20,
    onTertiaryContainer = PantryClay90,
    error = PantryRed80,
    onError = PantryRed10,
    errorContainer = PantryRed40,
    onErrorContainer = PantryRed90,
    background = PantryNeutral10,
    onBackground = PantryNeutral90,
    surface = PantryNeutral10,
    onSurface = PantryNeutral90,
)

@Composable
fun PantryTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true, // Use Material You on Android 12+
    content: @Composable () -> Unit,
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
        typography = PantryTypography,
        content = content,
    )
}
