package com.hamav.messenger.crypto

sealed interface DecryptResult {
    data class Success(val plainText: String) : DecryptResult
    data object KeyMissing : DecryptResult
    data object InvalidKeyOrCorrupted : DecryptResult
}