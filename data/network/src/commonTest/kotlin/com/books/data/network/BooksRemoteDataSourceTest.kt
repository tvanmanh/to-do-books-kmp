package com.books.data.network

import com.books.data.network.config.BooksNetworkConfig
import com.books.data.network.datasource.BooksRemoteDataSource
import com.books.data.network.datasource.BooksRemoteDataSourceImpl
import com.books.data.network.mock.MockBooksRemoteStore
import com.books.shared.utils.Resource
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Verifies the mocked remote layer returns correctly shaped data for the app contracts.
 */
class BooksRemoteDataSourceTest {
    private val dataSource: BooksRemoteDataSource = BooksRemoteDataSourceImpl(
        provideBooksApiService(BooksNetworkConfig.Mock(MockBooksRemoteStore())),
    )

    @Test
    // The contacts endpoint should return the first page successfully with the expected page size.
    fun loadsPagedContacts() = runTest {
        val result = dataSource.getContacts(page = 1, filter = "", sort = "NAME")
        assertTrue(result is Resource.Success)
        assertEquals(5, (result as Resource.Success).data.items.size)
    }

    @Test
    // Priority sorting should come back in descending order from the remote source.
    fun sortsContactsByPriorityDescending() = runTest {
        val result = dataSource.getContacts(page = 1, filter = "", sort = "PRIORITY")

        assertTrue(result is Resource.Success)
        val priorities = (result as Resource.Success).data.items.map { it.priority }
        assertTrue(priorities.zipWithNext().all { (left, right) -> left >= right })
    }

    @Test
    // Catalog filtering should narrow the result set to matching titles.
    fun filtersCatalogThroughApi() = runTest {
        val result = dataSource.getCatalog(query = "Title 1", sort = "TITLE")
        assertTrue(result.isNotEmpty())
    }

    @Test
    // Price-desc sorting should return the most expensive mocked books first.
    fun sortsCatalogByPriceDescending() = runTest {
        val result = dataSource.getCatalog(query = "", sort = "PRICE_DESC")

        assertTrue(result.first().price >= result.last().price)
    }

    @Test
    // Book detail should be addressable by id and return the requested mocked book.
    fun loadsBookDetail() = runTest {
        val result = dataSource.getBookDetail("book-1")
        assertEquals("book-1", result.book.id)
    }

    @Test
    // Sync endpoints should complete and report a usable sync timestamp without conflicts.
    fun syncEndpointsReturnWithoutFailure() = runTest {
        dataSource.syncWishlist(ids = listOf("book-1"), lastSyncAt = 100L)
        val result = dataSource.syncSellBooks(items = emptyList(), lastSyncAt = 100L)

        assertFalse(result.conflictedIds.isNotEmpty())
        assertTrue(result.syncedAt > 0L)
    }
}
