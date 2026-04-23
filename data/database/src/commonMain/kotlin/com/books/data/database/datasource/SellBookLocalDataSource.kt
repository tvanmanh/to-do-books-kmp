package com.books.data.database.datasource

import com.books.domain.model.data.SellBookData
import kotlinx.coroutines.flow.Flow

/** Contract for sell-listing local persistence operations. */
interface SellBookLocalDataSource {
    /** Observes local sell listings mapped into repository-facing bridge models. */
    fun observeSellBooks(): Flow<List<SellBookData>>

    /** Inserts or replaces a local sell listing. */
    suspend fun upsertSellBook(book: SellBookData)

    /** Deletes local sell listings by id. */
    suspend fun deleteSellBooks(ids: List<String>)

    /** Restores a batch of previously deleted sell listings. */
    suspend fun restoreSellBooks(books: List<SellBookData>)

    /** Returns the pending sell listings that should be considered for sync. */
    suspend fun pendingSellBooks(limit: Int): List<SellBookData>

    /** Marks the supplied listings as synced and updates their timestamp. */
    suspend fun markSellBooksSynced(ids: List<String>, syncedAt: Long)
}
