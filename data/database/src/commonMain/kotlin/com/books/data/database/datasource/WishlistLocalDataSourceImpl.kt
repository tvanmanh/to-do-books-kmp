package com.books.data.database.datasource

import com.books.data.database.dao.WishlistDao
import com.books.data.database.datasource.model.WishlistLocalItem
import com.books.data.database.entity.WishlistEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Room-backed implementation of [WishlistLocalDataSource]. */
class WishlistLocalDataSourceImpl(
    private val dao: WishlistDao,
) : WishlistLocalDataSource {
    override fun observeWishlistIds(): Flow<Set<String>> =
        dao.observeWishlist().map { items -> items.map { it.id }.toSet() }

    override fun observePendingWishlistIds(): Flow<Set<String>> =
        dao.observePendingWishlist().map { items -> items.map { it.id }.toSet() }

    override fun observeWishlist(): Flow<List<WishlistLocalItem>> =
        dao.observeWishlist().map { items -> items.map { WishlistLocalItem(id = it.id, synced = it.synced) } }

    override suspend fun toggleWishlist(id: String, isWishlisted: Boolean) {
        if (isWishlisted) dao.deleteWishlist(id) else dao.upsertWishlist(WishlistEntity(id = id, synced = false))
    }

    override suspend fun upsertWishlist(item: WishlistLocalItem) =
        dao.upsertWishlist(WishlistEntity(id = item.id, synced = item.synced))

    override suspend fun pendingWishlistIds(limit: Int): List<String> = dao.pendingWishlistIds(limit)

    override suspend fun markWishlistSynced(ids: List<String>) {
        if (ids.isEmpty()) return
        dao.markWishlistSynced(ids)
    }

    override suspend fun wishlistCount(): Int = dao.wishlistCount()
}
