package com.books.domain.repository

import com.books.domain.model.data.BuyBookData
import com.books.domain.model.data.BuyBookDetailData
import com.books.domain.model.domain.BuySortOptionDomain
import com.books.shared.utils.Resource
import kotlinx.coroutines.flow.Flow

/**
 * Domain contract for the buying flow.
 *
 * This repository exposes the remote catalog together with the locally persisted wishlist state.
 */
interface BuyRepository {
    /** Observes catalog items filtered by [query] and ordered by [sort]. */
    fun observeCatalog(query: String, sort: BuySortOptionDomain): Flow<Resource<List<BuyBookData>>>

    /** Observes a single book detail enriched with current wishlist state. */
    fun observeBookDetail(bookId: String): Flow<Resource<BuyBookDetailData>>

    /** Adds or removes a book from the local wishlist. */
    suspend fun toggleWishlist(bookId: String)

    /** Emits the current set of wishlisted book ids. */
    fun observeWishlistIds(): Flow<Set<String>>
}
