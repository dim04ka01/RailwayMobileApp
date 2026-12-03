package com.example.railwaymobileapp.ui.maintenance

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.railwaymobileapp.data.model.maintenance.AttachmentDto
import com.example.railwaymobileapp.data.model.maintenance.MaintenanceRecordDto
import com.example.railwaymobileapp.data.model.maintenance.MaintenanceRequestDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaintenanceScreen(
    onBack: () -> Unit,
    onAddRecord: () -> Unit,
    onRequestClick: (requestId: Int) -> Unit,
    viewModel: MaintenanceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadAll()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Обслуживание") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = onAddRecord) {
                        Icon(Icons.Default.Add, contentDescription = "Добавить запись")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Заявки") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("История") }
                )
            }

            when {
                uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                uiState.error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(uiState.error!!, color = MaterialTheme.colorScheme.error)
                }
                selectedTab == 0 -> RequestsTab(
                    uiState = uiState,
                    onStatusFilterChange = viewModel::onRequestStatusFilterChange,
                    onRequestClick = { request -> onRequestClick(request.id) },
                    loadAttachments = viewModel::loadAttachments
                )
                else -> RecordsTab(
                    uiState = uiState,
                    onTransportFilterChange = viewModel::onRecordTransportFilterChange,
                    loadAttachments = viewModel::loadAttachments
                )
            }
        }
    }
}

@Composable
private fun RequestsTab(
    uiState: MaintenanceUiState,
    onStatusFilterChange: (String?) -> Unit,
    onRequestClick: (MaintenanceRequestDto) -> Unit,
    loadAttachments: suspend (String, Int) -> List<AttachmentDto>
) {
    Column(Modifier.fillMaxSize()) {
        if (uiState.availableRequestStatuses.isNotEmpty()) {
            LazyRow(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.requestStatusFilter == null,
                        onClick = { onStatusFilterChange(null) },
                        label = { Text("Все") }
                    )
                }
                items(uiState.availableRequestStatuses) { status ->
                    FilterChip(
                        selected = uiState.requestStatusFilter == status,
                        onClick = { onStatusFilterChange(status) },
                        label = { Text(status) }
                    )
                }
            }
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.filteredRequests, key = { it.id }) { request ->
                RequestCard(
                    request = request,
                    onClick = { onRequestClick(request) },
                    loadAttachments = loadAttachments
                )
            }
        }
    }
}

@Composable
private fun RequestCard(
    request: MaintenanceRequestDto,
    onClick: () -> Unit,
    loadAttachments: suspend (String, Int) -> List<AttachmentDto>
) {
    Card(
        Modifier.fillMaxWidth().clickable { onClick() },
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Заявка №${request.id}", fontWeight = FontWeight.Bold)
                AssistChip(
                    onClick = {},
                    label = { Text(request.status) }
                )
            }
            Text("ТС: ${request.transportId}", style = MaterialTheme.typography.bodyMedium)
            request.description?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2)
            }
            Text("Создана: ${request.createdAt}", style = MaterialTheme.typography.labelSmall)

            if (request.photoCount > 0) {
                Spacer(Modifier.height(8.dp))
                AttachmentThumbnails(
                    entityType = "MaintenanceRequest",
                    entityId = request.id,
                    photoCount = request.photoCount,
                    loadAttachments = loadAttachments
                )
            }
        }
    }
}

@Composable
private fun RecordsTab(
    uiState: MaintenanceUiState,
    onTransportFilterChange: (String?) -> Unit,
    loadAttachments: suspend (String, Int) -> List<AttachmentDto>
) {
    Column(Modifier.fillMaxSize()) {
        if (uiState.availableRecordTransports.isNotEmpty()) {
            LazyRow(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.recordTransportFilter == null,
                        onClick = { onTransportFilterChange(null) },
                        label = { Text("Все ТС") }
                    )
                }
                items(uiState.availableRecordTransports) { transportId ->
                    FilterChip(
                        selected = uiState.recordTransportFilter == transportId,
                        onClick = { onTransportFilterChange(transportId) },
                        label = { Text(transportId) }
                    )
                }
            }
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.filteredRecords, key = { it.id }) { record ->
                RecordCard(record, loadAttachments = loadAttachments)
            }
        }
    }
}

@Composable
private fun RecordCard(
    record: MaintenanceRecordDto,
    loadAttachments: suspend (String, Int) -> List<AttachmentDto>
) {
    Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Запись №${record.id}", fontWeight = FontWeight.Bold)
                Text(record.date, style = MaterialTheme.typography.labelMedium)
            }
            Text("ТС: ${record.transportId}", style = MaterialTheme.typography.bodyMedium)
            record.description?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2)
            }
            record.employee?.let {
                Text(
                    "Выполнил: ${it.lastName} ${it.firstName}",
                    style = MaterialTheme.typography.labelSmall
                )
            }
            if (record.requestId != null) {
                Text("По заявке №${record.requestId}", style = MaterialTheme.typography.labelSmall)
            }

            if (record.photoCount > 0) {
                Spacer(Modifier.height(8.dp))
                AttachmentThumbnails(
                    entityType = "MaintenanceRecord",
                    entityId = record.id,
                    photoCount = record.photoCount,
                    loadAttachments = loadAttachments
                )
            }
        }
    }
}