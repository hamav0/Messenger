package com.hamav.messenger.ui.screens

import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.hamav.messenger.R
import com.hamav.messenger.crypto.BaseHashGenerator
import com.hamav.messenger.crypto.MessageCipher
import com.hamav.messenger.model.ChatItem
import com.hamav.messenger.model.MessageItem
import com.hamav.messenger.model.SyncStatus
import com.hamav.messenger.model.formatChatDateSeparator
import com.hamav.messenger.model.formatMessageTime
import com.hamav.messenger.model.getMessageLocalDate
import com.hamav.messenger.ui.components.AmbientBackdrop
import com.hamav.messenger.ui.components.GlassSurface
import com.hamav.messenger.ui.components.LocalHazeState
import com.hamav.messenger.ui.theme.LocalAppearance
import dev.chrisbanes.haze.hazeSource
import java.time.LocalDateTime
import java.time.ZoneId

private fun sampleMessageTime(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
    LocalDateTime.of(year, month, day, hour, minute)
        .atZone(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

private fun encodeBaseSample(text: String): String =
    "BASE:" + Base64.encodeToString(text.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)

private val demoCipher = MessageCipher()

private fun encodeAesSample(text: String, key: String): String =
    demoCipher.encrypt(text, key)

val sampleChat = ChatItem(
    id = "chat_1",
    title = "Проект: Крипто-чат",
    lastActivityMillis = sampleMessageTime(2026, 11, 28, 21, 25),
    hasCustomKey = false
)

val sampleMessages = listOf(
    MessageItem(
        id = "msg_1",
        chatId = "chat_1",
        senderId = "user_2",
        cipherText = encodeBaseSample("Привет! Это сообщение без ключа (BASE:). Оно читается всегда."),
        baseHash = BaseHashGenerator.sha256Hex("Привет! Это сообщение без ключа (BASE:). Оно читается всегда."),
        timestampMillis = sampleMessageTime(2026, 11, 28, 21, 10),
        isOutgoing = false,
        syncStatus = SyncStatus.SENT
    ),
    MessageItem(
        id = "msg_2",
        chatId = "chat_1",
        senderId = "me",
        cipherText = encodeBaseSample("А следующее сообщение зашифровано ключом «1234» (AES-256, ENC:)!"),
        baseHash = BaseHashGenerator.sha256Hex("А следующее сообщение зашифровано ключом «1234» (AES-256, ENC:)!"),
        timestampMillis = sampleMessageTime(2026, 11, 28, 21, 12),
        isOutgoing = true,
        syncStatus = SyncStatus.SENT
    ),
    MessageItem(
        id = "msg_3",
        chatId = "chat_1",
        senderId = "user_2",
        cipherText = encodeAesSample("Секретный текст! Чтобы его прочитать, нажми на ключ сверху и введи 1234.", "1234"),
        baseHash = BaseHashGenerator.sha256Hex("Секретный текст! Чтобы его прочитать, нажми на ключ сверху и введи 1234."),
        timestampMillis = sampleMessageTime(2026, 11, 28, 21, 14),
        isOutgoing = false,
        syncStatus = SyncStatus.SENT
    ),
    MessageItem(
        id = "msg_4",
        chatId = "chat_1",
        senderId = "me",
        cipherText = encodeBaseSample("Нажми на любое сообщение, чтобы открыть контекстное меню: копировать, изменить или удалить."),
        baseHash = BaseHashGenerator.sha256Hex("Нажми на любое сообщение, чтобы открыть контекстное меню: копировать, изменить или удалить."),
        timestampMillis = sampleMessageTime(2026, 11, 28, 21, 16),
        isOutgoing = true,
        syncStatus = SyncStatus.SENT
    ),
    MessageItem(
        id = "msg_5",
        chatId = "chat_1",
        senderId = "user_2",
        cipherText = encodeBaseSample("Поскролль чат вверх и вниз — сообщения проходят прямо под стеклянными панелями!"),
        baseHash = BaseHashGenerator.sha256Hex("Поскролль чат вверх и вниз — сообщения проходят прямо под стеклянными панелями!"),
        timestampMillis = sampleMessageTime(2026, 11, 28, 21, 18),
        isOutgoing = false,
        syncStatus = SyncStatus.SENT
    ),
    MessageItem(
        id = "msg_6",
        chatId = "chat_1",
        senderId = "me",
        cipherText = encodeBaseSample("Готово к работе!"),
        baseHash = BaseHashGenerator.sha256Hex("Готово к работе!"),
        timestampMillis = sampleMessageTime(2026, 11, 28, 21, 25),
        isOutgoing = true,
        syncStatus = SyncStatus.PENDING
    )
)

@Composable
fun ChatDetailScreen(
    chat: ChatItem = sampleChat,
    peerUsername: String? = null,
    peerBio: String? = null,
    messages: List<MessageItem> = sampleMessages,
    safetyEmojis: String? = null,
    displayTextForItem: (MessageItem) -> String = { it.cipherText },
    onBackClick: () -> Unit,
    onKeySettingsClick: (chatId: String) -> Unit,
    onSendMessage: (text: String) -> Unit,
    onEditMessage: (messageId: String, newText: String) -> Unit = { _, _ -> },
    onDeleteMessage: (messageId: String) -> Unit = {},
    onRetryPending: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val appearance = LocalAppearance.current
    val clipboardManager = LocalClipboardManager.current
    var showSafetyDialog by remember { mutableStateOf(false) }

    var draftText by remember { mutableStateOf("") }
    var inspectRawCipher by remember { mutableStateOf(false) }
    var messageToEdit by remember { mutableStateOf<Pair<MessageItem, String>?>(null) }

    val listState = rememberLazyListState()
    val missingKeyLabel = stringResource(id = R.string.keyMissingMessage)
    val invalidKeyLabel = stringResource(id = R.string.keyInvalidMessage)

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInsets = WindowInsets.navigationBars.union(WindowInsets.ime)
        .asPaddingValues().calculateBottomPadding()
    var showPeerInfoDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(index = 0)
        }
    }

    AmbientBackdrop(modifier = modifier) {
        val hazeState = LocalHazeState.current

        androidx.compose.foundation.layout.BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWideScreen = maxWidth >= 600.dp
            val contentMaxWidth = if (isWideScreen) 720.dp else maxWidth
            val bubbleMaxWidth = if (isWideScreen) 460.dp else 295.dp
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    reverseLayout = true,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = contentMaxWidth)
                        .then(if (hazeState != null) Modifier.hazeSource(hazeState) else Modifier),
                    contentPadding = PaddingValues(
                        top = statusBarTop + 76.dp,
                        bottom = bottomInsets + 76.dp,
                        start = 16.dp,
                        end = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.Bottom)
                ) {
                    val reversedMessages = messages.asReversed()
                    itemsIndexed(items = reversedMessages, key = { _, it -> it.id }) { index, message ->
                        val resolvedText = displayTextForItem(message)
                        val isLocked = resolvedText == missingKeyLabel || resolvedText == invalidKeyLabel
                        var menuExpanded by remember(message.id) { mutableStateOf(false) }

                        val currentDate = getMessageLocalDate(message.timestampMillis)
                        val olderMessage = reversedMessages.getOrNull(index + 1)
                        val isFirstMessageOfDay = olderMessage == null ||
                                getMessageLocalDate(olderMessage.timestampMillis) != currentDate

                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (isFirstMessageOfDay) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    GlassSurface(style = appearance.cardGlassStyle()) {
                                        Text(
                                            text = formatChatDateSeparator(currentDate, context),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = appearance.secondaryTextColor,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (message.isOutgoing) {
                                    Arrangement.End
                                } else {
                                    Arrangement.Start
                                }
                            ) {
                                Box {
                                    GlassSurface(
                                        style = appearance.bubbleGlassStyle(message.isOutgoing),
                                        modifier = Modifier.widthIn(max = bubbleMaxWidth),
                                        onClick = { menuExpanded = true }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(
                                                horizontal = 14.dp,
                                                vertical = 10.dp
                                            )
                                        ) {
                                            if (inspectRawCipher) {
                                                Text(
                                                    text = "CIPHER: ${message.cipherText}",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFamily = FontFamily.Monospace
                                                    ),
                                                    color = appearance.accentColor
                                                )
                                                Text(
                                                    text = "SHA256: ${message.baseHash.take(16)}…",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = FontFamily.Monospace
                                                    ),
                                                    color = appearance.secondaryTextColor,
                                                    modifier = Modifier.padding(top = 2.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = resolvedText,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = if (isLocked) appearance.warningColor else appearance.primaryTextColor
                                                )
                                                if (isLocked) {
                                                    Text(
                                                        text = stringResource(R.string.pressToEnterKey),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = appearance.accentColor,
                                                        modifier = Modifier
                                                            .padding(top = 4.dp)
                                                            .clickable { onKeySettingsClick(chat.id) }
                                                    )
                                                }
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .align(Alignment.End)
                                                    .padding(top = 4.dp),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (message.isOutgoing && message.syncStatus == SyncStatus.PENDING) {
                                                    Text(
                                                        text = stringResource(id = R.string.syncPending),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = appearance.warningColor,
                                                        modifier = Modifier.clickable { onRetryPending() }
                                                    )
                                                }

                                                Text(
                                                    text = formatMessageTime(
                                                        message.timestampMillis,
                                                        appearance.use24HourFormat
                                                    ),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = appearance.secondaryTextColor
                                                )
                                            }
                                        }
                                    }

                                    // Контекстное меню сообщения
                                    val menuShape = RoundedCornerShape(16.dp)
                                    val menuGradient = Brush.linearGradient(
                                        colors = listOf(
                                            appearance.activeBaseColor.copy(alpha = 0.96f),
                                            appearance.activePrimaryGlow.copy(alpha = 0.42f),
                                            appearance.activeBaseColor.copy(alpha = 0.98f)
                                        )
                                    )

                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false },
                                        containerColor = Color.Transparent,
                                        tonalElevation = 0.dp,
                                        shadowElevation = 0.dp
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .clip(menuShape)
                                                .background(appearance.activeBaseColor)
                                                .background(menuGradient)
                                                .border(
                                                    width = 1.dp,
                                                    color = appearance.accentColor.copy(alpha = 0.45f),
                                                    shape = menuShape
                                                )
                                                .padding(vertical = 4.dp)
                                        ) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = if (isLocked) {
                                                            stringResource(R.string.enterKeyToCopy)
                                                        } else {
                                                            stringResource(R.string.copy)
                                                        },
                                                        color = appearance.primaryTextColor
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        painter = painterResource(R.drawable.copy),
                                                        contentDescription = null,
                                                        tint = appearance.accentColor,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                },
                                                onClick = {
                                                    menuExpanded = false
                                                    if (isLocked) {
                                                        onKeySettingsClick(chat.id)
                                                    } else {
                                                        clipboardManager.setText(
                                                            AnnotatedString(resolvedText)
                                                        )
                                                    }
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = if (isLocked) {
                                                            stringResource(R.string.enterKeyToEdit)
                                                        } else {
                                                            stringResource(R.string.edit)
                                                        },
                                                        color = appearance.primaryTextColor
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        painter = painterResource(R.drawable.edit),
                                                        contentDescription = null,
                                                        tint = appearance.accentColor,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                },
                                                onClick = {
                                                    menuExpanded = false
                                                    if (isLocked) {
                                                        onKeySettingsClick(chat.id)
                                                    } else {
                                                        messageToEdit = message to resolvedText
                                                    }
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = stringResource(R.string.delete),
                                                        color = appearance.warningColor
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        painter = painterResource(R.drawable.delete),
                                                        contentDescription = null,
                                                        tint = appearance.warningColor,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                },
                                                onClick = {
                                                    menuExpanded = false
                                                    onDeleteMessage(message.id)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // Плавающая стеклянная шапка сверху
                GlassSurface(
                    style = appearance.cardGlassStyle(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .widthIn(max = contentMaxWidth)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                painter = painterResource(R.drawable.back_button),
                                contentDescription = stringResource(id = R.string.backButton),
                                tint = appearance.primaryTextColor
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(enabled = !peerUsername.isNullOrEmpty() || !peerBio.isNullOrEmpty()) {
                                    showPeerInfoDialog = true
                                }
                        ) {
                            Text(
                                text = chat.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = appearance.primaryTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!safetyEmojis.isNullOrEmpty()) {
                                Text(
                                    text = "ECDH: $safetyEmojis",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = appearance.accentColor,
                                    modifier = Modifier.clickable { showSafetyDialog = true }
                                )
                            } else if (!peerUsername.isNullOrEmpty()) {
                                Text(
                                    text = "@$peerUsername",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = appearance.secondaryTextColor
                                )
                            }
                        }

                        TextButton(onClick = { inspectRawCipher = !inspectRawCipher }) {
                            Text(
                                text = if (inspectRawCipher) stringResource(R.string.text) else stringResource(
                                    R.string.cypher
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (inspectRawCipher) appearance.accentColor else appearance.secondaryTextColor
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            painter = painterResource(
                                id = if (chat.hasCustomKey) R.drawable.activekey else R.drawable.keyoff
                            ),
                            contentDescription = stringResource(
                                id = if (chat.hasCustomKey) R.string.activeKey else R.string.keyOff
                            ),
                            tint = if (chat.hasCustomKey) {
                                appearance.accentColor
                            } else {
                                appearance.secondaryTextColor
                            },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(26.dp)
                                .clickable { onKeySettingsClick(chat.id) }
                        )
                    }
                }
// Плавающая стеклянная панель ввода снизу
                GlassSurface(
                    style = appearance.cardGlassStyle(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .imePadding()
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (draftText.isEmpty()) {
                                Text(
                                    text = stringResource(id = R.string.messageInputHint),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = appearance.secondaryTextColor
                                )
                            }
                            BasicTextField(
                                value = draftText,
                                onValueChange = { draftText = it },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = appearance.primaryTextColor
                                ),
                                cursorBrush = SolidColor(appearance.accentColor),
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(appearance.accentColor.copy(alpha = 0.25f))
                                .clickable {
                                    if (draftText.isNotBlank()) {
                                        onSendMessage(draftText.trim())
                                        draftText = ""
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.send),
                                contentDescription = stringResource(id = R.string.send),
                                tint = appearance.accentColor,
                                modifier = Modifier
                                    .size(20.dp)
                                    .offset(x = (-1).dp)
                            )
                        }
                    }
                }
            }
            if (showPeerInfoDialog) {
                AlertDialog(
                    onDismissRequest = { showPeerInfoDialog = false },
                    containerColor = appearance.activeBaseColor,
                    titleContentColor = appearance.primaryTextColor,
                    textContentColor = appearance.secondaryTextColor,
                    title = {
                        Text(text = chat.title, style = MaterialTheme.typography.titleMedium)
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!peerUsername.isNullOrEmpty()) {
                                Text(
                                    text = "@$peerUsername",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = appearance.accentColor
                                )
                            }
                            if (!peerBio.isNullOrEmpty()) {
                                Text(
                                    text = peerBio,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = appearance.primaryTextColor
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showPeerInfoDialog = false }) {
                            Text(stringResource(R.string.understood), color = appearance.accentColor)
                        }
                    }
                )
            }
        }
    }
    if (showSafetyDialog && !safetyEmojis.isNullOrEmpty()) {
        AlertDialog(
            onDismissRequest = { showSafetyDialog = false },
            containerColor = appearance.activeBaseColor,
            titleContentColor = appearance.primaryTextColor,
            textContentColor = appearance.secondaryTextColor,
            title = {
                Text(
                    text = stringResource(R.string.ecdhVerifyTitle),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = safetyEmojis,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Text(
                        text = stringResource(R.string.ecdhVerifyDescription),
                        style = MaterialTheme.typography.bodyMedium,
                        color = appearance.secondaryTextColor
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showSafetyDialog = false }) {
                    Text(
                        text = stringResource(R.string.understood),
                        color = appearance.accentColor
                    )
                }
            }
        )
    }

    // Диалог редактирования текста сообщения
    messageToEdit?.let { (targetMessage, currentPlainText) ->
        var editedText by remember(targetMessage.id) { mutableStateOf(currentPlainText) }
        AlertDialog(
            onDismissRequest = { messageToEdit = null },
            title = { Text(stringResource(R.string.edit)) },
            text = {
                OutlinedTextField(
                    value = editedText,
                    onValueChange = { editedText = it },
                    label = { Text(stringResource(R.string.text)) },
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editedText.isNotBlank()) {
                            onEditMessage(targetMessage.id, editedText)
                            messageToEdit = null
                        }
                    }
                ) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { messageToEdit = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}