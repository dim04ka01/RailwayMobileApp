package com.example.railwaymobileapp.ui.wagons

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.railwaymobileapp.data.model.transport.WagonDto
import com.example.railwaymobileapp.data.model.transport.WagonModelDto
import com.example.railwaymobileapp.data.remote.ApiResult
import com.example.railwaymobileapp.data.repository.WagonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class WagonSortOrder {
    BY_NUMBER_ASC,
    BY_NUMBER_DESC,
    BY_MODEL
}

data class WagonListUiState(
    val wagons: List<WagonDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedModelId: Int? = null,
    val sortOrder: WagonSortOrder = WagonSortOrder.BY_NUMBER_ASC
) {
    /** Уникальные модели из уже загруженного списка — для чипов фильтра */
    val availableModels: List<WagonModelDto> = wagons
        .mapNotNull { it.wagonModel }
        .distinctBy { it.id }
        .sortedBy { it.name }

    /** Отфильтрованный и отсортированный список, который рендерит UI */
    val filteredWagons: List<WagonDto> = wagons
        .asSequence()
        .filter { searchQuery.isBlank() || it.id.contains(searchQuery.trim(), ignoreCase = true) }
        .filter { selectedModelId == null || it.modelId == selectedModelId }
        .sortedWith(
            when (sortOrder) {
                WagonSortOrder.BY_NUMBER_ASC -> compareBy { it.id }
                WagonSortOrder.BY_NUMBER_DESC -> compareByDescending { it.id }
                WagonSortOrder.BY_MODEL -> compareBy { it.wagonModel?.name ?: "" }
            }
        )
        .toList()

    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank()
                || selectedModelId != null
                || sortOrder != WagonSortOrder.BY_NUMBER_ASC

    val isEmptyResult: Boolean
        get() = wagons.isNotEmpty() && filteredWagons.isEmpty()
}

@HiltViewModel
class WagonViewModel @Inject constructor(
    private val repository: WagonRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WagonListUiState())
    val uiState: StateFlow<WagonListUiState> = _uiState.asStateFlow()

    init { loadWagons() }

    fun loadWagons() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getWagons()) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, wagons = result.data) }
                is ApiResult.Error   -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onModelSelected(modelId: Int?) {
        _uiState.update { it.copy(selectedModelId = modelId) }
    }

    fun onSortOrderChange(order: WagonSortOrder) {
        _uiState.update { it.copy(sortOrder = order) }
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedModelId = null,
                sortOrder = WagonSortOrder.BY_NUMBER_ASC
            )
        }
    }
}