package com.books.composeapp

import com.books.di.ensureKoinStarted
import com.books.di.performIosBackgroundSync
import com.books.di.recordIosBackgroundSync
import com.books.di.updateIosOnlineStatus

fun initializeIosBooksPlatform() {
    ensureKoinStarted()
}

fun updateIosBooksNetworkStatus(isOnline: Boolean) {
    updateIosOnlineStatus(isOnline)
}

fun recordIosBooksBackgroundSync(timestampMillis: Long) {
    recordIosBackgroundSync(timestampMillis)
}

fun performIosBooksBackgroundSync() {
    performIosBackgroundSync()
}
