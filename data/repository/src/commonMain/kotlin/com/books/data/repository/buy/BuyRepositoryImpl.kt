package com.books.data.repository.buy

import com.books.data.database.datasource.WishlistLocalDataSource
import com.books.data.repository.ext.collectFirst
import com.books.data.repository.retryWithTimeout
import com.books.data.network.datasource.BooksRemoteDataSource
import com.books.domain.model.data.BuyBookData
import com.books.domain.model.data.BuyBookDetailData
import com.books.domain.model.domain.BuySortOptionDomain
import com.books.domain.repository.BuyRepository
import com.books.shared.utils.Resource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/** Coordinates remote catalog data with local wishlist state. */
class BuyRepositoryImpl(
    private val remote: BooksRemoteDataSource,
    private val wishlistLocalDataSource: WishlistLocalDataSource,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : BuyRepository {
    override fun observeCatalog(query: String, sort: BuySortOptionDomain): Flow<Resource<List<BuyBookData>>> = flow {
        emit(Resource.Loading)
        val books = retryWithTimeout {
            remote.getCatalog(query = query, sort = sort.name)
        }
        emitAll(
            wishlistLocalDataSource.observeWishlistIds().map { wishlistIds ->
                Resource.Success(books.map { it.copy(isWishlisted = it.id in wishlistIds) })
            },
        )
    }.flowOn(ioDispatcher)

    override fun observeBookDetail(bookId: String): Flow<Resource<BuyBookDetailData>> = flow {
        emit(Resource.Loading)
        val remoteDetail = retryWithTimeout {
            remote.getBookDetail(bookId)
        }
        emitAll(
            wishlistLocalDataSource.observeWishlistIds().map { wishlistIds ->
                Resource.Success(
                    remoteDetail.copy(
                        book = remoteDetail.book.copy(isWishlisted = bookId in wishlistIds),
                    ),
                )
            },
        )
    }.flowOn(ioDispatcher)

    override suspend fun toggleWishlist(bookId: String) {
        val current = wishlistLocalDataSource.observeWishlistIds().collectFirst()
        wishlistLocalDataSource.toggleWishlist(bookId, isWishlisted = bookId in current)
    }

    override fun observeWishlistIds(): Flow<Set<String>> = wishlistLocalDataSource.observeWishlistIds()
}
