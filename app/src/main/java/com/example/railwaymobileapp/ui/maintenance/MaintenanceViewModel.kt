package com.example.railwaymobileapp.ui.maintenance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.railwaymobileapp.data.model.maintenance.*
import com.example.railwaymobileapp.data.remote.ApiResult
import com.example.railwaymobileapp.data.repository.MaintenanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MaintenanceUiState(
    // Заявки
    val requests: List<MaintenanceRequestDto> = emptyList(),
    val requestStatusFilter: String? = null, // null = все
    // История
    val records: List<MaintenanceRecordDto> = emptyList(),
    val recordTransportFilter: String? = null, // null = все
    // Общее
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val filteredRequests: List<MaintenanceRequestDto> = requests
        .filter { requestStatusFilter == null || it.status == requestStatusFilter }
    val filteredRecords: List<MaintenanceRecordDto> = records
        .filter { recordTransportFilter == null || it.transportId == recordTransportFilter }
    val availableRequestStatuses: List<String> = requests.map { it.status }.distinct()
    val availableRecordTransports: List<String> = records.map { it.transportId }.distinct()
}

@HiltViewModel
class MaintenanceViewModel @Inject constructor(
    private val repository: MaintenanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MaintenanceUiState())
    val uiState: StateFlow<MaintenanceUiState> = _uiState.asStateFlow()

    /**
     * Кэш вложений по ключу (entityType, entityId).
     * Защищает от повторных сетевых запросов при рекомпозиции / скролле списка.
     * Сбрасывается в loadAll(), чтобы после обновления экрана данные подтягивались заново.
     */
    private val attachmentsCache = mutableMapOf<Pair<String, Int>, List<AttachmentDto>>()

    fun loadAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            attachmentsCache.clear()

            val requestsResult = repository.getRequests()
            val recordsResult = repository.getRecords()

            val requests = (requestsResult as? ApiResult.Success)?.data ?: emptyList()
            val records  = (recordsResult as? ApiResult.Success)?.data ?: emptyList()
            val error = (requestsResult as? ApiResult.Error)?.message
                ?: (recordsResult as? ApiResult.Error)?.message

            _uiState.update {
                it.copy(
                    isLoading = false,
                    requests = requests,
                    records = records,
                    error = error
                )
            }
        }
    }

    fun onRequestStatusFilterChange(status: String?) {
        _uiState.update { it.copy(requestStatusFilter = status) }
    }

    fun onRecordTransportFilterChange(transportId: String?) {
        _uiState.update { it.copy(recordTransportFilter = transportId) }
    }

    /**
     * Загружает вложения для сущности с кэшированием.
     * Вызывается из AttachmentThumbnails через produceState.
     *
     * entityType: "MaintenanceRequest" | "MaintenanceRecord"
     */
    suspend fun loadAttachments(entityType: String, entityId: Int): List<AttachmentDto> {
        val key = entityType to entityId
        attachmentsCache[key]?.let { return it }

        val result = when (entityType) {
            "MaintenanceRequest" -> repository.getRequestAttachments(entityId)
            "MaintenanceRecord"  -> repository.getRecordAttachments(entityId)
            else -> return emptyList()
        }

        return if (result is ApiResult.Success) {
            attachmentsCache[key] = result.data
            result.data
        } else {
            emptyList()
        }
    }

    /** Сброс кэша вложений — вызывать после создания новой записи. */
    fun invalidateAttachmentCache() {
        attachmentsCache.clear()
    }
}