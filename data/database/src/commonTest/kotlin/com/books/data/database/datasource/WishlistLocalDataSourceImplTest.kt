package com.books.data.database.datasource

import com.books.data.database.dao.WishlistDao
import com.books.data.database.datasource.model.WishlistLocalItem
import com.books.data.database.entity.WishlistEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Verifies shared wishlist local data-source behavior with a fake DAO that mirrors table state.
 */
class WishlistLocalDataSourceImplTest {
    @Test
    fun toggleWishlistInsertsUnsyncedRowWhenNotWishlisted() = runTest {
        val dao = FakeWishlistDao()
        val dataSource = WishlistLocalDataSourceImpl(dao)

        dataSource.toggleWishlist(id = "book-1", isWishlisted = false)

        assertEquals(setOf("book-1"), dataSource.observeWishlistIds().first())
        assertEquals(setOf("book-1"), dataSource.observePendingWishlistIds().first())
        assertEquals(1, dataSource.wishlistCount())
    }

    @Test
    fun toggleWishlistDeletesRowWhenAlreadyWishlisted() = runTest {
        val dao = FakeWishlistDao()
        val dataSource = WishlistLocalDataSourceImpl(dao)
        dataSource.upsertWishlist(WishlistLocalItem(id = "book-1", synced = true))

        dataSource.toggleWishlist(id = "book-1", isWishlisted = true)

        assertEquals(emptySet(), dataSource.observeWishlistIds().first())
        assertEquals(0, dataSource.wishlistCount())
    }

    @Test
    fun pendingAndMarkSyncedUseDaoState() = runTest {
        val dao = FakeWishlistDao()
        val dataSource = WishlistLocalDataSourceImpl(dao)
        dataSource.upsertWishlist(WishlistLocalItem(id = "book-1", synced = false))
        dataSource.upsertWishlist(WishlistLocalItem(id = "book-2", synced = false))

        assertEquals(listOf("book-1"), dataSource.pendingWishlistIds(limit = 1))

        dataSource.markWishlistSynced(listOf("book-1"))

        assertEquals(setOf("book-2"), dataSource.observePendingWishlistIds().first())
    }

    @Test
    fun emptyMarkSyncedDoesNotCallDao() = runTest {
        val dao = FakeWishlistDao()
        val dataSource = WishlistLocalDataSourceImpl(dao)

        dataSource.markWishlistSynced(emptyList())

        assertEquals(0, dao.markSyncedCallCount)
    }

    private class FakeWishlistDao : WishlistDao {
        private val rows = MutableStateFlow<List<WishlistEntity>>(emptyList())
        var markSyncedCallCount = 0

        override suspend fun wishlistCount(): Int = rows.value.size

        override fun observeWishlist(): Flow<List<WishlistEntity>> = rows

        override fun observePendingWishlist(): Flow<List<WishlistEntity>> =
            MutableStateFlow(rows.value.filterNot { it.synced })

        override suspend fun upsertWishlist(item: WishlistEntity) {
            rows.value = rows.value.filterNot { it.id == item.id } + item
        }

        override suspend fun deleteWishlist(id: String) {
            rows.value = rows.value.filterNot { it.id == id }
        }

        override suspend fun deleteWishlistIds(ids: List<String>) {
            rows.value = rows.value.filterNot { it.id in ids }
        }

        override suspend fun pendingWishlistIds(limit: Int): List<String> =
            rows.value.filterNot { it.synced }.map { it.id }.sorted().take(limit)

        override suspend fun markWishlistSynced(ids: List<String>) {
            markSyncedCallCount++
            rows.value = rows.value.map { row ->
                if (row.id in ids) row.copy(synced = true) else row
            }
        }
    }
}
