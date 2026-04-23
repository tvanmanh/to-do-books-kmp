package com.books.data.network.model

import kotlinx.serialization.Serializable

@Serializable
data class ContactPageDto(
    val items: List<CallContactDto>,
    val page: Int,
    val totalPages: Int,
    val totalItems: Int,
    val lastSyncAt: Long,
)
