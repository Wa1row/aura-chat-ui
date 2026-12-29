<div align="center">

# Aura — AI Chat UI

**AI-чат на Kotlin и Jetpack Compose, оформленный в духе Material You.**  
Работает с Gemini API: вставь свой ключ в настройках — и общайся с моделью. Пузыри сообщений, подсветка кода, анимация печати, история чатов, выбор модели и динамические цвета.

[![Telegram](https://img.shields.io/badge/Telegram-@zoidux-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/zoidux)
[![Download APK](https://img.shields.io/badge/Download-APK-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Wa1row/aura-chat-ui/releases/latest)
[![Build APK](https://github.com/Wa1row/aura-chat-ui/actions/workflows/build.yml/badge.svg)](https://github.com/Wa1row/aura-chat-ui/actions/workflows/build.yml)

![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?logo=android&logoColor=white)

</div>

## О проекте

**Aura** — это UI-концепт AI-чата для Android. Приложение показывает, как может выглядеть современный ассистент: чистые тональные поверхности, крупные скругления (24–28 dp), плавные анимации и динамическая палитра из обоев на Android 12+.

Чат общается с **Google Gemini API** напрямую с устройства. Нужен только свой API-ключ из [Google AI Studio](https://aistudio.google.com/apikey) — он вставляется в настройках приложения и хранится локально. Без ключа интерфейс работает, но вместо ответа подскажет, где взять ключ.

## Возможности

- **Material You** — динамические цвета из обоев (Android 12+), светлая, тёмная или системная тема.
- **Акцентные палитры** — шесть фиксированных цветов на выбор, когда динамические цвета выключены.
- **Gemini API** — реальные ответы модели с учётом истории переписки; ключ хранится в `SharedPreferences` и отправляется только в Google.
- **Три модели на выбор** — `Gemini 3.8 Flash` (по умолчанию), `Gemini 4 Hydrogen`, `Gemini 3.5 Flash-Lite`.
- **История чатов** — группировка по дням, превью последнего сообщения, создание, удаление и очистка всей истории с подтверждением.
- **Пузыри сообщений** — раздельные стили для пользователя и ассистента, подсветка блоков кода, анимация набора из трёх точек.
- **Экран приветствия** — подсказки-чипсы для быстрого старта диалога.
- **Настройки** — тема, динамические цвета, акцентная палитра, размер текста в чате, форма пузырей, показ времени сообщений и поле для API-ключа Gemini.
- **Заглушка вложений** — кнопка есть, загрузка файлов появится в следующих версиях.

## Скачать

Готовый debug-APK лежит в разделе **Releases**:

**[Скачать последний APK](https://github.com/Wa1row/aura-chat-ui/releases/latest)**

1. Скачай APK на телефон.
2. Открой файл и разреши установку из неизвестных источников.
3. Готово.

> Сборка идёт автоматически через GitHub Actions при каждом push в `main`.

## Как подключить Gemini

1. Открой [aistudio.google.com/apikey](https://aistudio.google.com/apikey) и создай API-ключ.
2. В приложении открой **Настройки** (шестерёнка вверху справа или пункт в шторке истории).
3. Вставь ключ в поле **API-ключ Gemini** и нажми **Сохранить** — подпись сменится на «Ключ сохранён».
4. Вернись в чат и напиши сообщение — ответ придёт от выбранной модели Gemini.

Модель меняется кнопкой со значком ползунков в верхней панели чата. Запросы уходят напрямую на `generativelanguage.googleapis.com` с заголовком `x-goog-api-key`.

## Технологии

| Слой | Технология |
|---|---|
| Язык | Kotlin 2.0.21 |
| UI | Jetpack Compose, Material 3, Compose BOM 2024.12.01 |
| Архитектура | MVVM, `ViewModel` + `StateFlow`/`mutableStateOf` |
| Сборка | Android Gradle Plugin 8.7.3, Gradle 8.10.2, JDK 17 |
| Минимум | Android 8.0 (API 26) |
| Target | Android 15 (API 35) |

## Структура проекта

```
app/src/main/java/com/tirex/aichatui/
├── ChatViewModel.kt          # Состояние чатов, выбор модели, вызов Gemini, хранение ключа
├── MainActivity.kt           # Точка входа
├── model/
│   └── ChatModels.kt         # Chat, Message, AiModel, ThemeMode, sampleChats
├── net/
│   └── GeminiClient.kt       # REST-клиент Gemini API (generateContent)
└── ui/
    ├── AiChatApp.kt          # Корневой UI: шторка истории, выбор модели, настройки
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
- Выбор провайдера (не только Gemini)

## Контакты

[![Telegram](https://img.shields.io/badge/Telegram-%40zoidux-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/zoidux)

Есть идея или нашёл баг — пиши в Telegram [@zoidux](https://t.me/zoidux).

---

<div align="center">
Сделано с любовью к Material You · Aura 1.2.0
</div>
