package com.books.data.database.datasource

import com.books.data.database.dao.SellBookDao
import com.books.data.database.datasource.adapter.toData
import com.books.data.database.datasource.adapter.toEntity
import com.books.domain.model.data.SellBookData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Room-backed implementation of [SellBookLocalDataSource]. */
class SellBookLocalDataSourceImpl(
    private val dao: SellBookDao,
) : SellBookLocalDataSource {
    override fun observeSellBooks(): Flow<List<SellBookData>> =
        dao.observeSellBooks().map { list -> list.map { it.toData() } }

    override suspend fun upsertSellBook(book: SellBookData) = dao.upsertSellBook(book.toEntity())

    override suspend fun deleteSellBooks(ids: List<String>) = dao.deleteSellBooks(ids)

    override suspend fun restoreSellBooks(books: List<SellBookData>) = dao.upsertSellBooks(books.map { it.toEntity() })

    override suspend fun pendingSellBooks(limit: Int): List<SellBookData> =
        dao.pendingSellBooks(limit).map { it.toData() }

    override suspend fun markSellBooksSynced(ids: List<String>, syncedAt: Long) {
        if (ids.isEmpty()) return
        dao.markSellBooksSynced(ids, syncedAt)
    }
}
