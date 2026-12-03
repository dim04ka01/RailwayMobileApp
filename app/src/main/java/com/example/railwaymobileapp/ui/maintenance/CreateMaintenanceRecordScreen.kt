package com.example.railwaymobileapp.ui.maintenance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.railwaymobileapp.data.model.maintenance.MaintenanceRequestDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMaintenanceRecordScreen(
    transportId: String?,
    requestId: Int?,
    onBack: () -> Unit,
    onCreated: () -> Unit,
    viewModel: CreateMaintenanceRecordViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }

    // Инициализация предзаполненными значениями (из заявки)
    LaunchedEffect(Unit) {
        viewModel.prefill(transportId, requestId)
    }

    // После успешного создания — вернуться назад
    LaunchedEffect(uiState.isCreated) {
        if (uiState.isCreated) onCreated()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Новая запись обслуживания") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = uiState.transportId,
                onValueChange = viewModel::onTransportIdChange,
                label = { Text("ID транспортного средства") },
                modifier = Modifier.fillMaxWidth(),
                enabled = requestId == null, // если из заявки — блокируем
                singleLine = true
            )

            // Выбор активной заявки (только если ТС выбран и запись создаётся не из заявки)
            if (uiState.availableRequests.isNotEmpty() && requestId == null) {
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = uiState.selectedRequest?.let { "Заявка №${it.id}" } ?: "Без заявки",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Привязать к заявке (опционально)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Без заявки") },
                            onClick = {
                                viewModel.onRequestSelected(null)
                                expanded = false
                            }
                        )
                        uiState.availableRequests.forEach { req ->
                            DropdownMenuItem(
                                text = { Text("Заявка №${req.id} — ${req.description ?: ""}") },
                                onClick = {
                                    viewModel.onRequestSelected(req)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = uiState.date,
                onValueChange = {},
                readOnly = true,
                label = { Text("Дата выполнения") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    TextButton(onClick = { showDatePicker = true }) { Text("Выбрать") }
                }
            )

            OutlinedTextField(
                value = uiState.description,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text("Описание выполненных работ") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                maxLines = 5
            )

            if (uiState.error != null) {
                Text(uiState.error!!, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = viewModel::submit,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSubmitting
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(Modifier.size(20.dp))
                } else {
                    Text("Сохранить запись")
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        viewModel.onDateChange(millis.toIsoDate())
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Отмена") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

// Утилита для преобразования millis -> "YYYY-MM-DD"
private fun Long.toIsoDate(): String {
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(this))
}