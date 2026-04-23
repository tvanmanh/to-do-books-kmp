package com.books.shared.bridge.network

import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

actual object NetworkMonitor {
    private var isOnline: Boolean = true
    private val observers = linkedMapOf<Int, (Boolean) -> Unit>()
    private var nextObserverId = 0

    actual fun currentStatus(): Boolean = isOnline

    actual fun startObserving(onStatusChange: (Boolean) -> Unit): () -> Unit {
        val observerId = nextObserverId++
        observers[observerId] = onStatusChange
        dispatchStatus(isOnline)
        return { observers.remove(observerId) }
    }

    actual fun updateStatus(isOnline: Boolean) {
        this.isOnline = isOnline
        dispatchStatus(isOnline)
    }

    private fun dispatchStatus(isOnline: Boolean) {
        dispatch_async(dispatch_get_main_queue()) {
            observers.values.forEach { observer -> observer(isOnline) }
        }
    }
}
