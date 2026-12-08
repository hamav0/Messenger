package com.hamav.messenger.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.hamav.messenger.model.formatChatDateSeparator
import com.hamav.messenger.model.formatMessageTime
import com.hamav.messenger.model.getMessageLocalDate
import com.hamav.messenger.R
import com.hamav.messenger.model.ChatItem
import com.hamav.messenger.model.KeyState
import com.hamav.messenger.ui.components.GlassSurface
import com.hamav.messenger.ui.components.LocalHazeState
import com.hamav.messenger.ui.theme.LocalAppearance
import dev.chrisbanes.haze.hazeSource
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId


private fun sampleTimestamp(year: Int, month: Int, day: Int): Long =
    LocalDateTime.of(year, month, day, 14, 30)
        .atZone(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

val sampleChats = listOf(
    ChatItem("chat_1", "Проект: Крипто-чат", sampleTimestamp(2026, 11, 29), false, KeyState.NOT_SET, true),
    ChatItem("chat_2", "Вася", sampleTimestamp(2026, 11, 28), false, KeyState.NOT_SET, false),
    ChatItem("chat_3", "Команда разработки Android 15", sampleTimestamp(2026, 11, 27), false, KeyState.NOT_SET, false),
    ChatItem("chat_4", "Дизайн и Liquid Glass", sampleTimestamp(2026, 11, 25), false, KeyState.NOT_SET, false),
    ChatItem("chat_5", "Безопасность и ключи AES-256", sampleTimestamp(2026, 11, 22), false, KeyState.NOT_SET, false),
    ChatItem("chat_6", "Алиса (Дизайнер)", sampleTimestamp(2026, 11, 20), false, KeyState.NOT_SET, false),
    ChatItem("chat_7", "Серверная инфраструктура", sampleTimestamp(2026, 11, 18), false, KeyState.NOT_SET, false),
    ChatItem("chat_8", "Тестирование UI и шейдеров", sampleTimestamp(2026, 11, 15), false, KeyState.NOT_SET, false),
    ChatItem("chat_9", "Дмитрий (Backend)", sampleTimestamp(2026, 11, 12), false, KeyState.NOT_SET, false),
    ChatItem("chat_10", "Заметки для себя", sampleTimestamp(2026, 10, 30), false, KeyState.NOT_SET, false)
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatListScreen(
    chats: List<ChatItem> = sampleChats,
    onChatClick: (String) -> Unit,
    onKeySettingsClick: (String) -> Unit,
    onRenameChat: (chatId: String, newTitle: String) -> Unit = { _, _ -> },
    onDeleteChats: (Set<String>) -> Unit = {},
    onTogglePinChats: (Set<String>, Boolean) -> Unit = { _, _ -> },
    bottomBarPadding: Dp = 88.dp,
    modifier: Modifier = Modifier
) {
    val appearance = LocalAppearance.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val hazeState = LocalHazeState.current
    val context = LocalContext.current

    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val isSelectionMode = selectedIds.isNotEmpty()

    BackHandler(enabled = isSelectionMode) {
        selectedIds = emptySet()
    }

    var chatToRename by remember { mutableStateOf<ChatItem?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val contentMaxWidth = if (maxWidth >= 600.dp) 720.dp else maxWidth

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = contentMaxWidth)
                .then(if (hazeState != null) Modifier.hazeSource(hazeState) else Modifier),
            contentPadding = PaddingValues(
                top = statusBarTop + 80.dp,
                bottom = navBarBottom + bottomBarPadding,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = chats, key = { it.id }) { chat ->
                val isSelected = chat.id in selectedIds

                GlassSurface(
                    style = appearance.cardGlassStyle(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isSelected) {
                                Modifier.border(
                                    width = 1.5.dp,
                                    color = appearance.accentColor,
                                    shape = appearance.cardGlassStyle().shape
                                )
                            } else {
                                Modifier
                            }
                        )
                        .combinedClickable(
                            onClick = {
                                if (isSelectionMode) {
                                    selectedIds = if (isSelected) {
                                        selectedIds - chat.id
                                    } else {
                                        selectedIds + chat.id
                                    }
                                } else {
                                    onChatClick(chat.id)
                                }
                            },
                            onLongClick = {
                                selectedIds = if (isSelected) {
                                    selectedIds - chat.id
                                } else {
                                    selectedIds + chat.id
                                }
                            }
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (chat.isPinned) {
                                    Icon(
                                        painter = painterResource(R.drawable.pinned),
                                        contentDescription = stringResource(R.string.pinned),
                                        tint = appearance.accentColor,
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .size(16.dp)
                                    )
                                }
                                Text(
                                    text = chat.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = appearance.primaryTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            val chatDate = getMessageLocalDate(chat.lastActivityMillis)
                            val isToday = chatDate == LocalDate.now(ZoneId.systemDefault())
                            Text(
                                text = if (isToday) {
                                    formatMessageTime(chat.lastActivityMillis, appearance.use24HourFormat)
                                } else {
                                    formatChatDateSeparator(chatDate, context)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = appearance.secondaryTextColor
                            )

                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Icon(
                            painter = painterResource(
                                id = if (chat.hasCustomKey) {
                                    R.drawable.activekey
                                } else {
                                    R.drawable.keyoff
                                }
                            ),
                            contentDescription = stringResource(
                                id = if (chat.hasCustomKey) {
                                    R.string.activeKey
                                } else {
                                    R.string.keyOff
                                }
                            ),
                            tint = if (chat.hasCustomKey) {
                                appearance.accentColor
                            } else {
                                appearance.secondaryTextColor
                            },
                            modifier = Modifier
                                .size(26.dp)
                                .clickable { onKeySettingsClick(chat.id) }
                        )
                    }
                }
            }
        }
// Верхняя плавающая шапка: обычная ИЛИ контекстное меню при зажатии чата
        GlassSurface(
            style = appearance.cardGlassStyle(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .widthIn(max = contentMaxWidth)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            if (isSelectionMode) {
                val selectedChats = chats.filter { it.id in selectedIds }
                val shouldPin = selectedChats.any { !it.isPinned }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedIds = emptySet() }) {
                        Icon(
                            painter = painterResource(R.drawable.cancel),
                            contentDescription = stringResource(R.string.cancel),
                            tint = appearance.primaryTextColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "${selectedIds.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = appearance.primaryTextColor,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        onTogglePinChats(selectedIds, shouldPin)
                        selectedIds = emptySet()
                    }) {
                        Icon(
                            painter = painterResource(
                                id = if (shouldPin) R.drawable.pin else R.drawable.pinned
                            ),
                            contentDescription = stringResource(
                                id = if (shouldPin) R.string.pin else R.string.pinned
                            ),
                            tint = if (shouldPin) appearance.accentColor else appearance.warningColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (selectedIds.size == 1) {
                        IconButton(onClick = {
                            chatToRename = selectedChats.firstOrNull()
                            selectedIds = emptySet()
                        }) {
                            Icon(
                                painter = painterResource(R.drawable.edit),
                                contentDescription = stringResource(R.string.renameChat),
                                tint = appearance.primaryTextColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            painter = painterResource(R.drawable.delete),
                            contentDescription = stringResource(R.string.deleteChat),
                            tint = appearance.warningColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.chats),
                        style = MaterialTheme.typography.titleLarge,
                        color = appearance.primaryTextColor
                    )
                }
            }
        }
    }
// Диалог переименования чата
    chatToRename?.let { target ->
        var editedTitle by remember(target.id) { mutableStateOf(target.title) }
        AlertDialog(
            onDismissRequest = { chatToRename = null },
            containerColor = appearance.activeBaseColor,
            titleContentColor = appearance.primaryTextColor,
            title = { Text(stringResource(R.string.renameChat)) },
            text = {
                OutlinedTextField(
                    value = editedTitle,
                    onValueChange = { editedTitle = it },
                    label = { Text(stringResource(R.string.newName)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editedTitle.isNotBlank()) {
                            onRenameChat(target.id, editedTitle)
                            chatToRename = null
                        }
                    }
                ) { Text(stringResource(R.string.save), color = appearance.accentColor) }
            },
            dismissButton = {
                TextButton(onClick = { chatToRename = null }) {
                    Text(stringResource(R.string.cancel), color = appearance.secondaryTextColor)
                }
            }
        )
    }
// Диалог подтверждения удаления выбранных чатов
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = appearance.activeBaseColor,
            titleContentColor = appearance.primaryTextColor,
            textContentColor = appearance.secondaryTextColor,
            title = { Text(stringResource(R.string.deleteSelectedChats, selectedIds.size)) },
            text = { Text(stringResource(R.string.chatMessagesWillBeDeleted)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteChats(selectedIds)
                        selectedIds = emptySet()
                        showDeleteConfirm = false
                    }
                ) {
                    Text(
                        text = stringResource(R.string.delete),
                        color = appearance.warningColor
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.cancel), color = appearance.secondaryTextColor)
                }
            }
        )
    }
}