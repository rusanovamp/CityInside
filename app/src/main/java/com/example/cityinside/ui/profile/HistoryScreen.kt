package com.example.cityinside.ui.profile

import androidx.compose.runtime.Composable
import com.example.cityinside.components.AppButton
import com.example.cityinside.components.ScreenPlaceholder

@Composable
fun HistoryScreen(onBack: () -> Unit) {
    ScreenPlaceholder(title = "История прогулок") {
        AppButton("Назад", onBack)
    }
}