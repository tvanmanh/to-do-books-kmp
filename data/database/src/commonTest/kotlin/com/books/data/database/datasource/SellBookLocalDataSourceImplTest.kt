package com.books.data.database.datasource

import com.books.data.database.dao.SellBookDao
import com.books.data.database.entity.SellBookEntity
import com.books.domain.model.data.SellBookData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/**
 * Verifies shared sell-listing local data-source behavior without requiring a platform database runtime.
 */
class SellBookLocalDataSourceImplTest {
    @Test
    fun upsertObserveAndPendingSyncUseDaoData() = runTest {
        val dao = FakeSellBookDao()
        val dataSource = SellBookLocalDataSourceImpl(dao)
        val synced = sellBook(id = "synced", updatedAt = 10L, pendingSync = false)
        val pending = sellBook(id = "pending", updatedAt = 20L, pendingSync = true)

        dataSource.upsertSellBook(synced)
        dataSource.upsertSellBook(pending)

        assertEquals(listOf(pending, synced), dataSource.observeSellBooks().first())
        assertEquals(listOf(pending), dataSource.pendingSellBooks(limit = 10))
    }

    @Test
    fun markSellBooksSyncedUpdatesOnlyRequestedRows() = runTest {
        val dao = FakeSellBookDao()
        val dataSource = SellBookLocalDataSourceImpl(dao)
        dataSource.restoreSellBooks(
            listOf(
                sellBook(id = "first", pendingSync = true),
                sellBook(id = "second", pendingSync = true),
            ),
        )

        dataSource.markSellBooksSynced(ids = listOf("first"), syncedAt = 99L)

        val books = dataSource.observeSellBooks().first().associateBy { it.id }
        assertFalse(books.getValue("first").pendingSync)
        assertEquals(99L, books.getValue("first").updatedAt)
        assertEquals(true, books.getValue("second").pendingSync)
    }

    @Test
    fun emptyMarkSyncedDoesNotCallDao() = runTest {
        val dao = FakeSellBookDao()
        val dataSource = SellBookLocalDataSourceImpl(dao)

        dataSource.markSellBooksSynced(ids = emptyList(), syncedAt = 50L)

        assertEquals(0, dao.markSyncedCallCount)
    }

    @Test
    fun deleteAndRestoreMaintainLocalRows() = runTest {
        val dao = FakeSellBookDao()
        val dataSource = SellBookLocalDataSourceImpl(dao)
        val first = sellBook(id = "first")
        val second = sellBook(id = "second")
        dataSource.restoreSellBooks(listOf(first, second))

        dataSource.deleteSellBooks(listOf("first"))
        assertEquals(listOf(second), dataSource.observeSellBooks().first())

        dataSource.restoreSellBooks(listOf(first))
        assertEquals(setOf("first", "second"), dataSource.observeSellBooks().first().map { it.id }.toSet())
    }

    private fun sellBook(
        id: String,
        updatedAt: Long = 1L,
        pendingSync: Boolean = true,
    ): SellBookData = SellBookData(
        id = id,
        title = "Title $id",
        author = "Author $id",
        condition = "Good",
        price = 12.0,
        notes = "Notes",
        updatedAt = updatedAt,
        pendingSync = pendingSync,
    )

    private class FakeSellBookDao : SellBookDao {
        private val rows = MutableStateFlow<List<SellBookEntity>>(emptyList())
        var markSyncedCallCount = 0

        override suspend fun sellBooksCount(): Int = rows.value.size

        override fun observeSellBooks(): Flow<List<SellBookEntity>> = rows

        override suspend fun upsertSellBook(item: SellBookEntity) {
            upsertSellBooks(listOf(item))
        }

        override suspend fun upsertSellBooks(items: List<SellBookEntity>) {
            val incoming = items.associateBy { it.id }
            rows.value = (rows.value.filterNot { it.id in incoming.keys } + items).sortedByDescending { it.updatedAt }
        }

        override suspend fun deleteSellBooks(ids: List<String>) {
            rows.value = rows.value.filterNot { it.id in ids }
        }

        override suspend fun pendingSellBooks(limit: Int): List<SellBookEntity> =
            rows.value.filter { it.pendingSync }.sortedByDescending { it.updatedAt }.take(limit)

        override suspend fun markSellBooksSynced(ids: List<String>, syncedAt: Long) {
            markSyncedCallCount++
            rows.value = rows.value.map { row ->
                if (row.id in ids) row.copy(pendingSync = false, updatedAt = syncedAt) else row
            }
        }
    }
}
