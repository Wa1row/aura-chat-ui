package com.tirex.aichatui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tirex.aichatui.data.ChatStore
import com.tirex.aichatui.model.AccentPalette
import com.tirex.aichatui.model.AiModel
import com.tirex.aichatui.model.BubbleStyle
import com.tirex.aichatui.model.Chat
import com.tirex.aichatui.model.Message
import com.tirex.aichatui.model.Provider
import com.tirex.aichatui.model.Role
import com.tirex.aichatui.model.TextSizeOption
import com.tirex.aichatui.model.ThemeMode
import com.tirex.aichatui.model.aiModels
import com.tirex.aichatui.model.sampleChats
import com.tirex.aichatui.net.AiResult
import com.tirex.aichatui.net.ClaudeClient
import com.tirex.aichatui.net.GeminiClient
import com.tirex.aichatui.net.OpenAiClient
import com.tirex.aichatui.net.PollinationsClient
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val chats = mutableStateListOf<Chat>()

    var activeChatId by mutableStateOf<Long?>(null)
        private set

    var model by mutableStateOf(loadModel())
        private set

    var themeMode by mutableStateOf(loadEnum(KEY_THEME, ThemeMode.entries, ThemeMode.SYSTEM))
        private set

    var dynamicColor by mutableStateOf(prefs.getBoolean(KEY_DYNAMIC_COLOR, true))
        private set

    var accentPalette by mutableStateOf(loadEnum(KEY_PALETTE, AccentPalette.entries, AccentPalette.VIOLET))
        private set

    var textSizeOption by mutableStateOf(loadEnum(KEY_TEXT_SIZE, TextSizeOption.entries, TextSizeOption.MEDIUM))
        private set

    var bubbleStyle by mutableStateOf(loadEnum(KEY_BUBBLE_STYLE, BubbleStyle.entries, BubbleStyle.ROUND))
        private set

    var showTimestamps by mutableStateOf(prefs.getBoolean(KEY_SHOW_TIME, true))
        private set

    var apiKey by mutableStateOf(prefs.getString(KEY_API, "").orEmpty())
        private set

    var openAiKey by mutableStateOf(prefs.getString(KEY_API_OPENAI, "").orEmpty())
        private set

    var claudeKey by mutableStateOf(prefs.getString(KEY_API_CLAUDE, "").orEmpty())
        private set

    var typingChatId by mutableStateOf<Long?>(null)
        private set

    private var nextId = 1000L

    init {
        val rawChats = prefs.getString(KEY_CHATS, null)
        if (rawChats == null) {
            chats.addAll(sampleChats())
            persistChats()
        } else {
            chats.addAll(
                ChatStore.decode(rawChats).map { chat ->
                    if (chat.timestamp > 0L) chat.copy(group = groupLabel(chat.timestamp)) else chat
                },
            )
        }
        val maxStoredId = chats.maxOfOrNull { chat ->
            maxOf(chat.id, chat.messages.maxOfOrNull { it.id } ?: 0L)
        } ?: 0L
        nextId = maxOf(1000L, maxStoredId + 1)
    }

    val activeChat: Chat? get() = chats.firstOrNull { it.id == activeChatId }
    val messages: List<Message> get() = activeChat?.messages.orEmpty()
    val isTyping: Boolean get() = typingChatId != null && typingChatId == activeChatId
    val isBusy: Boolean get() = typingChatId != null

    fun hasKeyFor(provider: Provider): Boolean = when (provider) {
        Provider.FREE -> true
        Provider.GEMINI -> apiKey.isNotBlank()
        Provider.OPENAI -> openAiKey.isNotBlank()
        Provider.CLAUDE -> claudeKey.isNotBlank()
    }

    fun keyFor(provider: Provider): String = when (provider) {
        Provider.FREE -> ""
        Provider.GEMINI -> apiKey
        Provider.OPENAI -> openAiKey
        Provider.CLAUDE -> claudeKey
    }

    val canChat: Boolean get() = hasKeyFor(model.provider)

    val statusLabel: String
        get() = when {
            model.provider == Provider.FREE -> "бесплатно • без ключа"
            canChat -> "онлайн • ${model.provider.label}"
            else -> "нужен ключ ${model.provider.label}"
        }

    fun newChat() {
        activeChatId = null
    }

    fun openChat(id: Long) {
        activeChatId = id
    }

    fun deleteChat(id: Long) {
        if (chats.removeAll { it.id == id }) {
            if (activeChatId == id) activeChatId = null
            persistChats()
        }
    }

    fun clearChats() {
        chats.clear()
        activeChatId = null
        persistChats()
    }

    fun selectModel(value: AiModel) {
        model = value
        prefs.edit().putString(KEY_MODEL, value.id).apply()
    }

    fun updateThemeMode(value: ThemeMode) {
        themeMode = value
        prefs.edit().putString(KEY_THEME, value.name).apply()
    }

    fun updateDynamicColor(enabled: Boolean) {
        dynamicColor = enabled
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
    }

    fun updateAccentPalette(value: AccentPalette) {
        accentPalette = value
        prefs.edit().putString(KEY_PALETTE, value.name).apply()
    }

    fun updateTextSizeOption(value: TextSizeOption) {
        textSizeOption = value
        prefs.edit().putString(KEY_TEXT_SIZE, value.name).apply()
    }

    fun updateBubbleStyle(value: BubbleStyle) {
        bubbleStyle = value
        prefs.edit().putString(KEY_BUBBLE_STYLE, value.name).apply()
    }

    fun updateShowTimestamps(enabled: Boolean) {
        showTimestamps = enabled
        prefs.edit().putBoolean(KEY_SHOW_TIME, enabled).apply()
    }

    fun updateApiKey(value: String) {
        val clean = value.trim()
        apiKey = clean
        prefs.edit().putString(KEY_API, clean).apply()
    }

    fun updateOpenAiKey(value: String) {
        val clean = value.trim()
        openAiKey = clean
        prefs.edit().putString(KEY_API_OPENAI, clean).apply()
    }

    fun updateClaudeKey(value: String) {
        val clean = value.trim()
        claudeKey = clean
        prefs.edit().putString(KEY_API_CLAUDE, clean).apply()
    }

    fun sendMessage(raw: String) {
        val text = raw.trim()
        if (text.isEmpty() || isBusy) return
        val now = nowTime()
        val nowMillis = System.currentTimeMillis()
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
                    group = groupLabel(nowMillis),
                    messages = listOf(Message(nextId++, Role.USER, text, now)),
                    timestamp = nowMillis,
                ),
            )
            activeChatId = chatId
            persistChats()
        } else {
            chatId = current.id
            updateChat(chatId) {
                it.copy(
                    messages = it.messages + Message(nextId++, Role.USER, text, now),
                    preview = text,
                    updatedAt = now,
                    group = groupLabel(nowMillis),
                    timestamp = nowMillis,
                )
            }
        }

        val history = chats.firstOrNull { it.id == chatId }?.messages.orEmpty()
        val chosenModel = model
        val provider = chosenModel.provider
        val key = keyFor(provider)

        typingChatId = chatId
        viewModelScope.launch {
            val reply = if (!hasKeyFor(provider)) {
                missingKeyReply(provider)
            } else {
                val result = when (provider) {
                    Provider.FREE -> PollinationsClient.generateContent(chosenModel.id, history)
                    Provider.GEMINI -> GeminiClient.generateContent(key, chosenModel.id, history)
                    Provider.OPENAI -> OpenAiClient.generateContent(key, chosenModel.id, history)
                    Provider.CLAUDE -> ClaudeClient.generateContent(key, chosenModel.id, history)
                }
                when (result) {
                    is AiResult.Success -> result.text
                    is AiResult.Error -> "Не получилось получить ответ ${provider.label}: ${result.message}"
                }
            }
            val replyMillis = System.currentTimeMillis()
            updateChat(chatId) { chat ->
                chat.copy(
                    messages = chat.messages + Message(
                        id = nextId++,
                        role = Role.ASSISTANT,
                        text = reply,
                        time = nowTime(),
                        model = chosenModel.name,
                    ),
                    preview = reply.lineSequence().firstOrNull().orEmpty().take(72),
                    updatedAt = nowTime(),
                    group = groupLabel(replyMillis),
                    timestamp = replyMillis,
                )
            }
            if (typingChatId == chatId) typingChatId = null
        }
    }

    private fun missingKeyReply(provider: Provider): String = when (provider) {
        Provider.GEMINI ->
            "API-ключ Gemini не задан. Открой «Настройки» → «API-ключи», вставь ключ из Google AI Studio " +
                "(aistudio.google.com/apikey) — или выбери бесплатную Aura Free."
        Provider.OPENAI ->
            "API-ключ ChatGPT (OpenAI) не задан. Открой «Настройки» → «API-ключи», вставь ключ с " +
                "platform.openai.com/api-keys — или выбери бесплатную Aura Free."
        Provider.CLAUDE ->
            "API-ключ Claude (Anthropic) не задан. Открой «Настройки» → «API-ключи», вставь ключ из " +
                "console.anthropic.com — или выбери бесплатную Aura Free."
        Provider.FREE -> "Бесплатная модель временно недоступна. Попробуй позже."
    }

    private fun updateChat(id: Long, transform: (Chat) -> Chat) {
        val index = chats.indexOfFirst { it.id == id }
        if (index >= 0) {
            chats[index] = transform(chats[index])
            persistChats()
        }
    }

    private fun persistChats() {
        prefs.edit().putString(KEY_CHATS, ChatStore.encode(chats)).apply()
    }

    private fun makeTitle(text: String): String {
        val flat = text.replace('\n', ' ').trim()
        return if (flat.length <= 30) flat else flat.take(30).trimEnd() + "…"
    }

    private fun nowTime(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    private fun groupLabel(timestamp: Long): String {
        if (timestamp <= 0L) return "Сегодня"
        val now = Calendar.getInstance()
        val then = Calendar.getInstance().apply { timeInMillis = timestamp }
        if (now.get(Calendar.YEAR) == then.get(Calendar.YEAR)) {
            val dayDiff = now.get(Calendar.DAY_OF_YEAR) - then.get(Calendar.DAY_OF_YEAR)
            if (dayDiff <= 0) return "Сегодня"
            if (dayDiff == 1) return "Вчера"
        }
        return SimpleDateFormat("d MMMM", Locale.forLanguageTag("ru")).format(Date(timestamp))
    }

    private fun loadModel(): AiModel {
        val savedId = prefs.getString(KEY_MODEL, null) ?: return aiModels.first()
        return aiModels.firstOrNull { it.id == savedId } ?: aiModels.first()
    }

    private fun <T : Enum<T>> loadEnum(key: String, values: List<T>, default: T): T {
        val saved = prefs.getString(key, null)
        return values.firstOrNull { it.name == saved } ?: default
    }

    companion object {
        private const val PREFS_NAME = "aura_prefs"
        private const val KEY_API = "gemini_api_key"
        private const val KEY_API_OPENAI = "openai_api_key"
        private const val KEY_API_CLAUDE = "claude_api_key"
        private const val KEY_MODEL = "selected_model"
        private const val KEY_CHATS = "chats_json"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_DYNAMIC_COLOR = "dynamic_color"
        private const val KEY_PALETTE = "accent_palette"
        private const val KEY_TEXT_SIZE = "chat_text_size"
        private const val KEY_BUBBLE_STYLE = "bubble_style"
        private const val KEY_SHOW_TIME = "show_timestamps"
    }
}
