package com.hamav.messenger.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hamav.messenger.model.KeyState
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    @Query("SELECT * FROM chats ORDER BY isPinned DESC, lastActivityMillis DESC")
    fun observeChats(): Flow<List<ChatEntity>>

    @Query("UPDATE chats SET isPinned = :isPinned WHERE id = :chatId")
    suspend fun updatePinned(chatId: String, isPinned: Boolean)

    @Query("SELECT * FROM chats WHERE id = :chatId LIMIT 1")
    fun observeChatById(chatId: String): Flow<ChatEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChats(chats: List<ChatEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChat(chat: ChatEntity)

    @Query("UPDATE chats SET title = :newTitle WHERE id = :chatId")
    suspend fun updateChatTitle(chatId: String, newTitle: String)

    @Query("UPDATE chats SET lastActivityMillis = :lastActivityMillis WHERE id = :chatId")
    suspend fun updateLastActivity(chatId: String, lastActivityMillis: Long)

    @Query("UPDATE chats SET hasCustomKey = :hasCustomKey, keyState = :keyState WHERE id = :chatId")
    suspend fun updateKeyStatus(chatId: String, hasCustomKey: Boolean, keyState: KeyState)

    @Query("DELETE FROM chats WHERE id = :chatId")
    suspend fun deleteChatById(chatId: String)

    @Query("DELETE FROM chats")
    suspend fun clearAllChats()

}
