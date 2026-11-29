package com.hamav.messenger.crypto

import java.security.MessageDigest

object BaseHashGenerator {

    fun sha256Hex(plainText: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(plainText.toByteArray(Charsets.UTF_8))
        return buildString(bytes.size * 2) {
            for (byte in bytes) {
                append("%02x".format(byte))
            }
        }
    }
}