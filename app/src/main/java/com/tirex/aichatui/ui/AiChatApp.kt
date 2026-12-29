package com.tirex.aichatui.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubble
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tirex.aichatui.ChatViewModel
import com.tirex.aichatui.model.AccentPalette
import com.tirex.aichatui.model.AiModel
import com.tirex.aichatui.model.BubbleStyle
import com.tirex.aichatui.model.Chat
import com.tirex.aichatui.model.Provider
import com.tirex.aichatui.model.TextSizeOption
import com.tirex.aichatui.model.ThemeMode
import com.tirex.aichatui.model.modelsFor
import com.tirex.aichatui.ui.theme.AuraTheme
import com.tirex.aichatui.ui.theme.seedColor
import kotlinx.coroutines.launch

@Composable
fun AuraApp(vm: ChatViewModel = viewModel()) {
    AuraTheme(
        themeMode = vm.themeMode,
        dynamicColor = vm.dynamicColor,
        accentPalette = vm.accentPalette,
    ) {
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        var showSettings by remember { mutableStateOf(false) }
        var showModels by remember { mutableStateOf(false) }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                HistoryDrawer(
                    chats = vm.chats,
                    activeChatId = vm.activeChatId,
                    onNewChat = {
                        vm.newChat()
                        scope.launch { drawerState.close() }
                    },
                    onOpenChat = { id ->
                        vm.openChat(id)
                        scope.launch { drawerState.close() }
                    },
                    onDeleteChat = { vm.deleteChat(it) },
                    onClearHistory = { vm.clearChats() },
                    onOpenSettings = {
                        scope.launch { drawerState.close() }
                        showSettings = true
                    },
                )
            },
        ) {
            ChatScreen(
                vm = vm,
                onOpenDrawer = { scope.launch { drawerState.open() } },
                onOpenModels = { showModels = true },
                onOpenSettings = { showSettings = true },
            )
        }

        if (showModels) {
            ModelsSheet(
                current = vm.model,
                hasKey = vm::hasKeyFor,
                onSelect = {
                    vm.selectModel(it)
                    showModels = false
                },
                onOpenSettings = {
                    showModels = false
                    showSettings = true
                },
                onDismiss = { showModels = false },
            )
        }

        if (showSettings) {
            SettingsSheet(
                themeMode = vm.themeMode,
                dynamicColor = vm.dynamicColor,
                accentPalette = vm.accentPalette,
                textSizeOption = vm.textSizeOption,
                bubbleStyle = vm.bubbleStyle,
                showTimestamps = vm.showTimestamps,
                geminiKey = vm.apiKey,
                openAiKey = vm.openAiKey,
                claudeKey = vm.claudeKey,
                onThemeMode = vm::updateThemeMode,
                onDynamicColor = vm::updateDynamicColor,
                onAccentPalette = vm::updateAccentPalette,
                onTextSizeOption = vm::updateTextSizeOption,
                onBubbleStyle = vm::updateBubbleStyle,
                onShowTimestamps = vm::updateShowTimestamps,
                onSaveGeminiKey = vm::updateApiKey,
                onSaveOpenAiKey = vm::updateOpenAiKey,
                onSaveClaudeKey = vm::updateClaudeKey,
                onDismiss = { showSettings = false },
            )
        }
    }
}

@Composable
private fun HistoryDrawer(
    chats: List<Chat>,
    activeChatId: Long?,
    onNewChat: () -> Unit,
    onOpenChat: (Long) -> Unit,
    onDeleteChat: (Long) -> Unit,
    onClearHistory: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val context = LocalContext.current
    var confirmClear by remember { mutableStateOf(false) }
    ModalDrawerSheet(
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.width(320.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column {
                    Text("Aura", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        "AI-чат",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            FilledTonalButton(
                onClick = onNewChat,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(20.dp),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Новый чат", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "ИСТОРИЯ",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = { confirmClear = true },
                    enabled = chats.isNotEmpty(),
                ) {
                    Text("Очистить")
                }
            }
            val groups = chats.groupBy { it.group }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
            ) {
                groups.forEach { (group, list) ->
                    item(key = "header-$group") {
                        Text(
                            text = group,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp),
                        )
                    }
                    items(list, key = { it.id }) { chat ->
                        NavigationDrawerItem(
                            selected = chat.id == activeChatId,
                            onClick = { onOpenChat(chat.id) },
                            shape = RoundedCornerShape(20.dp),
                            icon = {
                                Icon(
                                    imageVector = Icons.Outlined.ChatBubble,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            label = {
                                Column {
                                    Text(
                                        text = chat.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = chat.preview,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LocalContentColor.current.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            },
                            badge = {
                                IconButton(
                                    onClick = { onDeleteChat(chat.id) },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Удалить чат",
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            },
                            modifier = Modifier.heightIn(min = 64.dp),
                        )
                    }
                }
                if (chats.isEmpty()) {
                    item(key = "empty") {
                        Text(
                            text = "Пока нет чатов. Начните новый!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            NavigationDrawerItem(
                selected = false,
                onClick = onOpenSettings,
                shape = RoundedCornerShape(20.dp),
                icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                label = { Text("Настройки") },
                modifier = Modifier.padding(top = 8.dp),
            )
            TextButton(
                onClick = { openUrl(context, CREATOR_TELEGRAM_URL) },
                modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
            ) {
                Text(
                    text = "Создатель: $CREATOR_TELEGRAM_HANDLE",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Очистить историю?") },
            text = { Text("Все чаты и сообщения будут удалены с устройства.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClear = false
                        onClearHistory()
                    },
                ) {
                    Text("Очистить")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text("Отмена")
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModelsSheet(
    current: AiModel,
    hasKey: (Provider) -> Boolean,
    onSelect: (AiModel) -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = "Выберите модель",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Aura Free работает без ключа. Для Gemini, ChatGPT и Claude вставь свой API-ключ в настройках.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Provider.entries.forEach { provider ->
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = provider.label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = provider.hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    when {
                        provider == Provider.FREE -> StatusChip(
                            text = "без ключа",
                            container = MaterialTheme.colorScheme.primaryContainer,
                            content = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        hasKey(provider) -> StatusChip(
                            text = "ключ сохранён",
                            container = MaterialTheme.colorScheme.secondaryContainer,
                            content = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        else -> TextButton(onClick = onOpenSettings) {
                            Text("Указать ключ")
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                modelsFor(provider).forEach { item ->
                    val selected = item.id == current.id
                    Surface(
                        onClick = { onSelect(item) },
                        shape = RoundedCornerShape(22.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(item.name, style = MaterialTheme.typography.titleMedium)
                                    if (item.badge != null) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.tertiaryContainer,
                                        ) {
                                            Text(
                                                text = item.badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = item.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            RadioButton(selected = selected, onClick = { onSelect(item) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(text: String, container: Color, content: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = container,
        contentColor = content,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsSheet(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    accentPalette: AccentPalette,
    textSizeOption: TextSizeOption,
    bubbleStyle: BubbleStyle,
    showTimestamps: Boolean,
    geminiKey: String,
    openAiKey: String,
    claudeKey: String,
    onThemeMode: (ThemeMode) -> Unit,
    onDynamicColor: (Boolean) -> Unit,
    onAccentPalette: (AccentPalette) -> Unit,
    onTextSizeOption: (TextSizeOption) -> Unit,
    onBubbleStyle: (BubbleStyle) -> Unit,
    onShowTimestamps: (Boolean) -> Unit,
    onSaveGeminiKey: (String) -> Unit,
    onSaveOpenAiKey: (String) -> Unit,
    onSaveClaudeKey: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val dynamicSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val paletteEnabled = !(dynamicSupported && dynamicColor)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = "Настройки",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = "ОФОРМЛЕНИЕ",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(8.dp))
            OptionRow(
                options = ThemeMode.entries,
                selected = themeMode,
                label = { it.label },
                onSelect = onThemeMode,
            )
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Динамические цвета", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (dynamicSupported) {
                                "Палитра берётся из обоев (Material You)"
                            } else {
                                "Нужен Android 12 или новее"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = dynamicColor && dynamicSupported,
                        onCheckedChange = onDynamicColor,
                        enabled = dynamicSupported,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column {
                        Text("Акцентный цвет", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (paletteEnabled) {
                                "Цвет кнопок, пузырей и выделений"
                            } else {
                                "Выключи динамические цвета, чтобы выбрать свой акцент"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AccentPalette.entries.forEach { palette ->
                            val selected = palette == accentPalette
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .alpha(if (paletteEnabled) 1f else 0.4f)
                                    .clip(CircleShape)
                                    .background(palette.seedColor())
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                        shape = CircleShape,
                                    )
                                    .clickable(enabled = paletteEnabled) { onAccentPalette(palette) },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = palette.label,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "ЧАТ",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Размер текста",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            OptionRow(
                options = TextSizeOption.entries,
                selected = textSizeOption,
                label = { it.label },
                onSelect = onTextSizeOption,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Форма пузырей",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            OptionRow(
                options = BubbleStyle.entries,
                selected = bubbleStyle,
                label = { it.label },
                onSelect = onBubbleStyle,
            )
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Время сообщений", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Показывать время под сообщениями",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = showTimestamps,
                        onCheckedChange = onShowTimestamps,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "API-КЛЮЧИ",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Aura Free работает без ключа. Для Gemini, ChatGPT и Claude вставь свой ключ — он хранится только на этом устройстве.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            ApiKeyBlock(
                title = Provider.GEMINI.keyTitle,
                placeholder = Provider.GEMINI.keyPlaceholder,
                site = Provider.GEMINI.keySite,
                url = Provider.GEMINI.keyUrl,
                savedKey = geminiKey,
                onSave = onSaveGeminiKey,
            )
            Spacer(Modifier.height(10.dp))
            ApiKeyBlock(
                title = Provider.OPENAI.keyTitle,
                placeholder = Provider.OPENAI.keyPlaceholder,
                site = Provider.OPENAI.keySite,
                url = Provider.OPENAI.keyUrl,
                savedKey = openAiKey,
                onSave = onSaveOpenAiKey,
            )
            Spacer(Modifier.height(10.dp))
            ApiKeyBlock(
                title = Provider.CLAUDE.keyTitle,
                placeholder = Provider.CLAUDE.keyPlaceholder,
                site = Provider.CLAUDE.keySite,
                url = Provider.CLAUDE.keyUrl,
                savedKey = claudeKey,
                onSave = onSaveClaudeKey,
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = "О ПРОЕКТЕ",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Aura — AI Chat UI", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Проект $PROJECT_NAME · создатель $CREATOR_TELEGRAM_HANDLE",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = { openUrl(context, CREATOR_TELEGRAM_URL) },
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Text("Telegram $CREATOR_TELEGRAM_HANDLE")
                        }
                        OutlinedButton(
                            onClick = { openUrl(context, PROJECT_GITHUB_URL) },
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Text("GitHub")
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Aura • версия 1.3.0 • создатель $CREATOR_TELEGRAM_HANDLE",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ApiKeyBlock(
    title: String,
    placeholder: String,
    site: String,
    url: String,
    savedKey: String,
    onSave: (String) -> Unit,
) {
    val context = LocalContext.current
    var draft by remember(savedKey) { mutableStateOf(savedKey) }
    var visible by remember { mutableStateOf(false) }
    val save = {
        val trimmed = draft.trim()
        if (trimmed.isNotEmpty()) {
            onSave(trimmed)
            visible = false
        }
    }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(placeholder) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                visualTransformation = if (visible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { save() }),
                trailingIcon = {
                    IconButton(onClick = { visible = !visible }) {
                        Icon(
                            imageVector = if (visible) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },
                            contentDescription = if (visible) "Скрыть ключ" else "Показать ключ",
                        )
                    }
                },
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { save() },
                    enabled = draft.isNotBlank() && draft.trim() != savedKey,
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("Сохранить")
                }
                TextButton(
                    onClick = {
                        visible = false
                        draft = ""
                        onSave("")
                    },
                    enabled = savedKey.isNotBlank() || draft.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("Удалить")
                }
            }
            Text(
                text = when {
                    savedKey.isNotBlank() && draft.trim() == savedKey ->
                        "Ключ сохранён. Можно общаться в чате."
                    savedKey.isNotBlank() ->
                        "Введён новый ключ — нажми «Сохранить»."
                    else ->
                        "Ключ из $site. Хранится только на этом устройстве."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(
                onClick = { openUrl(context, url) },
                contentPadding = PaddingValues(0.dp),
            ) {
                Text("Получить ключ ↗", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun <T> OptionRow(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == selected,
                onClick = { onSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
            ) {
                Text(label(option), maxLines = 1)
            }
        }
    }
}
