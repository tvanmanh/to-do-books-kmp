package com.books.data.database.datasource

import com.books.data.database.datasource.model.SyncStateLocalItem
import com.books.data.database.datasource.model.WishlistLocalItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Covers first-run seeding and stale demo-data reconciliation for shared Android/iOS database state.
 */
class BooksDatabaseSeederTest {
    @Test
    fun seedDemoDataCreatesSyncedWishlistAndLeavesSyncStateEmpty() = runTest {
        val wishlist = FakeWishlistLocalDataSource()
        val syncState = FakeSyncStateLocalDataSource()
        val seeder = BooksDatabaseSeeder(wishlist, syncState)

        seeder.seedDemoDataIfEmpty()

        assertEquals(setOf("book-0", "book-2"), wishlist.observeWishlistIds().first())
        assertEquals(emptySet(), wishlist.observePendingWishlistIds().first())
        assertEquals(null, syncState.observeSyncState().first())
    }

    @Test
    fun seedDemoDataMarksStaleDemoWishlistRowsSyncedAndClearsDemoSyncTimestamp() = runTest {
        val wishlist = FakeWishlistLocalDataSource(
            initialRows = listOf(WishlistLocalItem(id = "book-0", synced = false)),
        )
        val syncState = FakeSyncStateLocalDataSource(
            initialState = SyncStateLocalItem(lastSyncAt = DEMO_LAST_SYNC_AT, status = "IDLE"),
        )
        val seeder = BooksDatabaseSeeder(wishlist, syncState)

        seeder.seedDemoDataIfEmpty()

        assertEquals(emptySet(), wishlist.observePendingWishlistIds().first())
        assertEquals(null, syncState.observeSyncState().first()?.lastSyncAt)
    }

    @Test
    fun seedDemoDataKeepsRealUserWishlistRowsPending() = runTest {
        val wishlist = FakeWishlistLocalDataSource(
            initialRows = listOf(WishlistLocalItem(id = "book-9", synced = false)),
        )
        val syncState = FakeSyncStateLocalDataSource(
            initialState = SyncStateLocalItem(lastSyncAt = DEMO_LAST_SYNC_AT, status = "IDLE"),
        )
        val seeder = BooksDatabaseSeeder(wishlist, syncState)

        seeder.seedDemoDataIfEmpty()

        assertEquals(setOf("book-9"), wishlist.observePendingWishlistIds().first())
        assertEquals(null, syncState.observeSyncState().first()?.lastSyncAt)
    }

    private class FakeWishlistLocalDataSource(
        initialRows: List<WishlistLocalItem> = emptyList(),
    ) : WishlistLocalDataSource {
        private val rows = MutableStateFlow(initialRows)

        override fun observeWishlistIds(): Flow<Set<String>> = rows.map { items -> items.map { it.id }.toSet() }

        override fun observePendingWishlistIds(): Flow<Set<String>> =
            rows.map { items -> items.filterNot { it.synced }.map { it.id }.toSet() }

        override fun observeWishlist(): Flow<List<WishlistLocalItem>> = rows

        override suspend fun toggleWishlist(id: String, isWishlisted: Boolean) {
            rows.value = if (isWishlisted) {
                rows.value.filterNot { it.id == id }
            } else {
                rows.value.filterNot { it.id == id } + WishlistLocalItem(id = id, synced = false)
            }
        }

        override suspend fun upsertWishlist(item: WishlistLocalItem) {
            rows.value = rows.value.filterNot { it.id == item.id } + item
        }

        override suspend fun pendingWishlistIds(limit: Int): List<String> =
            rows.value.filterNot { it.synced }.map { it.id }.sorted().take(limit)

        override suspend fun markWishlistSynced(ids: List<String>) {
            rows.value = rows.value.map { item ->
                if (item.id in ids) item.copy(synced = true) else item
            }
        }

        override suspend fun wishlistCount(): Int = rows.value.size
    }

    private class FakeSyncStateLocalDataSource(
        initialState: SyncStateLocalItem? = null,
    ) : SyncStateLocalDataSource {
        private val state = MutableStateFlow(initialState)

        override suspend fun saveSyncState(lastSyncAt: Long?, status: String) {
            state.value = SyncStateLocalItem(lastSyncAt = lastSyncAt, status = status)
        }

        override fun observeSyncState(): Flow<SyncStateLocalItem?> = state

        override suspend fun syncStateCount(): Int = if (state.value == null) 0 else 1
    }

    private companion object {
        const val DEMO_LAST_SYNC_AT = 1_776_818_520_000L
    }
}
