package com.tirex.aichatui.model

enum class Role { USER, ASSISTANT }

enum class Provider(
    val label: String,
    val hint: String,
    val keyTitle: String,
    val keyPlaceholder: String,
    val keyUrl: String,
    val keySite: String,
) {
    FREE(
        label = "Бесплатно",
        hint = "Без ключа и регистрации, есть лимит запросов",
        keyTitle = "",
        keyPlaceholder = "",
        keyUrl = "",
        keySite = "",
    ),
    GEMINI(
        label = "Gemini",
        hint = "Нужен API-ключ Google AI Studio",
        keyTitle = "API-ключ Gemini",
        keyPlaceholder = "AIza…",
        keyUrl = "https://aistudio.google.com/apikey",
        keySite = "aistudio.google.com/apikey",
    ),
    OPENAI(
        label = "ChatGPT",
        hint = "Нужен API-ключ OpenAI Platform",
        keyTitle = "API-ключ ChatGPT (OpenAI)",
        keyPlaceholder = "sk-…",
        keyUrl = "https://platform.openai.com/api-keys",
        keySite = "platform.openai.com/api-keys",
    ),
    CLAUDE(
        label = "Claude",
        hint = "Нужен API-ключ Anthropic Console",
        keyTitle = "API-ключ Claude (Anthropic)",
        keyPlaceholder = "sk-ant-…",
        keyUrl = "https://console.anthropic.com/settings/keys",
        keySite = "console.anthropic.com/settings/keys",
    ),
}

enum class ThemeMode(val label: String) {
    SYSTEM("Система"),
    LIGHT("Светлая"),
    DARK("Тёмная"),
}

enum class AccentPalette(val label: String) {
    VIOLET("Фиолетовая"),
    BLUE("Синяя"),
    GREEN("Зелёная"),
    ORANGE("Оранжевая"),
    PINK("Розовая"),
    TEAL("Бирюзовая"),
}

enum class TextSizeOption(val label: String, val scale: Float) {
    SMALL("Мелкий", 0.88f),
    MEDIUM("Обычный", 1.0f),
    LARGE("Крупный", 1.15f),
}

enum class BubbleStyle(val label: String, val cornerDp: Int) {
    ROUND("Мягкие", 24),
    CLASSIC("Обычные", 18),
    SQUARE("Строгие", 12),
}

data class Message(
    val id: Long,
    val role: Role,
    val text: String,
    val time: String,
    val model: String? = null,
)

data class Chat(
    val id: Long,
    val title: String,
    val preview: String,
    val updatedAt: String,
    val group: String,
    val messages: List<Message> = emptyList(),
    val timestamp: Long = 0L,
)

data class AiModel(
    val id: String,
    val name: String,
    val tagline: String,
    val provider: Provider,
    val badge: String? = null,
)

val aiModels: List<AiModel> = listOf(
    // Бесплатно, без ключа
    AiModel(
        id = "openai-fast",
        name = "Aura Free",
        tagline = "Бесплатно, без ключа · лимит запросов с одного IP",
        provider = Provider.FREE,
        badge = "Без ключа",
    ),
    // Gemini
    AiModel(
        id = "gemini-3.8-flash",
        name = "Gemini 3.8 Flash",
        tagline = "Быстрая модель для повседневных задач",
        provider = Provider.GEMINI,
    ),
    AiModel(
        id = "gemini-4-hydrogen",
        name = "Gemini 4 Hydrogen",
        tagline = "Флагман Gemini 4 для сложных задач и кода",
        provider = Provider.GEMINI,
    ),
    AiModel(
        id = "gemini-helium",
        name = "Gemini Helium",
        tagline = "Новинка Gemini 4: умная и быстрая",
        provider = Provider.GEMINI,
    ),
    AiModel(
        id = "gemini-3.5-flash-lite",
        name = "Gemini 3.5 Flash-Lite",
        tagline = "Максимально лёгкая и быстрая",
        provider = Provider.GEMINI,
    ),
    // OpenAI / ChatGPT
    AiModel(
        id = "gpt-6.2-sol",
        name = "GPT-6.2 Sol",
        tagline = "Баланс скорости и интеллекта",
        provider = Provider.OPENAI,
        badge = "Рекомендуем",
    ),
    AiModel(
        id = "gpt-6.3-astra",
        name = "GPT-6.3 Astra",
        tagline = "Флагман OpenAI для сложных задач",
        provider = Provider.OPENAI,
    ),
    AiModel(
        id = "gpt-6.1-terra",
        name = "GPT-6.1 Terra",
        tagline = "Быстрая и точная для повседневных задач",
        provider = Provider.OPENAI,
    ),
    AiModel(
        id = "gpt-6-luna",
        name = "GPT-6 Luna",
        tagline = "Самая экономичная и быстрая",
        provider = Provider.OPENAI,
    ),
    // Claude / Anthropic
    AiModel(
        id = "claude-sonnet-5-6",
        name = "Claude Sonnet 5.6",
        tagline = "Лучший баланс скорости и ума",
        provider = Provider.CLAUDE,
        badge = "Рекомендуем",
    ),
    AiModel(
        id = "claude-opus-5-6",
        name = "Claude Opus 5.6",
        tagline = "Флагман Anthropic для сложных задач",
        provider = Provider.CLAUDE,
    ),
    AiModel(
        id = "claude-fable-5-2",
        name = "Claude Fable 5.2",
        tagline = "Максимальный интеллект для долгих задач",
        provider = Provider.CLAUDE,
    ),
    AiModel(
        id = "claude-haiku-5-5",
        name = "Claude Haiku 5.5",
        tagline = "Быстрая и дешёвая",
        provider = Provider.CLAUDE,
    ),
)

fun modelsFor(provider: Provider): List<AiModel> = aiModels.filter { it.provider == provider }

fun sampleChats(): List<Chat> {
    val now = System.currentTimeMillis()
    val minute = 60_000L
    val day = 24 * 60 * minute
    return listOf(
        Chat(
            id = 1L,
            title = "Идеи для Material You",
            preview = "Поле — pill 28 dp, кнопка — FilledIconButton…",
            updatedAt = "12:40",
            group = "Сегодня",
            timestamp = now - 42 * minute,
            messages = listOf(
                Message(11L, Role.USER, "Привет! Помоги придумать, как сделать AI-чат в стиле Material You.", "12:38"),
                Message(
                    12L,
                    Role.ASSISTANT,
                    "Отличный старт. В Material You главное — не «украшать», а строить иерархию из тональных поверхностей.\n\n• Динамические цвета из обоев (dynamicLightColorScheme / dynamicDarkColorScheme) на Android 12+.\n• Большие скругления: 24–28 dp для карточек и поля ввода.\n• Тональные поверхности surfaceContainer / surfaceContainerHigh вместо теней.\n• Пузыри пользователя — primaryContainer, ответы — surfaceContainerHigh.",
                    "12:39",
                ),
                Message(13L, Role.USER, "Покажи минимальный composable для поля ввода.", "12:40"),
                Message(
                    14L,
                    Role.ASSISTANT,
                    "Вот компактный вариант:\n\n```kotlin\n@Composable\nfun ChatInput(onSend: (String) -> Unit) {\n    var text by remember { mutableStateOf(\"\") }\n    Surface(\n        shape = RoundedCornerShape(28.dp),\n        color = MaterialTheme.colorScheme.surfaceContainerHighest,\n    ) {\n        Row(verticalAlignment = Alignment.CenterVertically) {\n            TextField(text, { text = it }, modifier = Modifier.weight(1f))\n            FilledIconButton(onClick = { onSend(text); text = \"\" }) {\n                Icon(Icons.Rounded.ArrowUpward, contentDescription = \"Отправить\")\n            }\n        }\n    }\n}\n```\n\nПоле — pill 28 dp, кнопка — FilledIconButton. Внутри пузыря достаточно maxLines = 5.",
                    "12:40",
                ),
            ),
        ),
        Chat(
            id = 2L,
            title = "Kotlin: Flow или StateFlow?",
            preview = "Flow — холодный поток, StateFlow — горячий…",
            updatedAt = "18:13",
            group = "Вчера",
            timestamp = now - day,
            messages = listOf(
                Message(21L, Role.USER, "В чём разница между Flow и StateFlow? Коротко.", "18:12"),
                Message(
                    22L,
                    Role.ASSISTANT,
                    "Flow — холодный поток: код выполняется только при подписке. StateFlow — горячий: хранит последнее значение и сразу отдаёт его новым подписчикам.\n\n• Flow — для разовых запросов: сеть, база, файлы.\n• StateFlow — для состояния UI, всегда с начальным значением.\n• SharedFlow — для событий без стартового значения.",
                    "18:13",
                ),
            ),
        ),
        Chat(
            id = 3L,
            title = "План изучения Android",
            preview = "4 недели: Kotlin, Compose, Room, Retrofit…",
            updatedAt = "10:06",
            group = "Вчера",
            timestamp = now - day - 2 * 60 * minute,
            messages = listOf(
                Message(31L, Role.USER, "Составь план изучения Android-разработки на месяц.", "10:05"),
                Message(
                    32L,
                    Role.ASSISTANT,
                    "План на 4 недели, по 1–2 часа в день:\n\n1. Kotlin: синтаксис, классы, лямбды, нуллабельность.\n2. Coroutines, Flow и ViewModel.\n3. Jetpack Compose: состояние, списки, навигация, темы Material You.\n4. Room, Retrofit и сборка первого приложения.\n\nВ конце каждой недели — маленький проект, чтобы закрепить практику.",
                    "10:06",
                ),
            ),
        ),
    )
}
