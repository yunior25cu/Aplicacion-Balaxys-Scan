package com.authvex.BalaxysScan.ui.scan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.authvex.BalaxysScan.data.local.AuthPreferences
import com.authvex.BalaxysScan.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File

object DocumentTypeConstants {
    // Configuración de targets para redirección en backend
    const val TARGET_SALE = 2
    const val TARGET_PURCHASE = 1
}

enum class DocumentType(val target: Int, val label: String) {
    SALE(DocumentTypeConstants.TARGET_SALE, "Venta"),
    PURCHASE(DocumentTypeConstants.TARGET_PURCHASE, "Compra")
}

sealed interface ScanUiState {
    object Idle : ScanUiState
    object Loading : ScanUiState
    data class Success(val documentId: Int) : ScanUiState
    data class Error(val message: String) : ScanUiState
}

class ScanViewModel(
    private val repository: InvoiceRepository,
    private val authPreferences: AuthPreferences
) : ViewModel() {

    var uiState: ScanUiState by mutableStateOf(ScanUiState.Idle)
        private set

    var scannedFile: File? by mutableStateOf(null)
        private set

    var selectedType by mutableStateOf<DocumentType?>(null)

    fun onDocumentScanned(file: File) {
        scannedFile = file
    }

    fun uploadDocument() {
        val file = scannedFile ?: return
        val target = selectedType?.target ?: return
        
        if (file.length() > 25 * 1024 * 1024) {
            uiState = ScanUiState.Error("El archivo excede el límite de 25 MB")
            return
        }

        val contentType = getMimeType(file)
        val allowedTypes = listOf("application/pdf", "image/jpeg", "image/png", "image/tiff")
        
        if (contentType == null || contentType !in allowedTypes) {
            uiState = ScanUiState.Error("Formato de archivo no permitido (.pdf, .jpg, .jpeg, .png, .tif, .tiff)")
            return
        }

        viewModelScope.launch {
            uiState = ScanUiState.Loading
            val token = authPreferences.authToken.first()
            if (token == null) {
                uiState = ScanUiState.Error("Sesión expirada")
                return@launch
            }

            val result = repository.uploadInvoice(token, file, contentType, target)
            result.onSuccess { documentId ->
                uiState = ScanUiState.Success(documentId)
                file.delete()
            }.onFailure { error ->
                uiState = ScanUiState.Error(error.message ?: "Error en la subida")
            }
        }
    }

    private fun getMimeType(file: File): String? {
        return when (file.extension.lowercase()) {
            "pdf" -> "application/pdf"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "tif", "tiff" -> "image/tiff"
            else -> null
        }
    }
    
    fun reset() {
        uiState = ScanUiState.Idle
        scannedFile = null
    }
}
