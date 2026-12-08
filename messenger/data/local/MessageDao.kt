package com.hamav.messenger.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hamav.messenger.model.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {

    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestampMillis ASC")
    fun observeMessagesByChat(chatId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE syncStatus = :status ORDER BY timestampMillis ASC")
    suspend fun getMessagesBySyncStatus(status: SyncStatus): List<MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessages(messages: List<MessageEntity>)

    @Query("UPDATE messages SET cipherText = :cipherText, baseHash = :baseHash, syncStatus = :syncStatus WHERE id = :messageId")
    suspend fun updateMessageContent(
        messageId: String,
        cipherText: String,
        baseHash: String,
        syncStatus: SyncStatus
    )

    @Query("UPDATE messages SET syncStatus = :status WHERE id = :messageId")
    suspend fun updateSyncStatus(messageId: String, status: SyncStatus)

    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessageById(messageId: String)

    @Query("DELETE FROM messages")
    suspend fun clearAllMessages()

}
