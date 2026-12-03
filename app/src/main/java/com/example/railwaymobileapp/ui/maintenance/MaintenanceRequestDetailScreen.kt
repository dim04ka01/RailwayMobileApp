package com.example.railwaymobileapp.ui.maintenance

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.railwaymobileapp.data.model.maintenance.AttachmentDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaintenanceRequestDetailScreen(
    onBack: () -> Unit,
    onExecuteRequest: (transportId: String, requestId: Int) -> Unit,
    viewModel: MaintenanceRequestDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var viewerIndex by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Заявка на обслуживание") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                uiState.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                uiState.error != null -> Column(
                    Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(uiState.error!!, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = viewModel::load) { Text("Повторить") }
                }

                uiState.request != null -> {
                    val request = uiState.request!!
                    Column(
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // ---------- Карточка с реквизитами ----------
                        Card(Modifier.fillMaxWidth()) {
                            Column(
                                Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Заявка №${request.id}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    StatusBadge(request.status)
                                }
                                HorizontalDivider()
                                DetailRow("Транспорт", request.transportId)
                                request.transportInfo?.modelName?.let {
                                    DetailRow("Модель", it)
                                }
                                request.transportInfo?.wagonType?.let {
                                    DetailRow("Тип вагона", it)
                                }
                                DetailRow("Создана", request.createdAt)
                                request.desiredDate?.let { DetailRow("Желаемая дата", it) }
                                request.completionDate?.let { DetailRow("Дата выполнения", it) }
                                request.manager?.let {
                                    DetailRow("Менеджер", "${it.lastName} ${it.firstName}")
                                }
                            }
                        }

                        // ---------- Описание ----------
                        if (!request.description.isNullOrBlank()) {
                            Card(Modifier.fillMaxWidth()) {
                                Column(
                                    Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        "Описание проблемы",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(request.description)
                                }
                            }
                        }

                        // ---------- Фотографии ----------
                        PhotosSection(
                            attachments = uiState.attachments,
                            isLoading = uiState.isLoadingAttachments,
                            onPhotoClick = { index -> viewerIndex = index }
                        )

                        // ---------- Кнопка «Выполнить заявку» ----------
                        if (request.status == "В ожидании") {
                            Button(
                                onClick = { onExecuteRequest(request.transportId, request.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Выполнить заявку")
                            }
                        }
                    }
                }
            }
        }
    }

    val attachments = uiState.attachments
    viewerIndex?.let { idx ->
        if (idx in attachments.indices) {
            PhotoViewerDialog(
                attachments = attachments,
                initialIndex = idx,
                onDismiss = { viewerIndex = null }
            )
        }
    }
}

@Composable
private fun PhotosSection(
    attachments: List<AttachmentDto>,
    isLoading: Boolean,
    onPhotoClick: (Int) -> Unit
) {
    if (attachments.isEmpty() && !isLoading) return

    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Фотографии", style = MaterialTheme.typography.titleMedium)
            if (isLoading) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(attachments, key = { it.id }) { att ->
                        val idx = attachments.indexOf(att)
                        AsyncImage(
                            model = att.fullUrl,
                            contentDescription = att.originalName,
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onPhotoClick(idx) },
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: String) {
    val container = when (status) {
        "Выполнена" -> MaterialTheme.colorScheme.tertiaryContainer
        else        -> MaterialTheme.colorScheme.secondaryContainer
    }
    val content = when (status) {
        "Выполнена" -> MaterialTheme.colorScheme.onTertiaryContainer
        else        -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    Surface(color = container, shape = MaterialTheme.shapes.small) {
        Text(
            text = status,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = content
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}