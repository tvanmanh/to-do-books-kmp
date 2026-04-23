package com.books.data.database.datasource

import com.books.data.database.datasource.model.WishlistLocalItem
import kotlinx.coroutines.flow.Flow

/** Contract for wishlist-focused local persistence operations. */
interface WishlistLocalDataSource {
    /** Observes the current wishlist ids as a set for quick membership checks. */
    fun observeWishlistIds(): Flow<Set<String>>

    /** Observes only wishlist ids that are still pending a sync request. */
    fun observePendingWishlistIds(): Flow<Set<String>>

    /** Observes the raw wishlist rows for migration and seeding support. */
    fun observeWishlist(): Flow<List<WishlistLocalItem>>

    /** Toggles wishlist membership for one book id. */
    suspend fun toggleWishlist(id: String, isWishlisted: Boolean)

    /** Inserts or replaces one wishlist row. */
    suspend fun upsertWishlist(item: WishlistLocalItem)

    /** Returns wishlist ids that still need to be sent upstream. */
    suspend fun pendingWishlistIds(limit: Int): List<String>

    /** Marks a batch of wishlist entries as synced without removing them from the local wishlist. */
    suspend fun markWishlistSynced(ids: List<String>)

    /** Returns whether the wishlist table already has data. */
    suspend fun wishlistCount(): Int
}
