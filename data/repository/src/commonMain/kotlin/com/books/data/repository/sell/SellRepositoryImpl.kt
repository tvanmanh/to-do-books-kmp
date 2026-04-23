package com.books.data.repository.sell

import com.books.data.database.datasource.SellBookLocalDataSource
import com.books.data.repository.ext.collectFirst
import com.books.domain.model.data.SellBookData
import com.books.domain.repository.SellRepository
import kotlinx.coroutines.flow.Flow

/** Repository implementation for local sell listing management. */
class SellRepositoryImpl(
    private val sellBookLocalDataSource: SellBookLocalDataSource,
) : SellRepository {
    private var lastDeleted: List<SellBookData> = emptyList()

    override fun observeSellBooks(): Flow<List<SellBookData>> = sellBookLocalDataSource.observeSellBooks()

    override suspend fun saveBook(book: SellBookData): Result<Unit> = runCatching {
        sellBookLocalDataSource.upsertSellBook(book.copy(pendingSync = true))
    }

    override suspend fun deleteBooks(ids: List<String>) {
        lastDeleted = sellBookLocalDataSource.observeSellBooks().collectFirst().filter { it.id in ids }
        sellBookLocalDataSource.deleteSellBooks(ids)
    }

    override suspend fun undoDelete() {
        if (lastDeleted.isNotEmpty()) {
            sellBookLocalDataSource.restoreSellBooks(lastDeleted)
            lastDeleted = emptyList()
        }
    }
}
