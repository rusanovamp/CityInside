package ru.pixels.gorodiznutri.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.pixels.gorodiznutri.data.Walk
import ru.pixels.gorodiznutri.data.WalksRepository
import ru.pixels.gorodiznutri.ui.common.UiState

/**
 * Состояние переживает поворот экрана: данные лежат во ViewModel,
 * а строка поиска и выбранный интерес — в SavedStateHandle (переживают и убийство процесса).
 */
class HomeViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Walk>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Walk>>> = _state.asStateFlow()

    val query: StateFlow<String> = savedStateHandle.getStateFlow(KEY_QUERY, "")
    val interest: StateFlow<String?> = savedStateHandle.getStateFlow<String?>(KEY_INTEREST, null)

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = try {
                UiState.Success(WalksRepository.getWalks())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Не удалось загрузить прогулки")
            }
        }
    }

    fun onQueryChange(value: String) {
        savedStateHandle[KEY_QUERY] = value
    }

    fun onInterestClick(value: String) {
        savedStateHandle.set<String?>(KEY_INTEREST, if (interest.value == value) null else value)
    }

    fun resetFilters() {
        savedStateHandle[KEY_QUERY] = ""
        savedStateHandle.set<String?>(KEY_INTEREST, null)
    }

    fun toggleFavorite(id: String) {
        _favorites.update { if (id in it) it - id else it + id }
    }

    private companion object {
        const val KEY_QUERY = "query"
        const val KEY_INTEREST = "interest"
    }
}
