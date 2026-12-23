package com.example.cityinside.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cityinside.ui.home.*
import com.example.cityinside.ui.walk.*
import com.example.cityinside.ui.profile.*
import com.example.cityinside.ui.create.*
import androidx.compose.runtime.getValue
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.cityinside.components.AppBottomBar

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val bottomBarRoutes = listOf(
        Routes.HOME,
        Routes.MY_PLACES,
        Routes.PROFILE
    )

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                AppBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        if (currentRoute != route) {
                            navController.navigate(route) {
                                popUpTo(Routes.HOME) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(Routes.HOME) {
                HomeScreen(
                    onWalkClick = { walkId ->
                        navController.navigate(
                            Routes.walkDetail(walkId)
                        )
                    }
                )
            }

            composable(
                route = Routes.WALK_DETAIL,
                arguments = listOf(
                    navArgument("walkId") {
                        type = NavType.IntType
                    }
                )
            ) { entry ->

                val walkId = requireNotNull(entry.arguments)
                    .getInt("walkId")

                WalkDetailScreen(
                    walkId = walkId,
                    onStartWalk = {
                        navController.navigate(
                            Routes.navigation(walkId, 0)
                        )
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.NAVIGATION,
                arguments = listOf(
                    navArgument("walkId") {
                        type = NavType.IntType
                    },
                    navArgument("pointIndex") {
                        type = NavType.IntType
                    }
                )
            ) { entry ->

                val arguments = requireNotNull(entry.arguments)
                val walkId = arguments.getInt("walkId")
                val pointIndex = arguments.getInt("pointIndex")

                NavigationScreen(
                    walkId = walkId,
                    pointIndex = pointIndex,
                    onArrived = {
                        navController.navigate(
                            Routes.place(walkId, pointIndex)
                        )
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.PLACE,
                arguments = listOf(
                    navArgument("walkId") {
                        type = NavType.IntType
                    },
                    navArgument("pointIndex") {
                        type = NavType.IntType
                    }
                )
            ) { entry ->

                val arguments = requireNotNull(entry.arguments)
                val walkId = arguments.getInt("walkId")
                val pointIndex = arguments.getInt("pointIndex")

                PlaceScreen(
                    walkId = walkId,
                    pointIndex = pointIndex,
                    onNextPoint = {
                        if (pointIndex < 2) {
                            navController.navigate(
                                Routes.navigation(
                                    walkId,
                                    pointIndex + 1
                                )
                            ) {
                                popUpTo(
                                    Routes.navigation(walkId, pointIndex)
                                ) {
                                    inclusive = true
                                }
                            }
                        }
                    },
                    onFinish = {
                        navController.navigate(Routes.HISTORY) {
                            popUpTo(Routes.HOME)
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    onHistoryClick = {
                        navController.navigate(Routes.HISTORY)
                    },
                    onMyPlacesClick = {
                        navController.navigate(Routes.MY_PLACES)
                    }
                )
            }

            composable(Routes.HISTORY) {
                HistoryScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            // Мои места
            composable(Routes.MY_PLACES) {
                MyPlacesScreen(
                    onCreateRoute = {
                        navController.navigate(Routes.CREATE_ROUTE)
                    }
                )
            }

            composable(Routes.CREATE_ROUTE) {
                CreateRouteScreen(
                    onSave = {
                        navController.popBackStack()
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}