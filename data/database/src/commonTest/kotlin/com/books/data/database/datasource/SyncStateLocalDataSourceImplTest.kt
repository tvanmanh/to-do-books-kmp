package com.books.data.database.datasource

import com.books.data.database.dao.SyncStateDao
import com.books.data.database.entity.SyncStateEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Verifies shared sync-state local data-source behavior without depending on Android or iOS database drivers.
 */
class SyncStateLocalDataSourceImplTest {
    @Test
    fun saveAndObserveSyncStateMapsDaoEntity() = runTest {
        val dao = FakeSyncStateDao()
        val dataSource = SyncStateLocalDataSourceImpl(dao)

        dataSource.saveSyncState(lastSyncAt = 123L, status = "SUCCESS")

        val state = dataSource.observeSyncState().first()
        assertEquals(123L, state?.lastSyncAt)
        assertEquals("SUCCESS", state?.status)
        assertEquals(1, dataSource.syncStateCount())
    }

    private class FakeSyncStateDao : SyncStateDao {
        private val row = MutableStateFlow<SyncStateEntity?>(null)

        override suspend fun saveSyncState(state: SyncStateEntity) {
            row.value = state
        }

        override suspend fun syncStateCount(): Int = if (row.value == null) 0 else 1

        override fun observeSyncState(): Flow<SyncStateEntity?> = row
    }
}
