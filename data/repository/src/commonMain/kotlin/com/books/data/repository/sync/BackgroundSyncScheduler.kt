package com.books.data.repository.sync

/** Platform bridge for scheduling background sync work. */
interface BackgroundSyncScheduler {
    fun enqueue()
}
