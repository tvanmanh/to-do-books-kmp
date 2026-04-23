package com.books.data.network.datasource

import com.books.data.network.api.BooksApiService
import com.books.data.network.datasource.adapter.toBridgeDetail
import com.books.data.network.datasource.adapter.toBridgeModel
import com.books.data.network.model.SellBookSyncDto
import com.books.data.network.model.SellSyncRequest
import com.books.data.network.model.SyncResponseDto
import com.books.data.network.model.WishlistSyncRequest
import com.books.domain.model.data.BuyBookData
import com.books.domain.model.data.BuyBookDetailData
import com.books.domain.model.data.CallBookContactData
import com.books.domain.model.data.PagedResultData
import com.books.shared.constants.AppConstants
import com.books.shared.bridge.network.NetworkMonitor
import com.books.shared.utils.Resource

/** Shared Ktor-backed implementation of [BooksRemoteDataSource]. */
class BooksRemoteDataSourceImpl(
    private val service: BooksApiService,
) : BooksRemoteDataSource {
    override val isOnline: Boolean
        get() = NetworkMonitor.currentStatus()

    override suspend fun contactCount(): Int =
        service.getContacts(page = AppConstants.FIRST_PAGE, filter = "", sort = "NAME").totalItems

    override suspend fun getContacts(
        page: Int,
        filter: String,
        sort: String,
    ): Resource<PagedResultData<CallBookContactData>> =
        runCatching { service.getContacts(page = page, filter = filter, sort = sort) }
            .fold(
                onSuccess = {
                    Resource.Success(
                        PagedResultData(
                            items = it.items.map { dto ->
                                CallBookContactData(
                                    id = dto.id,
                                    name = dto.name,
                                    genre = dto.genre,
                                    phone = dto.phone,
                                    priority = dto.priority,
                                )
                            },
                            page = it.page,
                            totalPages = it.totalPages,
                            lastSyncAt = it.lastSyncAt,
                        ),
                    )
                },
                onFailure = { Resource.Error(it.message ?: "Unable to load contacts") },
            )

    override suspend fun getCatalog(query: String, sort: String): List<BuyBookData> =
        service.getCatalog(query = query, sort = sort).map { dto -> dto.toBridgeModel(isWishlisted = false) }

    override suspend fun getBookDetail(id: String): BuyBookDetailData =
        service.getBookDetail(id).toBridgeDetail(isWishlisted = false)

    override suspend fun syncWishlist(ids: List<String>, lastSyncAt: Long?) {
        service.syncWishlist(WishlistSyncRequest(ids = ids, lastSyncAt = lastSyncAt))
    }

    override suspend fun syncSellBooks(items: List<SellBookSyncDto>, lastSyncAt: Long?): SyncResponseDto =
        service.syncSellBooks(SellSyncRequest(items = items, lastSyncAt = lastSyncAt))
}
