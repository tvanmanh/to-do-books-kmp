package com.books.shared.bridge.formatter

import com.books.shared.rsc.strings.StringsApp
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.localeWithLocaleIdentifier

internal actual object PlatformFormatters {
    private const val appleReferenceOffsetSeconds = 978307200.0
    private val dateFormatter = NSDateFormatter()

    init {
        dateFormatter.dateFormat = "MMM d, yyyy • HH:mm"
        dateFormatter.locale = NSLocale.localeWithLocaleIdentifier("en_US_POSIX")
    }

    actual fun timestamp(value: Long?): String {
        if (value == null) return StringsApp.never
        val secondsSinceReferenceDate = (value.toDouble() / 1000.0) - appleReferenceOffsetSeconds
        val date = NSDate(timeIntervalSinceReferenceDate = secondsSinceReferenceDate)
        return dateFormatter.stringFromDate(date)
    }
}
