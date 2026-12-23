package com.example.cityinside.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.cityinside.R
import com.example.cityinside.navigation.Routes

@Composable
fun AppBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {

        NavigationBarItem(
            selected = currentRoute == Routes.HOME,
            onClick = { onNavigate(Routes.HOME) },
            icon = {
                Icon(
                    painter = painterResource(
                        android.R.drawable.ic_menu_view
                    ),
                    contentDescription = null
                )
            },
            label = {
                Text(stringResource(R.string.nav_home))
            }
        )

        NavigationBarItem(
            selected = currentRoute == Routes.MY_PLACES,
            onClick = { onNavigate(Routes.MY_PLACES) },
            icon = {
                Icon(
                    painter = painterResource(
                        android.R.drawable.ic_menu_mapmode
                    ),
                    contentDescription = null
                )
            },
            label = {
                Text(stringResource(R.string.nav_my_places))
            }
        )

        NavigationBarItem(
            selected = currentRoute == Routes.PROFILE,
            onClick = { onNavigate(Routes.PROFILE) },
            icon = {
                Icon(
                    painter = painterResource(
                        android.R.drawable.ic_menu_myplaces
                    ),
                    contentDescription = null
                )
            },
            label = {
                Text(stringResource(R.string.nav_profile))
            }
        )
    }
}