package com.books.data.network.api

import com.books.data.network.model.BuyBookDto
import com.books.data.network.model.ContactPageDto
import com.books.data.network.model.SellSyncRequest
import com.books.data.network.model.SyncResponseDto
import com.books.data.network.model.WishlistSyncRequest

/** Shared BOOKS API contract backed by the Ktor client. */
interface BooksApiService {
    suspend fun getContacts(page: Int, filter: String, sort: String): ContactPageDto

    suspend fun getCatalog(query: String, sort: String): List<BuyBookDto>

    suspend fun getBookDetail(id: String): BuyBookDto

    suspend fun syncWishlist(request: WishlistSyncRequest): SyncResponseDto

    suspend fun syncSellBooks(request: SellSyncRequest): SyncResponseDto
}
