package com.malabi.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val MalabiColors = lightColorScheme(
    primary = MalabiGreen,
    onPrimary = Color.White,
    primaryContainer = MalabiGreenSoft,
    onPrimaryContainer = Color.White,
    secondary = MalabiLime,
    onSecondary = MalabiInk,
    secondaryContainer = MalabiLimeSoft,
    onSecondaryContainer = MalabiGreen,
    background = MalabiPaper,
    onBackground = MalabiInk,
    surface = MalabiCard,
    onSurface = MalabiInk,
    surfaceVariant = MalabiPaper,
    onSurfaceVariant = MalabiMuted,
    outline = MalabiLine,
    error = MalabiRed,
    onError = Color.White
)

@Composable
fun MalabiTheme(content: @Composable () -> Unit) {
    // التطبيق عربي بالكامل، فالاتجاه من اليمين للشمال
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = MalabiColors,
            typography = MalabiTypography,
            content = content
        )
    }
}
