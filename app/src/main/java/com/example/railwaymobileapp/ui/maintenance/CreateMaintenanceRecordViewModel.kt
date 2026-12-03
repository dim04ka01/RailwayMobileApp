package com.example.railwaymobileapp.ui.maintenance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.railwaymobileapp.data.model.maintenance.CreateMaintenanceRecordRequest
import com.example.railwaymobileapp.data.model.maintenance.MaintenanceRequestDto
import com.example.railwaymobileapp.data.remote.ApiResult
import com.example.railwaymobileapp.data.repository.MaintenanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class CreateRecordUiState(
    val transportId: String = "",
    val date: String = "",
    val description: String = "",
    val selectedRequest: MaintenanceRequestDto? = null,
    val availableRequests: List<MaintenanceRequestDto> = emptyList(),
    val isSubmitting: Boolean = false,
    val isCreated: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CreateMaintenanceRecordViewModel @Inject constructor(
    private val repository: MaintenanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CreateRecordUiState(date = todayIso())
    )
    val uiState: StateFlow<CreateRecordUiState> = _uiState.asStateFlow()

    fun prefill(transportId: String?, requestId: Int?) {
        if (transportId == null) return
        _uiState.update { it.copy(transportId = transportId) }
        viewModelScope.launch {
            when (val result = repository.getActiveRequestsForTransport(transportId)) {
                is ApiResult.Success -> {
                    val preselected = result.data.find { it.id == requestId }
                    _uiState.update {
                        it.copy(
                            availableRequests = result.data,
                            selectedRequest = preselected
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun onTransportIdChange(id: String) {
        _uiState.update { it.copy(transportId = id) }
        viewModelScope.launch {
            when (val result = repository.getActiveRequestsForTransport(id)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(availableRequests = result.data, selectedRequest = null)
                }
                is ApiResult.Error -> _uiState.update { it.copy(availableRequests = emptyList()) }
            }
        }
    }

    fun onRequestSelected(request: MaintenanceRequestDto?) {
        _uiState.update { it.copy(selectedRequest = request) }
    }

    fun onDateChange(date: String) {
        _uiState.update { it.copy(date = date) }
    }

    fun onDescriptionChange(desc: String) {
        _uiState.update { it.copy(description = desc) }
    }

    fun submit() {
        val state = _uiState.value
        if (state.transportId.isBlank() || state.date.isBlank()) {
            _uiState.update { it.copy(error = "Заполните ТС и дату") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            val body = CreateMaintenanceRecordRequest(
                transportId = state.transportId,
                date = state.date,
                description = state.description.ifBlank { null },
                requestId = state.selectedRequest?.id
            )
            when (val result = repository.createRecord(body)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isSubmitting = false, isCreated = true)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    private fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
}