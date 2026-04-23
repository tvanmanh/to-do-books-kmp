package com.books.shared.bridge.sync

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSUserDefaults

actual object SyncRuntime {
    actual fun loadLastSyncLabel(): String {
        return NSUserDefaults.standardUserDefaults.stringForKey(LAST_SYNC_KEY) ?: "Never"
    }

    actual fun recordSync(): String {
        val label = formatNow()
        NSUserDefaults.standardUserDefaults.setObject(label, forKey = LAST_SYNC_KEY)
        return label
    }

    actual fun ensureAutomaticSync() = Unit
}

private fun formatNow(): String {
    val formatter = NSDateFormatter().apply {
        dateFormat = "MMM dd, yyyy • HH:mm"
    }
    return formatter.stringFromDate(NSDate())
}
