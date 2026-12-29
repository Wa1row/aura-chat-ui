package com.tirex.aichatui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tirex.aichatui.model.AiModel
import com.tirex.aichatui.model.Chat
import com.tirex.aichatui.model.Message
import com.tirex.aichatui.model.Role
import com.tirex.aichatui.model.ThemeMode
import com.tirex.aichatui.model.aiModels
import com.tirex.aichatui.model.sampleChats
import com.tirex.aichatui.net.GeminiClient
import com.tirex.aichatui.net.GeminiResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val chats = mutableStateListOf<Chat>().apply { addAll(sampleChats()) }

    var activeChatId by mutableStateOf<Long?>(null)
        private set

    var model by mutableStateOf(aiModels.first())
        private set

    var themeMode by mutableStateOf(ThemeMode.SYSTEM)
        private set

    var dynamicColor by mutableStateOf(true)
        private set

    var apiKey by mutableStateOf(prefs.getString(KEY_API, "").orEmpty())
        private set

    var typingChatId by mutableStateOf<Long?>(null)
        private set

    private var nextId = 1000L

    val activeChat: Chat? get() = chats.firstOrNull { it.id == activeChatId }
    val messages: List<Message> get() = activeChat?.messages.orEmpty()
    val isTyping: Boolean get() = typingChatId != null && typingChatId == activeChatId
    val isBusy: Boolean get() = typingChatId != null
    val hasApiKey: Boolean get() = apiKey.isNotBlank()

    fun newChat() {
        activeChatId = null
    }

    fun openChat(id: Long) {
        activeChatId = id
    }

    fun deleteChat(id: Long) {
        chats.removeAll { it.id == id }
        if (activeChatId == id) activeChatId = null
    }

    fun selectModel(value: AiModel) {
        model = value
    }

    fun updateThemeMode(value: ThemeMode) {
        themeMode = value
    }

    fun updateDynamicColor(enabled: Boolean) {
        dynamicColor = enabled
    }

    fun updateApiKey(value: String) {
        val clean = value.trim()
        apiKey = clean
        prefs.edit().putString(KEY_API, clean).apply()
    }

    fun sendMessage(raw: String) {
        val text = raw.trim()
        if (text.isEmpty() || isBusy) return
        val now = nowTime()
        val current = activeChat
        val chatId: Long
        if (current == null) {
            chatId = nextId++
            chats.add(
                0,
                Chat(
                    id = chatId,
                    title = makeTitle(text),
                    preview = text,
                    updatedAt = now,
                    group = "Сегодня",
                    messages = listOf(Message(nextId++, Role.USER, text, now)),
                ),
            )
            activeChatId = chatId
        } else {
            chatId = current.id
            updateChat(chatId) {
                it.copy(
                    messages = it.messages + Message(nextId++, Role.USER, text, now),
                    preview = text,
                    updatedAt = now,
                    group = "Сегодня",
                )
            }
        }

        val history = chats.firstOrNull { it.id == chatId }?.messages.orEmpty()
        val key = apiKey
        val chosenModel = model

        typingChatId = chatId
        viewModelScope.launch {
            val reply = if (key.isBlank()) {
                NO_KEY_REPLY
            } else {
                when (val result = GeminiClient.generateContent(key, chosenModel.id, history)) {
                    is GeminiResult.Success -> result.text
                    is GeminiResult.Error -> "Не получилось получить ответ Gemini: ${result.message}"
                }
            }
            updateChat(chatId) { chat ->
                chat.copy(
                    messages = chat.messages + Message(nextId++, Role.ASSISTANT, reply, nowTime()),
                    preview = reply.lineSequence().firstOrNull().orEmpty().take(72),
                    updatedAt = nowTime(),
                    group = "Сегодня",
                )
            }
            if (typingChatId == chatId) typingChatId = null
        }
    }

    private fun updateChat(id: Long, transform: (Chat) -> Chat) {
        val index = chats.indexOfFirst { it.id == id }
        if (index >= 0) chats[index] = transform(chats[index])
    }

    private fun makeTitle(text: String): String {
        val flat = text.replace('\n', ' ').trim()
        return if (flat.length <= 30) flat else flat.take(30).trimEnd() + "…"
    }

    private fun nowTime(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    companion object {
        private const val PREFS_NAME = "aura_prefs"
        private const val KEY_API = "gemini_api_key"
        private const val NO_KEY_REPLY =
            "API-ключ Gemini не задан. Открой «Настройки», вставь ключ из Google AI Studio " +
                "(aistudio.google.com/apikey) и нажми «Сохранить» — после этого я смогу отвечать."
    }
}
