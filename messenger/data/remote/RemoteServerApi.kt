package com.hamav.messenger.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class RemoteUserDto(
    val user_id: String,
    val username: String,
    val first_name: String = "",
    val last_name: String = "",
    val bio: String = ""
) {
    val displayName: String
        get() = listOf(first_name, last_name)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { username }
}

@Serializable
data class RemoteMessageDto(
    val message_id: String,
    val chat_id: String,
    val sender_id: String,
    val sender_name: String,
    val cipher_text: String,
    val base_hash: String,
    val timestamp_millis: Long
)

@Serializable
private data class RegisterRequest(
    val userId: String,
    val username: String,
    val passwordHash: String,
    val firstName: String,
    val lastName: String,
    val bio: String
)

@Serializable
private data class SendMessageRequest(
    val messageId: String,
    val chatId: String,
    val chatTitle: String,
    val senderId: String,
    val senderName: String,
    val cipherText: String,
    val baseHash: String,
    val timestampMillis: Long
)
@Serializable
data class RemoteChatDto(
    val chat_id: String,
    val title: String,
    val last_activity_millis: Long
)

@Serializable
private data class LoginRequest(
    val username: String,
    val passwordHash: String
)

@Serializable
private data class LoginResponse(
    val ok: Boolean = false,
    val user: RemoteUserDto? = null,
    val error: String? = null
)

@Serializable
private data class EditMessageRequest(
    val messageId: String,
    val cipherText: String,
    val baseHash: String
)

@Serializable
private data class DeleteMessageRequest(
    val messageId: String
)

class RemoteServerApi(
    private val baseUrl: String = "http://172.29.215.146/api.php"
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun registerUser(
        userId: String,
        username: String,
        passwordHash: String,
        firstName: String,
        lastName: String,
        bio: String
    ): String? = withContext(Dispatchers.IO) {
        try {
            val body = json.encodeToString(
                RegisterRequest(userId, username, passwordHash, firstName, lastName, bio)
            )
            postJson("$baseUrl?action=register", body)
            null
        } catch (e: Exception) {
            android.util.Log.e("RemoteServerApi", "registerUser failed", e)
            e.localizedMessage ?: "Network error"
        }
    }

    suspend fun editMessage(
        messageId: String,
        cipherText: String,
        baseHash: String
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val body = json.encodeToString(EditMessageRequest(messageId, cipherText, baseHash))
            postJson("$baseUrl?action=editMessage", body)
            true
        }.getOrDefault(false)
    }

    suspend fun deleteMessage(messageId: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val body = json.encodeToString(DeleteMessageRequest(messageId))
            postJson("$baseUrl?action=deleteMessage", body)
            true
        }.getOrDefault(false)
    }

    suspend fun updateProfile(
        userId: String,
        username: String,
        firstName: String,
        lastName: String,
        bio: String
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val body = json.encodeToString(
                RegisterRequest(userId, username, "", firstName, lastName, bio)
            )
            postJson("$baseUrl?action=updateProfile", body)
            true
        }.getOrDefault(false)
    }

    suspend fun fetchUsers(): List<RemoteUserDto> = withContext(Dispatchers.IO) {
        runCatching {
            val response = getText("$baseUrl?action=users")
            json.decodeFromString<List<RemoteUserDto>>(response)
        }.getOrDefault(emptyList())
    }

    suspend fun sendMessage(
        messageId: String,
        chatId: String,
        chatTitle: String,
        senderId: String,
        senderName: String,
        cipherText: String,
        baseHash: String,
        timestampMillis: Long
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val body = json.encodeToString(
                SendMessageRequest(
                    messageId = messageId,
                    chatId = chatId,
                    chatTitle = chatTitle,
                    senderId = senderId,
                    senderName = senderName,
                    cipherText = cipherText,
                    baseHash = baseHash,
                    timestampMillis = timestampMillis
                )
            )
            postJson("$baseUrl?action=sendMessage", body)
            true
        }.getOrDefault(false)
    }

    suspend fun fetchMessages(chatId: String, afterMillis: Long): List<RemoteMessageDto>? =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = getText("$baseUrl?action=getMessages&chatId=$chatId&after=$afterMillis")
                json.decodeFromString<List<RemoteMessageDto>>(response)
            }.getOrNull()
        }

    private fun getText(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 4000
            readTimeout = 4000
        }
        return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    suspend fun loginUser(username: String, passwordHash: String): RemoteUserDto? =
        withContext(Dispatchers.IO) {
            runCatching {
                val body = json.encodeToString(LoginRequest(username, passwordHash))
                val response = postJson("$baseUrl?action=login", body)
                val parsed = json.decodeFromString<LoginResponse>(response)
                if (parsed.ok) parsed.user else null
            }.getOrNull()
        }

    suspend fun fetchUserChats(userId: String): List<RemoteChatDto> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = getText("$baseUrl?action=getUserChats&userId=$userId")
                json.decodeFromString<List<RemoteChatDto>>(response)
            }.getOrDefault(emptyList())
        }


    private fun postJson(urlString: String, jsonBody: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 4000
            readTimeout = 4000
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }
        conn.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(jsonBody) }
        return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }
}
