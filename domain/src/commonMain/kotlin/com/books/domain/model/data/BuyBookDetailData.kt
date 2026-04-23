package com.books.domain.model.data

data class BuyBookDetailData(
    val book: BuyBookData,
    val description: String,
    val stock: Int,
    val remoteUpdatedAt: Long,
)
