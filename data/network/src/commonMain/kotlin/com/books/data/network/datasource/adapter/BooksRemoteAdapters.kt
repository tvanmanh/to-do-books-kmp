package com.books.data.network.datasource.adapter

import com.books.data.network.model.BuyBookDto
import com.books.domain.model.data.BuyBookData
import com.books.domain.model.data.BuyBookDetailData

/** Maps a catalog DTO to the lightweight repository-facing buy list model. */
fun BuyBookDto.toBridgeModel(isWishlisted: Boolean): BuyBookData = BuyBookData(
    id = id,
    title = title,
    author = author,
    genre = genre,
    price = price,
    rating = rating,
    isWishlisted = isWishlisted,
)

/** Maps a catalog DTO to the richer repository-facing buy-detail model. */
fun BuyBookDto.toBridgeDetail(isWishlisted: Boolean): BuyBookDetailData = BuyBookDetailData(
    book = toBridgeModel(isWishlisted),
    description = description,
    stock = stock,
    remoteUpdatedAt = updatedAt,
)
