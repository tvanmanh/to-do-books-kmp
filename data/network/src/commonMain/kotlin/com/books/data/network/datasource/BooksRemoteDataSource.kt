package com.books.data.network.datasource

import com.books.data.network.model.SellBookSyncDto
import com.books.data.network.model.SyncResponseDto
import com.books.domain.model.data.BuyBookData
import com.books.domain.model.data.BuyBookDetailData
import com.books.domain.model.data.CallBookContactData
import com.books.domain.model.data.PagedResultData
import com.books.shared.utils.Resource

/** Contract for all remote BOOKS backend operations used by repositories. */
interface BooksRemoteDataSource {
    /** Exposes the current remote/network availability state known by the gateway. */
    val isOnline: Boolean

    /** Returns the full remote contact count for the home screen summary. */
    suspend fun contactCount(): Int

    /** Loads one contact page and maps it into repository-facing bridge models. */
    suspend fun getContacts(page: Int, filter: String, sort: String): Resource<PagedResultData<CallBookContactData>>

    /** Returns the remote catalog mapped into repository-facing bridge models. */
    suspend fun getCatalog(query: String, sort: String): List<BuyBookData>

    /** Loads a single remote book detail and maps it into a repository-facing bridge detail object. */
    suspend fun getBookDetail(id: String): BuyBookDetailData

    /** Pushes wishlist ids to the backend sync endpoint together with the previous sync timestamp. */
    suspend fun syncWishlist(ids: List<String>, lastSyncAt: Long?)

    /** Pushes pending sell listings to the backend sync endpoint together with the previous sync timestamp. */
    suspend fun syncSellBooks(items: List<SellBookSyncDto>, lastSyncAt: Long?): SyncResponseDto
}
