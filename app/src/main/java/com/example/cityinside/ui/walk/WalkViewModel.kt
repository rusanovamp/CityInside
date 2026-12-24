package com.example.cityinside.ui.walk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cityinside.data.CityRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WalkViewModel(
    private val repository: CityRepository,
    private val walkId: Int,
    private val pointIndex: Int
) : ViewModel() {

    private val _state = MutableStateFlow(WalkUiState())

    val state = _state.asStateFlow()

    init {
        loadPlace()
    }

    fun loadPlace() {

        viewModelScope.launch {

            _state.value = WalkUiState(loading = true)

            try {

                val places = repository.getWalkPlaces(walkId)
                val place = places.getOrNull(pointIndex)
                val rating = if (place != null) {
                    repository.getRating(place.id) ?: 0
                } else {
                    0
                }

                _state.value = WalkUiState(
                    place = place,
                    totalPoints = places.size,
                    loading = false,
                    rating = rating
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _state.value = WalkUiState(
                    loading = false,
                    error = true
                )
            }
        }
    }
    fun ratePlace(rating: Int) {

        val current = _state.value
        val place = current.place ?: return

        if (current.ratingSaving || rating !in 1..5) return

        _state.value = current.copy(
            rating = rating,
            ratingSaving = true,
            ratingError = false
        )

        viewModelScope.launch {
            try {

                repository.ratePlace(place.id, rating)

                _state.value = _state.value.copy(
                    ratingSaving = false
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    rating = current.rating,
                    ratingSaving = false,
                    ratingError = true
                )
            }
        }
    }
    fun completeWalk() {

        val current = _state.value

        if (
            current.finishing ||
            current.finished ||
            current.ratingSaving ||
            current.place == null ||
            pointIndex != current.totalPoints - 1
        ) return

        _state.value = current.copy(
            finishing = true,
            finishError = false
        )

        viewModelScope.launch {
            try {
                repository.completeWalk(walkId)

                _state.value = _state.value.copy(
                    finishing = false,
                    finished = true
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    finishing = false,
                    finishError = true
                )
            }
        }
    }
}