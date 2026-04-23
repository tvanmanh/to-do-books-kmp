package com.books.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.books.data.database.entity.WishlistEntity
import kotlinx.coroutines.flow.Flow

/** DAO dedicated to wishlist table persistence. */
@Dao
interface WishlistDao {
    @Query("SELECT COUNT(*) FROM wishlist")
    suspend fun wishlistCount(): Int

    @Query("SELECT * FROM wishlist")
    fun observeWishlist(): Flow<List<WishlistEntity>>

    @Query("SELECT * FROM wishlist WHERE synced = 0")
    fun observePendingWishlist(): Flow<List<WishlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWishlist(item: WishlistEntity)

    @Query("DELETE FROM wishlist WHERE id = :id")
    suspend fun deleteWishlist(id: String)

    @Query("DELETE FROM wishlist WHERE id IN (:ids)")
    suspend fun deleteWishlistIds(ids: List<String>)

    @Query("SELECT id FROM wishlist WHERE synced = 0 ORDER BY id LIMIT :limit")
    suspend fun pendingWishlistIds(limit: Int): List<String>

    @Query("UPDATE wishlist SET synced = 1 WHERE id IN (:ids)")
    suspend fun markWishlistSynced(ids: List<String>)
}
