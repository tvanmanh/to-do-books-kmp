package com.books.data.database.datasource

import com.books.data.database.dao.SyncStateDao
import com.books.data.database.datasource.model.SyncStateLocalItem
import com.books.data.database.entity.SyncStateEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Room-backed implementation of [SyncStateLocalDataSource]. */
class SyncStateLocalDataSourceImpl(
    private val dao: SyncStateDao,
) : SyncStateLocalDataSource {
    override suspend fun saveSyncState(lastSyncAt: Long?, status: String) {
        dao.saveSyncState(SyncStateEntity(lastSyncAt = lastSyncAt, status = status))
    }

    override fun observeSyncState(): Flow<SyncStateLocalItem?> =
        dao.observeSyncState().map { entity ->
            entity?.let { SyncStateLocalItem(lastSyncAt = it.lastSyncAt, status = it.status) }
        }

    override suspend fun syncStateCount(): Int = dao.syncStateCount()
}
