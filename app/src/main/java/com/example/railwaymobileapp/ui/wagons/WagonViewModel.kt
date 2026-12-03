package com.example.railwaymobileapp.ui.wagons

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

data class WagonListUiState(
    val wagons: List<WagonDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class WagonViewModel @Inject constructor(
    private val repository: WagonRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WagonListUiState())
    val uiState: StateFlow<WagonListUiState> = _uiState.asStateFlow()

    init {
        loadWagons()
    }

    fun loadWagons() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getWagons()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, wagons = result.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }
}