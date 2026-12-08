package com.hamav.messenger.crypto

import android.util.Base64
import java.nio.ByteBuffer
import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class MessageCipher(
    private val secureRandom: SecureRandom = SecureRandom()
) {
    // Кэш расшифрованных сообщений: (cipherText + ключ) -> результат, чтобы не гонять PBKDF2 при скролле
    private val decryptCache = ConcurrentHashMap<String, DecryptResult>()

    fun encrypt(plainText: String, customKey: String?): String {
        if (customKey.isNullOrEmpty()) {
            val encoded = Base64.encodeToString(
                plainText.toByteArray(Charsets.UTF_8),
                Base64.NO_WRAP
            )
            return "$BASE_PREFIX$encoded"
        }

        val salt = ByteArray(SALT_SIZE_BYTES).also(secureRandom::nextBytes)
        val iv = ByteArray(GCM_IV_SIZE_BYTES).also(secureRandom::nextBytes)
        val secretKey = deriveKey(customKey, salt)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
        val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

        val payload = ByteBuffer.allocate(1 + SALT_SIZE_BYTES + iv.size + encryptedBytes.size)
            .put(SALT_SIZE_BYTES.toByte())
            .put(salt)
            .put(iv)
            .put(encryptedBytes)
            .array()

        return "$KEY_PREFIX${Base64.encodeToString(payload, Base64.NO_WRAP)}"
    }

    fun decrypt(cipherText: String, customKey: String?): DecryptResult {
        if (cipherText.startsWith(KEY_PREFIX) && customKey.isNullOrEmpty()) {
            return DecryptResult.KeyMissing
        }

        val cacheKey = "${customKey.orEmpty()}|$cipherText"
        decryptCache[cacheKey]?.let { return it }

        val result = when {
            cipherText.startsWith(BASE_PREFIX) -> {
                runCatching {
                    val raw = cipherText.removePrefix(BASE_PREFIX)
                    val decoded = Base64.decode(raw, Base64.NO_WRAP)
                    DecryptResult.Success(String(decoded, Charsets.UTF_8))
                }.getOrDefault(DecryptResult.InvalidKeyOrCorrupted)
            }

            cipherText.startsWith(KEY_PREFIX) -> {
                runCatching {
                    val raw = cipherText.removePrefix(KEY_PREFIX)
                    val payload = Base64.decode(raw, Base64.NO_WRAP)
                    val buffer = ByteBuffer.wrap(payload)

                    val saltLen = buffer.get().toInt() and 0xFF
                    if (saltLen <= 0 || saltLen > buffer.remaining()) {
                        return DecryptResult.InvalidKeyOrCorrupted
                    }

                    val salt = ByteArray(saltLen).also(buffer::get)
                    if (buffer.remaining() < GCM_IV_SIZE_BYTES + 1) {
                        return DecryptResult.InvalidKeyOrCorrupted
                    }

                    val iv = ByteArray(GCM_IV_SIZE_BYTES).also(buffer::get)
                    val encryptedBytes = ByteArray(buffer.remaining()).also(buffer::get)

                    val secretKey = deriveKey(customKey!!, salt)
                    val cipher = Cipher.getInstance(TRANSFORMATION)
                    cipher.init(
                        Cipher.DECRYPT_MODE,
                        secretKey,
                        GCMParameterSpec(GCM_TAG_BITS, iv)
                    )
                    val plainBytes = cipher.doFinal(encryptedBytes)
                    DecryptResult.Success(String(plainBytes, Charsets.UTF_8))
                }.getOrDefault(DecryptResult.InvalidKeyOrCorrupted)
            }

            else -> DecryptResult.InvalidKeyOrCorrupted
        }

        if (decryptCache.size > 500) {
            decryptCache.clear()
        }
        decryptCache[cacheKey] = result
        return result
    }

    private fun deriveKey(customKey: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(customKey.toCharArray(), salt, PBKDF2_ITERATIONS, AES_KEY_BITS)
        val factory = SecretKeyFactory.getInstance(KEY_DERIVATION_ALGORITHM)
        val keyBytes = factory.generateSecret(spec).encoded
        spec.clearPassword()
        return SecretKeySpec(keyBytes, "AES")
    }

    fun clearCache() {
        decryptCache.clear()
    }

    companion object {
        private const val BASE_PREFIX = "BASE:"
        private const val KEY_PREFIX = "ENC:"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_DERIVATION_ALGORITHM = "PBKDF2WithHmacSHA256"
        private const val PBKDF2_ITERATIONS = 100_000
        private const val AES_KEY_BITS = 256
        private const val SALT_SIZE_BYTES = 16
        private const val GCM_IV_SIZE_BYTES = 12
        private const val GCM_TAG_BITS = 128
    }
}
