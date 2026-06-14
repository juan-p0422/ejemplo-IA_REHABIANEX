package com.example.ejemplo_rehabianex.model

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class ChatRequest(
    @SerializedName("supervisor_uid")
    val supervisorUid: String = "supervisor_001",
    val question: String,
    val mode: String = "ai"
)

data class ChatResponse(
    val answer: JsonElement? = null,
    val response: JsonElement? = null,
    val message: JsonElement? = null,
    val data: JsonElement? = null
) {
    fun displayText(rawJson: JsonElement?, gson: Gson = Gson()): String {
        return listOf(answer, response, message, data)
            .firstNotNullOfOrNull { it?.asDisplayString(gson) }
            ?: rawJson?.let { gson.toJson(it) }
            ?: "No se recibi\u00f3 respuesta de la API."
    }
}

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val isLoading: Boolean = false
)

private fun JsonElement.asDisplayString(gson: Gson): String? {
    if (isJsonNull) return null
    if (isJsonPrimitive && asJsonPrimitive.isString) return asString
    return gson.toJson(this)
}
