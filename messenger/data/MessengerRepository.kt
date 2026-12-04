package com.hamav.messenger.data

import com.hamav.messenger.crypto.BaseHashGenerator
import com.hamav.messenger.crypto.DecryptResult
import com.hamav.messenger.crypto.MessageCipher
import com.hamav.messenger.data.local.ChatDao
import com.hamav.messenger.data.local.ChatEntity
import com.hamav.messenger.data.local.ChatKeyStore
import com.hamav.messenger.data.local.MessageDao
import com.hamav.messenger.data.local.MessageEntity
import com.hamav.messenger.data.p2p.P2pPacket
import com.hamav.messenger.model.ChatItem
import com.hamav.messenger.model.KeyState
import com.hamav.messenger.model.MessageItem
import com.hamav.messenger.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

class MessengerRepository(
    private val chatDao: ChatDao,
    private val messageDao: MessageDao,
    private val keyStore: ChatKeyStore,
    private val messageCipher: MessageCipher = MessageCipher()
) {
    suspend fun getPendingMessages(): List<MessageItem> =
        messageDao.getMessagesBySyncStatus(SyncStatus.PENDING).map { it.toDomain() }
    fun observeChats(): Flow<List<ChatItem>> =
        chatDao.observeChats().map { list -> list.map { it.toDomain() } }

    fun observeChat(chatId: String): Flow<ChatItem?> =
        chatDao.observeChatById(chatId).map { it?.toDomain() }

    fun observeMessages(chatId: String): Flow<List<MessageItem>> =
        messageDao.observeMessagesByChat(chatId).map { list -> list.map { it.toDomain() } }

    fun observeChatKeys(): Flow<Map<String, String>> = keyStore.observeKeys()

    suspend fun ensureSeedData(seedChats: List<ChatItem>, seedMessages: List<MessageItem>) {
        if (chatDao.observeChats().first().isEmpty() && seedChats.isNotEmpty()) {
            chatDao.upsertChats(seedChats.map(ChatEntity::fromDomain))
            messageDao.upsertMessages(seedMessages.map(MessageEntity::fromDomain))
        }
    }

    // --- P2P-интеграция ---

    fun buildSharedP2pChatId(localUserId: String, remoteUserId: String): String {
        val sorted = listOf(localUserId.lowercase(), remoteUserId.lowercase()).sorted()
        return "p2p_${sorted[0]}_${sorted[1]}"
    }

    suspend fun ensureP2pChat(
        localUserId: String,
        remoteUserId: String,
        remoteDisplayName: String,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        val chatId = buildSharedP2pChatId(localUserId, remoteUserId)
        val existing = chatDao.observeChatById(chatId).first()
        if (existing == null) {
            chatDao.upsertChat(
                ChatEntity(
                    id = chatId,
                    title = remoteDisplayName,
                    lastActivityMillis = nowMillis,
                    hasCustomKey = false,
                    keyState = KeyState.NOT_SET,
                    isPinned = true
                )
            )
        } else if (existing.title != remoteDisplayName && remoteDisplayName.isNotBlank()) {
            chatDao.updateChatTitle(chatId = chatId, newTitle = remoteDisplayName)
        }
        return chatId
    }

    suspend fun saveIncomingP2pMessage(packet: P2pPacket.ChatMessage, localUserId: String) {
        val chatId = buildSharedP2pChatId(localUserId, packet.senderId)
        ensureP2pChat(
            localUserId = localUserId,
            remoteUserId = packet.senderId,
            remoteDisplayName = packet.senderName,
            nowMillis = packet.timestampMillis
        )

        val entity = MessageEntity(
            id = packet.messageId,
            chatId = chatId,
            senderId = packet.senderId,
            cipherText = packet.cipherText,
            baseHash = packet.baseHash,
            timestampMillis = packet.timestampMillis,
            isOutgoing = false,
            syncStatus = SyncStatus.SENT
        )
        messageDao.upsertMessage(entity)
        chatDao.updateLastActivity(chatId = chatId, lastActivityMillis = packet.timestampMillis)
    }

    suspend fun markMessageDelivered(messageId: String) {
        messageDao.updateSyncStatus(messageId = messageId, status = SyncStatus.SENT)
    }

    // --- CRUD: Чаты ---

    suspend fun createChat(
        title: String,
        initialKey: String? = null,
        nowMillis: Long = System.currentTimeMillis()
    ): String? {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return null

        val chatId = "chat_${UUID.randomUUID()}"
        val normalizedKey = initialKey?.trim()?.takeIf { it.isNotEmpty() }
        val hasKey = normalizedKey != null

        val entity = ChatEntity(
            id = chatId,
            title = trimmedTitle,
            lastActivityMillis = nowMillis,
            hasCustomKey = hasKey,
            keyState = if (hasKey) KeyState.ACTIVE else KeyState.NOT_SET,
            isPinned = false
        )
        chatDao.upsertChat(entity)
        if (hasKey) {
            keyStore.setKey(chatId = chatId, key = normalizedKey)
        }
        return chatId
    }

    suspend fun renameChat(chatId: String, newTitle: String) {
        val trimmed = newTitle.trim()
        if (trimmed.isEmpty()) return
        chatDao.updateChatTitle(chatId = chatId, newTitle = trimmed)
    }

    suspend fun togglePinChats(chatIds: Set<String>, pin: Boolean) {
        chatIds.forEach { chatId ->
            chatDao.updatePinned(chatId = chatId, isPinned = pin)
        }
    }

    suspend fun deleteChats(chatIds: Set<String>) {
        chatIds.forEach { chatId ->
            keyStore.setKey(chatId = chatId, key = null)
            chatDao.deleteChatById(chatId = chatId)
        }
    }

    // --- CRUD: Сообщения ---

    suspend fun sendMessage(
        chatId: String,
        senderId: String,
        senderName: String,
        plainText: String,
        nowMillis: Long = System.currentTimeMillis()
    ): P2pPacket.ChatMessage? {
        val trimmed = plainText.trim()
        if (trimmed.isEmpty()) return null

        val customKey = keyStore.getKey(chatId)
        val cipherText = messageCipher.encrypt(trimmed, customKey)
        val baseHash = BaseHashGenerator.sha256Hex(trimmed)
        val messageId = "msg_${UUID.randomUUID()}"

        val entity = MessageEntity(
            id = messageId,
            chatId = chatId,
            senderId = senderId,
            cipherText = cipherText,
            baseHash = baseHash,
            timestampMillis = nowMillis,
            isOutgoing = true,
            syncStatus = SyncStatus.PENDING
        )

        messageDao.upsertMessage(entity)
        chatDao.updateLastActivity(chatId = chatId, lastActivityMillis = nowMillis)

        return P2pPacket.ChatMessage(
            messageId = messageId,
            chatId = chatId,
            senderId = senderId,
            senderName = senderName,
            cipherText = cipherText,
            baseHash = baseHash,
            timestampMillis = nowMillis
        )
    }

    suspend fun editMessage(chatId: String, messageId: String, newPlainText: String) {
        val trimmed = newPlainText.trim()
        if (trimmed.isEmpty()) return

        val customKey = keyStore.getKey(chatId)
        val cipherText = messageCipher.encrypt(trimmed, customKey)
        val baseHash = BaseHashGenerator.sha256Hex(trimmed)

        messageDao.updateMessageContent(
            messageId = messageId,
            cipherText = cipherText,
            baseHash = baseHash,
            syncStatus = SyncStatus.PENDING
        )
    }

    suspend fun deleteMessage(messageId: String) {
        messageDao.deleteMessageById(messageId = messageId)
    }

    // --- Ключи ---

    suspend fun updateChatKey(chatId: String, rawKeyInput: String) {
        val normalizedKey = rawKeyInput.takeIf { it.isNotEmpty() }
        keyStore.setKey(chatId = chatId, key = normalizedKey)

        val hasKey = normalizedKey != null
        chatDao.updateKeyStatus(
            chatId = chatId,
            hasCustomKey = hasKey,
            keyState = if (hasKey) KeyState.ACTIVE else KeyState.NOT_SET
        )
    }

    suspend fun clearChatKey(chatId: String) {
        keyStore.setKey(chatId = chatId, key = null)
        chatDao.updateKeyStatus(
            chatId = chatId,
            hasCustomKey = false,
            keyState = KeyState.NOT_SET
        )
    }

    fun decryptMessageText(cipherText: String, customKey: String?): DecryptResult =
        messageCipher.decrypt(cipherText = cipherText, customKey = customKey)
}
