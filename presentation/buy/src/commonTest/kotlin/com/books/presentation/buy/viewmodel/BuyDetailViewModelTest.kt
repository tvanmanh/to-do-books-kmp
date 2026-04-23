package com.books.presentation.buy.viewmodel

import com.books.domain.model.data.BuyBookData
import com.books.domain.model.data.BuyBookDetailData
import com.books.domain.model.domain.BuyBookDetailDomain
import com.books.domain.model.domain.BuySortOptionDomain
import com.books.domain.repository.BuyRepository
import com.books.domain.usecase.buy.ObserveBuyDetailUseCase
import com.books.shared.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Verifies buy-detail screen data is loaded through its ViewModel instead of directly from UI.
 */
class BuyDetailViewModelTest {
    @Test
    fun detailDelegatesToUseCaseWithBookId() = runTest {
        val repository = FakeDetailBuyRepository()
        val viewModel = BuyDetailViewModel(
            bookId = "book-42",
            observeDetailUseCase = ObserveBuyDetailUseCase(repository),
        )

        val detail = viewModel.detail.firstSuccess()

        assertEquals("book-42", repository.lastBookId)
        assertEquals("book-42", detail.book.id)
    }
}

private class FakeDetailBuyRepository : BuyRepository {
    var lastBookId: String? = null

    override fun observeCatalog(query: String, sort: BuySortOptionDomain): Flow<Resource<List<BuyBookData>>> =
        flowOf(Resource.Success(emptyList()))

    override fun observeBookDetail(bookId: String): Flow<Resource<BuyBookDetailData>> {
        lastBookId = bookId
        return flowOf(
            Resource.Success(
                BuyBookDetailData(
                    book = BuyBookData(
                        id = bookId,
                        title = "Book",
                        author = "Author",
                        genre = "Genre",
                        price = 10.0,
                        rating = 4.0,
                        isWishlisted = false,
                    ),
                    description = "Description",
                    stock = 1,
                    remoteUpdatedAt = 0L,
                ),
            ),
        )
    }

    override suspend fun toggleWishlist(bookId: String) = Unit

    override fun observeWishlistIds(): Flow<Set<String>> = flowOf(emptySet())
}

private suspend fun Flow<Resource<BuyBookDetailDomain>>.firstSuccess(): BuyBookDetailDomain {
    return (first() as Resource.Success).data
}
