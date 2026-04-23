package com.books.data.repository

import com.books.data.database.datasource.SellBookLocalDataSource
import com.books.data.repository.sell.SellRepositoryImpl
import com.books.domain.model.data.SellBookData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

/**
 * Covers repository coordination rules for sell listings on top of the local data source.
 */
class SellRepositoryImplTest {
    private val local = FakeSellBookLocalDataSource()
    private val repository = SellRepositoryImpl(local)

    @Test
    // Observing sell books should expose the exact flow from the local source.
    fun observeSellBooksDelegatesToLocalSource() {
        val books = flowOf(listOf(sampleBook(id = "1")))
        local.observableBooks = books

        val result = repository.observeSellBooks()

        assertSame(books, result)
    }

    @Test
    // Saving a listing should always mark it pending sync, even if the caller passes a synced item.
    fun saveBookAlwaysMarksItemPendingSync() = runTest {
        repository.saveBook(sampleBook(pendingSync = false))

        assertEquals(true, local.upsertedBooks.single().pendingSync)
    }

    @Test
    // Deleting should remove the requested ids and retain enough state for a future undo.
    fun deleteBooksRemembersDeletedItemsAndDeletesThem() = runTest {
        local.observableBooks = flowOf(listOf(sampleBook(id = "1"), sampleBook(id = "2")))

        repository.deleteBooks(listOf("2"))

        assertEquals(listOf("2"), local.deletedIds.single())
    }

    @Test
    // Undo should restore the most recently deleted batch back into local storage.
    fun undoDeleteRestoresLastDeletedBatch() = runTest {
        local.observableBooks = flowOf(listOf(sampleBook(id = "1"), sampleBook(id = "2")))
        repository.deleteBooks(listOf("1"))

        repository.undoDelete()

        assertEquals(1, local.restoredBatches.single().size)
        assertEquals("1", local.restoredBatches.single().single().id)
    }

    @Test
    // Undo should be a safe no-op when nothing has been deleted yet.
    fun undoDeleteDoesNothingWhenNoDeletionHappened() = runTest {
        repository.undoDelete()

        assertEquals(emptyList(), local.restoredBatches)
    }

    private fun sampleBook(id: String = "1", pendingSync: Boolean = true) = SellBookData(
        id = id,
        title = "Book $id",
        author = "Author",
        condition = "Good",
        price = 10.0,
        notes = "",
        updatedAt = 1L,
        pendingSync = pendingSync,
    )

    private class FakeSellBookLocalDataSource : SellBookLocalDataSource {
        var observableBooks: Flow<List<SellBookData>> = flowOf(emptyList())
        val upsertedBooks = mutableListOf<SellBookData>()
        val deletedIds = mutableListOf<List<String>>()
        val restoredBatches = mutableListOf<List<SellBookData>>()

        override fun observeSellBooks(): Flow<List<SellBookData>> = observableBooks

        override suspend fun upsertSellBook(book: SellBookData) {
            upsertedBooks += book
        }

        override suspend fun deleteSellBooks(ids: List<String>) {
            deletedIds += ids
        }

        override suspend fun restoreSellBooks(books: List<SellBookData>) {
            restoredBatches += books
        }

        override suspend fun pendingSellBooks(limit: Int): List<SellBookData> = emptyList()

        override suspend fun markSellBooksSynced(ids: List<String>, syncedAt: Long) = Unit
    }
}
