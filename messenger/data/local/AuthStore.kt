package com.hamav.messenger.data.local

import android.content.Context
import androidx.core.content.edit
import com.hamav.messenger.crypto.BaseHashGenerator

data class UserProfile(
    val username: String,
    val firstName: String = "",
    val lastName: String = "",
    val bio: String = ""
)

sealed interface AuthResult {
    data class Success(val profile: UserProfile) : AuthResult
    data class Error(val message: String) : AuthResult
}

class AuthStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("hamav_auth", Context.MODE_PRIVATE)

    fun getCurrentProfile(): UserProfile? {
        val username = prefs.getString(KEY_CURRENT_USER, null) ?: return null
        val key = username.lowercase()
        return UserProfile(
            username = username,
            firstName = prefs.getString("${key}_first_name", "") ?: "",
            lastName = prefs.getString("${key}_last_name", "") ?: "",
            bio = prefs.getString("${key}_bio", "") ?: ""
        )
    }

    fun register(rawLogin: String, rawPassword: String): AuthResult {
        val login = rawLogin.trim()
        val password = rawPassword.trim()

        if (login.length < 3) return AuthResult.Error("Логин должен содержать минимум 3 символа")
        if (password.length < 4) return AuthResult.Error("Пароль должен содержать минимум 4 символа")

        val key = login.lowercase()
        if (prefs.contains("$USER_PREFIX$key")) {
            return AuthResult.Error("Пользователь с таким логином уже существует")
        }

        prefs.edit {
            putString("$USER_PREFIX$key", hashPassword(login, password))
            putString("${key}_first_name", login)
            putString(KEY_CURRENT_USER, login)
        }
        return AuthResult.Success(getCurrentProfile()!!)
    }

    fun login(rawLogin: String, rawPassword: String): AuthResult {
        val login = rawLogin.trim()
        val password = rawPassword.trim()

        if (login.isEmpty() || password.isEmpty()) {
            return AuthResult.Error("Заполните логин и пароль")
        }

        val key = login.lowercase()
        val savedHash = prefs.getString("$USER_PREFIX$key", null)
            ?: return AuthResult.Error("Пользователь не найден")

        if (savedHash != hashPassword(login, password)) {
            return AuthResult.Error("Неверный пароль")
        }

        prefs.edit { putString(KEY_CURRENT_USER, login) }
        return AuthResult.Success(getCurrentProfile()!!)
    }

    fun updateProfile(
        newUsername: String,
        firstName: String,
        lastName: String,
        bio: String
    ): AuthResult {
        val current = getCurrentProfile() ?: return AuthResult.Error("Сессия не найдена")
        val trimmedUser = newUsername.trim()
        if (trimmedUser.length < 3) {
            return AuthResult.Error("Юзернейм должен содержать минимум 3 символа")
        }

        val oldKey = current.username.lowercase()
        val newKey = trimmedUser.lowercase()

        if (oldKey != newKey && prefs.contains("$USER_PREFIX$newKey")) {
            return AuthResult.Error("Этот юзернейм уже занят")
        }

        val savedPasswordHash = prefs.getString("$USER_PREFIX$oldKey", "") ?: ""

        prefs.edit {
            if (oldKey != newKey) {
                remove("$USER_PREFIX$oldKey")
                remove("${oldKey}_first_name")
                remove("${oldKey}_last_name")
                remove("${oldKey}_bio")
                putString("$USER_PREFIX$newKey", savedPasswordHash)
            }
            putString("${newKey}_first_name", firstName.trim())
            putString("${newKey}_last_name", lastName.trim())
            putString("${newKey}_bio", bio.trim())
            putString(KEY_CURRENT_USER, trimmedUser)
        }
        return AuthResult.Success(getCurrentProfile()!!)
    }

    fun logout() {
        prefs.edit { remove(KEY_CURRENT_USER) }
    }

    private fun hashPassword(login: String, password: String): String =
        BaseHashGenerator.sha256Hex("${login.lowercase()}:$password:hamav_salt_v1")

    companion object {
        private const val KEY_CURRENT_USER = "current_user"
        private const val USER_PREFIX = "user_hash_"
    }
}
