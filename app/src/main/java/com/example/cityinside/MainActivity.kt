package com.example.cityinside

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.cityinside.navigation.AppNavigation
import com.example.cityinside.ui.theme.CityInsideTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            CityInsideTheme {
                AppNavigation()
            }
        }
    }
}