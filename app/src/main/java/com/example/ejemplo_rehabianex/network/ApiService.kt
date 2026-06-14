package com.example.ejemplo_rehabianex.network

import com.example.ejemplo_rehabianex.model.ChatRequest
import com.google.gson.JsonElement
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("api/ai/supervisor-chat")
    suspend fun sendSupervisorChat(
        @Body request: ChatRequest
    ): JsonElement
}
