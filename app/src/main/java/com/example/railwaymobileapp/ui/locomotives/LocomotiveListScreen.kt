package com.example.railwaymobileapp.ui.locomotives

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.railwaymobileapp.data.model.transport.LocomotiveDto
import com.example.railwaymobileapp.data.model.transport.LocomotiveModelDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocomotiveListScreen(
    onBack: () -> Unit,
    onLocomotiveClick: (String) -> Unit,
    viewModel: LocomotiveViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Локомотивы") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            LocomotiveSearchAndFilterBar(
                searchQuery = uiState.searchQuery,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                availableModels = uiState.availableModels,
                selectedModelId = uiState.selectedModelId,
                onModelSelected = viewModel::onModelSelected,
                sortOrder = uiState.sortOrder,
                onSortOrderChange = viewModel::onSortOrderChange,
                hasActiveFilters = uiState.hasActiveFilters,
                onClearFilters = viewModel::clearFilters
            )

            Box(Modifier.fillMaxSize()) {
                when {
                    uiState.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    uiState.error != null -> Column(
                        Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(uiState.error!!, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = viewModel::loadLocomotives) { Text("Повторить") }
                    }
                    uiState.locomotives.isEmpty() -> Text(
                        "Локомотивы не найдены",
                        Modifier.align(Alignment.Center)
                    )
                    uiState.isEmptyResult -> Column(
                        Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("По вашему запросу ничего не найдено")
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(onClick = viewModel::clearFilters) { Text("Сбросить фильтры") }
                    }
                    else -> LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.filteredLocomotives, key = { it.id }) { loco ->
                            LocomotiveCard(loco, onClick = { onLocomotiveClick(loco.id) })
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LocomotiveSearchAndFilterBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    availableModels: List<LocomotiveModelDto>,
    selectedModelId: Int?,
    onModelSelected: (Int?) -> Unit,
    sortOrder: LocomotiveSortOrder,
    onSortOrderChange: (LocomotiveSortOrder) -> Unit,
    hasActiveFilters: Boolean,
    onClearFilters: () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Поиск по номеру локомотива") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Очистить")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        if (availableModels.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedModelId == null,
                        onClick = { onModelSelected(null) },
                        label = { Text("Все модели") }
                    )
                }
                items(availableModels, key = { it.id }) { model ->
                    FilterChip(
                        selected = selectedModelId == model.id,
                        onClick = { onModelSelected(model.id) },
                        label = { Text(model.name) }
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Сортировка:", style = MaterialTheme.typography.labelMedium)
            FilterChip(
                selected = sortOrder == LocomotiveSortOrder.BY_NUMBER_ASC,
                onClick = { onSortOrderChange(LocomotiveSortOrder.BY_NUMBER_ASC) },
                label = { Text("№ ↑") }
            )
            FilterChip(
                selected = sortOrder == LocomotiveSortOrder.BY_NUMBER_DESC,
                onClick = { onSortOrderChange(LocomotiveSortOrder.BY_NUMBER_DESC) },
                label = { Text("№ ↓") }
            )
            FilterChip(
                selected = sortOrder == LocomotiveSortOrder.BY_MODEL,
                onClick = { onSortOrderChange(LocomotiveSortOrder.BY_MODEL) },
                label = { Text("По модели") }
            )
        }

        if (hasActiveFilters) {
            TextButton(onClick = onClearFilters) { Text("Сбросить фильтры") }
        }
    }
}

@Composable
fun LocomotiveCard(
    locomotive: LocomotiveDto,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Train,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = "Локомотив №${locomotive.id}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = locomotive.locomotiveModel?.name ?: "Модель не указана",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                locomotive.productionDate?.let {
                    Text(
                        text = "Выпуск: $it",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}