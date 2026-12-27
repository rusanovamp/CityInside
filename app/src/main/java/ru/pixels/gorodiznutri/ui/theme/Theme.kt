package ru.pixels.gorodiznutri.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object GorodColors {
    val Cream = Color(0xFFF3F1E6)
    val CardBg = Color(0xFFFBFAF5)
    val Outline = Color(0xFFE1DECB)
    val Olive = Color(0xFF4F6238)
    val OliveSoft = Color(0xFFE3EAD4)
    val TextPrimary = Color(0xFF262F20)
    val Muted = Color(0xFF7C8074)
}

@Composable
fun GorodTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = GorodColors.Olive,
            onPrimary = Color.White,
            background = GorodColors.Cream,
            surface = GorodColors.Cream,
            onBackground = GorodColors.TextPrimary,
            onSurface = GorodColors.TextPrimary,
            secondaryContainer = GorodColors.OliveSoft,
            onSecondaryContainer = GorodColors.Olive,
        ),
        content = content,
    )
}
