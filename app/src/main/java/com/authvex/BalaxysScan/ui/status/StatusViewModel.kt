package com.authvex.BalaxysScan.ui.status

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.authvex.BalaxysScan.data.api.MobileOcrStatusDto
import com.authvex.BalaxysScan.data.local.AuthPreferences
import com.authvex.BalaxysScan.data.repository.InvoiceRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface StatusUiState {
    object Loading : StatusUiState
    data class Success(val status: MobileOcrStatusDto) : StatusUiState
    data class Error(val message: String) : StatusUiState
}

class StatusViewModel(
    private val repository: InvoiceRepository,
    private val authPreferences: AuthPreferences
) : ViewModel() {

    var uiState: StatusUiState by mutableStateOf(StatusUiState.Loading)
        private set

    fun getStatus(documentId: Int) {
        viewModelScope.launch {
            uiState = StatusUiState.Loading
            pollStatus(documentId)
        }
    }

    private suspend fun pollStatus(documentId: Int) {
        val token = authPreferences.authToken.first()
        if (token == null) {
            uiState = StatusUiState.Error("Sesión expirada")
            return
        }

        try {
            while (true) {
                val response = repository.getStatus(token, documentId)
                uiState = StatusUiState.Success(response)
                
                // Mapeo de estados backend para detener polling
                // ingestionStatus: 3=Queued, 4=Processing, 5=ReadyForReview, 6=Error
                if (response.ingestionStatus == 5 || response.ingestionStatus == 6) {
                    break
                }
                
                // Si la cola indica fallo (queueStatus 4?), también nos detenemos
                if (response.queueStatus == 4) {
                    break
                }

                delay(3000) // Poll cada 3 segundos
            }
        } catch (e: Exception) {
            uiState = StatusUiState.Error(e.message ?: "Error al verificar estado")
        }
    }
}
