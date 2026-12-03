package com.example.railwaymobileapp.ui.maintenance

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import java.io.File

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
    val context = LocalContext.current
    var showDatePicker by remember { mutableStateOf(false) }
    var showRequestDropdown by remember { mutableStateOf(false) }

    // ===== Лончеры для РАСПОЗНАВАНИЯ номера =====
    var ocrPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val ocrCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) ocrPhotoUri?.let { viewModel.recognizeNumber(it) }
    }

    val ocrPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val file = File(context.cacheDir, "ocr_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context, "${context.packageName}.fileprovider", file
            )
            ocrPhotoUri = uri
            ocrCameraLauncher.launch(uri)
        }
    }

    val ocrGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> if (uri != null) viewModel.recognizeNumber(uri) }

    // ===== Лончеры для ПРИКРЕПЛЕНИЯ фото к записи =====
    var attachPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val attachCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) attachPhotoUri?.let { viewModel.attachPhoto(it) }
    }

    val attachPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val file = File(context.cacheDir, "attach_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context, "${context.packageName}.fileprovider", file
            )
            attachPhotoUri = uri
            attachCameraLauncher.launch(uri)
        }
    }

    val attachGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> if (uri != null) viewModel.attachPhoto(uri) }

    LaunchedEffect(Unit) {
        viewModel.prefill(transportId, requestId)
    }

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
            // ===== СЕКЦИЯ 1: ВЫБОР ЗАЯВКИ (обязательно) =====
            Text(
                "Заявка на обслуживание",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Запись создаётся только по заявке. Выберите нужную из списка активных.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (requestId != null && uiState.selectedRequest != null) {
                // Открыто из «Выполнить заявку» — показываем заявку как фиксированное поле
                OutlinedTextField(
                    value = "Заявка №${uiState.selectedRequest!!.id} — ТС ${uiState.selectedRequest!!.transportId}",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Заявка") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false
                )
            } else {
                ExposedDropdownMenuBox(
                    expanded = showRequestDropdown,
                    onExpandedChange = {
                        if (!uiState.isLoadingRequests) showRequestDropdown = !showRequestDropdown
                    }
                ) {
                    OutlinedTextField(
                        value = uiState.selectedRequest?.let {
                            "Заявка №${it.id} — ТС ${it.transportId}"
                        } ?: if (uiState.isLoadingRequests) "Загрузка…" else "Выберите заявку",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Заявка *") },
                        isError = uiState.selectedRequest == null && uiState.error != null,
                        trailingIcon = {
                            if (uiState.isLoadingRequests) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                ExposedDropdownMenuDefaults.TrailingIcon(showRequestDropdown)
                            }
                        },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = showRequestDropdown,
                        onDismissRequest = { showRequestDropdown = false }
                    ) {
                        if (uiState.filteredRequests.isEmpty()) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (uiState.allActiveRequests.isEmpty())
                                            "Нет активных заявок"
                                        else "Нет заявок с таким номером ТС"
                                    )
                                },
                                onClick = { showRequestDropdown = false }
                            )
                        } else {
                            uiState.filteredRequests.forEach { req ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("Заявка №${req.id}")
                                            Text(
                                                "ТС ${req.transportId}" +
                                                        (req.description?.let { " — $it" } ?: ""),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    onClick = {
                                        viewModel.onRequestSelected(req)
                                        showRequestDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // ===== СЕКЦИЯ 2: ПОИСК/ФИЛЬТР ЗАЯВКИ ПО НОМЕРУ ТС (вспомогательное) =====
            if (requestId == null) {
                HorizontalDivider()
                Text(
                    "Не нашли заявку? Отфильтруйте по номеру ТС",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Вспомогательное поле: помогает сузить список заявок. Само по себе запись не создаёт.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = uiState.transportId,
                    onValueChange = viewModel::onTransportIdChange,
                    label = { Text("Номер ТС (фильтр)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Распознавание номера — только для фильтра
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                val file = File(
                                    context.cacheDir,
                                    "ocr_${System.currentTimeMillis()}.jpg"
                                )
                                val uri = FileProvider.getUriForFile(
                                    context, "${context.packageName}.fileprovider", file
                                )
                                ocrPhotoUri = uri
                                ocrCameraLauncher.launch(uri)
                            } else {
                                ocrPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !uiState.isRecognizing
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Сфотографировать номер")
                    }
                    OutlinedButton(
                        onClick = { ocrGalleryLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f),
                        enabled = !uiState.isRecognizing
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Из галереи")
                    }
                }

                if (uiState.isRecognizing) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Распознаём номер…",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                uiState.recognizedHint?.let {
                    Text(
                        text = "$it — список заявок отфильтрован",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // ===== СЕКЦИЯ 3: ДАТА И ОПИСАНИЕ =====
            HorizontalDivider()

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

            // ===== СЕКЦИЯ 4: ПРИКРЕПЛЕНИЕ ФОТО =====
            HorizontalDivider()
            Text(
                "Прикрепить фотографии к записи",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Фото сохранятся вместе с записью после нажатия «Сохранить».",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            val file = File(
                                context.cacheDir,
                                "attach_${System.currentTimeMillis()}.jpg"
                            )
                            val uri = FileProvider.getUriForFile(
                                context, "${context.packageName}.fileprovider", file
                            )
                            attachPhotoUri = uri
                            attachCameraLauncher.launch(uri)
                        } else {
                            attachPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isSubmitting
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Сделать фото")
                }
                OutlinedButton(
                    onClick = { attachGalleryLauncher.launch("image/*") },
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isSubmitting
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Из галереи")
                }
            }

            if (uiState.attachedPhotos.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.attachedPhotos, key = { it.localUri.toString() }) { photo ->
                        Box(Modifier.size(88.dp).clip(RoundedCornerShape(8.dp))) {
                            AsyncImage(
                                model = photo.localUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = { viewModel.removePhoto(photo.localUri) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(24.dp)
                                    .background(
                                        Color.Black.copy(alpha = 0.5f),
                                        RoundedCornerShape(12.dp)
                                    )
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Удалить",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ===== ОШИБКА И СОХРАНЕНИЕ =====
            if (uiState.error != null) {
                HorizontalDivider()
                Text(uiState.error!!, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = viewModel::submit,
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.canSubmit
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

private fun Long.toIsoDate(): String {
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(this))
}