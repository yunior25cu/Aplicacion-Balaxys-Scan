package com.authvex.BalaxysScan.data.api

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val correo: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val accessToken: String,
    val tokenType: String,
    val expiresIn: Int,
    val expiresAt: String,
    val refreshToken: String,
    val loginInfo: LoginInfo
)

@Serializable
data class LoginInfo(
    val empresaId: Int,
    val empresaNombre: String? = null,
    val codigoPais: String? = null,
    val modo: Boolean,
    val usuarioId: Int,
    val usuarioNombre: String? = null,
    val idioma: String? = null,
    val permisos: String? = null
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String
)

@Serializable
data class InitUploadRequest(
    val fileName: String,
    val contentType: String,
    val fileSize: Long,
    val target: Int = 2
)

@Serializable
data class InitUploadResponse(
    val documentId: Int,
    val uploadUrl: String,
    val blobPath: String,
    val uploadExpiresAt: String
)

@Serializable
data class CompleteUploadRequest(
    val documentId: Int,
    val fileSize: Long
)

@Serializable
data class MobileOcrStatusDto(
    val documentId: Int,
    val batchId: Int? = null,
    val target: Int? = null,
    val ingestionStatus: Int? = null,
    val reviewStatus: Int? = null,
    val queueStatus: Int? = null,
    val sourceBlobPath: String? = null,
    val ingestionErrorMessage: String? = null,
    val documentNumber: String? = null,
    val partnerName: String? = null
)

@Serializable
data class ApiErrorResponse(
    val message: String? = null,
    val title: String? = null,
    val detail: String? = null,
    val status: Int? = null
)
