package com.tirex.aichatui.net

import com.tirex.aichatui.model.Message
import com.tirex.aichatui.model.Role
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

internal object OpenAiCompat {

    suspend fun chat(
        url: String,
        label: String,
        model: String,
        messages: List<Message>,
        headers: Map<String, String>,
    ): AiResult = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject()
                .put("model", model)
                .put("messages", buildMessages(messages))
            val result = HttpJson.post(url, headers, payload.toString())
            if (result.code !in 200..299) {
                return@withContext AiResult.Error(HttpJson.statusError(label, result.code, result.body))
            }
            val text = extractText(result.body)
            if (text.isNullOrBlank()) {
                return@withContext AiResult.Error("$label вернул пустой ответ")
            }
            AiResult.Success(text.trim())
        } catch (e: IOException) {
            AiResult.Error("нет соединения: ${e.localizedMessage ?: "сеть недоступна"}")
        } catch (e: Exception) {
            AiResult.Error(e.localizedMessage ?: "неизвестная ошибка")
        }
    }

    private fun buildMessages(messages: List<Message>): JSONArray {
        val array = JSONArray()
        array.put(JSONObject().put("role", "system").put("content", SYSTEM_PROMPT))
        messages.forEach { message ->
            val role = if (message.role == Role.USER) "user" else "assistant"
            array.put(JSONObject().put("role", role).put("content", message.text))
        }
        return array
    }

    private fun extractText(response: String): String? {
        val root = runCatching { JSONObject(response) }.getOrNull() ?: return null
        val message = root.optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message") ?: return null
        return when (val content = message.opt("content")) {
            is String -> content
            is JSONArray -> buildString {
                for (i in 0 until content.length()) {
                    val part = content.optJSONObject(i) ?: continue
                    val type = part.optString("type", "text")
                    if (type == "text" || type == "output_text") append(part.optString("text", ""))
                }
            }
            else -> null
        }
    }
}
