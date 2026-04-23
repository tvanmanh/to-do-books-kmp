package com.books.domain.model.domain

import androidx.compose.runtime.Immutable

@Immutable
data class PagedResultDomain<T>(
    val items: List<T>,
    val page: Int,
    val totalPages: Int,
    val lastSyncAt: Long,
)
