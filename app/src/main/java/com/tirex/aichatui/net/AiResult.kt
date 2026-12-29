package com.tirex.aichatui.net

sealed interface AiResult {
    data class Success(val text: String) : AiResult
    data class Error(val message: String) : AiResult
}

internal const val SYSTEM_PROMPT =
    "Ты Aura — умный и дружелюбный AI-ассистент в мобильном приложении. " +
        "Отвечай на языке пользователя. Будь конкретным: примеры кода оформляй " +
        "в markdown-блоках с указанием языка."
