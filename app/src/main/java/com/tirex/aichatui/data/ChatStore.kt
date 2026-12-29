package com.tirex.aichatui.data

import com.tirex.aichatui.model.Chat
import com.tirex.aichatui.model.Message
import com.tirex.aichatui.model.Role
import org.json.JSONArray
import org.json.JSONObject

object ChatStore {

    fun encode(chats: List<Chat>): String {
        val array = JSONArray()
        chats.forEach { chat ->
            val messages = JSONArray()
            chat.messages.forEach { message ->
                val encoded = JSONObject()
                    .put("id", message.id)
                    .put("role", message.role.name)
                    .put("text", message.text)
                    .put("time", message.time)
                message.model?.let { encoded.put("model", it) }
                messages.put(encoded)
            }
            array.put(
                JSONObject()
                    .put("id", chat.id)
                    .put("title", chat.title)
                    .put("preview", chat.preview)
                    .put("updatedAt", chat.updatedAt)
                    .put("group", chat.group)
                    .put("timestamp", chat.timestamp)
                    .put("messages", messages),
            )
        }
        return array.toString()
    }

    fun decode(raw: String): List<Chat> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val messagesArray = obj.optJSONArray("messages") ?: JSONArray()
                    val messages = buildList {
                        for (j in 0 until messagesArray.length()) {
                            val item = messagesArray.optJSONObject(j) ?: continue
                            val role = runCatching {
                                Role.valueOf(item.optString("role", Role.USER.name))
                            }.getOrDefault(Role.USER)
                            add(
                                Message(
                                    id = item.optLong("id", 0L),
                                    role = role,
                                    text = item.optString("text", ""),
                                    time = item.optString("time", ""),
                                    model = item.optString("model", "").takeIf { it.isNotBlank() },
                                ),
                            )
                        }
                    }
                    add(
                        Chat(
                            id = obj.optLong("id", 0L),
                            title = obj.optString("title", ""),
                            preview = obj.optString("preview", ""),
                            updatedAt = obj.optString("updatedAt", ""),
                            group = obj.optString("group", "Сегодня"),
                            messages = messages,
                            timestamp = obj.optLong("timestamp", 0L),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
