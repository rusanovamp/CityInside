package com.example.cityinside.ui.profile

import androidx.compose.runtime.Composable
import com.example.cityinside.components.AppButton
import com.example.cityinside.components.ScreenPlaceholder

@Composable
fun ProfileScreen(
    onHistoryClick: () -> Unit,
    onMyPlacesClick: () -> Unit
) {
    ScreenPlaceholder(title = "Профиль") {
        AppButton("История прогулок", onHistoryClick)
        AppButton("Мои места", onMyPlacesClick)
    }
}