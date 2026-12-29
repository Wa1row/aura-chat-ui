package com.tirex.aichatui.net

import com.tirex.aichatui.model.Message

object OpenAiClient {

    private const val ENDPOINT = "https://api.openai.com/v1/chat/completions"
    private const val LABEL = "OpenAI"

    suspend fun generateContent(apiKey: String, model: String, messages: List<Message>): AiResult =
        OpenAiCompat.chat(
            url = ENDPOINT,
            label = LABEL,
            model = model,
            messages = messages,
            headers = mapOf("Authorization" to "Bearer $apiKey"),
        )
}
