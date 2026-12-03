package com.example.railwaymobileapp.ui.wagons

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.railwaymobileapp.data.model.transport.WagonDto
import com.example.railwaymobileapp.data.remote.ApiResult
import com.example.railwaymobileapp.data.repository.WagonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WagonDetailUiState(
    val wagon: WagonDto? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class WagonDetailViewModel @Inject constructor(
    private val repository: WagonRepository,
    savedStateHandle: SavedStateHandle // Получаем ID из навигации
) : ViewModel() {

    private val wagonId: String = savedStateHandle["wagonId"] ?: ""

    private val _uiState = MutableStateFlow(WagonDetailUiState())
    val uiState: StateFlow<WagonDetailUiState> = _uiState.asStateFlow()

    init {
        loadWagon()
    }

    fun loadWagon() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            // Вам нужно будет добавить метод getWagon(id) в WagonRepository
            // (он должен вызывать wagonApi.getWagon(id))
            val result = repository.getWagonById(wagonId)
            when (result) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, wagon = result.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }
}