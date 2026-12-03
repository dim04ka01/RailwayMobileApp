package com.example.railwaymobileapp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.railwaymobileapp.data.local.TokenStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val login: String? = null,
    val role: String? = null,
    val isLoading: Boolean = true,
    val loggedOut: Boolean = false
) {
    val roleDisplay: String get() = when (role?.lowercase()) {
        "admin", "administrator" -> "Администратор"
        "manager"                -> "Менеджер"
        "employee", "user"       -> "Сотрудник"
        else                     -> role ?: "—"
    }
    val displayLogin: String get() = login?.ifBlank { "Пользователь" } ?: "Пользователь"
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val tokenStorage: TokenStorage
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    login = tokenStorage.getLogin(),
                    role  = tokenStorage.getRole(),
                    isLoading = false
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenStorage.clear()
            _uiState.update { it.copy(loggedOut = true) }
        }
    }
}