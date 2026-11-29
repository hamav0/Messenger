package com.hamav.messenger.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hamav.messenger.crypto.DecryptResult
import com.hamav.messenger.data.MessengerRepository
import com.hamav.messenger.data.local.AuthResult
import com.hamav.messenger.data.local.AuthStore
import com.hamav.messenger.data.local.UserProfile
import com.hamav.messenger.model.ChatItem
import com.hamav.messenger.model.MessageItem
import com.hamav.messenger.ui.screens.sampleChats
import com.hamav.messenger.ui.screens.sampleMessages
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MessengerViewModel(
    private val repository: MessengerRepository,
    private val authStore: AuthStore
) : ViewModel() {

    private val _userProfile = MutableStateFlow<UserProfile?>(authStore.getCurrentProfile())
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _selectedChatId = MutableStateFlow<String?>(null)
    val selectedChatId: StateFlow<String?> = _selectedChatId.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _profileError = MutableStateFlow<String?>(null)
    val profileError: StateFlow<String?> = _profileError.asStateFlow()

    val chats: StateFlow<List<ChatItem>> = repository.observeChats()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val chatKeys: StateFlow<Map<String, String>> = repository.observeChatKeys()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyMap()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedChat: StateFlow<ChatItem?> = _selectedChatId
        .flatMapLatest { id -> if (id == null) flowOf(null) else repository.observeChat(id) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val messages: StateFlow<List<MessageItem>> = _selectedChatId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeMessages(id) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            repository.ensureSeedData(
                seedChats = sampleChats,
                seedMessages = sampleMessages
            )
        }
    }

    // --- Авторизация, регистрация и CRUD профиля ---

    fun login(login: String, password: String): Boolean {
        return when (val result = authStore.login(login, password)) {
            is AuthResult.Success -> {
                _authError.value = null
                _userProfile.value = result.profile
                true
            }
            is AuthResult.Error -> {
                _authError.value = result.message
                false
            }
        }
    }

    fun register(login: String, password: String): Boolean {
        return when (val result = authStore.register(login, password)) {
            is AuthResult.Success -> {
                _authError.value = null
                _userProfile.value = result.profile
                true
            }
            is AuthResult.Error -> {
                _authError.value = result.message
                false
            }
        }
    }

    fun updateProfile(
        newUsername: String,
        firstName: String,
        lastName: String,
        bio: String
    ): Boolean {
        return when (val result = authStore.updateProfile(newUsername, firstName, lastName, bio)) {
            is AuthResult.Success -> {
                _profileError.value = null
                _userProfile.value = result.profile
                true
            }
            is AuthResult.Error -> {
                _profileError.value = result.message
                false
            }
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun logout() {
        authStore.logout()
        _userProfile.value = null
        _selectedChatId.value = null
    }

    // --- CRUD: Чаты ---

    fun selectChat(chatId: String) {
        _selectedChatId.value = chatId
    }

    fun createChat(title: String, initialKey: String?) {
        viewModelScope.launch {
            repository.createChat(title = title, initialKey = initialKey)
        }
    }

    fun renameChat(chatId: String, newTitle: String) {
        viewModelScope.launch {
            repository.renameChat(chatId = chatId, newTitle = newTitle)
        }
    }

    fun togglePinChats(chatIds: Set<String>, pin: Boolean) {
        viewModelScope.launch {
            repository.togglePinChats(chatIds = chatIds, pin = pin)
        }
    }

    fun deleteChats(chatIds: Set<String>) {
        viewModelScope.launch {
            if (_selectedChatId.value in chatIds) {
                _selectedChatId.value = null
            }
            repository.deleteChats(chatIds = chatIds)
        }
    }

    // --- CRUD: Сообщения ---

    fun sendMessage(text: String) {
        val chatId = _selectedChatId.value ?: return
        val sender = _userProfile.value?.username ?: "me"
        viewModelScope.launch {
            repository.sendMessage(
                chatId = chatId,
                senderId = sender,
                plainText = text
            )
        }
    }

    fun editMessage(messageId: String, newText: String) {
        val chatId = _selectedChatId.value ?: return
        viewModelScope.launch {
            repository.editMessage(
                chatId = chatId,
                messageId = messageId,
                newPlainText = newText
            )
        }
    }

    fun deleteMessage(messageId: String) {
        viewModelScope.launch {
            repository.deleteMessage(messageId = messageId)
        }
    }

    // --- Ключи ---

    fun saveKey(chatId: String, keyInput: String) {
        viewModelScope.launch {
            repository.updateChatKey(chatId = chatId, rawKeyInput = keyInput)
        }
    }

    fun clearKey(chatId: String) {
        viewModelScope.launch {
            repository.clearChatKey(chatId = chatId)
        }
    }

    fun resolveMessageText(
        message: MessageItem,
        missingKeyLabel: String,
        invalidKeyLabel: String
    ): String {
        val key = chatKeys.value[message.chatId]
        return when (val result = repository.decryptMessageText(message.cipherText, key)) {
            is DecryptResult.Success -> result.plainText
            DecryptResult.KeyMissing -> missingKeyLabel
            DecryptResult.InvalidKeyOrCorrupted -> invalidKeyLabel
        }
    }

    class Factory(
        private val repository: MessengerRepository,
        private val authStore: AuthStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MessengerViewModel::class.java)) {
                return MessengerViewModel(repository, authStore) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
