package com.example.xuexiapp.core.network

import retrofit2.http.Body
import retrofit2.http.POST

interface GlmApi {
    @POST("chat/completions")
    suspend fun chat(@Body request: GlmRequest): GlmResponse
}
