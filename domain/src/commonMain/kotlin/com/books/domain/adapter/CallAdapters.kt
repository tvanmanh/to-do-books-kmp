package com.books.domain.adapter

import com.books.domain.model.data.CallBookContactData
import com.books.domain.model.data.PagedResultData
import com.books.domain.model.domain.CallBookContactDomain
import com.books.domain.model.domain.PagedResultDomain

fun CallBookContactData.toDomain(): CallBookContactDomain = CallBookContactDomain(
    id = id,
    name = name,
    genre = genre,
    phone = phone,
    priority = priority,
)

fun <T, R> PagedResultData<T>.toDomain(transform: (T) -> R): PagedResultDomain<R> = PagedResultDomain(
    items = items.map(transform),
    page = page,
    totalPages = totalPages,
    lastSyncAt = lastSyncAt,
)
