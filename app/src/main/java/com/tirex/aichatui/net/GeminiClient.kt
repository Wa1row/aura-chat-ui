package com.tirex.aichatui.net

import com.tirex.aichatui.model.Message
import com.tirex.aichatui.model.Role
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

sealed interface GeminiResult {
    data class Success(val text: String) : GeminiResult
    data class Error(val message: String) : GeminiResult
}

object GeminiClient {

    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/"
    private const val CONNECT_TIMEOUT_MS = 30_000
    private const val READ_TIMEOUT_MS = 120_000
    private const val ERROR_DETAIL_LIMIT = 300
    private const val TEMPERATURE = 0.8

    private const val SYSTEM_PROMPT =
        "Ты Aura — умный и дружелюбный AI-ассистент в мобильном приложении. " +
            "Отвечай на языке пользователя. Будь конкретным: примеры кода оформляй " +
            "в markdown-блоках с указанием языка."

    suspend fun generateContent(
        apiKey: String,
        model: String,
        messages: List<Message>,
    ): GeminiResult = withContext(Dispatchers.IO) {
        try {
            val requestBody = buildRequestBody(messages).toString().toByteArray(Charsets.UTF_8)
            val connection = (URL(BASE_URL + model + ":generateContent").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("x-goog-api-key", apiKey)
            }
            try {
                connection.outputStream.use { it.write(requestBody) }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val response = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                if (code !in 200..299) {
                    return@withContext GeminiResult.Error(errorMessage(code, response))
                }
                val text = extractText(response)
                if (text.isNullOrBlank()) {
                    return@withContext GeminiResult.Error(noTextMessage(response))
                }
                GeminiResult.Success(text.trim())
            } finally {
                connection.disconnect()
            }
        } catch (e: IOException) {
            GeminiResult.Error("нет соединения: ${e.localizedMessage ?: "сеть недоступна"}")
        } catch (e: Exception) {
            GeminiResult.Error(e.localizedMessage ?: "неизвестная ошибка")
        }
    }

    internal fun buildRequestBody(messages: List<Message>): JSONObject {
        val contents = JSONArray()
        messages.forEach { message ->
            val role = if (message.role == Role.USER) "user" else "model"
            contents.put(
                JSONObject()
                    .put("role", role)
                    .put("parts", JSONArray().put(JSONObject().put("text", message.text))),
            )
        }
        val systemInstruction = JSONObject()
            .put("parts", JSONArray().put(JSONObject().put("text", SYSTEM_PROMPT)))
        return JSONObject()
            .put("system_instruction", systemInstruction)
            .put("contents", contents)
            .put("generationConfig", JSONObject().put("temperature", TEMPERATURE))
    }

    private fun extractText(response: String): String? {
        val root = runCatching { JSONObject(response) }.getOrNull() ?: return null
        val candidate = root.optJSONArray("candidates")?.optJSONObject(0) ?: return null
        val parts = candidate.optJSONObject("content")?.optJSONArray("parts") ?: return null
        val text = StringBuilder()
        for (i in 0 until parts.length()) {
            val part = parts.optJSONObject(i) ?: continue
            if (part.optBoolean("thought", false)) continue
            val chunk = part.optString("text", "")
            if (chunk.isNotEmpty()) text.append(chunk)
        }
        return text.toString()
    }

    private fun errorMessage(code: Int, response: String): String {
        val apiMessage = runCatching {
            JSONObject(response).optJSONObject("error")?.optString("message", "").orEmpty()
        }.getOrDefault("").take(ERROR_DETAIL_LIMIT)
        val detail = apiMessage.ifBlank { response.take(ERROR_DETAIL_LIMIT) }
        return when (code) {
            401, 403 -> "Gemini не принял API-ключ ($code). $detail".trim()
            429 -> "Лимит Gemini исчерпан ($code). Попробуй позже. $detail".trim()
            else -> "Gemini API ($code): $detail".trim()
        }
    }

    private fun noTextMessage(response: String): String {
        val root = runCatching { JSONObject(response) }.getOrNull() ?: return "Gemini вернул пустой ответ"
        val blockReason = root.optJSONObject("promptFeedback")?.optString("blockReason", "").orEmpty()
        if (blockReason.isNotBlank() && blockReason != "null") {
            return "Запрос заблокирован Gemini: $blockReason"
        }
        val finishReason = root.optJSONArray("candidates")?.optJSONObject(0)
            ?.optString("finishReason", "").orEmpty()
        if (finishReason.isNotBlank() && finishReason != "STOP" && finishReason != "null") {
            return "Gemini не вернул текст (finishReason: $finishReason)"
        }
        return "Gemini вернул пустой ответ"
    }
}
