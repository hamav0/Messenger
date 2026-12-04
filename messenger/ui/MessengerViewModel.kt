package com.hamav.messenger.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hamav.messenger.crypto.DecryptResult
import com.hamav.messenger.data.MessengerRepository
import com.hamav.messenger.data.local.AuthResult
import com.hamav.messenger.data.local.AuthStore
import com.hamav.messenger.data.local.UserProfile
import com.hamav.messenger.data.p2p.DiscoveredPeer
import com.hamav.messenger.data.p2p.NearbyP2pManager
import com.hamav.messenger.data.p2p.P2pPacket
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
    appContext: Context,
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

    private val p2pManager = NearbyP2pManager(
        context = appContext,
        onIncomingPacket = { endpointId, packet ->
            handleIncomingP2pPacket(endpointId, packet)
        },
        onSessionReady = { endpointId ->
            flushPendingMessagesToPeer(endpointId)
        }
    )

    private fun flushPendingMessagesToPeer(endpointId: String) {
        val profile = _userProfile.value
        val senderId = profile?.username ?: "me"
        val senderName = profile?.firstName?.takeIf { it.isNotBlank() } ?: senderId

        viewModelScope.launch {
            val pending = repository.getPendingMessages()
            pending.filter { it.chatId.startsWith("p2p_") }.forEach { msg ->
                p2pManager.sendPacket(
                    endpointId,
                    P2pPacket.ChatMessage(
                        messageId = msg.id,
                        chatId = msg.chatId,
                        senderId = senderId,
                        senderName = senderName,
                        cipherText = msg.cipherText,
                        baseHash = msg.baseHash,
                        timestampMillis = msg.timestampMillis
                    )
                )
            }
        }
    }


    val p2pPeers: StateFlow<Map<String, DiscoveredPeer>> = p2pManager.peers

    val activeP2pSafetyEmojis: StateFlow<String?> = kotlinx.coroutines.flow.combine(
        _selectedChatId,
        p2pPeers
    ) { chatId, peersMap ->
        if (chatId != null && chatId.startsWith("p2p_")) {
            peersMap.values.firstOrNull { it.isConnected }?.safetyEmojis
        } else {
            null
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    val isP2pScanning: StateFlow<Boolean> = p2pManager.isScanning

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

    // --- Управление P2P-сетью (Bluetooth / Wi-Fi Direct) ---

    fun toggleP2pDiscovery() {
        if (isP2pScanning.value) {
            p2pManager.stopMesh()
        } else {
            val profile = _userProfile.value
            val userId = profile?.username ?: "guest"
            val displayName = listOfNotNull(
                profile?.firstName?.takeIf { it.isNotBlank() },
                profile?.lastName?.takeIf { it.isNotBlank() }
            ).joinToString(" ").ifBlank { userId }

            p2pManager.startMesh(userId = userId, displayName = displayName)
        }
    }

    fun connectToP2pPeer(endpointId: String) {
        p2pManager.connectToPeer(endpointId)
    }

    private fun handleIncomingP2pPacket(endpointId: String, packet: P2pPacket) {
        val localId = _userProfile.value?.username ?: "guest"
        viewModelScope.launch {
            when (packet) {
                is P2pPacket.Handshake -> {
                    repository.ensureP2pChat(
                        localUserId = localId,
                        remoteUserId = packet.userId,
                        remoteDisplayName = packet.displayName
                    )
                }

                is P2pPacket.ChatMessage -> {
                    repository.saveIncomingP2pMessage(packet = packet, localUserId = localId)
                    // Отправляем подтверждение доставки обратно отправителю
                    p2pManager.sendPacket(endpointId, P2pPacket.DeliveryAck(packet.messageId))
                }

                is P2pPacket.DeliveryAck -> {
                    repository.markMessageDelivered(packet.messageId)
                }
            }
        }
    }

    override fun onCleared() {
        p2pManager.stopMesh()
        super.onCleared()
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
        p2pManager.stopMesh()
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
        val profile = _userProfile.value
        val senderId = profile?.username ?: "me"
        val senderName = profile?.firstName?.takeIf { it.isNotBlank() } ?: senderId

        viewModelScope.launch {
            val packet = repository.sendMessage(
                chatId = chatId,
                senderId = senderId,
                senderName = senderName,
                plainText = text
            )
            if (packet != null && chatId.startsWith("p2p_")) {
                val sent = p2pManager.broadcastPacket(packet)
                if (!sent) {
                    retryPendingMessages()
                }
            }
        }
    }

    fun retryPendingMessages() {
        p2pPeers.value.values
            .filter { it.isConnected }
            .forEach { peer -> flushPendingMessagesToPeer(peer.endpointId) }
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
        private val appContext: Context,
        private val repository: MessengerRepository,
        private val authStore: AuthStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MessengerViewModel::class.java)) {
                return MessengerViewModel(appContext.applicationContext, repository, authStore) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

}