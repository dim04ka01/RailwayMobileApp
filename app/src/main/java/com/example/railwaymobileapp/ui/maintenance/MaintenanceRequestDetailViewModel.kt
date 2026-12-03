package com.example.railwaymobileapp.ui.maintenance

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.railwaymobileapp.data.model.maintenance.AttachmentDto
import com.example.railwaymobileapp.data.model.maintenance.MaintenanceRequestDto
import com.example.railwaymobileapp.data.remote.ApiResult
import com.example.railwaymobileapp.data.repository.MaintenanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MaintenanceRequestDetailUiState(
    val request: MaintenanceRequestDto? = null,
    val attachments: List<AttachmentDto> = emptyList(), // <--- ТЕ САМЫЕ ПОЛЯ
    val isLoadingAttachments: Boolean = false,         // <--- КОТОРЫХ НЕ ХВАТАЕТ
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class MaintenanceRequestDetailViewModel @Inject constructor(
    private val repository: MaintenanceRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val requestId: Int = savedStateHandle["requestId"] ?: -1

    private val _uiState = MutableStateFlow(MaintenanceRequestDetailUiState())
    val uiState: StateFlow<MaintenanceRequestDetailUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getRequest(requestId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, request = result.data) }
                    loadAttachments() // <--- Запускаем загрузку фото
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    private fun loadAttachments() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAttachments = true) }
            val result = repository.getRequestAttachments(requestId)
            _uiState.update {
                it.copy(
                    isLoadingAttachments = false,
                    attachments = (result as? ApiResult.Success)?.data.orEmpty()
                )
            }
        }
    }
}