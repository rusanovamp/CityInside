package com.example.cityinside.ui.home

import androidx.compose.runtime.Composable
import com.example.cityinside.components.AppButton
import com.example.cityinside.components.ScreenPlaceholder

@Composable
fun HomeScreen(onWalkClick: (Int) -> Unit) {
    ScreenPlaceholder(title = "Главная") {
        AppButton(
            text = "Выбрать прогулку",
            onClick = { onWalkClick(1) }
        )
    }
}