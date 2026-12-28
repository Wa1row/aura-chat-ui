package com.tirex.aichatui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tirex.aichatui.model.AiModel
import com.tirex.aichatui.model.Chat
import com.tirex.aichatui.model.Message
import com.tirex.aichatui.model.Role
import com.tirex.aichatui.model.ThemeMode
import com.tirex.aichatui.model.aiModels
import com.tirex.aichatui.model.sampleChats
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    val chats = mutableStateListOf<Chat>().apply { addAll(sampleChats()) }

    var activeChatId by mutableStateOf<Long?>(null)
        private set

    var model by mutableStateOf(aiModels.first())
        private set

    var themeMode by mutableStateOf(ThemeMode.SYSTEM)
        private set

    var dynamicColor by mutableStateOf(true)
        private set

    var typingChatId by mutableStateOf<Long?>(null)
        private set

    private var nextId = 1000L

    val activeChat: Chat? get() = chats.firstOrNull { it.id == activeChatId }
    val messages: List<Message> get() = activeChat?.messages.orEmpty()
    val isTyping: Boolean get() = typingChatId != null && typingChatId == activeChatId
    val isBusy: Boolean get() = typingChatId != null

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

        typingChatId = chatId
        val chosenModel = model
        viewModelScope.launch {
            delay(1200)
            val reply = demoReply(text, chosenModel)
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

    private fun demoReply(prompt: String, chosen: AiModel): String {
        val q = prompt.lowercase()
        return when {
            q.startsWith("привет") || q.startsWith("здравств") ||
                q.startsWith("hi") || q.startsWith("hello") ->
                "Привет! Я Aura — демо-интерфейс будущего AI-чата. Напиши вопрос, и я покажу, как выглядит ответ. Сейчас выбрана модель ${chosen.name}."

            "kotlin" in q || "compose" in q || "код" in q ->
                "Держи небольшой пример на Kotlin:\n\n```kotlin\n@Composable\nfun Greeting(name: String) {\n    Surface(\n        shape = RoundedCornerShape(24.dp),\n        color = MaterialTheme.colorScheme.primaryContainer,\n    ) {\n        Text(\n            text = \"Привет, \" + name,\n            modifier = Modifier.padding(16.dp),\n        )\n    }\n}\n```\n\nЭто демо-ответ: позже здесь будет вызов реальной модели ${chosen.name}."

            "flow" in q ->
                "Flow — холодный поток: код внутри выполняется только при подписке. StateFlow — горячий: хранит последнее состояние и сразу отдаёт его новым подписчикам.\n\n• Flow — для разовых запросов: сеть, база.\n• StateFlow — для UI-состояния.\n• SharedFlow — для событий без стартового значения.\n\nВ демо-режиме ответы заготовлены, реальная модель появится позже."

            "план" in q || "учёб" in q || "учеб" in q || "android" in q ->
                "Примерный план на 4 недели:\n\n1. Kotlin: синтаксис, классы, лямбды.\n2. Coroutines и Flow.\n3. Jetpack Compose: состояние, списки, навигация.\n4. Room, Retrofit, ViewModel и первое приложение.\n\nКаждый день — 1–2 часа практики, в конце недели — маленький проект."

            else ->
                "Это демо-режим интерфейса: настоящая модель пока не подключена. Ты написал: «$prompt».\n\nКогда подключишь backend, сюда будет приходить ответ выбранной модели (${chosen.name}). Пока можно проверить пузыри, код-блоки, анимацию печати и историю чатов."
        }
    }
}
