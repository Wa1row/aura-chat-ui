package com.tirex.aichatui.net

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

internal data class HttpResult(val code: Int, val body: String)

internal object HttpJson {

    private const val CONNECT_TIMEOUT_MS = 30_000
    private const val READ_TIMEOUT_MS = 120_000
    private const val ERROR_DETAIL_LIMIT = 300

    @Throws(IOException::class)
    fun post(url: String, headers: Map<String, String>, body: String): HttpResult {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            headers.forEach { (name, value) -> setRequestProperty(name, value) }
        }
        try {
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            return HttpResult(code, response)
        } finally {
            connection.disconnect()
        }
    }

    fun errorDetail(response: String, limit: Int = ERROR_DETAIL_LIMIT): String {
        val root = runCatching { JSONObject(response) }.getOrNull()
        val errorValue = root?.opt("error")
        val apiMessage = when (errorValue) {
            is JSONObject -> errorValue.optString("message", "")
            is String -> errorValue
            null -> ""
            else -> errorValue.toString()
        }
        return apiMessage.ifBlank { response }.trim().take(limit)
    }

    fun statusError(label: String, code: Int, response: String): String {
        val detail = errorDetail(response)
        return when (code) {
            401, 403 -> "$label не принял API-ключ ($code). $detail".trim()
            429 -> "Лимит $label исчерпан ($code). Попробуй позже. $detail".trim()
            404 -> "$label: модель недоступна ($code). $detail".trim()
            else -> "$label API ($code): $detail".trim()
        }
    }
}
