package com.hamav.messenger.data.local

import android.content.Context
import androidx.core.content.edit
import com.hamav.messenger.R
import com.hamav.messenger.crypto.BaseHashGenerator
import java.security.SecureRandom

data class UserProfile(
    val userId: String,
    val username: String,
    val firstName: String = "",
    val lastName: String = "",
    val bio: String = ""
) {
    val displayName: String
        get() = listOf(firstName, lastName)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { username }
}

sealed interface AuthResult {
    data class Success(val profile: UserProfile) : AuthResult
    data class Error(val message: String) : AuthResult
}

class AuthStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext
        .getSharedPreferences("messenger_auth", Context.MODE_PRIVATE)

    private val random = SecureRandom()

    fun isUsernameValid(username: String): Boolean =
        USERNAME_REGEX.matches(username)

    fun getCurrentProfile(): UserProfile? {
        val userId = prefs.getString(KEY_CURRENT_USER_ID, null) ?: return null
        val username = prefs.getString("${userId}_username", null) ?: return null
        return UserProfile(
            userId = userId,
            username = username,
            firstName = prefs.getString("${userId}_first_name", "") ?: "",
            lastName = prefs.getString("${userId}_last_name", "") ?: "",
            bio = prefs.getString("${userId}_bio", "") ?: ""
        )
    }

    fun register(rawUsername: String, rawPassword: String): AuthResult {
        val username = rawUsername.trim()
        val password = rawPassword.trim()

        if (!isUsernameValid(username)) {
            return AuthResult.Error(appContext.getString(R.string.errInvalidUsername))
        }
        if (password.length < 4) {
            return AuthResult.Error(appContext.getString(R.string.errShortPassword))
        }

        val lookupKey = "$USERNAME_LOOKUP_PREFIX${username.lowercase()}"
        if (prefs.contains(lookupKey)) {
            return AuthResult.Error(appContext.getString(R.string.errUsernameTaken))
        }

        val userId = generateUniqueUserId()
        prefs.edit {
            putString(lookupKey, userId)
            putString("${userId}_username", username)
            putString("${userId}_password_hash", hashPassword(userId, password))
            putString("${userId}_first_name", username)
            putString(KEY_CURRENT_USER_ID, userId)
        }
        return AuthResult.Success(getCurrentProfile()!!)
    }

    fun login(rawUsername: String, rawPassword: String): AuthResult {
        val username = rawUsername.trim()
        val password = rawPassword.trim()

        if (username.isEmpty() || password.isEmpty()) {
            return AuthResult.Error(appContext.getString(R.string.errEmptyCredentials))
        }

        val userId = prefs.getString("$USERNAME_LOOKUP_PREFIX${username.lowercase()}", null)
            ?: return AuthResult.Error(appContext.getString(R.string.errUserNotFound))

        val savedHash = prefs.getString("${userId}_password_hash", null)
        if (savedHash != hashPassword(userId, password)) {
            return AuthResult.Error(appContext.getString(R.string.errWrongPassword))
        }

        prefs.edit { putString(KEY_CURRENT_USER_ID, userId) }
        return AuthResult.Success(getCurrentProfile()!!)
    }

    fun updateProfile(
        newUsername: String,
        firstName: String,
        lastName: String,
        bio: String
    ): AuthResult {
        val current = getCurrentProfile()
            ?: return AuthResult.Error(appContext.getString(R.string.errSessionNotFound))
        val trimmedUser = newUsername.trim()

        if (!isUsernameValid(trimmedUser)) {
            return AuthResult.Error(appContext.getString(R.string.errInvalidUsername))
        }

        val oldLookup = "$USERNAME_LOOKUP_PREFIX${current.username.lowercase()}"
        val newLookup = "$USERNAME_LOOKUP_PREFIX${trimmedUser.lowercase()}"

        if (oldLookup != newLookup && prefs.contains(newLookup)) {
            return AuthResult.Error(appContext.getString(R.string.errUsernameTaken))
        }

        prefs.edit {
            if (oldLookup != newLookup) {
                remove(oldLookup)
                putString(newLookup, current.userId)
            }
            putString("${current.userId}_username", trimmedUser)
            putString("${current.userId}_first_name", firstName.trim())
            putString("${current.userId}_last_name", lastName.trim())
            putString("${current.userId}_bio", bio.trim())
        }
        return AuthResult.Success(getCurrentProfile()!!)
    }

    fun logout() {
        prefs.edit { remove(KEY_CURRENT_USER_ID) }
    }

    fun saveRemoteSession(profile: UserProfile, passwordHash: String) {
        val lookupKey = "$USERNAME_LOOKUP_PREFIX${profile.username.lowercase()}"
        prefs.edit {
            putString(lookupKey, profile.userId)
            putString("${profile.userId}_username", profile.username)
            putString("${profile.userId}_password_hash", passwordHash)
            putString("${profile.userId}_first_name", profile.firstName)
            putString("${profile.userId}_last_name", profile.lastName)
            putString("${profile.userId}_bio", profile.bio)
            putString(KEY_CURRENT_USER_ID, profile.userId)
        }
    }

    private fun generateUniqueUserId(): String {
        while (true) {
            val candidate = (1..16)
                .map { ID_ALPHABET[random.nextInt(ID_ALPHABET.length)] }
                .joinToString("")
            if (!prefs.contains("${candidate}_username")) {
                return candidate
            }
        }
    }

    private fun hashPassword(userId: String, password: String): String =
        BaseHashGenerator.sha256Hex("$userId:$password:app_salt_v2")

    companion object {
        private const val KEY_CURRENT_USER_ID = "current_user_id"
        private const val USERNAME_LOOKUP_PREFIX = "uname_to_id_"
        private const val ID_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        private val USERNAME_REGEX = Regex("^[a-zA-Z0-9_](?!.*[._]{2})[a-zA-Z0-9._]{1,22}[a-zA-Z0-9_]$")
    }
}
