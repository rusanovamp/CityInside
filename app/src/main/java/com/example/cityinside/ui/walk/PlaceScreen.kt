package com.example.cityinside.ui.walk

import androidx.compose.runtime.Composable
import com.example.cityinside.components.AppButton
import com.example.cityinside.components.ScreenPlaceholder

@Composable
fun PlaceScreen(
    walkId: Int,
    pointIndex: Int,
    onNextPoint: () -> Unit,
    onFinish: () -> Unit,
    onBack: () -> Unit
) {
    ScreenPlaceholder(title = "Информация о месте") {
        AppButton("Следующее место", onNextPoint)
        AppButton("Завершить прогулку", onFinish)
        AppButton("Назад", onBack)
    }
}