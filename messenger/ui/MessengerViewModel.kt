package com.hamav.messenger.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hamav.messenger.R
import com.hamav.messenger.crypto.DecryptResult
import com.hamav.messenger.data.MessengerRepository
import com.hamav.messenger.data.local.AuthResult
import com.hamav.messenger.data.local.AuthStore
import com.hamav.messenger.data.local.UserProfile
import com.hamav.messenger.data.p2p.DiscoveredPeer
import com.hamav.messenger.data.p2p.NearbyP2pManager
import com.hamav.messenger.data.p2p.P2pPacket
import com.hamav.messenger.data.remote.RemoteServerApi
import com.hamav.messenger.data.remote.RemoteUserDto
import com.hamav.messenger.model.ChatItem
import com.hamav.messenger.model.MessageItem
import com.hamav.messenger.ui.screens.sampleChats
import com.hamav.messenger.ui.screens.sampleMessages
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MessengerViewModel(
    private val appContext: Context,
    private val repository: MessengerRepository,
    private val authStore: AuthStore,
) : ViewModel() {

    private val remoteApi = RemoteServerApi()

    private val _userProfile = MutableStateFlow<UserProfile?>(authStore.getCurrentProfile())
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _selectedChatId = MutableStateFlow<String?>(null)
    val selectedChatId: StateFlow<String?> = _selectedChatId.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _profileError = MutableStateFlow<String?>(null)
    val profileError: StateFlow<String?> = _profileError.asStateFlow()

    private val _remoteUsers = MutableStateFlow<List<RemoteUserDto>>(emptyList())
    val remoteUsers: StateFlow<List<RemoteUserDto>> = _remoteUsers.asStateFlow()
    private val pendingDeleteIds = java.util.Collections.synchronizedSet(mutableSetOf<String>())
    private val p2pManager = NearbyP2pManager(
        context = appContext,
        onIncomingPacket = { endpointId, packet ->
            handleIncomingP2pPacket(endpointId, packet)
        },
        onSessionReady = { endpointId ->
            flushPendingMessagesToPeer(endpointId)
        }
    )

    val p2pPeers: StateFlow<Map<String, DiscoveredPeer>> = p2pManager.peers
    val isP2pScanning: StateFlow<Boolean> = p2pManager.isScanning

    val activeP2pSafetyEmojis: StateFlow<String?> = combine(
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
            while (isActive) {
                delay(2_000)
                val chatId = _selectedChatId.value
                val localUser = _userProfile.value
                if (chatId != null && chatId.startsWith("srv_") && localUser != null) {
                    val allServerMessages = remoteApi.fetchMessages(chatId = chatId, afterMillis = 0L)
                    // Если сервер недоступен (null) — ничего не трогаем, локальная БД остаётся нетронутой!
                    if (allServerMessages != null) {
                        val filtered = allServerMessages.filter { it.message_id !in pendingDeleteIds }
                        repository.syncChatMessagesFromServer(
                            chatId = chatId,
                            serverMessages = filtered,
                            localUserId = localUser.userId
                        )
                    }
                }
            }
        }
    }

    fun refreshRemoteUsers() {
        viewModelScope.launch {
            val myId = _userProfile.value?.userId
            val allUsers = remoteApi.fetchUsers()
            _remoteUsers.value = allUsers.filter { it.user_id != myId }
            syncServerChatsFromCloud()
        }
    }

    fun syncServerChatsFromCloud() {
        val localUser = _userProfile.value ?: return
        viewModelScope.launch {
            val remoteChats = remoteApi.fetchUserChats(localUser.userId)
            remoteChats.forEach { rChat ->
                val parts = rChat.chat_id.removePrefix("srv_").split("_")
                val peerId = parts.firstOrNull { it != localUser.userId } ?: return@forEach
                val peerDto = _remoteUsers.value.find { it.user_id == peerId }
                val chatTitle = peerDto?.displayName ?: rChat.title

                repository.ensureServerChat(
                    localUserId = localUser.userId,
                    remoteUserId = peerId,
                    remoteDisplayName = chatTitle,
                    nowMillis = rChat.last_activity_millis
                )

                val msgs = remoteApi.fetchMessages(chatId = rChat.chat_id, afterMillis = 0L) ?: return@forEach
                msgs.forEach { dto ->
                    repository.upsertServerMessage(dto = dto, localUserId = localUser.userId)
                }
            }
        }
    }

    fun loginWithServerFallback(login: String, password: String, onResult: (Boolean) -> Unit) {
        // Сначала пробуем локальный вход
        if (login(login, password)) {
            onResult(true)
            return
        }
        fun loginWithServerFallback(login: String, password: String, onResult: (Boolean) -> Unit) {
            if (login(login, password)) {
                onResult(true)
                return
            }
            viewModelScope.launch {
                val allUsers = remoteApi.fetchUsers()
                val candidate = allUsers.find { it.username.equals(login.trim(), ignoreCase = true) }
                if (candidate != null) {
                    val hash = com.hamav.messenger.crypto.BaseHashGenerator.sha256Hex(
                        "${candidate.user_id}:${password.trim()}:app_salt_v2"
                    )
                    val verified = remoteApi.loginUser(candidate.username, hash)
                    if (verified != null) {
                        val profile = UserProfile(
                            userId = verified.user_id,
                            username = verified.username,
                            firstName = verified.first_name,
                            lastName = verified.last_name,
                            bio = verified.bio
                        )
                        authStore.saveRemoteSession(profile, hash)
                        _authError.value = null
                        _userProfile.value = profile
                        refreshRemoteUsers()
                        onResult(true)
                        return@launch
                    }
                }
                _authError.value = appContext.getString(R.string.errorUserOrPassword)
                onResult(false)
            }
        }
        // Если локально аккаунта нет (например, после очистки данных), проверяем на сервере MySQL
        viewModelScope.launch {
            val allUsers = remoteApi.fetchUsers()
            val candidate = allUsers.find { it.username.equals(login.trim(), ignoreCase = true) }
            if (candidate != null) {
                val hash = com.hamav.messenger.crypto.BaseHashGenerator.sha256Hex(
                    "${candidate.user_id}:${password.trim()}:app_salt_v2"
                )
                val verified = remoteApi.loginUser(candidate.username, hash)
                if (verified != null) {
                    val profile = UserProfile(
                        userId = verified.user_id,
                        username = verified.username,
                        firstName = verified.first_name,
                        lastName = verified.last_name,
                        bio = verified.bio
                    )
                    authStore.saveRemoteSession(profile, hash)
                    _authError.value = null
                    _userProfile.value = profile
                    refreshRemoteUsers()
                    onResult(true)
                    return@launch
                }
            }
            _authError.value = appContext.getString(R.string.errorUserOrPassword)
            onResult(false)
        }
    }

    fun startServerChatWithUser(remoteUser: RemoteUserDto, initialKey: String?) {
        val localUser = _userProfile.value ?: return
        viewModelScope.launch {
            val chatId = repository.ensureServerChat(
                localUserId = localUser.userId,
                remoteUserId = remoteUser.user_id,
                remoteDisplayName = remoteUser.displayName,
                initialKey = initialKey
            )
            _selectedChatId.value = chatId
        }
    }

    // --- Управление P2P-сетью ---

    fun toggleP2pDiscovery() {
        if (isP2pScanning.value) {
            p2pManager.stopMesh()
        } else {
            val profile = _userProfile.value
            val userId = profile?.userId ?: "guest"
            val displayName = profile?.displayName ?: userId
            p2pManager.startMesh(userId = userId, displayName = displayName)
        }
    }

    fun connectToP2pPeer(endpointId: String) {
        p2pManager.connectToPeer(endpointId)
    }

    private fun handleIncomingP2pPacket(endpointId: String, packet: P2pPacket) {
        val localId = _userProfile.value?.userId ?: "guest"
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
                    p2pManager.sendPacket(endpointId, P2pPacket.DeliveryAck(packet.messageId))
                }

                is P2pPacket.DeliveryAck -> {
                    repository.markMessageDelivered(packet.messageId)
                }
            }
        }
    }

    private fun flushPendingMessagesToPeer(endpointId: String) {
        val profile = _userProfile.value
        val senderId = profile?.userId ?: "guest"
        val senderName = profile?.displayName ?: senderId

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

    fun retryPendingMessages() {
        p2pPeers.value.values
            .filter { it.isConnected }
            .forEach { peer -> flushPendingMessagesToPeer(peer.endpointId) }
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
                refreshRemoteUsers()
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
                viewModelScope.launch {
                    val serverError = remoteApi.registerUser(
                        userId = result.profile.userId,
                        username = result.profile.username,
                        passwordHash = com.hamav.messenger.crypto.BaseHashGenerator.sha256Hex(
                            "${result.profile.userId}:$password:app_salt_v2"
                        ),
                        firstName = result.profile.firstName,
                        lastName = result.profile.lastName,
                        bio = result.profile.bio
                    )
                    if (serverError != null) {
                        _authError.value = "MySQL sync error: $serverError"
                    } else {
                        refreshRemoteUsers()
                    }
                }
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
                viewModelScope.launch {
                    remoteApi.updateProfile(
                        userId = result.profile.userId,
                        username = result.profile.username,
                        firstName = result.profile.firstName,
                        lastName = result.profile.lastName,
                        bio = result.profile.bio
                    )
                    refreshRemoteUsers()
                }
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
        _remoteUsers.value = emptyList()
        viewModelScope.launch {
            repository.clearLocalDatabase()
        }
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
        val chatTitle = selectedChat.value?.title ?: "Chat"
        val profile = _userProfile.value
        val senderId = profile?.userId ?: "me"
        val senderName = profile?.displayName ?: senderId
        viewModelScope.launch {
            val packet = repository.sendMessage(
                chatId = chatId,
                senderId = senderId,
                senderName = senderName,
                plainText = text
            ) ?: return@launch
            when {
                chatId.startsWith("p2p_") -> {
                    val sent = p2pManager.broadcastPacket(packet)
                    if (!sent) {
                        retryPendingMessages()
                    }
                }
                chatId.startsWith("srv_") -> {
                    val sent = remoteApi.sendMessage(
                        messageId = packet.messageId,
                        chatId = packet.chatId,
                        chatTitle = chatTitle,
                        senderId = packet.senderId,
                        senderName = packet.senderName,
                        cipherText = packet.cipherText,
                        baseHash = packet.baseHash,
                        timestampMillis = packet.timestampMillis
                    )
                    if (sent) {
                        repository.markMessageDelivered(packet.messageId)
                    }
                }
            }
        }
    }
    fun editMessage(messageId: String, newText: String) {
        val chatId = _selectedChatId.value ?: return
        viewModelScope.launch {
            val updated = repository.editMessage(
                chatId = chatId,
                messageId = messageId,
                newPlainText = newText
            ) ?: return@launch

            if (chatId.startsWith("srv_")) {
                val sent = remoteApi.editMessage(
                    messageId = messageId,
                    cipherText = updated.first,
                    baseHash = updated.second
                )
                if (sent) {
                    repository.markMessageDelivered(messageId)
                }
            }
        }
    }

    fun deleteMessage(messageId: String) {
        val chatId = _selectedChatId.value
        pendingDeleteIds.add(messageId)
        viewModelScope.launch {
            try {
                repository.deleteMessage(messageId = messageId)
                if (chatId != null && chatId.startsWith("srv_")) {
                    remoteApi.deleteMessage(messageId = messageId)
                }
            } finally {
                pendingDeleteIds.remove(messageId)
            }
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