package com.books.shared.bridge.time

actual object Time {
    actual fun now(): Long = System.currentTimeMillis()
}
