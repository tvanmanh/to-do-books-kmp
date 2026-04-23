package com.books.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.books.data.database.entity.SellBookEntity
import kotlinx.coroutines.flow.Flow

/** DAO dedicated to local sell listing persistence. */
@Dao
interface SellBookDao {
    @Query("SELECT COUNT(*) FROM sell_books")
    suspend fun sellBooksCount(): Int

    @Query("SELECT * FROM sell_books ORDER BY updatedAt DESC")
    fun observeSellBooks(): Flow<List<SellBookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSellBook(item: SellBookEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSellBooks(items: List<SellBookEntity>)

    @Query("DELETE FROM sell_books WHERE id IN (:ids)")
    suspend fun deleteSellBooks(ids: List<String>)

    @Query("SELECT * FROM sell_books WHERE pendingSync = 1 ORDER BY updatedAt DESC LIMIT :limit")
    suspend fun pendingSellBooks(limit: Int): List<SellBookEntity>

    @Query("UPDATE sell_books SET pendingSync = 0, updatedAt = :syncedAt WHERE id IN (:ids)")
    suspend fun markSellBooksSynced(ids: List<String>, syncedAt: Long)
}
