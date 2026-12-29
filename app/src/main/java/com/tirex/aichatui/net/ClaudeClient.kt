package com.tirex.aichatui.net

import com.tirex.aichatui.model.Message
import com.tirex.aichatui.model.Role
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

object ClaudeClient {

    private const val ENDPOINT = "https://api.anthropic.com/v1/messages"
    private const val API_VERSION = "2023-06-01"
    private const val MAX_TOKENS = 8192
    private const val LABEL = "Claude"
    private const val ERROR_DETAIL_LIMIT = 300

    suspend fun generateContent(apiKey: String, model: String, messages: List<Message>): AiResult =
        withContext(Dispatchers.IO) {
            try {
                val payload = JSONObject()
                    .put("model", model)
                    .put("max_tokens", MAX_TOKENS)
                    .put("system", SYSTEM_PROMPT)
                    .put("messages", buildMessages(messages))
                val result = HttpJson.post(
                    ENDPOINT,
                    mapOf(
                        "x-api-key" to apiKey,
                        "anthropic-version" to API_VERSION,
                    ),
                    payload.toString(),
                )
                if (result.code !in 200..299) {
                    return@withContext AiResult.Error(errorMessage(result.code, result.body))
                }
                val text = extractText(result.body)
                if (text.isNullOrBlank()) {
                    return@withContext AiResult.Error(noTextMessage(result.body))
                }
                AiResult.Success(text.trim())
            } catch (e: IOException) {
                AiResult.Error("нет соединения: ${e.localizedMessage ?: "сеть недоступна"}")
            } catch (e: Exception) {
                AiResult.Error(e.localizedMessage ?: "неизвестная ошибка")
            }
        }

    internal fun buildMessages(messages: List<Message>): JSONArray {
        val array = JSONArray()
        var lastName: String? = null
        messages.forEach { message ->
            val role = if (message.role == Role.USER) "user" else "assistant"
            if (array.length() == 0) {
                if (role != "user") return@forEach
                array.put(JSONObject().put("role", role).put("content", message.text))
                lastName = role
                return@forEach
            }
            if (role == lastName) {
                val previous = array.optJSONObject(array.length() - 1)
                val merged = previous?.optString("content", "").orEmpty()
                previous?.put("content", merged + "\n\n" + message.text)
            } else {
                array.put(JSONObject().put("role", role).put("content", message.text))
                lastName = role
            }
        }
        return array
    }

    private fun extractText(response: String): String? {
        val root = runCatching { JSONObject(response) }.getOrNull() ?: return null
        val blocks = root.optJSONArray("content") ?: return null
        val text = StringBuilder()
        for (i in 0 until blocks.length()) {
            val block = blocks.optJSONObject(i) ?: continue
            if (block.optString("type", "") == "text") {
                val chunk = block.optString("text", "")
                if (chunk.isNotEmpty()) text.append(chunk)
            }
        }
        return text.toString()
    }

    private fun errorMessage(code: Int, response: String): String {
        val detail = HttpJson.errorDetail(response, ERROR_DETAIL_LIMIT)
        return when (code) {
            401, 403 -> "Claude не принял API-ключ ($code). $detail".trim()
            429 -> "Лимит Claude исчерпан ($code). Попробуй позже. $detail".trim()
            else -> "Claude API ($code): $detail".trim()
        }
    }

    private fun noTextMessage(response: String): String {
        val root = runCatching { JSONObject(response) }.getOrNull()
        val stopReason = root?.optString("stop_reason", "").orEmpty()
        if (stopReason.isNotBlank() && stopReason != "null" && stopReason != "end_turn") {
            return "Claude не вернул текст (stop_reason: $stopReason)"
        }
        return "Claude вернул пустой ответ"
    }
}
