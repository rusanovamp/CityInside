package com.example.cityinside.ui.walk

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.cityinside.components.LoadingScreen
import com.example.cityinside.components.ErrorScreen
import com.example.cityinside.components.EmptyScreen
import com.example.cityinside.data.CityRepository
import android.content.Context
@Composable
fun PlaceScreen(
    walkId: Int,
    pointIndex: Int,
    onNextPoint: () -> Unit,
    onFinish: () -> Unit,
    onBack: () -> Unit
) {

    val context = LocalContext.current.applicationContext
    val preferences = remember(context) {
        context.getSharedPreferences(
            "walk_reports",
            Context.MODE_PRIVATE
        )
    }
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

    val walkViewModel: WalkViewModel = viewModel(
        factory = factory
    )

    val state by walkViewModel.state.collectAsStateWithLifecycle()

    var showReport by rememberSaveable(walkId, pointIndex) {
        mutableStateOf(false)
    }

    var reportText by rememberSaveable(walkId, pointIndex) {
        mutableStateOf("")
    }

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

    val rating = state.rating
    val isLastPoint = pointIndex == state.totalPoints - 1
    val backDescription = stringResource(R.string.walk_back)

    LaunchedEffect(state.finished) {
        if (state.finished) {
            onFinish()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                enabled = !state.finishing,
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
                        modifier = Modifier.offset(y = (-2).dp),
                        fontSize = 32.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = stringResource(R.string.walk_about_place),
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
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            WalkImage(
                imageName = place.image,
                contentDescription = place.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2.1f)
                    .clip(RoundedCornerShape(16.dp))
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline
                ),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Text(
                        text = place.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = place.description,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = stringResource(R.string.walk_free_entry),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline
                ),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = stringResource(R.string.walk_rate_place),
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Row(
                        horizontalArrangement = Arrangement.Center
                    ) {

                        for (star in 1..5) {

                            val description = stringResource(
                                R.string.walk_star_description,
                                star
                            )

                            IconButton(
                                onClick = {
                                    walkViewModel.ratePlace(star)
                                },
                                enabled = !state.ratingSaving &&
                                        !state.finishing,
                                modifier = Modifier.semantics {
                                    contentDescription = description
                                }
                            ) {
                                Text(
                                    text = if (star <= rating) "★" else "☆",
                                    fontSize = 30.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    Text(
                        text = if (rating == 0) {
                            stringResource(R.string.walk_choose_rating)
                        } else {
                            stringResource(
                                R.string.walk_selected_rating,
                                rating
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (state.ratingError) {
                        Text(
                            text = stringResource(R.string.walk_rating_error),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            TextButton(
                onClick = {
                    reportText = preferences.getString(
                        "place_${place.id}",
                        ""
                    ) ?: ""

                    showReport = true
                },
                enabled = !state.finishing,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    stringResource(R.string.walk_report_problem)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (state.finishError) {
            Text(
                text = stringResource(R.string.walk_finish_error),
                color = MaterialTheme.colorScheme.error
            )
        }

        AppButton(
            text = stringResource(
                when {
                    state.finishing -> R.string.walk_finishing
                    isLastPoint -> R.string.walk_finish
                    else -> R.string.walk_continue
                }
            ),
            onClick = {
                if (isLastPoint) {
                    walkViewModel.completeWalk()
                } else {
                    onNextPoint()
                }
            },
            enabled = !state.ratingSaving &&
                    !state.finishing &&
                    !state.finished,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (showReport) {
        AlertDialog(
            onDismissRequest = {
                showReport = false
            },
            title = {
                Text(
                    stringResource(R.string.walk_report_problem)
                )
            },
            text = {
                OutlinedTextField(
                    value = reportText,
                    onValueChange = {
                        reportText = it
                    },
                    label = {
                        Text(
                            stringResource(
                                R.string.walk_problem_description
                            )
                        )
                    },
                    minLines = 3
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        preferences.edit()
                            .putString(
                                "place_${place.id}",
                                reportText.trim()
                            )
                            .apply()

                        showReport = false
                    },
                    enabled = reportText.isNotBlank()
                ) {
                    Text(
                        stringResource(R.string.walk_dialog_done)
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showReport = false
                    }
                ) {
                    Text(
                        stringResource(R.string.walk_dialog_cancel)
                    )
                }
            }
        )
    }
}