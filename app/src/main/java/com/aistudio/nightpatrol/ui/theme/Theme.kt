package com.aistudio.nightpatrol.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NightPatrolColorScheme =
    darkColorScheme(
        primary = BatGold,
        onPrimary = GothamMidnight,
        primaryContainer = GothamSurfaceVariant,
        onPrimaryContainer = BatGold,
        secondary = VigilanteCrimson,
        onSecondary = InkPrimary,
        secondaryContainer = Color(0xFF3B151D),
        onSecondaryContainer = InkPrimary,
        tertiary = NightwingBlue,
        background = GothamMidnight,
        onBackground = InkPrimary,
        surface = GothamSurface,
        onSurface = InkPrimary,
        surfaceVariant = GothamSurfaceVariant,
        onSurfaceVariant = InkSecondary,
        outline = GothamBorder,
        error = Color(0xFFFF5A5F),
        onError = GothamMidnight,
    )

/** The app is dark-only by design: a night-patrol theme with no light variant. */
@Composable
fun NightPatrolTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NightPatrolColorScheme,
        typography = NightPatrolTypography,
        content = content,
    )
}
