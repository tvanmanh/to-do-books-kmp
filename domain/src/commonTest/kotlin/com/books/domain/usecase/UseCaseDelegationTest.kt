package com.books.domain.usecase

import com.books.domain.model.data.BuyBookData
import com.books.domain.model.data.BuyBookDetailData
import com.books.domain.model.data.CallBookContactData
import com.books.domain.model.data.HomeSummaryData
import com.books.domain.model.data.PagedResultData
import com.books.domain.model.data.SellBookData
import com.books.domain.model.data.SyncStatusData
import com.books.domain.model.domain.BuySortOptionDomain
import com.books.domain.model.domain.HomeSummaryDomain
import com.books.domain.model.domain.SellBookDomain
import com.books.domain.model.domain.SyncStatusDomain
import com.books.domain.repository.BuyRepository
import com.books.domain.repository.CallRepository
import com.books.domain.repository.HomeRepository
import com.books.domain.repository.SellRepository
import com.books.domain.repository.SyncRepository
import com.books.domain.usecase.buy.ObserveBuyCatalogParams
import com.books.domain.usecase.buy.ObserveBuyCatalogUseCase
import com.books.domain.usecase.buy.ObserveBuyDetailUseCase
import com.books.domain.usecase.buy.ToggleWishlistUseCase
import com.books.domain.usecase.call.GetCallContactsParams
import com.books.domain.usecase.call.GetCallContactsUseCase
import com.books.domain.usecase.home.ObserveHomeSummaryUseCase
import com.books.domain.usecase.sell.DeleteSellBooksUseCase
import com.books.domain.usecase.sell.ObserveSellBooksUseCase
import com.books.domain.usecase.sell.UndoSellDeleteUseCase
import com.books.domain.usecase.sync.EnqueueBackgroundSyncUseCase
import com.books.domain.usecase.sync.ObserveSyncStatusUseCase
import com.books.domain.usecase.sync.RunManualSyncUseCase
import com.books.shared.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.single
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Verifies thin use cases keep repository contracts at the bridge-model layer and map into domain outputs.
 */
class UseCaseDelegationTest {
    @Test
    // Pass the search query and sort option through to the buy catalog repository call.
    fun observeBuyCatalogDelegatesQueryAndSort() = runTest {
        val repository = FakeBuyRepository()
        repository.catalogFlow = flowOf(
            Resource.Success(
                listOf(BuyBookData("book-1", "Book", "Author", "Genre", 10.0, 4.0, false)),
            ),
        )

        val result = ObserveBuyCatalogUseCase(repository).call(
            ObserveBuyCatalogParams(query = "harbor", sort = BuySortOptionDomain.AUTHOR),
        )

        val mapped = (result.single() as Resource.Success).data
        assertEquals(listOf("book-1"), mapped.map { it.id })
        assertEquals("harbor", repository.lastQuery)
        assertEquals(BuySortOptionDomain.AUTHOR, repository.lastSort)
    }

    @Test
    // Forward the selected book id to the detail repository flow and map the bridge model in the use case.
    fun observeBuyDetailDelegatesBookId() = runTest {
        val repository = FakeBuyRepository()
        repository.detailFlow = flowOf(
            Resource.Success(
                BuyBookDetailData(
                    book = BuyBookData("book-1", "Book", "Author", "Genre", 10.0, 4.5, false),
                    description = "desc",
                    stock = 3,
                    remoteUpdatedAt = 10L,
                ),
            ),
        )

        val result = ObserveBuyDetailUseCase(repository).call("book-1")

        val mapped = (result.single() as Resource.Success).data
        assertEquals("book-1", mapped.book.id)
        assertEquals("book-1", repository.lastDetailId)
    }

    @Test
    // Delegate wishlist toggles directly to the buy repository.
    fun toggleWishlistDelegatesBookId() = runTest {
        val repository = FakeBuyRepository()

        ToggleWishlistUseCase(repository).call("book-7")

        assertEquals(listOf("book-7"), repository.toggledIds)
    }

    @Test
    // Preserve paging, filter, and sort inputs when requesting call contacts.
    fun getCallContactsDelegatesPagingAndFilter() = runTest {
        val repository = FakeCallRepository()

        val result = GetCallContactsUseCase(repository).call(
            GetCallContactsParams(page = 2, filter = "fiction", sort = "NAME"),
        )

        val page = (result as Resource.Success).data
        assertEquals(2, page.page)
        assertEquals(listOf("c-1"), page.items.map { it.id })
        assertEquals(2, repository.lastPage)
        assertEquals("fiction", repository.lastFilter)
        assertEquals("NAME", repository.lastSort)
    }

    @Test
    // Expose the home summary flow after converting the repository-facing bridge model into the domain model.
    fun observeHomeSummaryDelegatesFlow() = runTest {
        val summaryFlow = flowOf(HomeSummaryData(1, 2, 3, true, false))
        val repository = object : HomeRepository {
            override fun observeSummary(): Flow<HomeSummaryData> = summaryFlow
        }

        val result = ObserveHomeSummaryUseCase(repository).call()

        assertEquals(HomeSummaryDomain(1, 2, 3, true, false), result.single())
    }

    @Test
    // Expose the sell listings flow after mapping bridge models into domain listings.
    fun observeSellBooksDelegatesFlow() = runTest {
        val sellFlow = flowOf(listOf(SellBookData("1", "Book", "Author", "Good", 10.0, "", 1L, true)))
        val repository = FakeSellRepository(observedBooks = sellFlow)

        val result = ObserveSellBooksUseCase(repository).call()

        assertEquals(listOf(SellBookDomain("1", "Book", "Author", "Good", 10.0, "", 1L, true)), result.single())
    }

    @Test
    // Send the selected sell ids to the delete repository call as one batch.
    fun deleteSellBooksDelegatesIds() = runTest {
        val repository = FakeSellRepository()

        DeleteSellBooksUseCase(repository).call(listOf("1", "2"))

        assertEquals(listOf(listOf("1", "2")), repository.deletedBatches)
    }

    @Test
    // Forward undo requests to the sell repository without extra logic.
    fun undoSellDeleteDelegatesCall() = runTest {
        val repository = FakeSellRepository()

        UndoSellDeleteUseCase(repository).call()

        assertTrue(repository.undoCalled)
    }

    @Test
    // Expose the sync status stream after mapping the repository-facing status into the domain model.
    fun observeSyncStatusDelegatesFlow() = runTest {
        val statusFlow = flowOf(SyncStatusData(pendingItems = 2))
        val repository = FakeSyncRepository(observedStatus = statusFlow)

        val result = ObserveSyncStatusUseCase(repository).call()

        assertEquals(SyncStatusDomain(pendingItems = 2), result.single())
    }

    @Test
    // Return the manual sync result from the repository without wrapping or translation.
    fun runManualSyncDelegatesResult() = runTest {
        val repository = FakeSyncRepository(runResult = Result.success(Unit))

        val result = RunManualSyncUseCase(repository).call()

        assertTrue(result.isSuccess)
        assertEquals(1, repository.manualSyncCalls)
    }

    @Test
    // Delegate background sync scheduling to the repository layer.
    fun enqueueBackgroundSyncDelegatesCall() {
        val repository = FakeSyncRepository()

        EnqueueBackgroundSyncUseCase(repository).call()

        assertEquals(1, repository.enqueueCalls)
    }
}

private class FakeBuyRepository : BuyRepository {
    var lastQuery: String? = null
    var lastSort: BuySortOptionDomain? = null
    var lastDetailId: String? = null
    val toggledIds = mutableListOf<String>()
    var catalogFlow: Flow<Resource<List<BuyBookData>>> = flowOf(Resource.Success(emptyList()))
    var detailFlow: Flow<Resource<BuyBookDetailData>> = flowOf(
        Resource.Success(
            BuyBookDetailData(
                book = BuyBookData("book", "Book", "Author", "Genre", 10.0, 4.0, false),
                description = "",
                stock = 0,
                remoteUpdatedAt = 0L,
            ),
        ),
    )

    override fun observeCatalog(query: String, sort: BuySortOptionDomain): Flow<Resource<List<BuyBookData>>> {
        lastQuery = query
        lastSort = sort
        return catalogFlow
    }

    override fun observeBookDetail(bookId: String): Flow<Resource<BuyBookDetailData>> {
        lastDetailId = bookId
        return detailFlow
    }

    override suspend fun toggleWishlist(bookId: String) {
        toggledIds += bookId
    }

    override fun observeWishlistIds(): Flow<Set<String>> = flowOf(emptySet())
}

private class FakeCallRepository : CallRepository {
    var lastPage: Int? = null
    var lastFilter: String? = null
    var lastSort: String? = null

    override suspend fun getContacts(
        page: Int,
        filter: String,
        sort: String,
    ): Resource<PagedResultData<CallBookContactData>> {
        lastPage = page
        lastFilter = filter
        lastSort = sort
        return Resource.Success(
            PagedResultData(
                items = listOf(CallBookContactData("c-1", "Store 01", "Genre", "0900", 1)),
                page = page,
                totalPages = 1,
                lastSyncAt = 0L,
            ),
        )
    }
}

private class FakeSellRepository(
    private val observedBooks: Flow<List<SellBookData>> = flowOf(emptyList()),
) : SellRepository {
    val deletedBatches = mutableListOf<List<String>>()
    var undoCalled = false

    override fun observeSellBooks(): Flow<List<SellBookData>> = observedBooks

    override suspend fun saveBook(book: SellBookData): Result<Unit> = Result.success(Unit)

    override suspend fun deleteBooks(ids: List<String>) {
        deletedBatches += ids
    }

    override suspend fun undoDelete() {
        undoCalled = true
    }
}

private class FakeSyncRepository(
    private val observedStatus: Flow<SyncStatusData> = flowOf(SyncStatusData()),
    private val runResult: Result<Unit> = Result.success(Unit),
) : SyncRepository {
    var manualSyncCalls = 0
    var enqueueCalls = 0

    override fun observeStatus(): Flow<SyncStatusData> = observedStatus

    override suspend fun runManualSync(): Result<Unit> {
        manualSyncCalls += 1
        return runResult
    }

    override fun enqueueBackgroundSync() {
        enqueueCalls += 1
    }
}
