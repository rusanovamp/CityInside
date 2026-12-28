package com.example.cityinside.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
private val LightColorScheme = lightColorScheme(
    primary = CityGreen,
    onPrimary = CityWhite,
    secondary = CityLightGreen,
    onSecondary = CityText,
    background = CityBackground,
    onBackground = CityText,
    surface = CityWhite,
    onSurface = CityText,
    error = CityError,
    onError = CityWhite
)

@Composable
fun CityInsideTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}

object GorodColors {
    val Olive = androidx.compose.ui.graphics.Color(0xFF556B2F)
    val OliveSoft = androidx.compose.ui.graphics.Color(0xFFE8ECE0)
    val CardBg = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    val Outline = androidx.compose.ui.graphics.Color(0xFFE0E0E0)
    val TextPrimary = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
    val Muted = androidx.compose.ui.graphics.Color(0xFF757575)
}
