package com.example.cityinside.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cityinside.components.UiState
import com.example.cityinside.data.Walk
import com.example.cityinside.data.WalksRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailsViewModel : ViewModel() {

    private val _state = MutableStateFlow<UiState<Walk>>(UiState.Loading)
    val state: StateFlow<UiState<Walk>> = _state.asStateFlow()

    fun load(walkIndex: Int) {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = try {
                val walks = WalksRepository.getWalks()
                val walk = walks.getOrNull(walkIndex) ?: walks.first()
                UiState.Success(walk)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Не удалось загрузить прогулку")
            }
        }
    }
}
