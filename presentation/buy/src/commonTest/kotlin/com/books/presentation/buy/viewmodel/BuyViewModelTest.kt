package com.books.presentation.buy.viewmodel

import com.books.domain.model.data.BuyBookData
import com.books.domain.model.data.BuyBookDetailData
import com.books.domain.model.domain.BuyBookDomain
import com.books.domain.model.domain.BuySortOptionDomain
import com.books.domain.repository.BuyRepository
import com.books.domain.usecase.buy.ObserveBuyCatalogUseCase
import com.books.domain.usecase.buy.ToggleWishlistUseCase
import com.books.shared.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
/**
 * Exercises buy-screen state changes so filtering and wishlist actions stay predictable in the UI.
 */
class BuyViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    // Updating the search query should refresh catalog results and keep the new query in state.
    fun updateQueryChangesUiStateAndCatalogRequest() = runTest {
        val repository = FakeBuyRepository()
        val viewModel = BuyViewModel(
            observeCatalogUseCase = ObserveBuyCatalogUseCase(repository),
            toggleWishlistUseCase = ToggleWishlistUseCase(repository),
        )

        viewModel.updateQuery("harbor")
        val result = viewModel.catalog
            .firstSuccess()

        assertEquals("harbor", viewModel.uiState.value.query)
        assertEquals("harbor", repository.lastQuery)
        assertEquals(BuySortOptionDomain.TITLE, repository.lastSort)
        assertEquals("harbor", result.first().title)
    }

    @Test
    // Changing sort should update UI state and request a fresh catalog with the selected ordering.
    fun updateSortChangesUiStateAndCatalogRequest() = runTest {
        val repository = FakeBuyRepository()
        val viewModel = BuyViewModel(
            observeCatalogUseCase = ObserveBuyCatalogUseCase(repository),
            toggleWishlistUseCase = ToggleWishlistUseCase(repository),
        )

        viewModel.updateSort(BuySortOptionDomain.PRICE_DESC)
        viewModel.catalog.firstSuccess()

        assertEquals(BuySortOptionDomain.PRICE_DESC, viewModel.uiState.value.sort)
        assertEquals(BuySortOptionDomain.PRICE_DESC, repository.lastSort)
    }

    @Test
    // The wishlist-only toggle should only affect screen state and not trigger repository mutations.
    fun updateWishlistOnlyChangesFlagOnly() {
        val repository = FakeBuyRepository()
        val viewModel = BuyViewModel(
            observeCatalogUseCase = ObserveBuyCatalogUseCase(repository),
            toggleWishlistUseCase = ToggleWishlistUseCase(repository),
        )

        viewModel.updateWishlistOnly(true)

        assertTrue(viewModel.uiState.value.showWishlistOnly)
        assertFalse(repository.toggleCalled)
    }

    @Test
    // Tapping wishlist from the screen should delegate to the domain action with the chosen book id.
    fun toggleWishlistDelegatesToUseCase() = runTest {
        val repository = FakeBuyRepository()
        val viewModel = BuyViewModel(
            observeCatalogUseCase = ObserveBuyCatalogUseCase(repository),
            toggleWishlistUseCase = ToggleWishlistUseCase(repository),
        )

        viewModel.toggleWishlist("book-9")
        advanceUntilIdle()

        assertTrue(repository.toggleCalled)
        assertEquals("book-9", repository.toggledId)
    }
}

private class FakeBuyRepository : BuyRepository {
    var lastQuery: String? = null
    var lastSort: BuySortOptionDomain? = null
    var toggledId: String? = null
    var toggleCalled = false

    override fun observeCatalog(query: String, sort: BuySortOptionDomain): Flow<Resource<List<BuyBookData>>> {
        lastQuery = query
        lastSort = sort
        return flowOf(
            Resource.Success(
                listOf(
                    BuyBookData(
                        id = "book-1",
                        title = query.ifBlank { "default" },
                        author = "Author",
                        genre = "Genre",
                        price = 10.0,
                        rating = 4.0,
                        isWishlisted = false,
                    ),
                ),
            ),
        )
    }

    override fun observeBookDetail(bookId: String): Flow<Resource<BuyBookDetailData>> = flowOf(
        Resource.Success(
            BuyBookDetailData(
                book = BuyBookData(bookId, "Book", "Author", "Genre", 10.0, 4.0, false),
                description = "",
                stock = 1,
                remoteUpdatedAt = 0L,
            ),
        ),
    )

    override suspend fun toggleWishlist(bookId: String) {
        toggleCalled = true
        toggledId = bookId
    }

    override fun observeWishlistIds(): Flow<Set<String>> = flowOf(emptySet())
}

private suspend fun kotlinx.coroutines.flow.Flow<Resource<List<BuyBookDomain>>>.firstSuccess(): List<BuyBookDomain> {
    return (first() as Resource.Success).data
}
