package com.authvex.BalaxysScan.data.api

import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Url

interface ApiService {
    @POST("Auth/login-token")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("Auth/refresh-token-body")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): LoginResponse

    @POST("ocr/mobile/init")
    suspend fun initUpload(
        @Header("Authorization") token: String,
        @Body request: InitUploadRequest
    ): InitUploadResponse

    @POST("ocr/mobile/complete")
    suspend fun completeUpload(
        @Header("Authorization") token: String,
        @Body request: CompleteUploadRequest
    ): MobileOcrStatusDto

    @GET("ocr/mobile/status/{documentId}")
    suspend fun getStatus(
        @Header("Authorization") token: String,
        @Path("documentId") documentId: Int
    ): MobileOcrStatusDto

    // Direct upload to Blob Storage via SAS. NO Authorization header here.
    @PUT
    suspend fun uploadToBlob(
        @Url url: String,
        @Header("x-ms-blob-type") blobType: String = "BlockBlob",
        @Header("Content-Type") contentType: String,
        @Body body: RequestBody
    ): Response<Unit>
}
