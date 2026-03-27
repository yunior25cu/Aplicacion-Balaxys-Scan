package com.authvex.BalaxysScan.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.authvex.BalaxysScan.data.api.LoginRequest
import com.authvex.BalaxysScan.data.local.AuthPreferences
import com.authvex.BalaxysScan.data.repository.InvoiceRepository
import kotlinx.coroutines.launch

sealed interface LoginUiState {
    object Idle : LoginUiState
    object Loading : LoginUiState
    object Success : LoginUiState
    data class Error(val message: String) : LoginUiState
}

class LoginViewModel(
    private val repository: InvoiceRepository,
    private val authPreferences: AuthPreferences
) : ViewModel() {

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var uiState: LoginUiState by mutableStateOf(LoginUiState.Idle)
        private set

    fun onLoginClick() {
        if (email.isBlank() || password.isBlank()) {
            uiState = LoginUiState.Error("Por favor, completa todos los campos")
            return
        }

        viewModelScope.launch {
            uiState = LoginUiState.Loading
            try {
                val response = repository.login(LoginRequest(email, password))
                
                val token = response.accessToken
                if (token.isNullOrBlank()) {
                    uiState = LoginUiState.Error("Credenciales incorrectas o token no recibido")
                    return@launch
                }

                authPreferences.saveAuthData(
                    accessToken = token,
                    refreshToken = response.refreshToken ?: "",
                    expiresAt = response.expiresAt ?: "",
                    empresaId = response.loginInfo?.empresaId ?: 0,
                    usuarioId = response.loginInfo?.usuarioId ?: 0
                )
                uiState = LoginUiState.Success
            } catch (e: Exception) {
                uiState = LoginUiState.Error(e.message ?: "Error desconocido")
            }
        }
    }
}
