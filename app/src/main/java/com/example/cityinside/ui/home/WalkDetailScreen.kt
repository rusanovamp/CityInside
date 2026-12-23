package com.example.cityinside.ui.home

import androidx.compose.runtime.Composable
import com.example.cityinside.components.AppButton
import com.example.cityinside.components.ScreenPlaceholder

@Composable
fun WalkDetailScreen(
    walkId: Int,
    onStartWalk: () -> Unit,
    onBack: () -> Unit
) {
    ScreenPlaceholder(title = "Информация о прогулке") {
        AppButton("Начать прогулку", onStartWalk)
        AppButton("Назад", onBack)
    }
}