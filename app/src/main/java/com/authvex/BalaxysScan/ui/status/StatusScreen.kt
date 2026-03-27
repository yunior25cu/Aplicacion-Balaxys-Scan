package com.authvex.BalaxysScan.ui.status

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.authvex.BalaxysScan.R
import com.authvex.BalaxysScan.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusScreen(
    documentId: Int,
    viewModel: StatusViewModel,
    onBackToHome: () -> Unit
) {
    val uiState = viewModel.uiState

    LaunchedEffect(documentId) {
        viewModel.getStatus(documentId)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.status_title), fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            when (uiState) {
                is StatusUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Consultando con el servidor...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                is StatusUiState.Success -> {
                    val status = uiState.status
                    // Corregido: TARGET_SALE es 2 en el contrato definitivo
                    val isSale = status.target == 2
                    val partnerLabel = if (isSale) "Cliente" else "Proveedor"
                    
                    StatusHeaderCard(status.ingestionStatus ?: 0)
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    InfoCard(
                        title = "Detalles del Documento",
                        icon = Icons.Default.Info
                    ) {
                        DetailItem(label = "Tipo", value = if (isSale) "Venta" else "Compra")
                        DetailItem(label = "ID Documento", value = "#${status.documentId}")
                        status.documentNumber?.let { DetailItem(label = "Nº Factura", value = it) }
                        status.partnerName?.let { DetailItem(label = partnerLabel, value = it) }
                        status.batchId?.let { DetailItem(label = "Lote (Batch)", value = it.toString()) }
                    }

                    if (status.ingestionStatus == 6 && status.ingestionErrorMessage != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        ErrorCard(message = status.ingestionErrorMessage)
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    
                    Text(
                        text = "El documento será revisado en el backoffice web.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    Button(
                        onClick = onBackToHome,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.finish_button), style = MaterialTheme.typography.titleMedium)
                    }
                }
                is StatusUiState.Error -> {
                    StatusErrorView(message = uiState.message) {
                        viewModel.getStatus(documentId)
                    }
                }
            }
        }
    }
}

@Composable
fun StatusHeaderCard(ingestionStatus: Int) {
    val (color, icon, title, description) = when (ingestionStatus) {
        1 -> listOf(StatusQueued, Icons.Default.CloudDone, "Recibido", "El documento ha sido registrado exitosamente.")
        3 -> listOf(StatusQueued, Icons.Default.List, "En Cola", "Esperando turno para ser procesado.")
        4 -> listOf(StatusProcessing, Icons.Default.Sync, "Procesando", "Extrayendo información mediante OCR AI.")
        5 -> listOf(StatusSuccess, Icons.Default.CheckCircle, "Completado", "Información extraída y lista para revisión.")
        6 -> listOf(StatusError, Icons.Default.Error, "Error", "No se pudo procesar el documento.")
        else -> listOf(MaterialTheme.colorScheme.outline, Icons.Default.Help, "Desconocido", "Estado no identificado.")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = (color as Color).copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon as ImageVector,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title as String,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = description as String,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun InfoCard(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun DetailItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ErrorCard(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = message, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun StatusErrorView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.WifiOff, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Error de Conexión", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(message, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 32.dp))
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onRetry) {
            Text("Reintentar")
        }
    }
}
