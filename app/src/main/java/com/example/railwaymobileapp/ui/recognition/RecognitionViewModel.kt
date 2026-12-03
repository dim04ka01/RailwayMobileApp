package com.example.railwaymobileapp.ui.recognition

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.railwaymobileapp.data.remote.api.UploadApi
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlin.math.max
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

data class RecognitionUiState(
    val isLoading: Boolean = false,
    val resultText: String? = null,
    val error: String? = null
)

@HiltViewModel
class RecognitionViewModel @Inject constructor(
    private val uploadApi: UploadApi,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecognitionUiState())
    val uiState: StateFlow<RecognitionUiState> = _uiState.asStateFlow()

    fun uploadPhoto(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, resultText = null) }
            try {
                // Конвертируем Uri в File
                val file = uriToFile(uri)
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("image", file.name, requestFile) // "image" - имя поля на сервере

                val response = uploadApi.uploadImage(body)

                if (response.isSuccessful && response.body() != null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            resultText = response.body()?.number ?: "Текст не распознан"
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false, error = "Ошибка сервера: ${response.code()}") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Ошибка: ${e.message}") }
            }
        }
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
}