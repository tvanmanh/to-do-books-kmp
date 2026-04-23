package com.books.data.network.api

import com.books.data.network.model.BuyBookDto
import com.books.data.network.model.ContactPageDto
import com.books.data.network.model.SellSyncRequest
import com.books.data.network.model.SyncResponseDto
import com.books.data.network.model.WishlistSyncRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class KtorBooksApiService(
    private val client: HttpClient,
) : BooksApiService {
    override suspend fun getContacts(page: Int, filter: String, sort: String): ContactPageDto =
        client.get("contacts") {
            parameter("page", page)
            parameter("filter", filter)
            parameter("sort", sort)
        }.body()

    override suspend fun getCatalog(query: String, sort: String): List<BuyBookDto> =
        client.get("catalog") {
            parameter("query", query)
            parameter("sort", sort)
        }.body()

    override suspend fun getBookDetail(id: String): BuyBookDto =
        client.get("catalog/$id").body()

    override suspend fun syncWishlist(request: WishlistSyncRequest): SyncResponseDto =
        client.post("sync/wishlist") {
            header(MOCK_ITEM_COUNT_HEADER, request.ids.size)
            setBody(request)
        }.body()

    override suspend fun syncSellBooks(request: SellSyncRequest): SyncResponseDto =
        client.post("sync/sell") {
            header(MOCK_ITEM_COUNT_HEADER, request.items.size)
            setBody(request)
        }.body()

    companion object {
        const val MOCK_ITEM_COUNT_HEADER = "X-Mock-Item-Count"
    }
}
