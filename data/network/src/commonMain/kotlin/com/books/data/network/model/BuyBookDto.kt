package com.books.data.network.model

import kotlinx.serialization.Serializable

@Serializable
data class BuyBookDto(
    val id: String,
    val title: String,
    val author: String,
    val genre: String,
    val price: Double,
    val rating: Double,
    val description: String,
    val stock: Int,
    val updatedAt: Long,
)
