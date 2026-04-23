package com.books.data.repository.sync

import com.books.shared.bridge.sync.SyncRuntime

class BackgroundSyncSchedulerImpl : BackgroundSyncScheduler {
    override fun enqueue() {
        SyncRuntime.ensureAutomaticSync()
    }
}
