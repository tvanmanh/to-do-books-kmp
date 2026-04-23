package com.books.shared.bridge.time

import platform.Foundation.NSDate

actual object Time {
    private const val appleReferenceOffsetSeconds = 978307200.0

    actual fun now(): Long =
        ((NSDate().timeIntervalSinceReferenceDate + appleReferenceOffsetSeconds) * 1000.0).toLong()
}
