package com.tirex.aichatui.model

enum class Role { USER, ASSISTANT }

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
    val badge: String? = null,
)

val aiModels: List<AiModel> = listOf(
    AiModel("gemini-3.8-flash", "Gemini 3.8 Flash", "Быстрая модель для повседневных задач", "По умолчанию"),
    AiModel("gemini-4-hydrogen", "Gemini 4 Hydrogen", "Флагман Gemini 4 для сложных задач и кода"),
    AiModel("gemini-3.5-flash-lite", "Gemini 3.5 Flash-Lite", "Максимально лёгкая и быстрая"),
)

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
