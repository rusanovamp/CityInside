package com.example.cityinside.ui.walk

import com.example.cityinside.data.model.Place

data class WalkUiState(
    val place: Place? = null,
    val totalPoints: Int = 0,
    val loading: Boolean = true,
    val error: Boolean = false,
    val rating: Int = 0,
    val ratingSaving: Boolean = false,
    val ratingError: Boolean = false,
    val finishing: Boolean = false,
    val finished: Boolean = false,
    val finishError: Boolean = false
)