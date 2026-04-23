package com.books.data.database.datasource

import com.books.data.database.datasource.model.WishlistLocalItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Seeds and normalizes first-run local state without leaking that logic into feature repositories. */
class BooksDatabaseSeeder(
    private val wishlistLocalDataSource: WishlistLocalDataSource,
    private val syncStateLocalDataSource: SyncStateLocalDataSource,
) {
    private val seedMutex = Mutex()

    /** Seeds only non-sync demo data exactly once when local tables are empty. */
    suspend fun seedDemoDataIfEmpty() = seedMutex.withLock {
        seedWishlistIfEmpty()
        reconcileSeededPendingStateIfNeeded()
    }

    /** Inserts a demo wishlist set for first launch. */
    private suspend fun seedWishlistIfEmpty() {
        if (wishlistLocalDataSource.wishlistCount() > 0) return
        wishlistLocalDataSource.upsertWishlist(WishlistLocalItem(id = "book-0", synced = true))
        wishlistLocalDataSource.upsertWishlist(WishlistLocalItem(id = "book-2", synced = true))
    }

    /**
     * Upgrades older first-run demo data where Sync had a fake timestamp or seeded wishlist rows
     * were incorrectly treated as unsynced.
     *
     * Sync must start empty, so the legacy demo timestamp is reset to a `Never` state. Known demo
     * wishlist rows are also marked synced so Sync pending counts reflect real user changes only.
     */
    private suspend fun reconcileSeededPendingStateIfNeeded() {
        val syncState = syncStateLocalDataSource.observeSyncState().first() ?: return
        if (syncState.status != "IDLE" || syncState.lastSyncAt != DEMO_LAST_SYNC_AT) return

        val wishlist = wishlistLocalDataSource.observeWishlist().first()
        val staleDemoWishlistIds = wishlist
            .filter { item -> !item.synced && item.id in DEMO_WISHLIST_IDS }
            .map { it.id }

        if (staleDemoWishlistIds.isNotEmpty()) {
            wishlistLocalDataSource.markWishlistSynced(staleDemoWishlistIds)
        }
        syncStateLocalDataSource.saveSyncState(lastSyncAt = null, status = "IDLE")
    }

    private companion object {
        const val DEMO_LAST_SYNC_AT = 1_776_818_520_000L
        val DEMO_WISHLIST_IDS = setOf("book-0", "book-2")
    }
}
