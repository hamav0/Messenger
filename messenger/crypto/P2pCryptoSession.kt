package com.hamav.messenger.crypto

import android.util.Base64
import java.nio.ByteBuffer
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.spec.ECGenParameterSpec
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class P2pCryptoSession {
    private val keyPair = KeyPairGenerator.getInstance("EC").apply {
        initialize(ECGenParameterSpec("secp256r1"), SecureRandom())
    }.generateKeyPair()

    private val secureRandom = SecureRandom()

    @Volatile
    private var sharedAesKey: SecretKeySpec? = null

    fun getPublicKeyBase64(): String =
        Base64.encodeToString(keyPair.public.encoded, Base64.NO_WRAP)

    fun deriveSharedSecret(peerPublicKeyBase64: String) {
        val peerBytes = Base64.decode(peerPublicKeyBase64, Base64.NO_WRAP)
        val peerPublicKey = KeyFactory.getInstance("EC")
            .generatePublic(X509EncodedKeySpec(peerBytes))

        val agreement = KeyAgreement.getInstance("ECDH")
        agreement.init(keyPair.private)
        agreement.doPhase(peerPublicKey, true)
        val rawSecret = agreement.generateSecret()

        // Превращаем общий секрет ECDH в 256-битный ключ AES через SHA-256
        val aesKeyBytes = MessageDigest.getInstance("SHA-256").digest(rawSecret)
        sharedAesKey = SecretKeySpec(aesKeyBytes, "AES")
    }

    fun isReady(): Boolean = sharedAesKey != null

    fun getSafetyEmojiCode(): String? {
        val keyBytes = sharedAesKey?.encoded ?: return null
        val emojiAlphabet = listOf(
            "🔐", "🚀", "🦊", "💎", "🛡️", "⚡", "🌙", "🔥",
            "🧭", "🛰️", "🐉", "🍀", "🎯", "🔮", "⚓", "🦉",
            "❄️", "🌊", "🪐", "🎭", "🗝️", "🦅", "🌿", "💠",
            "🎲", "🔭", "🦄", "🌋", "🧊", "🦚", "⚡", "🌀"
        )
        return (0 until 4).joinToString(" ") { index ->
            val unsignedByte = keyBytes[index].toInt() and 0xFF
            emojiAlphabet[unsignedByte % emojiAlphabet.size]
        }
    }


    fun encryptWirePayload(plainJson: String): ByteArray {
        val key = sharedAesKey ?: error("ECDH handshake not completed")
        val iv = ByteArray(12).also(secureRandom::nextBytes)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val encrypted = cipher.doFinal(plainJson.toByteArray(Charsets.UTF_8))

        return ByteBuffer.allocate(iv.size + encrypted.size)
            .put(iv)
            .put(encrypted)
            .array()
    }

    fun decryptWirePayload(wireBytes: ByteArray): String? = runCatching {
        val key = sharedAesKey ?: return null
        if (wireBytes.size <= 12) return null

        val buffer = ByteBuffer.wrap(wireBytes)
        val iv = ByteArray(12).also(buffer::get)
        val encrypted = ByteArray(buffer.remaining()).also(buffer::get)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }.getOrNull()
}
