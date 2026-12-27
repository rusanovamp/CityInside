package ru.pixels.gorodiznutri.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.pixels.gorodiznutri.data.Walk
import ru.pixels.gorodiznutri.data.WalksRepository
import ru.pixels.gorodiznutri.ui.common.UiState

/** Данные прогулки хранятся во ViewModel, поэтому при повороте экрана повторной загрузки нет. */
class DetailsViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val walkId: String = checkNotNull(savedStateHandle["walkId"])

    private val _state = MutableStateFlow<UiState<Walk>>(UiState.Loading)
    val state: StateFlow<UiState<Walk>> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = try {
                UiState.Success(WalksRepository.getWalk(walkId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Не удалось загрузить прогулку")
            }
        }
    }
}
