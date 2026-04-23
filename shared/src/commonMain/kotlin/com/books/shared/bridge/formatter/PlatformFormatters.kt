package com.books.shared.bridge.formatter

/**
 * Platform bridge for date/time text that needs native locale or formatter behavior.
 */
internal expect object PlatformFormatters {
    /**
     * Formats a nullable epoch timestamp into the label shown by the app.
     */
    fun timestamp(value: Long?): String
}
