package com.hamav.messenger.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hamav.messenger.model.MessageItem
import com.hamav.messenger.model.SyncStatus

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatEntity::class,
            parentColumns = ["id"],
            childColumns = ["chatId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["chatId"])]
)
data class MessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val senderId: String,
    val cipherText: String,
    val baseHash: String,
    val timestampMillis: Long,
    val isOutgoing: Boolean,
    val syncStatus: SyncStatus
) {
    fun toDomain(): MessageItem = MessageItem(
        id = id,
        chatId = chatId,
        senderId = senderId,
        cipherText = cipherText,
        baseHash = baseHash,
        timestampMillis = timestampMillis,
        isOutgoing = isOutgoing,
        syncStatus = syncStatus
    )

    companion object {
        fun fromDomain(item: MessageItem): MessageEntity = MessageEntity(
            id = item.id,
            chatId = item.chatId,
            senderId = item.senderId,
            cipherText = item.cipherText,
            baseHash = item.baseHash,
            timestampMillis = item.timestampMillis,
            isOutgoing = item.isOutgoing,
            syncStatus = item.syncStatus
        )
    }
}