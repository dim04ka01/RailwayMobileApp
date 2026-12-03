package com.example.railwaymobileapp.ui.locomotives

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.railwaymobileapp.data.model.transport.LocomotiveDto
import com.example.railwaymobileapp.data.remote.ApiResult
import com.example.railwaymobileapp.data.repository.LocomotiveRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LocomotiveDetailUiState(
    val locomotive: LocomotiveDto? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class LocomotiveDetailViewModel @Inject constructor(
    private val repository: LocomotiveRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val locomotiveId: String = savedStateHandle["locomotiveId"] ?: ""

    private val _uiState = MutableStateFlow(LocomotiveDetailUiState())
    val uiState: StateFlow<LocomotiveDetailUiState> = _uiState.asStateFlow()

    init {
        loadLocomotive()
    }

    fun loadLocomotive() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = repository.getLocomotiveById(locomotiveId)
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, locomotive = result.data) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }
}