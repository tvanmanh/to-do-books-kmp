package com.books.data.network.model

import kotlinx.serialization.Serializable

@Serializable
data class CallContactDto(
    val id: String,
    val name: String,
    val genre: String,
    val phone: String,
    val priority: Int,
)
