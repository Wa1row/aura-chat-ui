package com.tirex.aichatui.net

import com.tirex.aichatui.model.Message

object PollinationsClient {

    private const val ENDPOINT = "https://text.pollinations.ai/openai"
    private const val LABEL = "Aura Free"

    suspend fun generateContent(model: String, messages: List<Message>): AiResult =
        OpenAiCompat.chat(
            url = ENDPOINT,
            label = LABEL,
            model = model,
            messages = messages,
            headers = emptyMap(),
        )
}
