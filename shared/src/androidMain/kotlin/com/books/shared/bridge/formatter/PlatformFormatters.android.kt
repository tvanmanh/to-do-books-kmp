package com.books.shared.bridge.formatter

import com.books.shared.rsc.strings.StringsApp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

internal actual object PlatformFormatters {
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy • HH:mm")

    actual fun timestamp(value: Long?): String {
        if (value == null) return StringsApp.never
        return Instant.ofEpochMilli(value)
            .atZone(ZoneId.systemDefault())
            .format(dateTimeFormatter)
    }
}
