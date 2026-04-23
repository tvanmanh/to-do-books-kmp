package com.books.data.database.datasource.adapter

import com.books.data.database.entity.SellBookEntity
import com.books.domain.model.data.SellBookData

fun SellBookEntity.toData(): SellBookData = SellBookData(
    id = id,
    title = title,
    author = author,
    condition = condition,
    price = price,
    notes = notes,
    updatedAt = updatedAt,
    pendingSync = pendingSync,
)

fun SellBookData.toEntity(): SellBookEntity = SellBookEntity(
    id = id,
    title = title,
    author = author,
    condition = condition,
    price = price,
    notes = notes,
    updatedAt = updatedAt,
    pendingSync = pendingSync,
)
