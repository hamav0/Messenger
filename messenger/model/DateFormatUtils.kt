package com.hamav.messenger.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

fun formatChatDate(
    timestampMillis: Long,
    nowMillis: Long = System.currentTimeMillis(),
    zoneId: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault()
): String {
    val date = Instant.ofEpochMilli(timestampMillis).atZone(zoneId).toLocalDate()
    val today = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()

    val isOlderThanYear = ChronoUnit.DAYS.between(date, today) >= 365 ||
            date.isBefore(today.minusYears(1))

    return if (isOlderThanYear) {
        date.format(DateTimeFormatter.ofPattern("dd.MM.yy", locale))
    } else {
        date.format(DateTimeFormatter.ofPattern("d MMM", locale)).removeSuffix(".")
    }
}