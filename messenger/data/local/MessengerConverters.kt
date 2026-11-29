package com.hamav.messenger.data.local

import androidx.room.TypeConverter
import com.hamav.messenger.model.KeyState
import com.hamav.messenger.model.SyncStatus

class MessengerConverters {

    @TypeConverter
    fun fromSyncStatus(value: SyncStatus): String = value.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus =
        runCatching { SyncStatus.valueOf(value) }.getOrDefault(SyncStatus.PENDING)

    @TypeConverter
    fun fromKeyState(value: KeyState): String = value.name

    @TypeConverter
    fun toKeyState(value: String): KeyState =
        runCatching { KeyState.valueOf(value) }.getOrDefault(KeyState.NOT_SET)
}