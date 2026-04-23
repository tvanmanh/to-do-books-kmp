package com.books.data.repository.call

import com.books.data.network.datasource.BooksRemoteDataSource
import com.books.data.repository.retryWithTimeout
import com.books.domain.repository.CallRepository

/** Repository implementation for paged contact browsing. */
class CallRepositoryImpl(
    private val remote: BooksRemoteDataSource,
) : CallRepository {
    override suspend fun getContacts(page: Int, filter: String, sort: String) =
        retryWithTimeout { remote.getContacts(page = page, filter = filter, sort = sort) }
}
