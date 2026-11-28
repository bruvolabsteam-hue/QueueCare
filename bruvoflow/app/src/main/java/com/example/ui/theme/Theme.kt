package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val BruvoDarkColorScheme = darkColorScheme(
    primary = BruvoPrimaryTeal,
    onPrimary = BruvoOnPrimary,
    primaryContainer = BruvoPrimaryContainer,
    onPrimaryContainer = BruvoOnPrimaryContainer,
    secondary = BruvoSecondaryCyan,
    onSecondary = BruvoVoidBg,
    secondaryContainer = BruvoSecondaryContainer,
    onSecondaryContainer = BruvoOnSecondaryContainer,
    tertiary = BruvoAmber,
    onTertiary = BruvoVoidBg,
    tertiaryContainer = BruvoAmberContainer,
    onTertiaryContainer = BruvoOnAmberContainer,
    background = BruvoVoidBg,
    onBackground = BruvoTextWhite,
    surface = BruvoCardSurface,
    onSurface = BruvoTextWhite,
    surfaceVariant = BruvoCardSurfaceElevated,
    onSurfaceVariant = BruvoTextMuted,
    outline = BruvoBorder,
    outlineVariant = BruvoBorder,
    error = BruvoErrorRed,
    onError = BruvoTextWhite,
    errorContainer = BruvoErrorContainer,
    onErrorContainer = BruvoOnErrorContainer,
    surfaceContainer = BruvoCardSurfaceElevated,
    surfaceContainerHigh = BruvoSurfaceContainerHigh
)

@Composable
fun BruvoFlowTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BruvoDarkColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    BruvoFlowTheme(content = content)
}
