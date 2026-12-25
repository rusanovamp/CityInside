package com.example.cityinside.ui.walk

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cityinside.R
import com.example.cityinside.components.AppButton
import com.example.cityinside.components.EmptyScreen
import com.example.cityinside.components.ErrorScreen
import com.example.cityinside.components.LoadingScreen
import com.example.cityinside.data.CityRepository

@Composable
fun NavigationScreen(
    walkId: Int,
    pointIndex: Int,
    onArrived: () -> Unit,
    onBack: () -> Unit
) {

    val context = LocalContext.current.applicationContext

    val factory = remember(context, walkId, pointIndex) {
        viewModelFactory {
            initializer {
                WalkViewModel(
                    CityRepository.get(context),
                    walkId,
                    pointIndex
                )
            }
        }
    }

    val walkViewModel: WalkViewModel =
        viewModel(factory = factory)

    val state by walkViewModel.state.collectAsStateWithLifecycle()

    var paused by rememberSaveable(walkId, pointIndex) {
        mutableStateOf(false)
    }

    val isLandscape =
        LocalConfiguration.current.orientation ==
                Configuration.ORIENTATION_LANDSCAPE

    if (state.loading) {
        LoadingScreen()
        return
    }

    if (state.error) {
        ErrorScreen(
            onRetry = { walkViewModel.loadPlace() }
        )
        return
    }

    val place = state.place

    if (place == null) {
        EmptyScreen()
        return
    }

    val backDescription = stringResource(R.string.walk_back)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (isLandscape) {
                    Modifier.verticalScroll(
                        rememberScrollState()
                    )
                } else {
                    Modifier
                }
            )
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onBack,
                modifier = Modifier.semantics {
                    contentDescription = backDescription
                }
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "‹",
                        fontSize = 32.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = stringResource(
                    R.string.walk_title,
                    place.name
                ),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Text(
            text = stringResource(
                R.string.walk_point_number,
                pointIndex + 1,
                state.totalPoints
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        WalkImage(
            imageName = place.mapImage,
            contentDescription = stringResource(
                R.string.walk_map
            ),
            modifier = Modifier
                .then(
                    if (isLandscape) {
                        Modifier
                            .widthIn(max = 280.dp)
                            .fillMaxWidth()
                            .aspectRatio(0.72f)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    }
                )
                .clip(RoundedCornerShape(16.dp))
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline
            ),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                WalkImage(
                    imageName = place.image,
                    contentDescription = place.name,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = stringResource(
                            R.string.walk_next_point
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Text(
                        text = place.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        TextButton(
            onClick = {
                paused = !paused
            }
        ) {

            Text(
                text = stringResource(
                    if (paused) {
                        R.string.walk_resume
                    } else {
                        R.string.walk_pause
                    }
                )
            )
        }

        AppButton(
            text = stringResource(
                R.string.walk_arrived
            ),
            onClick = onArrived,
            modifier = Modifier.fillMaxWidth(),
            enabled = !paused
        )
    }
}