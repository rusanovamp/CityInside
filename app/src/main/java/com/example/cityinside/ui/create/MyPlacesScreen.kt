package com.example.cityinside.ui.create

import androidx.compose.runtime.Composable
import com.example.cityinside.components.AppButton
import com.example.cityinside.components.ScreenPlaceholder

@Composable
fun MyPlacesScreen(onCreateRoute: () -> Unit) {
    ScreenPlaceholder(title = "Мои места") {
        AppButton("Создать маршрут", onCreateRoute)
    }
}