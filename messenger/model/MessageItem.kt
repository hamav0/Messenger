package com.hamav.messenger.model

data class MessageItem(
    val id: String,
    val chatId: String,
    val senderId: String,
    val cipherText: String,
    val baseHash: String,
    val timestampMillis: Long,
    val isOutgoing: Boolean,
    val syncStatus: SyncStatus = SyncStatus.SENT
)