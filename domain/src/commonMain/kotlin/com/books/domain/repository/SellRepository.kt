package com.books.domain.repository

import com.books.domain.model.data.SellBookData
import kotlinx.coroutines.flow.Flow

/** Domain contract for local sell listings and their edit lifecycle. */
interface SellRepository {
    /** Observes all locally stored sell listings ordered by most recent update. */
    fun observeSellBooks(): Flow<List<SellBookData>>

    /** Creates or updates a local listing. */
    suspend fun saveBook(book: SellBookData): Result<Unit>

    /** Deletes the listings identified by [ids]. */
    suspend fun deleteBooks(ids: List<String>)

    /** Restores the most recently deleted listings when undo is available. */
    suspend fun undoDelete()
}
