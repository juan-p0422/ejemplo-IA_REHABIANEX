package com.example.ejemplo_rehabianex.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ejemplo_rehabianex.model.ChatMessage
import com.example.ejemplo_rehabianex.model.ChatRequest
import com.example.ejemplo_rehabianex.model.ChatResponse
import com.example.ejemplo_rehabianex.network.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChatViewModel : ViewModel() {
    private val gson = Gson()
    private val apiService = RetrofitClient.apiService

    val messages = mutableStateListOf(
        ChatMessage(
            text = "Hola, soy el asistente de Rehabianex. \u00bfQu\u00e9 deseas analizar hoy?",
            isUser = false
        )
    )

    var isSending by mutableStateOf(false)
        private set

    fun sendQuestion(question: String) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isEmpty() || isSending) return

        messages.add(ChatMessage(text = cleanQuestion, isUser = true))
        messages.add(ChatMessage(text = "Pensando...", isUser = false, isLoading = true))
        isSending = true

        viewModelScope.launch {
            val answer = requestAnswer(cleanQuestion)
            val loadingIndex = messages.indexOfLast { it.isLoading }
            if (loadingIndex >= 0) {
                messages[loadingIndex] = ChatMessage(text = answer, isUser = false)
            }
            isSending = false
        }
    }

    private suspend fun requestAnswer(question: String): String = withContext(Dispatchers.IO) {
        try {
            val rawResponse = apiService.sendSupervisorChat(
                ChatRequest(question = question)
            )
            val chatResponse = gson.fromJson(rawResponse, ChatResponse::class.java)
            chatResponse.displayText(rawResponse, gson)
        } catch (exception: Exception) {
            "Error al consultar la API: ${exception.localizedMessage ?: "int\u00e9ntalo nuevamente."}"
        }
    }
}
