<div align="center">

# Aura — AI Chat UI

**AI-чат на Kotlin и Jetpack Compose, оформленный в духе Material You.**  
Демо-интерфейс ассистента: пузыри сообщений, подсветка кода, анимация печати, история чатов, выбор модели и динамические цвета.

[![Telegram](https://img.shields.io/badge/Telegram-@zoidux-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/zoidux)
[![Download APK](https://img.shields.io/badge/Download-APK-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Wa1row/aura-chat-ui/releases/latest)
[![Build APK](https://github.com/Wa1row/aura-chat-ui/actions/workflows/build.yml/badge.svg)](https://github.com/Wa1row/aura-chat-ui/actions/workflows/build.yml)

![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?logo=android&logoColor=white)

</div>

## О проекте

**Aura** — это UI-концепт AI-чата для Android. Приложение показывает, как может выглядеть современный ассистент: чистые тональные поверхности, крупные скругления (24–28 dp), плавные анимации и динамическая палитра из обоев на Android 12+.

Сейчас это **демо-режим**: ответы ассистента заготовлены локально и генерируются без сети. Интерфейс, навигация, история и настройки — полностью рабочие и готовы к подключению реального backend.

## Возможности

- **Material You** — динамические цвета из обоев (Android 12+), светлая, тёмная или системная тема.
- **Демо-чат** — локальные ответы-заготовки на русском: приветствие, код на Kotlin, Flow vs StateFlow, план изучения Android и др.
- **Три модели на выбор** — `Aura Flash` (по умолчанию), `Aura Pro`, `Aura Mini`.
- **История чатов** — группировка по дням, превью последнего сообщения, создание и удаление чатов.
- **Пузыри сообщений** — раздельные стили для пользователя и ассистента, подсветка блоков кода, анимация набора из трёх точек.
- **Экран приветствия** — подсказки-чипсы для быстрого старта диалога.
- **Настройки** — переключение темы и динамических цветов.
- **Заглушка вложений** — кнопка есть, загрузка файлов появится в следующих версиях.

## Скачать

Готовый debug-APK лежит в разделе **Releases**:

**[Скачать последний APK](https://github.com/Wa1row/aura-chat-ui/releases/latest)**

1. Скачай APK на телефон.
2. Открой файл и разреши установку из неизвестных источников.
3. Готово.

> Сборка идёт автоматически через GitHub Actions при каждом push в `main`.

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
├── ChatViewModel.kt          # Состояние чатов, выбор модели, демо-ответы
├── MainActivity.kt           # Точка входа
├── model/
│   └── ChatModels.kt         # Chat, Message, AiModel, ThemeMode, sampleChats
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

- Подключение реального AI-backend
- Выбор провайдера и API-ключ в настройках
- Вложения: изображения и файлы
- Стриминг ответов

## Контакты

[![Telegram](https://img.shields.io/badge/Telegram-%40zoidux-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/zoidux)

Есть идея или нашёл баг — пиши в Telegram [@zoidux](https://t.me/zoidux).

Это всеголишь прототип и демо сборка, не имеющая в себе api ключ для работы какого либо ai


---

<div align="center">
Сделано с любовью к Material You · Aura 1.0.0
</div>
