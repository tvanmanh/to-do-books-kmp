package com.books.domain.model.data

data class SellBookData(
    val id: String,
    val title: String,
    val author: String,
    val condition: String,
    val price: Double,
    val notes: String,
    val updatedAt: Long,
    val pendingSync: Boolean,
)
