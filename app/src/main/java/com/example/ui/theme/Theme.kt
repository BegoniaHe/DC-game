package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val NightPatrolColorScheme = darkColorScheme(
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
    onError = GothamMidnight
)

val NightPatrolTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        letterSpacing = 2.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        letterSpacing = 1.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp
    )
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NightPatrolColorScheme,
        typography = NightPatrolTypography,
        content = content
    )
}
