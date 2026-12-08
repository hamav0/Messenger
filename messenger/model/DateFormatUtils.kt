package com.hamav.messenger.model

import android.content.Context
import com.hamav.messenger.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

fun formatMessageTime(timestampMillis: Long, use24Hour: Boolean): String {
    val time = Instant.ofEpochMilli(timestampMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalTime()
    val pattern = if (use24Hour) "HH:mm" else "h:mm a"
    val formatter = DateTimeFormatter.ofPattern(pattern, Locale.US)
    return time.format(formatter)
}

fun getMessageLocalDate(timestampMillis: Long): LocalDate =
    Instant.ofEpochMilli(timestampMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()

fun formatChatDateSeparator(
    date: LocalDate,
    context: Context,
    locale: Locale = Locale.getDefault()
): String {
    val today = LocalDate.now(ZoneId.systemDefault())
    val daysDiff = ChronoUnit.DAYS.between(date, today)

    return when (daysDiff) {
        0L -> context.getString(R.string.dateToday)
        1L -> context.getString(R.string.dateYesterday)
        2L -> context.getString(R.string.dateDayBeforeYesterday)
        else -> {
            val isRussian = locale.language.equals("ru", ignoreCase = true)
            val pattern = if (date.year == today.year) {
                if (isRussian) "d MMMM" else "MMMM d"
            } else {
                if (isRussian) "d MMMM yyyy 'года'" else "MMMM d, yyyy"
            }
            date.format(DateTimeFormatter.ofPattern(pattern, locale))
        }
    }
}
