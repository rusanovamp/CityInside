package ru.pixels.gorodiznutri

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.pixels.gorodiznutri.ui.common.AppBottomBar
import ru.pixels.gorodiznutri.ui.common.PlaceholderScreen
import ru.pixels.gorodiznutri.ui.common.Tab
import ru.pixels.gorodiznutri.ui.details.DetailsScreen
import ru.pixels.gorodiznutri.ui.home.HomeScreen
import ru.pixels.gorodiznutri.ui.theme.GorodColors
import ru.pixels.gorodiznutri.ui.theme.GorodTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GorodTheme { GorodApp() }
        }
    }
}

@Composable
private fun GorodApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route

    // На экране прогулки подсвечена вкладка «Главная», как в макете.
    val selectedTab = when (route) {
        Tab.Add.route -> Tab.Add
        Tab.Profile.route -> Tab.Profile
        else -> Tab.Home
    }

    Scaffold(
        containerColor = GorodColors.Cream,
        bottomBar = {
            AppBottomBar(selected = selectedTab) { tab ->
                navController.navigate(tab.route) {
                    popUpTo(Tab.Home.route) { inclusive = false }
                    launchSingleTop = true
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Tab.Home.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Tab.Home.route) {
                HomeScreen(onWalkClick = { id -> navController.navigate("details/$id") })
            }
            composable(
                route = "details/{walkId}",
                arguments = listOf(navArgument("walkId") { type = NavType.StringType }),
            ) {
                DetailsScreen(onBack = { navController.popBackStack() })
            }
            composable(Tab.Add.route) { PlaceholderScreen("Добавить место") }
            composable(Tab.Profile.route) { PlaceholderScreen("Профиль") }
        }
    }
}
