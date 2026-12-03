package com.example.railwaymobileapp.ui.wagons

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.railwaymobileapp.data.model.transport.WagonDto
import com.example.railwaymobileapp.data.model.transport.WagonModelDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WagonListScreen(
    onBack: () -> Unit,
    onWagonClick: (String) -> Unit,
    viewModel: WagonViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Вагоны") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SearchAndFilterBar(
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

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.isLoading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                    uiState.error != null -> Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(uiState.error!!, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = viewModel::loadWagons) { Text("Повторить") }
                    }
                    uiState.wagons.isEmpty() -> Text(
                        "Вагоны не найдены",
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    uiState.isEmptyResult -> EmptyFilterResult(
                        modifier = Modifier.align(Alignment.Center),
                        onClearFilters = viewModel::clearFilters
                    )
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.filteredWagons, key = { it.id }) { wagon ->
                            WagonCard(
                                wagon = wagon,
                                onClick = { onWagonClick(wagon.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchAndFilterBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    availableModels: List<WagonModelDto>,
    selectedModelId: Int?,
    onModelSelected: (Int?) -> Unit,
    sortOrder: WagonSortOrder,
    onSortOrderChange: (WagonSortOrder) -> Unit,
    hasActiveFilters: Boolean,
    onClearFilters: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Поиск по номеру вагона") },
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
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Сортировка:", style = MaterialTheme.typography.labelMedium)
            FilterChip(
                selected = sortOrder == WagonSortOrder.BY_NUMBER_ASC,
                onClick = { onSortOrderChange(WagonSortOrder.BY_NUMBER_ASC) },
                label = { Text("№ ↑") }
            )
            FilterChip(
                selected = sortOrder == WagonSortOrder.BY_NUMBER_DESC,
                onClick = { onSortOrderChange(WagonSortOrder.BY_NUMBER_DESC) },
                label = { Text("№ ↓") }
            )
            FilterChip(
                selected = sortOrder == WagonSortOrder.BY_MODEL,
                onClick = { onSortOrderChange(WagonSortOrder.BY_MODEL) },
                label = { Text("По модели") }
            )
        }

        if (hasActiveFilters) {
            TextButton(onClick = onClearFilters) {
                Text("Сбросить фильтры")
            }
        }
    }
}

@Composable
private fun EmptyFilterResult(modifier: Modifier = Modifier, onClearFilters: () -> Unit) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("По вашему запросу ничего не найдено")
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onClearFilters) { Text("Сбросить фильтры") }
    }
}

@Composable
fun WagonCard(
    wagon: WagonDto,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Левая часть: номер вагона
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "№ ${wagon.id}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = wagon.wagonType?.name ?: "Тип не указан",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Правая часть: дополнительная информация
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoRow(
                    icon = Icons.Outlined.Build,
                    text = wagon.wagonModel?.name ?: "Модель не указана"
                )

                InfoRow(
                    icon = Icons.Outlined.CalendarToday,
                    text = wagon.productionDate ?: "Дата неизвестна"
                )
            }
        }
    }
}

// Вспомогательная функция для красивых строк с иконками
@Composable
fun InfoRow(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = text,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}