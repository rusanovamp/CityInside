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