<div align="center">

# Aura — AI Chat UI

**AI-чат на Kotlin и Jetpack Compose, оформленный в духе Material You.**  
Работает с четырьмя провайдерами: бесплатная **Aura Free** без ключа, а также **Gemini**, **ChatGPT (OpenAI)** и **Claude (Anthropic)** со своим API-ключом. Пузыри сообщений, подсветка кода, анимация печати, история чатов, выбор модели и динамические цвета.

[![Telegram](https://img.shields.io/badge/Telegram-@zoidux-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/zoidux)
[![Download APK](https://img.shields.io/badge/Download-APK-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Wa1row/aura-chat-ui/releases/latest)
[![Build APK](https://github.com/Wa1row/aura-chat-ui/actions/workflows/build.yml/badge.svg)](https://github.com/Wa1row/aura-chat-ui/actions/workflows/build.yml)

![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?logo=android&logoColor=white)

</div>

## О проекте

**Aura** — это UI-концепт AI-чата для Android. Приложение показывает, как может выглядеть современный ассистент: чистые тональные поверхности, крупные скругления (24–28 dp), плавные анимации и динамическая палитра из обоев на Android 12+.

Чат общается с провайдерами напрямую с устройства. **Aura Free** работает сразу после установки, без ключа и регистрации (бесплатный прокси-сервис с лимитом запросов на IP). Для **Gemini**, **ChatGPT** и **Claude** нужен свой API-ключ — он вставляется в настройках, хранится в `SharedPreferences` и отправляется только соответствующему провайдеру.

## Возможности

- **Material You** — динамические цвета из обоев (Android 12+), светлая, тёмная или системная тема.
- **Акцентные палитры** — шесть фиксированных цветов на выбор, когда динамические цвета выключены.
- **Четыре провайдера** — Aura Free (без ключа), Gemini, ChatGPT (OpenAI), Claude (Anthropic).
- **13 моделей на выбор** — Aura Free, Gemini 3.8 Flash / 4 Hydrogen / Helium / 3.5 Flash-Lite, GPT-6.2 Sol / 6.3 Astra / 6.1 Terra / 6 Luna, Claude Sonnet 5.6 / Opus 5.6 / Fable 5.2 / Haiku 5.5. Модели сгруппированы по провайдеру, у каждого виден статус ключа.
- **История чатов** — группировка по дням, превью последнего сообщения, создание, удаление и очистка всей истории с подтверждением. Формат JSON хранит и модель, которая отвечала.
- **Пузыри сообщений** — раздельные стили для пользователя и ассистента, подсветка блоков кода, анимация набора из трёх точек, подпись модели под ответом.
- **Экран приветствия** — подсказки-чипсы для быстрого старта диалога и ссылка на создателя.
- **Настройки** — тема, динамические цвета, акцентная палитра, размер текста в чате, форма пузырей, показ времени сообщений и три поля для API-ключей.
- **Ссылки на создателя** — Telegram [@zoidux](https://t.me/zoidux) в шапке настроек, на приветственном экране и в разделе «О проекте».
- **Заглушка вложений** — кнопка есть, загрузка файлов появится в следующих версиях.

## Скачать

Готовый debug-APK лежит в разделе **Releases**:

**[Скачать последний APK](https://github.com/Wa1row/aura-chat-ui/releases/latest)**

1. Скачай APK на телефон.
2. Открой файл и разреши установку из неизвестных источников.
3. Готово.

> Сборка идёт автоматически через GitHub Actions при каждом push в `main`.

## Как подключить провайдеров

- **Aura Free** — просто выбери модель на экране «Выберите модель». Ключ не нужен.
- **Gemini** — ключ из [Google AI Studio](https://aistudio.google.com/apikey), поле «API-ключ Gemini». Запросы уходят на `generativelanguage.googleapis.com` с заголовком `x-goog-api-key`.
- **ChatGPT (OpenAI)** — ключ из [platform.openai.com/api-keys](https://platform.openai.com/api-keys), поле «API-ключ ChatGPT (OpenAI)». Запросы уходят на `api.openai.com/v1/chat/completions` с `Authorization: Bearer …`.
- **Claude (Anthropic)** — ключ из [console.anthropic.com/settings/keys](https://console.anthropic.com/settings/keys), поле «API-ключ Claude (Anthropic)». Запросы уходят на `api.anthropic.com/v1/messages` с `x-api-key` и `anthropic-version: 2023-06-01`.

Модель меняется кнопкой со значком ползунков в верхней панели чата. Если ключ для выбранной модели не задан, приложение подскажет, куда его вставить, и предложит Aura Free.

## Технологии

| Слой | Технология |
|---|---|
| Язык | Kotlin 2.0.21 |
| UI | Jetpack Compose, Material 3, Compose BOM 2024.12.01 |
| Архитектура | MVVM, `ViewModel` + `mutableStateOf`, ручной DI через `viewModel()` |
| Сеть | `HttpURLConnection` + `org.json`, корутины, без сторонних SDK |
| Сборка | Android Gradle Plugin 8.7.3, Gradle 8.10.2, JDK 17 |
| Минимум | Android 8.0 (API 26) |
| Target | Android 15 (API 35) |

## Структура проекта

```
app/src/main/java/com/tirex/aichatui/
├── ChatViewModel.kt          # Состояние чатов, выбор модели, ключи, вызов провайдеров
├── MainActivity.kt           # Точка входа
├── data/
│   └── ChatStore.kt          # JSON-сериализация истории чатов
├── model/
│   └── ChatModels.kt         # Chat, Message, AiModel, Provider, темы, sampleChats
├── net/
│   ├── AiResult.kt           # Success / Error + системный промпт
│   ├── ClaudeClient.kt       # REST-клиент Anthropic Messages API
│   ├── GeminiClient.kt       # REST-клиент Gemini API (generateContent)
│   ├── HttpJson.kt           # Общий HTTP POST и разбор ошибок
│   ├── OpenAiClient.kt       # REST-клиент OpenAI Chat Completions
│   ├── OpenAiCompat.kt       # Общий OpenAI-совместимый чат-клиент
│   └── PollinationsClient.kt # Бесплатный Aura Free через OpenAI-совместимый эндпоинт
└── ui/
    ├── AiChatApp.kt          # Корневой UI: шторка истории, выбор модели, настройки
    ├── AppLinks.kt           # Ссылки на Telegram и GitHub, openUrl()
    ├── ChatScreen.kt         # Экран чата: сообщения, код, ввод, анимация печати
    └── theme/
        └── Theme.kt          # Цветовые схемы Material 3 и динамические цвета
```

## Сборка

```bash
git clone https://github.com/Wa1row/aura-chat-ui.git
cd aura-chat-ui
gradle :app:assembleDebug
```

APK появится в `app/build/outputs/apk/debug/app-debug.apk`.

## Планы

- Стриминг ответов
- Вложения: изображения и файлы
- Голосовой ввод
- Экспорт и импорт истории чатов

## Контакты

[![Telegram](https://img.shields.io/badge/Telegram-%40zoidux-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/zoidux)

Есть идея или нашёл баг — пиши в Telegram [@zoidux](https://t.me/zoidux).

---

<div align="center">
Сделано с любовью к Material You · Aura 1.3.0
</div>
