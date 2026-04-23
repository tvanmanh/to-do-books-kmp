package com.books.domain.adapter

import com.books.domain.model.data.BuyBookData
import com.books.domain.model.data.BuyBookDetailData
import com.books.domain.model.domain.BuyBookDomain
import com.books.domain.model.domain.BuyBookDetailDomain

fun BuyBookData.toDomain(): BuyBookDomain = BuyBookDomain(
    id = id,
    title = title,
    author = author,
    genre = genre,
    price = price,
    rating = rating,
    isWishlisted = isWishlisted,
)

fun BuyBookDetailData.toDomain(): BuyBookDetailDomain = BuyBookDetailDomain(
    book = book.toDomain(),
    description = description,
    stock = stock,
    remoteUpdatedAt = remoteUpdatedAt,
)
