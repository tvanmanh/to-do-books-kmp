package com.books.domain.adapter

import com.books.domain.model.data.SellBookData
import com.books.domain.model.domain.SellBookDomain

fun SellBookData.toDomain(): SellBookDomain = SellBookDomain(
    id = id,
    title = title,
    author = author,
    condition = condition,
    price = price,
    notes = notes,
    updatedAt = updatedAt,
    pendingSync = pendingSync,
)

fun SellBookDomain.toData(): SellBookData = SellBookData(
    id = id,
    title = title,
    author = author,
    condition = condition,
    price = price,
    notes = notes,
    updatedAt = updatedAt,
    pendingSync = pendingSync,
)
