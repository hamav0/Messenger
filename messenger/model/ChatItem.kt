package com.hamav.messenger.model

data class ChatItem(
    val id: String,
    val title: String,
    val lastActivityMillis: Long,
    val hasCustomKey: Boolean,
    val keyState: KeyState = if (hasCustomKey) KeyState.ACTIVE else KeyState.NOT_SET,
    val isPinned: Boolean = false
)