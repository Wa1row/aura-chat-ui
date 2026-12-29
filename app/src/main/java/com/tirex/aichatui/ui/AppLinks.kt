package com.tirex.aichatui.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

const val CREATOR_TELEGRAM_URL = "https://t.me/zoidux"
const val CREATOR_TELEGRAM_HANDLE = "@zoidux"
const val PROJECT_GITHUB_URL = "https://github.com/Wa1row/aura-chat-ui"
const val PROJECT_NAME = "Wa1row/aura-chat-ui"

fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }.onFailure {
        Toast.makeText(context, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show()
    }
}
