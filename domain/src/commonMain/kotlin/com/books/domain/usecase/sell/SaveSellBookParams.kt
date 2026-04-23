package com.books.domain.usecase.sell

data class SaveSellBookParams(
    val id: String?,
    val title: String,
    val author: String,
    val condition: String,
    val price: String,
    val notes: String,
)
