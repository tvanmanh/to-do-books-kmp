package com.books.domain.model.data

data class BuyBookData(
    val id: String,
    val title: String,
    val author: String,
    val genre: String,
    val price: Double,
    val rating: Double,
    val isWishlisted: Boolean,
)
