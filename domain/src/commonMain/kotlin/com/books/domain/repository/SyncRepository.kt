package com.books.domain.repository

import com.books.domain.model.data.SyncStatusData
import kotlinx.coroutines.flow.Flow

/** Domain contract for manual and background synchronization state. */
interface SyncRepository {
    /** Emits current sync state, last sync time, and pending item count. */
    fun observeStatus(): Flow<SyncStatusData>

    /** Attempts an immediate foreground sync of pending local changes. */
    suspend fun runManualSync(): Result<Unit>

    /** Schedules background sync work with the platform scheduler. */
    fun enqueueBackgroundSync()
}
