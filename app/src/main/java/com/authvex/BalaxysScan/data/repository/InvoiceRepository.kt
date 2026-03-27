package com.authvex.BalaxysScan.data.repository

import com.authvex.BalaxysScan.data.api.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.HttpException
import kotlinx.serialization.json.Json
import java.io.File

class InvoiceRepository(private val apiService: ApiService) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun login(request: LoginRequest): LoginResponse {
        return try {
            apiService.login(request)
        } catch (e: HttpException) {
            throw parseError(e)
        }
    }

    suspend fun refreshToken(refreshToken: String): LoginResponse {
        return try {
            apiService.refreshToken(RefreshTokenRequest(refreshToken))
        } catch (e: HttpException) {
            throw parseError(e)
        }
    }

    suspend fun uploadInvoice(token: String, file: File, contentType: String, target: Int): Result<Int> {
        return try {
            // Validation: Max 25 MB
            if (file.length() > 25 * 1024 * 1024) {
                return Result.failure(Exception("Archivo demasiado grande (Máximo 25 MB)"))
            }

            // 1. Init Upload (POST /api/v1/ocr/mobile/init)
            val initResponse = try {
                apiService.initUpload(
                    "Bearer $token",
                    InitUploadRequest(
                        fileName = file.name,
                        contentType = contentType,
                        fileSize = file.length(),
                        target = target
                    )
                )
            } catch (e: HttpException) {
                return Result.failure(parseError(e))
            }

            // 2. Upload directo al blob mediante PUT a uploadUrl (SIN BEARER)
            val requestBody = file.asRequestBody(contentType.toMediaTypeOrNull())
            val uploadResponse = apiService.uploadToBlob(
                url = initResponse.uploadUrl,
                contentType = contentType,
                body = requestBody
            )

            if (!uploadResponse.isSuccessful) {
                return Result.failure(Exception("Error al subir archivo al blob: ${uploadResponse.code()}"))
            }

            // 3. Complete (POST /api/v1/ocr/mobile/complete)
            try {
                apiService.completeUpload(
                    "Bearer $token",
                    CompleteUploadRequest(
                        documentId = initResponse.documentId,
                        fileSize = file.length()
                    )
                )
            } catch (e: HttpException) {
                return Result.failure(parseError(e))
            }

            Result.success(initResponse.documentId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getStatus(token: String, documentId: Int): MobileOcrStatusDto {
        return try {
            apiService.getStatus("Bearer $token", documentId)
        } catch (e: HttpException) {
            throw parseError(e)
        }
    }

    private fun parseError(e: HttpException): Exception {
        return try {
            val errorBody = e.response()?.errorBody()?.string()
            if (errorBody != null) {
                val apiError = json.decodeFromString<ApiErrorResponse>(errorBody)
                Exception(apiError.message ?: apiError.title ?: apiError.detail ?: "Error del servidor (${e.code()})")
            } else {
                Exception("Error del servidor (${e.code()})")
            }
        } catch (parseEx: Exception) {
            Exception("Error desconocido (${e.code()})")
        }
    }
}
