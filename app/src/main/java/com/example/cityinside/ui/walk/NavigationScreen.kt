package com.example.cityinside.ui.walk

import androidx.compose.runtime.Composable
import com.example.cityinside.components.AppButton
import com.example.cityinside.components.ScreenPlaceholder

@Composable
fun NavigationScreen(
    walkId: Int,
    pointIndex: Int,
    onArrived: () -> Unit,
    onBack: () -> Unit
) {
    ScreenPlaceholder(title = "Навигация") {
        AppButton("Я на месте", onArrived)
        AppButton("Назад", onBack)
    }
}