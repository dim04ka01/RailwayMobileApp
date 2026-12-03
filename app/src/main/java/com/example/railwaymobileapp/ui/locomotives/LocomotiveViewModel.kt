package com.example.railwaymobileapp.ui.locomotives

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.railwaymobileapp.data.model.transport.LocomotiveDto
import com.example.railwaymobileapp.data.model.transport.LocomotiveModelDto
import com.example.railwaymobileapp.data.remote.ApiResult
import com.example.railwaymobileapp.data.repository.LocomotiveRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LocomotiveSortOrder {
    BY_NUMBER_ASC,
    BY_NUMBER_DESC,
    BY_MODEL
}

data class LocomotiveListUiState(
    val locomotives: List<LocomotiveDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedModelId: Int? = null,
    val sortOrder: LocomotiveSortOrder = LocomotiveSortOrder.BY_NUMBER_ASC
) {
    val availableModels: List<LocomotiveModelDto> = locomotives
        .mapNotNull { it.locomotiveModel }
        .distinctBy { it.id }
        .sortedBy { it.name }

    val filteredLocomotives: List<LocomotiveDto> = locomotives
        .asSequence()
        .filter { searchQuery.isBlank() || it.id.contains(searchQuery.trim(), ignoreCase = true) }
        .filter { selectedModelId == null || it.modelId == selectedModelId }
        .sortedWith(
            when (sortOrder) {
                LocomotiveSortOrder.BY_NUMBER_ASC -> compareBy { it.id }
                LocomotiveSortOrder.BY_NUMBER_DESC -> compareByDescending { it.id }
                LocomotiveSortOrder.BY_MODEL -> compareBy { it.locomotiveModel?.name ?: "" }
            }
        )
        .toList()

    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank()
                || selectedModelId != null
                || sortOrder != LocomotiveSortOrder.BY_NUMBER_ASC

    val isEmptyResult: Boolean
        get() = locomotives.isNotEmpty() && filteredLocomotives.isEmpty()
}

@HiltViewModel
class LocomotiveViewModel @Inject constructor(
    private val repository: LocomotiveRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocomotiveListUiState())
    val uiState: StateFlow<LocomotiveListUiState> = _uiState.asStateFlow()

    init { loadLocomotives() }

    fun loadLocomotives() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getLocomotives()) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, locomotives = result.data) }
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

    fun onSortOrderChange(order: LocomotiveSortOrder) {
        _uiState.update { it.copy(sortOrder = order) }
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedModelId = null,
                sortOrder = LocomotiveSortOrder.BY_NUMBER_ASC
            )
        }
    }
}