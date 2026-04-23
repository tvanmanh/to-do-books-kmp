package com.books.data.network.model

import kotlinx.serialization.Serializable

@Serializable
data class SellBookSyncDto(
    val id: String,
    val title: String,
    val author: String,
    val condition: String,
    val price: Double,
    val notes: String,
    val updatedAt: Long,
)
