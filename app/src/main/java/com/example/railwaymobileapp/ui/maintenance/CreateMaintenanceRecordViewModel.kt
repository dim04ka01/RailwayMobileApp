package com.example.railwaymobileapp.ui.maintenance

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.railwaymobileapp.data.model.maintenance.AttachedPhoto
import com.example.railwaymobileapp.data.model.maintenance.CreateMaintenanceRecordRequest
import com.example.railwaymobileapp.data.model.maintenance.MaintenanceRequestDto
import com.example.railwaymobileapp.data.remote.ApiResult
import com.example.railwaymobileapp.data.remote.api.UploadApi
import com.example.railwaymobileapp.data.repository.MaintenanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlin.math.max
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class CreateRecordUiState(
    val transportId: String = "",                     // вспомогательное поле-фильтр
    val date: String = "",
    val description: String = "",
    val selectedRequest: MaintenanceRequestDto? = null,
    val allActiveRequests: List<MaintenanceRequestDto> = emptyList(),
    val isLoadingRequests: Boolean = false,
    val isSubmitting: Boolean = false,
    val isRecognizing: Boolean = false,
    val recognizedHint: String? = null,
    val isCreated: Boolean = false,
    val error: String? = null,
    val attachedPhotos: List<AttachedPhoto> = emptyList(),
    val pendingPrefillRequestId: Int? = null
) {
    val filteredRequests: List<MaintenanceRequestDto>
        get() = if (transportId.isBlank()) allActiveRequests
        else allActiveRequests.filter {
            it.transportId.contains(transportId.trim(), ignoreCase = true)
        }

    val canSubmit: Boolean
        get() = selectedRequest != null && date.isNotBlank() && !isSubmitting
}

@HiltViewModel
class CreateMaintenanceRecordViewModel @Inject constructor(
    private val repository: MaintenanceRepository,
    private val uploadApi: UploadApi,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CreateRecordUiState(date = todayIso())
    )
    val uiState: StateFlow<CreateRecordUiState> = _uiState.asStateFlow()

    init {
        loadActiveRequests()
    }

    private fun loadActiveRequests() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingRequests = true, error = null) }
            when (val result = repository.getRequests()) {
                is ApiResult.Success -> {
                    // Запись создаётся только по активной заявке
                    val active = result.data.filter { it.status == "В ожидании" }
                    _uiState.update {
                        it.copy(isLoadingRequests = false, allActiveRequests = active)
                    }
                    applyPrefillIfReady()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoadingRequests = false, error = result.message)
                }
            }
        }
    }

    /**
     * Открытие формы с предзаполнением из заявки («Выполнить заявку»).
     * Заявка ищется в already-loaded списке активных; если список ещё не пришёл,
     * id запоминается в pendingPrefillRequestId и применяется после загрузки.
     */
    fun prefill(transportId: String?, requestId: Int?) {
        if (requestId == null) return
        _uiState.update { it.copy(pendingPrefillRequestId = requestId) }
        applyPrefillIfReady()
    }

    private fun applyPrefillIfReady() {
        val state = _uiState.value
        val pendingId = state.pendingPrefillRequestId ?: return
        if (state.allActiveRequests.isEmpty()) return
        val req = state.allActiveRequests.find { it.id == pendingId } ?: return
        _uiState.update {
            it.copy(
                selectedRequest = req,
                transportId = req.transportId,
                pendingPrefillRequestId = null
            )
        }
    }

    fun onTransportIdChange(id: String) {
        _uiState.update { state ->
            // Если выбранная заявка перестала попадать в фильтр — снимаем выбор
            val stillMatches = state.selectedRequest?.transportId
                ?.contains(id.trim(), ignoreCase = true) ?: true
            state.copy(
                transportId = id,
                selectedRequest = if (stillMatches) state.selectedRequest else null
            )
        }
    }

    fun onRequestSelected(request: MaintenanceRequestDto?) {
        _uiState.update {
            it.copy(
                selectedRequest = request,
                transportId = request?.transportId ?: it.transportId
            )
        }
    }

    fun onDateChange(date: String) {
        _uiState.update { it.copy(date = date) }
    }

    fun onDescriptionChange(desc: String) {
        _uiState.update { it.copy(description = desc) }
    }

    fun recognizeNumber(uri: Uri) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isRecognizing = true, error = null, recognizedHint = null)
            }
            try {
                val file = uriToFile(uri)
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("image", file.name, requestFile)
                val response = uploadApi.uploadImage(body)
                val number = response.body()?.number
                if (response.isSuccessful && !number.isNullOrBlank()) {
                    _uiState.update { state ->
                        // Распознанное число идёт в фильтр, а не в selectedRequest
                        val stillMatches = state.selectedRequest?.transportId
                            ?.contains(number.trim(), ignoreCase = true) ?: true
                        state.copy(
                            isRecognizing = false,
                            transportId = number,
                            recognizedHint = "Распознан номер: $number",
                            selectedRequest = if (stillMatches) state.selectedRequest else null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(isRecognizing = false, error = "Не удалось распознать номер")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isRecognizing = false, error = "Ошибка распознавания: ${e.message}")
                }
            }
        }
    }

    fun submit() {
        val state = _uiState.value

        if (state.selectedRequest == null) {
            _uiState.update {
                it.copy(error = "Выберите заявку — запись создаётся только по заявке")
            }
            return
        }
        if (state.date.isBlank()) {
            _uiState.update { it.copy(error = "Укажите дату выполнения") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }

            val selectedRequest = state.selectedRequest!!
            val body = CreateMaintenanceRecordRequest(
                transportId = selectedRequest.transportId, // берём из заявки, а не из поля
                date = state.date,
                description = state.description.ifBlank { null },
                requestId = selectedRequest.id
            )

            when (val result = repository.createRecord(body)) {
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
                is ApiResult.Success -> {
                    val recordId = result.data.id
                    val failedCount = attachPhotosToRecord(recordId, state.attachedPhotos)

                    if (failedCount == 0) {
                        _uiState.update { it.copy(isSubmitting = false, isCreated = true) }
                    } else {
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                isCreated = true,
                                error = "Запись создана, но $failedCount фото не загрузились"
                            )
                        }
                    }
                }
            }
        }
    }

    fun attachPhoto(uri: Uri) {
        _uiState.update {
            it.copy(attachedPhotos = it.attachedPhotos + AttachedPhoto(localUri = uri))
        }
    }

    fun removePhoto(uri: Uri) {
        _uiState.update { state ->
            state.copy(attachedPhotos = state.attachedPhotos.filterNot { it.localUri == uri })
        }
    }

    private suspend fun attachPhotosToRecord(recordId: Int, photos: List<AttachedPhoto>): Int {
        var failed = 0
        photos.forEach { photo ->
            try {
                val file = uriToFile(photo.localUri)
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("file", file.name, requestFile)
                val typeBody = "MaintenanceRecord".toRequestBody("text/plain".toMediaType())
                val idBody = recordId.toString().toRequestBody("text/plain".toMediaType())
                val response = uploadApi.uploadAttachment(part, typeBody, idBody)
                if (!response.isSuccessful) failed++
            } catch (e: Exception) {
                failed++
            }
        }
        return failed
    }

    private fun uriToFile(uri: android.net.Uri): File {
        val file = File(context.cacheDir, "compressed_${System.currentTimeMillis()}.jpg")

        // 1. Открываем поток и декодируем картинку с уменьшением (чтобы не упасть в OOM)
        val inputStream = context.contentResolver.openInputStream(uri)
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true // Сначала узнаем размеры
        }
        BitmapFactory.decodeStream(inputStream, null, options)
        inputStream?.close()

        // 2. Вычисляем, во сколько раз уменьшить (до ~1280px по большей стороне)
        var scale = 1
        val maxDimension = max(options.outWidth, options.outHeight)
        if (maxDimension > 1280) {
            scale = (maxDimension / 1280.0).toInt()
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = scale
        }

        // 3. Декодируем уменьшенную картинку
        val inputStream2 = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream2, null, decodeOptions)
        inputStream2?.close()

        // 4. Сжимаем в JPEG с качеством 80% и сохраняем в файл
        if (bitmap != null) {
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            outputStream.flush()
            outputStream.close()
            bitmap.recycle() // Очищаем память
        }
        return file
    }

    private fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
}