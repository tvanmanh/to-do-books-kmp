package com.books.data.database.datasource

import com.books.data.database.datasource.model.SyncStateLocalItem
import kotlinx.coroutines.flow.Flow

/** Contract for sync-state local persistence operations. */
interface SyncStateLocalDataSource {
    /** Persists the latest sync timestamp and state string. */
    suspend fun saveSyncState(lastSyncAt: Long?, status: String)

    /** Observes the single global sync-state row. */
    fun observeSyncState(): Flow<SyncStateLocalItem?>

    /** Returns whether the sync-state table already has data. */
    suspend fun syncStateCount(): Int
}
