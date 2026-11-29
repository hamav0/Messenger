package com.hamav.messenger.model

enum class SyncStatus {
    SENT,
    PENDING,
    FAILED
}

enum class KeyState {
    NOT_SET,
    ACTIVE,
    INVALID_OR_LOCKED
}