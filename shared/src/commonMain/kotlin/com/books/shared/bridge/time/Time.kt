package com.books.shared.bridge.time

/**
 * Platform bridge for retrieving wall-clock time in shared code.
 */
expect object Time {
    /**
     * Returns the current epoch time in milliseconds.
     */
    fun now(): Long
}
