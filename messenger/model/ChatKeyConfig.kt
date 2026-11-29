package com.hamav.messenger.model

data class ChatKeyConfig(
    val chatId: String,
    val customKey: String? = null,
    val state: KeyState = KeyState.NOT_SET
) {
    val isEnabled: Boolean
        get() = !customKey.isNullOrEmpty()
}