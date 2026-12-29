package com.example.cityinside.ui.profile

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cityinside.R
import com.example.cityinside.data.CityRepository
import com.example.cityinside.data.model.Walk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HistoryUiState {
    object Loading : HistoryUiState
    object Error : HistoryUiState
    object Empty : HistoryUiState
    data class Success(val walks: List<Walk>) : HistoryUiState
}

class HistoryViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<HistoryUiState>(HistoryUiState.Loading)
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    fun loadHistory(context: Context) {
        viewModelScope.launch {
            _uiState.value = HistoryUiState.Loading
            try {
                val walks = CityRepository.get(context).getHistory()
                _uiState.value = if (walks.isEmpty()) {
                    HistoryUiState.Empty
                } else {
                    HistoryUiState.Success(walks)
                }
            } catch (e: Exception) {
                _uiState.value = HistoryUiState.Error
            }
        }
    }
}

@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onWalkClick: (Int) -> Unit = {},
    viewModel: HistoryViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (state is HistoryUiState.Loading) {
            viewModel.loadHistory(context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.history_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        when (val currentState = state) {
            is HistoryUiState.Loading -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is HistoryUiState.Error -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.error_loading),
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.loadHistory(context) }) {
                            Text(stringResource(R.string.btn_retry))
                        }
                    }
                }
            }
            is HistoryUiState.Empty -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(text = stringResource(R.string.history_empty))
                }
            }
            is HistoryUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(currentState.walks) { walk ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onWalkClick(walk.id) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(text = walk.title, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(
                                        R.string.history_walk_info,
                                        walk.duration,
                                        walk.distance
                                    ),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_back))
        }
    }
}
