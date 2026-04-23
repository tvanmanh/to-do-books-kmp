package com.books.domain.model.data

data class PagedResultData<T>(
    val items: List<T>,
    val page: Int,
    val totalPages: Int,
    val lastSyncAt: Long,
)
