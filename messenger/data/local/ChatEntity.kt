package com.hamav.messenger.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.hamav.messenger.model.ChatItem
import com.hamav.messenger.model.KeyState

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val title: String,
    val lastActivityMillis: Long,
    val hasCustomKey: Boolean,
    val keyState: KeyState,
    val isPinned: Boolean = false
) {
    fun toDomain(): ChatItem = ChatItem(
        id = id,
        title = title,
        lastActivityMillis = lastActivityMillis,
        hasCustomKey = hasCustomKey,
        keyState = keyState,
        isPinned = isPinned
    )

    companion object {
        fun fromDomain(item: ChatItem): ChatEntity = ChatEntity(
            id = item.id,
            title = item.title,
            lastActivityMillis = item.lastActivityMillis,
            hasCustomKey = item.hasCustomKey,
            keyState = item.keyState,
            isPinned = item.isPinned
        )
    }
}