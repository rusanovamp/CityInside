package com.example.cityinside.ui.create

import androidx.compose.runtime.Composable
import com.example.cityinside.components.AppButton
import com.example.cityinside.components.ScreenPlaceholder

@Composable
fun CreateRouteScreen(
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    ScreenPlaceholder(title = "Создание маршрута") {
        AppButton("Сохранить маршрут", onSave)
        AppButton("Назад", onBack)
    }
}